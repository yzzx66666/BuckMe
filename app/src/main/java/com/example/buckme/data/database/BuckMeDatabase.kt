package com.example.buckme.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.buckme.data.dao.BuckMeDao
import com.example.buckme.data.entity.AccountSettingsEntity
import com.example.buckme.data.entity.SavingsGoalEntity
import com.example.buckme.data.entity.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TransactionEntity::class,
        SavingsGoalEntity::class,
        AccountSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BuckMeDatabase : RoomDatabase() {

    abstract fun buckMeDao(): BuckMeDao

    companion object {
        @Volatile
        private var INSTANCE: BuckMeDatabase? = null

        fun getDatabase(context: Context): BuckMeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BuckMeDatabase::class.java,
                    "buckme_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(DatabaseCallback(context.applicationContext))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.buckMeDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: BuckMeDao) {
                if (dao.getAccountSettingsSync() == null) {
                    dao.insertOrUpdateAccountSettings(
                        AccountSettingsEntity(
                            id = 1,
                            accountName = "活期账户",
                            openingBalanceInCents = 10000L, // $100.00
                            currencyCode = "$",
                            playSplashVideo = true
                        )
                    )
                }
                if (dao.getSavingsGoalSync() == null) {
                    dao.insertOrUpdateSavingsGoal(
                        SavingsGoalEntity(
                            id = 1,
                            goalName = "家庭储蓄",
                            targetAmountInCents = 500000L, // $5,000.00
                            savedAmountInCents = 0L         // $0.00
                        )
                    )
                }
            }
        }
    }
}
