package dev.orgtd

import dev.orgtd.orgmode.Headline
import dev.orgtd.orgmode.OrgDocument
import java.time.LocalDateTime

/** 批量归档：把已完成（DONE）和已取消（CANCELED）的任务一起沉到 `* Archived`。 */
object ArchiveSweep {

    fun count(doc: OrgDocument): Int {
        val archived = archivedRoots(doc)
        return doc.entries.count { candidate ->
            (candidate.isDone || candidate.keyword == "CANCELED") &&
                !insideArchived(candidate, archived)
        }
    }

    fun archiveAll(doc: OrgDocument, fileName: String, now: LocalDateTime): OrgDocument {
        var working = doc
        while (true) {
            val archived = archivedRoots(working)
            val target = working.entries.firstOrNull { candidate ->
                (candidate.isDone || candidate.keyword == "CANCELED") &&
                    !insideArchived(candidate, archived)
            } ?: break

            val withId = working.ensureId(target)
            val id = withId.entryAt(target.lineIndex)?.id ?: break
            val next = withId.archive(id, fileName, now)
            if (next.serialize() == working.serialize()) break
            working = next
        }
        return working
    }

    private fun archivedRoots(doc: OrgDocument): List<Headline> =
        doc.entries.filter {
            it.properties.containsKey("ARCHIVE_TIME") || it.properties.containsKey("ARCHIVED_AT")
        }

    private fun insideArchived(candidate: Headline, roots: List<Headline>): Boolean =
        roots.any { candidate.lineIndex >= it.lineIndex && candidate.lineIndex < it.endExclusive }
}
