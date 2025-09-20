package rmit.ad.labtest.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

fun LocalDateTime.toDisplayString(): String {
    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")
    return this.format(formatter)
}

fun LocalDateTime.toDateString(): String {
    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    return this.format(formatter)
}

fun LocalDateTime.toTimeString(): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    return this.format(formatter)
}
