package dev.orgtd

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** 日志里「完成」行的统一格式：`14:37 任务标题 · Work / IRF`。 */
object LogLine {

    private val TIME = DateTimeFormatter.ofPattern("HH:mm")

    fun completion(title: String, path: String?, at: LocalDateTime): String = buildString {
        append(at.format(TIME)).append(' ').append(title)
        if (!path.isNullOrBlank()) append(" · ").append(path)
    }
}
