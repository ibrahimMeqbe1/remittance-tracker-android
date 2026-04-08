package com.example.remittance_tracker.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remittance_tracker.data.local.TransactionDatabase
import com.example.remittance_tracker.data.model.Transaction
import com.example.remittance_tracker.data.repository.TransactionRepository
import com.example.remittance_tracker.presentation.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private val viewModel: TransactionViewModel by viewModels {
        val database = TransactionDatabase.getDatabase(this)
        TransactionViewModel.Factory(TransactionRepository(database.transactionDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colors.background) {
                    RemittanceDashboard(viewModel)
                }
            }
        }
    }
}

@Composable
fun RemittanceDashboard(viewModel: TransactionViewModel) {
    val transactions by viewModel.allTransactions.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "سجل الحوالات الآلي",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        SummaryCard(transactions)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "آخر العمليات",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn {
            items(transactions) { transaction ->
                TransactionItem(transaction)
            }
        }
    }
}

@Composable
fun SummaryCard(transactions: List<Transaction>) {
    val totalAmount = transactions.sumOf { it.amount }
    Card(
        elevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color(0xFFE3F2FD)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "إجمالي الحوالات", fontSize = 16.sp)
            Text(
                text = "$totalAmount USD", // Simplification: assuming one currency for summary
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1976D2)
            )
            Text(text = "عدد العمليات: ${transactions.size}", fontSize = 14.sp)
        }
    }
}

@Composable
fun TransactionItem(transaction: Transaction) {
    Card(
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = transaction.senderName, fontWeight = FontWeight.Bold)
                Text(text = transaction.sourceApp, fontSize = 12.sp, color = Color.Gray)
                val date = Date(transaction.timestamp)
                val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                Text(text = format.format(date), fontSize = 10.sp, color = Color.LightGray)
            }
            Text(
                text = "${transaction.amount} ${transaction.currency}",
                color = Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
