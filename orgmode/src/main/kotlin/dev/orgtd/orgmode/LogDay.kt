package dev.orgtd.orgmode

import java.time.LocalDate

/** `* Log` 数据树里的一天。 */
data class LogDay(
    val date: LocalDate,
    val done: List<String>,
    val notes: List<String>,
)
