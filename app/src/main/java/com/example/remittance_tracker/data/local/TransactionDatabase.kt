package com.example.remittance_tracker.data.local

import android.content.Context
import androidx.room.*
import com.example.remittance_tracker.data.model.FailedNotification
import com.example.remittance_tracker.data.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("SELECT EXISTS(SELECT 1 FROM transactions WHERE notificationHash = :hash LIMIT 1)")
    suspend fun isDuplicate(hash: String): Boolean

    @Insert
    suspend fun insertFailedNotification(failed: FailedNotification)

    @Query("SELECT * FROM failed_notifications ORDER BY timestamp DESC")
    fun getAllFailedNotifications(): Flow<List<FailedNotification>>
}

@Database(entities = [Transaction::class, FailedNotification::class], version = 1, exportSchema = false)
abstract class TransactionDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: TransactionDatabase? = null

        fun getDatabase(context: Context): TransactionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TransactionDatabase::class.java,
                    "remittance_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
