package simats.com.oralrehab.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getTodayString(): String = dateFormat.format(Date())

    fun formatLongToDateString(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }
}
