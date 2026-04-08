package com.example.remittance_tracker.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.remittance_tracker.data.local.TransactionDatabase
import com.example.remittance_tracker.data.model.FailedNotification
import com.example.remittance_tracker.data.repository.TransactionRepository
import com.example.remittance_tracker.parser.BankParser
import com.example.remittance_tracker.parser.JawwalPayParser
import com.example.remittance_tracker.parser.PalPayParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationInterceptor : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private lateinit var repository: TransactionRepository
    
    private val parsers = listOf(
        BankParser(),
        JawwalPayParser(),
        PalPayParser()
    )

    override fun onCreate() {
        super.onCreate()
        val database = TransactionDatabase.getDatabase(this)
        repository = TransactionRepository(database.transactionDao())
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""

        Log.d("NotificationInterceptor", "Received from $packageName: $title - $text")

        val matchingParser = parsers.find { it.getPackageName() == packageName }
        
        matchingParser?.let { parser ->
            serviceScope.launch {
                try {
                    val transaction = parser.parse(text)
                    if (transaction != null) {
                        // Check for duplicates before inserting
                        if (!repository.isDuplicate(transaction.notificationHash)) {
                            repository.insertTransaction(transaction)
                            Log.d("NotificationInterceptor", "Saved transaction: ${transaction.amount} ${transaction.currency}")
                        } else {
                            Log.d("NotificationInterceptor", "Duplicate notification ignored")
                        }
                    } else {
                        // If it's from a tracked app but parsing failed, log it
                        repository.insertFailedNotification(
                            FailedNotification(
                                sourceApp = packageName,
                                timestamp = System.currentTimeMillis(),
                                rawNotification = text,
                                errorMessage = "Parsing failed for: $text"
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.e("NotificationInterceptor", "Error processing notification", e)
                }
            }
        }
    }
}
