package dev.orgtd

import dev.orgtd.orgmode.OrgDocument
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchiveSweepTest {

    private val doc = OrgDocument.parse(
        "* Work\n** IRF\n*** TODO 待办\n*** DONE 完成\n*** CANCELED 取消\n",
    )

    @Test
    fun `批量归档同时收走完成和取消的任务`() {
        assertEquals(2, ArchiveSweep.count(doc))

        val archived = ArchiveSweep.archiveAll(
            doc,
            "gtd.org",
            LocalDateTime.of(2026, 12, 14, 15, 0),
        ).serialize()

        assertTrue(archived.contains("* Archived"))
        assertTrue(archived.contains("** DONE 完成"))
        assertTrue(archived.contains("** CANCELED 取消"))
        assertTrue(archived.contains("*** TODO 待办"))
        assertEquals(0, ArchiveSweep.count(OrgDocument.parse(archived)))
    }

    @Test
    fun `重复归档不会产生多余内容`() {
        val once = ArchiveSweep.archiveAll(doc, "gtd.org", LocalDateTime.of(2026, 12, 14, 15, 0))
        val twice = ArchiveSweep.archiveAll(once, "gtd.org", LocalDateTime.of(2026, 12, 14, 15, 1))

        assertEquals(once.serialize(), twice.serialize())
    }
}
