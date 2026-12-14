package com.example.snoopkick.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object FormatUtils {
    
    // Format price to currency
    fun formatPrice(price: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return format.format(price)
    }

    fun formatRupiah(price: Double): String {
        val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "Rp ${format.format(price)}"
    }
    
    // Format price without currency symbol
    fun formatPriceNumber(price: Double): String {
        return String.format(Locale.US, "%,.2f", price)
    }
    
    // Parse date from API format
    fun parseDate(dateString: String, inputFormat: String = "yyyy-MM-dd HH:mm:ss"): Date? {
        return try {
            val format = SimpleDateFormat(inputFormat, Locale.US)
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
    
    // Format date for display
    fun formatDate(date: Date, outputFormat: String = "MMM dd, yyyy"): String {
        val format = SimpleDateFormat(outputFormat, Locale.US)
        return format.format(date)
    }
    
    // Format date string
    fun formatDateString(
        dateString: String,
        inputFormat: String = "yyyy-MM-dd HH:mm:ss",
        outputFormat: String = "MMM dd, yyyy"
    ): String {
        return try {
            val date = parseDate(dateString, inputFormat)
            date?.let { formatDate(it, outputFormat) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
    
    // Format relative time (e.g., "2 hours ago")
    fun formatRelativeTime(dateString: String): String {
        val date = parseDate(dateString) ?: return dateString
        val now = Date()
        val diff = now.time - date.time
        
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        
        return when {
            days > 30 -> formatDate(date)
            days > 1 -> "${days.toInt()} days ago"
            days == 1L -> "Yesterday"
            hours > 1 -> "${hours.toInt()} hours ago"
            hours == 1L -> "1 hour ago"
            minutes > 1 -> "${minutes.toInt()} minutes ago"
            minutes == 1L -> "1 minute ago"
            else -> "Just now"
        }
    }
}
