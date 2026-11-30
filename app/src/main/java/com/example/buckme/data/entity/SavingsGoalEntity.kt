package com.example.buckme.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey
    val id: Long = 1,
    val goalName: String = "家庭储蓄",
    val targetAmountInCents: Long = 500000L, // $5,000.00
    val savedAmountInCents: Long = 0L,     // $0.00
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
