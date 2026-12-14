package dev.orgtd

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class Language { SYSTEM, ZH, EN }

/**
 * 界面文案。
 *
 * 没有走 Android 资源文件，是因为切换语言要在不重建 Activity 的情况下立即生效，
 * 而且后台的通知动作、ViewModel 的错误提示也要用同一套文案。
 * [en] 为 true 时返回英文。
 */
class AppStrings(private val en: Boolean) {

    val isEnglish: Boolean get() = en

    private fun s(zh: String, english: String) = if (en) english else zh

    // 底部导航
    val today = s("今天", "Today")
    val week = s("本周", "This week")
    val all = s("全部", "All")
    val completed = s("已完成", "Done")
    val inbox = s("Inbox", "Inbox")
    val lists = s("清单", "Lists")
    fun listProgress(open: Int, done: Int) =
        s("$open 待办 · $done 完成", "$open open · $done done")
    val archiveAll = s("归档全部已完成/已取消", "Archive all done/canceled")
    fun archiveAllConfirm(count: Int) =
        s(
            "归档全部 $count 个已完成或已取消的任务？归档后可在「已归档」里取消归档。",
            "Archive all $count done or canceled tasks? You can restore them from Archived later.",
        )
    val moveToList = s("移动到清单", "Move to list")
    val completedProjects = s("已完成项目", "Completed projects")
    val completeProject = s("标记项目完成", "Mark project complete")
    val reopenProject = s("重新打开项目", "Reopen project")
    val projectAllDone = s("所有任务已完成，可以标记项目完成", "All tasks done — you can mark this project complete")
    val widgetError = s("组件读取失败", "Widget error")
    val postponeToDate = s("推迟到某天…", "Postpone to a date…")
    val remindBefore5 = s("提前 5 分钟提醒", "Remind 5 min before")
    val appSettings = s("后台运行设置", "Background settings")
    val appSettingsHint = s(
        "华为/鸿蒙机型建议在「应用启动管理」里允许 orgtd 自启动和后台活动，否则提醒可能被系统清掉。",
        "On Huawei/HarmonyOS, allow orgtd to auto-launch and run in the background, otherwise reminders may be killed.",
    )
    val search = s("搜索", "Search")

    // 通用动作
    val refresh = s("刷新", "Refresh")
    val settings = s("设置", "Settings")
    val back = s("返回", "Back")
    val cancel = s("取消", "Cancel")
    val confirm = s("确定", "OK")
    val add = s("添加", "Add")
    val save = s("保存", "Save")
    val delete = s("删除", "Delete")
    val close = s("关闭", "Close")
    val rename = s("重命名", "Rename")
    val moveUp = s("上移", "Move up")
    val moveDown = s("下移", "Move down")
    val retry = s("重试", "Retry")
    val dismiss = s("知道了", "Dismiss")
    val undo = s("撤销", "Undo")
    val listActions = s("清单操作", "List actions")

    // 任务编辑
    val newTask = s("新建任务", "New task")
    val titleLabel = s("标题", "Title")
    val dateLabel = s("日期", "Date")
    val noDate = s("无日期", "No date")
    val chooseDate = s("选择日期…", "Pick a date…")
    val priorityLabel = s("优先级", "Priority")
    val timeLabel = s("时间", "Time")
    val notesLabel = s("备注", "Notes")
    val categoryLabel = s("归类", "List")
    val dragToMoveHint = s("长按任务后，把它拖到下面的分类", "Drag the task onto a category below")
    val log = s("日志", "Log")
    val todayDoneTitle = s("今天完成", "Completed today")
    val noDoneToday = s("今天还没有完成的任务", "Nothing completed today yet")
    val logNotes = s("随手记", "Notes")
    val logNotesHint = s("今天还做了什么？", "What else did you get done today?")
    val saveTodayLog = s("写入今日日志", "Write today's log")
    val logSaved = s("已写入今日日志", "Today's log saved")
    val logAlreadySaved = s("今天已有日志，再次写入会更新自动完成清单并保留手动笔记。", "A log for today exists; writing again updates the completed list and keeps your notes.")
    val logHistory = s("以前的日志", "Previous days")
    val editLog = s("编辑", "Edit")
    val deleteLogTitle = s("删除这天的日志？", "Delete this day's log?")
    val deleteLogMessage = s("只删除日志里的这一天，不影响任务。", "Only this day's log entry is removed; tasks are untouched.")
    val logDeleted = s("已删除这天的日志", "Log entry deleted")
    val noLogHistory = s("还没有历史日志", "No previous logs yet")
    val archive = s("归档", "Archive")
    val unarchive = s("取消归档", "Unarchive")
    val archived = s("已归档", "Archived")
    val noArchived = s("没有已归档的任务", "No archived tasks")
    val timeNotSet = s("未设置", "Not set")
    val setTime = s("设置时间", "Set time")
    val clearTime = s("清除时间", "Clear time")
    val clear = s("清除", "Clear")
    val gestureHintTitle = s("手势提示", "Gesture tips")
    val gestureHintBody = s(
        "左滑任务 = 完成，右滑任务 = 推迟一天；长按清单可以拖动排序；列表下拉可以刷新。",
        "Swipe left to complete a task, swipe right to postpone it by a day; long-press a list to reorder; pull down to refresh.",
    )
    val gotIt = s("知道了", "Got it")
    val autoLogDoneLabel = s("完成时自动写入日志", "Append to today's log on completion")
    val autoLogDoneHint = s(
        "勾选完成时，把这条任务追加到「日志」里今天的 Done 列表；可以在日志页查看。",
        "When you complete a task, append it to today's Done list in the Log tab.",
    )
    val tidyOnDoneLabel = s("完成后整理到分类底部", "Move completed tasks to the bottom")
    val tidyOnDoneHint = s(
        "勾选完成后，把该条目移到同一分类下最后一个待办之后，让文件里待办在上、已完成沉底。",
        "When you complete a task, move it below the last open task in the same list/project so the org file stays tidy.",
    )
    val unsavedChanges = s("有未保存的修改", "Unsaved changes")
    val discardChangesTitle = s("放弃未保存的修改？", "Discard unsaved changes?")
    val discardChangesBody = s("直接关闭会丢失这次编辑。", "Closing now will lose these edits.")
    val discard = s("放弃修改", "Discard")
    val keepEditing = s("继续编辑", "Keep editing")
    val archivedDone = s("已归档", "Archived")
    fun movedTo(name: String) = s("已移动到 $name", "Moved to $name")
    val postpone = s("推迟到明天", "Postpone to tomorrow")
    val postponeIn3Days = s("推迟 3 天", "Postpone 3 days")
    val postponeInWeek = s("推迟一周", "Postpone a week")
    val swipeComplete = s("完成", "Complete")
    val swipePostpone = s("推迟", "Postpone")
    val exportTitle = s("分享 org 文件", "Share org file")
    val exportHint = s(
        "把当前文件通过系统分享发送到坚果云、文件管理器或其他应用，用于换设备或迁移。",
        "Send the current file through the system share sheet to Nutstore, a file manager, or another app — useful for migration.",
    )
    val exportFailed = s("导出失败", "Export failed")
    val about = s("关于", "About")
    fun versionLabel(version: String) = s("版本 $version", "Version $version")
    val checkUpdate = s("检查更新", "Check for updates")
    val checking = s("检查中…", "Checking…")
    val upToDate = s("已是最新版本", "You are up to date")
    fun newVersion(version: String) = s("发现新版本 $version", "Version $version is available")
    val openDownload = s("打开下载页", "Open download page")
    val checkFailed = s("检查更新失败", "Update check failed")
    val installNow = s("下载并安装", "Download and install")
    val downloadingFile = s("下载中", "Downloading")
    val downloadFailed = s("下载失败", "Download failed")
    val installHint = s("安装包会从 GitHub Releases 下载，安装时系统会再确认一次。", "The APK is fetched from GitHub Releases; the system will ask you to confirm the install.")
    val allowInstallHint = s(
        "需要在系统设置里允许 orgtd 安装应用，允许后回来再点一次「下载并安装」。",
        "Allow orgtd to install apps in system settings, then come back and tap Download and install again.",
    )
    fun fileSizeMb(mb: String) = s("$mb MB", "$mb MB")
    val priorityNone = s("无", "None")
    val priorityHigh = s("高", "High")
    val priorityMedium = s("中", "Medium")
    val priorityLow = s("低", "Low")
    val tomorrow = s("明天", "Tomorrow")
    val dayAfter = s("后天", "In 2 days")
    val nameLabel = s("名称", "Name")

    // 清单
    val newList = s("新建清单", "New list")
    val renameList = s("重命名清单", "Rename list")
    val deleteList = s("删除清单", "Delete list")
    val ungrouped = s("未归类", "Unfiled")
    val noLists = s("还没有清单\n点右下角 + 新建，或在 org 文件里写顶层标题", "No lists yet\nTap + to create one, or add a top-level heading in the org file")
    val listGone = s("这个清单已经不在了", "This list no longer exists")
    val listEmpty = s("这个清单还没有任务\n点右下角 + 添加", "No tasks in this list yet\nTap + to add one")

    // 设置
    val styleLabel = s("界面风格", "Style")
    val styleMaterial = "Material"
    val styleApple = "Apple"
    val appleThemeNote = s("Apple 风格使用 iOS 系统蓝配色", "Apple style uses the iOS system blue palette")
    val theme = s("主题", "Theme")
    val appearance = s("外观", "Appearance")
    val followSystem = s("跟随系统", "System")
    val lightMode = s("浅色", "Light")
    val darkMode = s("深色", "Dark")
    val language = s("语言", "Language")
    val followSystemLanguage = s("跟随系统", "System")
    val languageChinese = "中文"
    val languageEnglish = "English"
    val storage = s("存储位置", "Storage")
    val localFolder = s("本地目录", "Local folder")
    val remindDateOnlyLabel = s("日期任务默认 9:00 提醒", "Remind date-only tasks at 9:00")
    val fileNameLabel = s("文件名", "File name")
    val webdav = s("坚果云 WebDAV", "WebDAV")
    val davUrlLabel = s("org 文件地址", "org file URL")
    val davAccountLabel = s("坚果云账号（邮箱）", "Nutstore account (email)")
    val davPasswordLabel = s("应用密码", "App password")
    val davPasswordKeepLabel = s("应用密码（留空不修改）", "App password (blank to keep)")
    val davHint = s(
        "应用密码在坚果云「安全选项 → 添加应用密码」生成，不是登录密码。",
        "Generate an app password in Nutstore → Security → Add app password. It is not your login password.",
    )
    val saveConnect = s("保存并连接", "Save and connect")
    val chooseFolder = s("选择目录", "Choose folder")
    val reselectFolder = s("重新选择目录", "Choose another folder")
    val localFolderHint = s(
        "坚果云自己的目录在 Android/data 里，第三方应用无权访问。把同步工具落地的普通目录授权给 App 即可。",
        "Nutstore keeps its files under Android/data, which other apps cannot read. Grant orgtd a normal folder that your sync tool writes to.",
    )

    // 横幅
    val exactAlarmBanner = s("精确闹钟未授权，提醒可能延迟", "Exact alarms not allowed; reminders may be late")
    val authorize = s("去授权", "Allow")
    val offlineBanner = s("离线：显示上次同步的副本，改动不会保存", "Offline: showing the last synced copy; changes are not saved")

    // 空状态
    val noTasksToday = s("今天没有安排的任务", "Nothing scheduled for today")
    val noTasksWeek = s("本周还没有排期", "Nothing scheduled this week")
    val noOpenTasks = s("没有未完成的任务", "No open tasks")
    val noCompleted = s("还没有完成的任务", "No completed tasks")
    val inboxEmpty = s("Inbox 是空的", "Your Inbox is empty")
    val noMatches = s("没有匹配的任务", "No matching tasks")
    val searchPrompt = s("输入关键词开始搜索", "Type to search")
    val searchFieldLabel = s("搜索标题、正文或标签", "Search title, notes or tags")
    val startFresh = s("直接在手机上新建一个 org 文件", "Start a new org file on this phone")
    val startFreshHint = s(
        "文件保存在 App 私有目录，不需要先有坚果云或 Emacs。以后可以再切换到 WebDAV 或本地目录。",
        "The file is stored in the app's private storage. No Nutstore or Emacs needed; you can switch to WebDAV or a local folder later.",
    )
    val appStorage = s("App 内新建", "App storage")
    val useAppStorage = s("使用 App 内新建的文件", "Use the app's own file")
    val appStorageHint = s(
        "文件保存在 App 私有目录，卸载 App 会一起删除。",
        "The file lives in the app's private storage and is removed when the app is uninstalled.",
    )
    val createFileHere = s("在这个目录里新建 gtd.org", "Create gtd.org in this folder")
    val sampleTask = s("点开我——这是一条示例任务", "Tap me — this is a sample task")
    val sampleNote = s(
        "这段是备注正文，会原样写回 org 文件。",
        "This is the note body; it is written back to the org file as-is.",
    )
    val sampleList = s("工作", "Work")
    val noFolderTitle = s("还没有选择同步目录", "No folder selected yet")
    val noFolderHint = s(
        "把坚果云同步到的目录授权给 orgtd，App 只读写其中的 gtd.org",
        "Grant orgtd the folder synced from Nutstore. The app only reads and writes gtd.org there.",
    )

    fun missingFileTitle(fileName: String) = s("目录里没有 $fileName", "No $fileName in this folder")
    val missingFileHint = s(
        "确认同步目录里存在这个文件，或者重新选择目录",
        "Check that the file exists, or choose another folder",
    )

    // 任务行
    fun repeats(rule: String) = s("重复 $rule", "Repeats $rule")
    fun subtasks(count: Int) = s("$count 个子任务", if (count == 1) "1 subtask" else "$count subtasks")
    fun subtasksProgress(done: Int, total: Int) =
        s("$done/$total 个子任务", "$done/$total subtasks")
    fun completedOn(date: String) = s("完成于 $date", "Done $date")

    // 删除
    val deleted = s("已删除", "Deleted")
    fun deleteListMessage(name: String) = s(
        "「$name」和其中的任务会移到文件末尾的 * 已删除 下，可在 Emacs 里恢复。",
        "\"$name\" and its tasks will be moved under * 已删除 at the end of the file, recoverable from Emacs.",
    )

    // 日期
    val dateToday = s("今天", "Today")
    val dateTomorrow = s("明天", "Tomorrow")
    val dateYesterday = s("昨天", "Yesterday")

    // 错误
    val staleTask = s("这条任务已经变了，请刷新", "This task changed; please refresh")
    val staleList = s("清单已经变了，请刷新", "This list changed; please refresh")
    val conflictReload = s("文件已在别处修改，已为你刷新，请重试", "The file changed elsewhere; refreshed, please retry")
    val fileMissing = s("文件不存在，请刷新", "File not found; please refresh")
    val readFailed = s("读取失败", "Read failed")
    val writeFailed = s("写入失败", "Write failed")
    val undoFailed = s("撤销失败", "Undo failed")
    val undoChanged = s("文件已经变了，无法撤销", "The file changed; cannot undo")
    val offlineWriteBlocked = s("当前是离线副本，无法写回；请等到能联网后刷新", "Offline copy; cannot write back until you are online")

    // 通知
    val channelName = s("任务提醒", "Task reminders")
    val channelDescription = s("SCHEDULED / DEADLINE 带时刻的到期提醒", "Reminders for SCHEDULED / DEADLINE entries with a time")
    val actionComplete = s("完成", "Complete")
    val actionPostpone = s("推迟", "Postpone")
    val reminderFallback = s("该做了", "Time to do this")

    fun formatReminderTime(dateTime: java.time.LocalDateTime): String =
        dateTime.format(if (en) REMINDER_EN else REMINDER_ZH)

    fun formatDate(date: LocalDate, today: LocalDate): String = when {
        date == today -> dateToday
        date == today.plusDays(1) -> dateTomorrow
        date == today.minusDays(1) -> dateYesterday
        date.year == today.year -> date.format(if (en) MONTH_DAY_EN else MONTH_DAY_ZH)
        else -> date.format(if (en) YEAR_MONTH_DAY_EN else YEAR_MONTH_DAY_ZH)
    }

    private companion object {
        val MONTH_DAY_ZH: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日", Locale.CHINA)
        val MONTH_DAY_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
        val YEAR_MONTH_DAY_ZH: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA)
        val YEAR_MONTH_DAY_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
        val REMINDER_ZH: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日 HH:mm", Locale.CHINA)
        val REMINDER_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.ENGLISH)
    }
}

object Strings {
    fun resolve(language: Language, locale: Locale = Locale.getDefault()): AppStrings {
        val english = when (language) {
            Language.EN -> true
            Language.ZH -> false
            Language.SYSTEM -> !locale.language.startsWith("zh")
        }
        return AppStrings(english)
    }
}
