package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val DB_PATTERN = "yyyy-MM-dd"
    
    fun getCurrentDateStr(): String {
        val sdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDateStrForDisplay(dateStr: String): String {
        return try {
            val dbSdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
            val date = dbSdf.parse(dateStr)
            if (date != null) {
                val displaySdf = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
                displaySdf.format(date)
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }

    fun formatDateShort(dateStr: String): String {
        return try {
            val dbSdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
            val date = dbSdf.parse(dateStr)
            if (date != null) {
                val shortSdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                shortSdf.format(date)
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }
    
    fun getDayOfWeekLetter(dateStr: String): String {
        return try {
            val dbSdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
            val date = dbSdf.parse(dateStr)
            if (date != null) {
                val letterSdf = SimpleDateFormat("E", Locale.getDefault())
                letterSdf.format(date).substring(0, 1)
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getGreetingMessage(name: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val period = when {
            hour in 5..11 -> "Morning"
            hour in 12..16 -> "Afternoon"
            hour in 17..21 -> "Evening"
            else -> "Night"
        }
        return "Good $period, $name"
    }

    fun getPastNDays(n: Int): List<String> {
        val list = mutableListOf<String>()
        val dbSdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
        val cal = Calendar.getInstance()
        for (i in 0 until n) {
            list.add(0, dbSdf.format(cal.time)) // add chronologically
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return list
    }

    fun getMonthDays(offsetMonths: Int = 0): List<String> {
        val list = mutableListOf<String>()
        val dbSdf = SimpleDateFormat(DB_PATTERN, Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -offsetMonths)
        val targetMonth = cal.get(Calendar.MONTH)
        
        cal.set(Calendar.DAY_OF_MONTH, 1)
        while (cal.get(Calendar.MONTH) == targetMonth) {
            list.add(dbSdf.format(cal.time))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return list
    }
}
