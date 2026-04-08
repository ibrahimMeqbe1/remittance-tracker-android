package com.example.remittance_tracker.parser

import com.example.remittance_tracker.data.model.SourceApp
import com.example.remittance_tracker.data.model.Transaction
import java.security.MessageDigest
import java.util.regex.Pattern

interface NotificationParser {
    fun parse(text: String): Transaction?
    fun getPackageName(): String
}

abstract class BaseParser : NotificationParser {
    protected fun generateHash(text: String): String {
        return MessageDigest.getInstance("MD5")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
}

class BankParser : BaseParser() {
    override fun getPackageName() = "com.bop.mobile" // Example package name for Bank of Palestine

    override fun parse(text: String): Transaction? {
        // Example: "وصلتك حوالة بمبلغ 100 USD من محمد أحمد"
        val regex = "وصلتك حوالة بمبلغ (\\d+\\.?\\d*) (\\w+) من (.+)".toRegex()
        val matchResult = regex.find(text)

        return matchResult?.let {
            val (amount, currency, sender) = it.destructured
            Transaction(
                sourceApp = SourceApp.BOP.name,
                timestamp = System.currentTimeMillis(),
                senderName = sender.trim(),
                amount = amount.toDouble(),
                currency = currency,
                rawNotification = text,
                notificationHash = generateHash(text)
            )
        }
    }
}

class JawwalPayParser : BaseParser() {
    override fun getPackageName() = "com.jawwalpay.customer"

    override fun parse(text: String): Transaction? {
        // Example: "تم استلام 50 ILS من 059xxxxxxx"
        val regex = "تم استلام (\\d+\\.?\\d*) (\\w+) من (.+)".toRegex()
        val matchResult = regex.find(text)

        return matchResult?.let {
            val (amount, currency, sender) = it.destructured
            Transaction(
                sourceApp = SourceApp.JawwalPay.name,
                timestamp = System.currentTimeMillis(),
                senderName = sender.trim(),
                amount = amount.toDouble(),
                currency = currency,
                rawNotification = text,
                notificationHash = generateHash(text)
            )
        }
    }
}

class PalPayParser : BaseParser() {
    override fun getPackageName() = "com.palpay.wallet"

    override fun parse(text: String): Transaction? {
        // Example: "حوالة واردة بقيمة 200 ILS من شركة X"
        val regex = "حوالة واردة بقيمة (\\d+\\.?\\d*) (\\w+) من (.+)".toRegex()
        val matchResult = regex.find(text)

        return matchResult?.let {
            val (amount, currency, sender) = it.destructured
            Transaction(
                sourceApp = SourceApp.PalPay.name,
                timestamp = System.currentTimeMillis(),
                senderName = sender.trim(),
                amount = amount.toDouble(),
                currency = currency,
                rawNotification = text,
                notificationHash = generateHash(text)
            )
        }
    }
}
