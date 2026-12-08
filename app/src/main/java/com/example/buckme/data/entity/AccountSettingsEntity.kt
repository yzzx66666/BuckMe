package com.example.buckme.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_settings")
data class AccountSettingsEntity(
    @PrimaryKey
    val id: Long = 1,
    val accountName: String = "活期账户",
    val openingBalanceInCents: Long = 10000L, // Initial $100.00
    val currencyCode: String = "$",
    val playSplashVideo: Boolean = true,
    val customIncomeCategories: String = "",
    val customExpenseCategories: String = ""
)
