package com.example.remittance_tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

sealed class SourceApp(val name: String) {
    object BOP : SourceApp("Bank of Palestine")
    object JawwalPay : SourceApp("Jawwal Pay")
    object PalPay : SourceApp("PalPay")
    object Unknown : SourceApp("Unknown")

    companion object {
        fun fromString(name: String): SourceApp {
            return when (name) {
                BOP.name -> BOP
                JawwalPay.name -> JawwalPay
                PalPay.name -> PalPay
                else -> Unknown
            }
        }
    }
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceApp: String, // Stored as String for Room compatibility
    val timestamp: Long,
    val senderName: String,
    val amount: Double,
    val currency: String,
    val rawNotification: String,
    val notificationHash: String
)

@Entity(tableName = "failed_notifications")
data class FailedNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceApp: String,
    val timestamp: Long,
    val rawNotification: String,
    val errorMessage: String
)
