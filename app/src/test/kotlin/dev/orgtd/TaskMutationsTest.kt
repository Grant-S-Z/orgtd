package dev.orgtd

import dev.orgtd.orgmode.OrgDocument
import java.time.LocalDateTime
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskMutationsTest {

    @Test
    fun `勾选完成后条目沉到最后一个 TODO 之后`() {
        val doc = OrgDocument.parse("* Work\n** TODO A\n** TODO B\n** DONE 旧完成\n")
        val result = TaskMutations.toggle(doc, 1, LocalDateTime.of(2026, 12, 8, 10, 0)).serialize()

        val b = result.indexOf("** TODO B")
        val a = result.indexOf("** DONE A")
        val old = result.indexOf("** DONE 旧完成")
        assertTrue(b in 0 until a)
        assertTrue(a in 0 until old)
    }

    @Test
    fun `没有剩余 TODO 时移动到分类末尾`() {
        val doc = OrgDocument.parse("* Work\n** TODO A\n** DONE 旧完成\n")
        val result = TaskMutations.toggle(doc, 1, LocalDateTime.of(2026, 12, 8, 10, 0)).serialize()

        assertTrue(result.indexOf("** DONE 旧完成") < result.indexOf("** DONE A"))
    }

    @Test
    fun `关闭整理后完成后保持原位`() {
        val doc = OrgDocument.parse("* Work\n** TODO A\n** TODO B\n** DONE 旧完成\n")
        val result = TaskMutations.toggle(
            doc,
            1,
            LocalDateTime.of(2026, 12, 8, 10, 0),
            tidy = false,
        ).serialize()

        val a = result.indexOf("** DONE A")
        val b = result.indexOf("** TODO B")
        assertTrue(a in 0 until b)
    }

    @Test
    fun `取消勾选不会移动条目`() {
        val doc = OrgDocument.parse("* Work\n** DONE A\n** TODO B\n")
        val result = TaskMutations.toggle(doc, 1, LocalDateTime.of(2026, 12, 8, 10, 0)).serialize()

        assertTrue(result.indexOf("** TODO A") < result.indexOf("** TODO B"))
    }
}
