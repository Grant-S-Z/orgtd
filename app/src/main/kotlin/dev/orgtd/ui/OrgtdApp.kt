package dev.orgtd.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.orgtd.AppStrings
import dev.orgtd.GroupUi
import dev.orgtd.ListUi
import dev.orgtd.Language
import dev.orgtd.data.DarkMode
import dev.orgtd.TaskUi
import dev.orgtd.groupingPath
import dev.orgtd.projectPath
import dev.orgtd.UiStyle
import dev.orgtd.matches
import dev.orgtd.UiState
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val NO_DETAIL = Int.MIN_VALUE

private val LocalTaskLongPress = staticCompositionLocalOf<((TaskUi) -> Unit)?> { null }
private const val UNGROUPED_LIST = -1
private const val UNSCOPED = Int.MIN_VALUE

private enum class Tab(val icon: ImageVector) {
    Today(Icons.Filled.DateRange),
    Lists(Icons.AutoMirrored.Filled.List),
    Log(Icons.Filled.Edit),
    Search(Icons.Filled.Search),
}

private fun Tab.label(strings: AppStrings): String = when (this) {
    Tab.Today -> strings.today
    Tab.Lists -> strings.lists
    Tab.Log -> strings.log
    Tab.Search -> strings.search
}

private enum class Range { Today, Week, All, Completed }

/** 各页面统一的排序：未完成在前，然后按日期、时刻，没有日期的排最后。 */
private val TASK_ORDER: Comparator<TaskUi> = compareBy<TaskUi> { it.done }
    .thenBy { it.date ?: LocalDate.MAX }
    .thenBy { it.time ?: LocalTime.MAX }

/** 列表底部留出 FAB 的高度，避免最后一项被遮住。 */
private val TASK_LIST_PADDING = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp)
private val TASK_LIST_PADDING_APPLE = PaddingValues(top = 8.dp, bottom = 96.dp)

private fun Range.label(strings: AppStrings): String = when (this) {
    Range.Today -> strings.today
    Range.Week -> strings.week
    Range.All -> strings.all
    Range.Completed -> strings.completed
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrgtdApp(
    state: UiState,
    fileName: String,
    exactAlarmGranted: Boolean,
    onRequestExactAlarm: () -> Unit,
    onPickFolder: () -> Unit,
    onCreateInternalFile: () -> Unit,
    onExportFile: suspend () -> String?,
    onCreateFileInFolder: () -> Unit,
    onUseInternal: () -> Unit,
    onRefresh: () -> Unit,
    onToggle: (Int) -> Unit,
    onAddTask: (String, LocalDate?, LocalTime?) -> Unit,
    onAddTaskToList: (String, LocalDate?, LocalTime?, Int) -> Unit,
    onUpdateTask: (Int, String, LocalDate?, LocalTime?, Char?, String) -> Unit,
    onPostponeTask: (Int, Long) -> Unit,
    onSetReminderBefore: (Int, Boolean) -> Unit,
    onArchiveTask: (Int) -> Unit,
    onUnarchiveTask: (Int) -> Unit,
    onMoveTask: (Int, Int?) -> Unit,
    onArchiveAllCompleted: () -> Unit,
    onCompleteProject: (Int) -> Unit,
    onReopenProject: (Int) -> Unit,
    onDeleteTask: (Int) -> Unit,
    onUndoDelete: () -> Unit,
    onAddList: (String) -> Unit,
    onRenameList: (Int, String) -> Unit,
    onDeleteList: (Int) -> Unit,
    onMoveList: (Int, Int) -> Unit,
    onReorderList: (Int, Int) -> Unit,
    onSaveWebDav: (String, String, String) -> Unit,
    onSetTheme: (String) -> Unit,
    onSetDarkMode: (DarkMode) -> Unit,
    onSetLanguage: (Language) -> Unit,
    onSetUiStyle: (UiStyle) -> Unit,
    onSetRemindDateOnly: (Boolean) -> Unit,
    onSetTidyOnDone: (Boolean) -> Unit,
    onSetAutoLogDone: (Boolean) -> Unit,
    onSetFileName: (String) -> Unit,
    onDismissError: () -> Unit,
    onGestureHintShown: () -> Unit,
    onSaveLog: (String) -> Unit,
    onUpdateLogDay: (LocalDate, String) -> Unit,
    onDeleteLogDay: (LocalDate) -> Unit,
) {
    val strings = LocalStrings.current
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var rangeIndex by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showAddList by rememberSaveable { mutableStateOf(false) }
    var editingLine by rememberSaveable { mutableIntStateOf(-1) }
    var renamingLine by rememberSaveable { mutableIntStateOf(-1) }
    var deletingLine by rememberSaveable { mutableIntStateOf(-1) }
    var detailLine by rememberSaveable { mutableIntStateOf(NO_DETAIL) }
    var addScope by rememberSaveable { mutableIntStateOf(UNSCOPED) }
    var movingTask by remember { mutableStateOf<TaskUi?>(null) }

    val inDetail = detailLine != NO_DETAIL
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    val contentAlpha = remember { Animatable(1f) }
    LaunchedEffect(tabIndex) {
        contentAlpha.snapTo(0.55f)
        contentAlpha.animateTo(1f, tween(150))
    }

    val detailName = when (detailLine) {
        NO_DETAIL -> null
        UNGROUPED_LIST -> strings.ungrouped
        else -> state.lists.firstOrNull { it.line == detailLine }?.name
    }

    BackHandler(enabled = inDetail && !wide) { detailLine = NO_DETAIL }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    if (tabIndex !in Tab.entries.indices) tabIndex = 0
    val tab = Tab.entries[tabIndex]
    val fabVisible = remember { mutableStateOf(true) }
    val fabScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -6f) fabVisible.value = false
                if (available.y > 6f) fabVisible.value = true
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(tabIndex, inDetail) { fabVisible.value = true }

    fun confirmDelete(line: Int) {
        onDeleteTask(line)
        editingLine = -1
        scope.launch {
            val result = snackbar.showSnackbar(strings.deleted, actionLabel = strings.undo)
            if (result == SnackbarResult.ActionPerformed) onUndoDelete()
        }
    }

    CompositionLocalProvider(
        LocalTaskLongPress provides { task -> movingTask = task },
    ) {
    Box(Modifier.fillMaxSize()) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (inDetail && !wide) {
                TopAppBar(
                    title = { Text(detailName ?: strings.lists) },
                    navigationIcon = {
                        IconButton(onClick = { detailLine = NO_DETAIL }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                        }
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = strings.refresh)
                        }
                    },
                )
            } else {
                TopAppBar(
                    title = { Text(tab.label(strings)) },
                    actions = {
                        if (state.folderSelected) {
                            IconButton(onClick = onRefresh) {
                                Icon(Icons.Filled.Refresh, contentDescription = strings.refresh)
                            }
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = strings.settings)
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (!inDetail) {
                if (LocalAppleStyle.current) {
                    IosTabBar(selected = tabIndex, onSelect = { tabIndex = it })
                } else NavigationBar {
                    Tab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tabIndex == index,
                            onClick = { tabIndex = index },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label(strings)) },
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = fabVisible.value || inDetail,
                enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f, animationSpec = tween(120)),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.85f, animationSpec = tween(120)),
            ) {
            when {
                inDetail -> if (detailName != null) {
                    OrgtdFab(
                        onClick = {
                            addScope = detailLine
                            showAdd = true
                        },
                        description = strings.newTask,
                    )
                }

                state.folderSelected && tab != Tab.Search && tab != Tab.Log -> OrgtdFab(
                    onClick = {
                        if (tab == Tab.Lists) {
                            showAddList = true
                        } else {
                            addScope = UNSCOPED
                            showAdd = true
                        }
                    },
                    description = if (tab == Tab.Lists) strings.newList else strings.newTask,
                )
            }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(fabScrollConnection)
                .graphicsLayer { alpha = contentAlpha.value },
        ) {
            state.error?.let { message -> ErrorBar(message, onDismissError) }
            if (state.offline) {
                OfflineBanner(onRetry = onRefresh)
            }
            if (state.folderSelected && !exactAlarmGranted) {
                ExactAlarmBanner(onRequestExactAlarm)
            }

            when {
                !state.folderSelected -> FolderPrompt(onPickFolder, onCreateInternalFile)
                state.loading && state.tasks.isEmpty() -> Loading()
                state.missingFile -> MissingFile(fileName, onPickFolder, onCreateFileInFolder)
                wide && tab == Tab.Lists -> {
                    Row(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .width(320.dp)
                                .fillMaxHeight(),
                        ) {
                            ListsTab(
                                state = state,
                                onOpenList = { detailLine = it.line },
                                onOpenUngrouped = { detailLine = UNGROUPED_LIST },
                                onRename = { renamingLine = it },
                                onDelete = { deletingLine = it },
                                onMove = onMoveList,
                                onReorder = onReorderList,
                                onRefresh = onRefresh,
                            )
                        }
                        VerticalDivider()
                        val selected = when {
                            detailLine != NO_DETAIL -> detailLine
                            state.lists.isNotEmpty() -> state.lists.first().line
                            state.ungrouped.isNotEmpty() -> UNGROUPED_LIST
                            else -> NO_DETAIL
                        }
                        val selectedName = when (selected) {
                            NO_DETAIL -> null
                            UNGROUPED_LIST -> strings.ungrouped
                            else -> state.lists.firstOrNull { it.line == selected }?.name
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            if (selected == NO_DETAIL) {
                                EmptyHint(strings.noLists, Icons.AutoMirrored.Filled.List)
                            } else {
                                ListTasks(
                                    state = state,
                                    listLine = selected,
                                    name = selectedName,
                                    onToggle = onToggle,
                                    onOpen = { editingLine = it },
                                    onPostpone = { onPostponeTask(it, 1) },
                                    onAddToProject = { projectLine ->
                                        addScope = projectLine
                                        showAdd = true
                                    },
                                    onCompleteProject = onCompleteProject,
                                    onReopenProject = onReopenProject,
                                )
                            }
                        }
                    }
                }

                inDetail -> ListTasks(
                    state = state,
                    listLine = detailLine,
                    name = detailName,
                    onToggle = onToggle,
                    onOpen = { editingLine = it },
                    onPostpone = { onPostponeTask(it, 1) },
                    onAddToProject = { projectLine ->
                        addScope = projectLine
                        showAdd = true
                    },
                    onCompleteProject = onCompleteProject,
                    onReopenProject = onReopenProject,
                )

                tab == Tab.Today -> TodayTab(
                    state = state,
                    rangeIndex = rangeIndex,
                    onRangeChange = { rangeIndex = it },
                    onToggle = onToggle,
                    onOpen = { editingLine = it },
                    onPostpone = { onPostponeTask(it, 1) },
                    onArchiveAllCompleted = onArchiveAllCompleted,
                    onRefresh = onRefresh,
                )

                tab == Tab.Lists -> ListsTab(
                    state = state,
                    onOpenList = { detailLine = it.line },
                    onOpenUngrouped = { detailLine = UNGROUPED_LIST },
                    onRename = { line ->
                        renamingLine = line
                    },
                    onDelete = { line -> deletingLine = line },
                    onMove = onMoveList,
                    onReorder = onReorderList,
                    onRefresh = onRefresh,
                )
                tab == Tab.Log -> LogTab(
                    state = state,
                    onSaveLog = { notes ->
                        onSaveLog(notes)
                        scope.launch { snackbar.showSnackbar(strings.logSaved) }
                    },
                    onUpdateLogDay = { date, notes ->
                        onUpdateLogDay(date, notes)
                        scope.launch { snackbar.showSnackbar(strings.logSaved) }
                    },
                    onDeleteLogDay = { date ->
                        onDeleteLogDay(date)
                        scope.launch { snackbar.showSnackbar(strings.logDeleted) }
                    },
                )

                tab == Tab.Search -> SearchTab(
                    state = state,
                    onToggle = onToggle,
                    onOpen = { editingLine = it },
                    onPostpone = { onPostponeTask(it, 1) },
                )

                else -> Unit
            }
        }
    }

    if (state.folderSelected && !state.settings.gestureHintShown && !state.loading && state.tasks.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = onGestureHintShown,
            title = { Text(strings.gestureHintTitle) },
            text = { Text(strings.gestureHintBody) },
            confirmButton = {
                TextButton(onClick = onGestureHintShown) { Text(strings.gotIt) }
            },
        )
    }

    if (showAdd) {
        AddTaskDialog(
            onDismiss = { showAdd = false },
            destinations = buildList {
                state.lists.forEach { add(it.line to it.name) }
                state.groups.forEach { add(it.line to it.path) }
            },
            initialDestination = if (addScope == UNSCOPED) null else addScope,
            onConfirm = { title, date, time, destination ->
                val target = destination
                if (target == null) {
                    onAddTask(title, date, time)
                } else {
                    onAddTaskToList(title, date, time, target)
                }
                addScope = UNSCOPED
                showAdd = false
            },
        )
    }

    if (showSettings) {
        SettingsSheet(
            settings = state.settings,
            onDismiss = { showSettings = false },
            onPickFolder = {
                showSettings = false
                onPickFolder()
            },
            onSaveWebDav = { url, user, password ->
                onSaveWebDav(url, user, password)
                showSettings = false
            },
            onSetTheme = onSetTheme,
            onSetDarkMode = onSetDarkMode,
            onSetLanguage = onSetLanguage,
            onSetUiStyle = onSetUiStyle,
            onSetRemindDateOnly = onSetRemindDateOnly,
            onSetTidyOnDone = onSetTidyOnDone,
            onSetAutoLogDone = onSetAutoLogDone,
            onSetFileName = onSetFileName,
            onUseInternal = onUseInternal,
            onExportFile = onExportFile,
        )
    }

    if (showAddList) {
        NameDialog(
            title = strings.newList,
            initial = "",
            onDismiss = { showAddList = false },
            onConfirm = { name ->
                onAddList(name)
                showAddList = false
            },
        )
    }

    val renaming = state.lists.firstOrNull { it.line == renamingLine }
    if (renaming != null) {
        NameDialog(
            title = strings.renameList,
            initial = renaming.name,
            onDismiss = { renamingLine = -1 },
            onConfirm = { name ->
                onRenameList(renaming.line, name)
                renamingLine = -1
            },
        )
    }

    val deleting = state.lists.firstOrNull { it.line == deletingLine }
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { deletingLine = -1 },
            title = { Text(strings.deleteList) },
            text = { Text(strings.deleteListMessage(deleting.name)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteList(deleting.line)
                    deletingLine = -1
                }) { Text(strings.delete) }
            },
            dismissButton = { TextButton(onClick = { deletingLine = -1 }) { Text(strings.cancel) } },
        )
    }

    val editing = state.tasks.firstOrNull { it.line == editingLine }
    if (editing != null) {
        TaskSheet(
            task = editing,
            onDismiss = { editingLine = -1 },
            onSave = { title, date, time, priority, description ->
                onUpdateTask(editing.line, title, date, time, priority, description)
                editingLine = -1
            },
            onDelete = { confirmDelete(editing.line) },
            onReminderBefore = { enabled ->
                onSetReminderBefore(editing.line, enabled)
                editingLine = -1
            },
            onArchive = {
                onArchiveTask(editing.line)
                editingLine = -1
                scope.launch { snackbar.showSnackbar(strings.archivedDone) }
            },
            onUnarchive = {
                onUnarchiveTask(editing.line)
                editingLine = -1
            },
            destinations = buildList {
                state.lists.forEach { add(it.line to it.name) }
                state.groups.forEach { add(it.line to it.path) }
            },
            onMoveTo = { listLine ->
                val label = if (listLine == null) {
                    strings.ungrouped
                } else {
                    state.lists.firstOrNull { it.line == listLine }?.name
                        ?: state.groups.firstOrNull { it.line == listLine }?.path
                        ?: strings.ungrouped
                }
                onMoveTask(editing.line, listLine)
                editingLine = -1
                scope.launch { snackbar.showSnackbar(strings.movedTo(label)) }
            },
        )
    }

    TaskMoveDialog(
        task = movingTask ?: return@Box,
        destinations = buildList {
            state.lists.forEach { add(it.line to it.name) }
            state.groups.forEach { add(it.line to it.path) }
        },
        onDismiss = { movingTask = null },
        onMove = { destination ->
            val task = movingTask
            val label = if (destination == null) {
                strings.ungrouped
            } else {
                state.lists.firstOrNull { it.line == destination }?.name
                    ?: state.groups.firstOrNull { it.line == destination }?.path
                    ?: strings.ungrouped
            }
            if (task != null) {
                onMoveTask(task.line, destination)
                scope.launch { snackbar.showSnackbar(strings.movedTo(label)) }
            }
            movingTask = null
        },
    )
    }
    }
}

// ------------------------------------------------------------------ 各 tab

@Composable
private fun TodayTab(
    state: UiState,
    rangeIndex: Int,
    onRangeChange: (Int) -> Unit,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
    onArchiveAllCompleted: () -> Unit,
    onRefresh: () -> Unit,
) {
    val strings = LocalStrings.current
    val today = LocalDate.now()
    RangeSelector(rangeIndex, onRangeChange)

    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = state.loading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
    when (Range.entries[rangeIndex]) {
        Range.Today -> GroupedTaskList(state.today, today, onToggle, onOpen, onPostpone, strings.noTasksToday)
        Range.Week -> GroupedTaskList(state.week, today, onToggle, onOpen, onPostpone, strings.noTasksWeek)
        Range.Completed -> {
            var showArchived by rememberSaveable { mutableStateOf(false) }
            var confirmArchiveAll by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = showArchived,
                        onClick = { showArchived = !showArchived },
                        label = { Text(strings.archived) },
                    )
                    Spacer(Modifier.weight(1f))
                    if (!showArchived && state.completed.isNotEmpty()) {
                        TextButton(onClick = { confirmArchiveAll = true }) { Text(strings.archiveAll) }
                    }
                }
                Box(Modifier.weight(1f)) {
                    TaskList(
                        tasks = if (showArchived) state.archived else state.completed,
                        today = today,
                        onToggle = onToggle,
                        onOpen = onOpen,
                        onPostpone = onPostpone,
                        emptyText = if (showArchived) strings.noArchived else strings.noCompleted,
                    )
                }
            }

            if (confirmArchiveAll) {
                AlertDialog(
                    onDismissRequest = { confirmArchiveAll = false },
                    title = { Text(strings.archiveAll) },
                    text = { Text(strings.archiveAllConfirm(state.completed.size)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                confirmArchiveAll = false
                                onArchiveAllCompleted()
                            },
                        ) { Text(strings.archiveAll) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmArchiveAll = false }) { Text(strings.cancel) }
                    },
                )
            }
        }
        Range.All -> GroupedTaskList(
            tasks = state.tasks.filter { !it.done && !it.projectCompleted },
            today = today,
            onToggle = onToggle,
            onOpen = onOpen,
            onPostpone = onPostpone,
            emptyText = strings.noOpenTasks,
        )
    }
    }
}

@Composable
private fun ListTasks(
    state: UiState,
    listLine: Int,
    name: String?,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
    onAddToProject: (Int) -> Unit,
    onCompleteProject: (Int) -> Unit,
    onReopenProject: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    if (name == null) {
        EmptyHint(strings.listGone)
        return
    }

    // 归档任务彻底消失：详情页只显示未归档的（含 DONE），要查看归档去「已完成 → 已归档」
    val tasks = state.tasks.filter {
        !it.archived && (if (listLine == UNGROUPED_LIST) it.listName == null else it.listName == name)
    }
    val groups = state.groups.filter {
        if (listLine == UNGROUPED_LIST) it.listLine == null else it.listLine == listLine
    }
    val direct = tasks.filter { it.projectLine == null }.sortedWith(TASK_ORDER)
    val activeGroups = groups.filter { !it.completed }
    val completedGroups = groups.filter { it.completed }
    var collapsedProjects by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    fun collapsed(line: Int) = line in collapsedProjects
    fun toggleCollapsed(line: Int) {
        collapsedProjects = if (collapsed(line)) collapsedProjects - line else collapsedProjects + line
    }

    if (direct.isEmpty() && groups.isEmpty()) {
        EmptyHint(strings.listEmpty)
        return
    }

    LazyColumn(contentPadding = TASK_LIST_PADDING) {
        items(direct, key = { it.line }) { task ->
            SwipeableTaskRow(task, LocalDate.now(), onToggle, onOpen, onPostpone)
        }

        activeGroups.forEach { group ->
            item(key = "group-${group.line}") {
                ProjectHeader(
                    group = group,
                    collapsed = collapsed(group.line),
                    onToggleCollapse = { toggleCollapsed(group.line) },
                    onAdd = onAddToProject,
                    onComplete = onCompleteProject,
                    onReopen = onReopenProject,
                )
            }
            if (!collapsed(group.line)) {
                items(
                    tasks.filter { it.projectLine == group.line }.sortedWith(TASK_ORDER),
                    key = { it.line },
                ) { task ->
                    SwipeableTaskRow(task, LocalDate.now(), onToggle, onOpen, onPostpone, Modifier.animateItem())
                }
            }
        }

        if (completedGroups.isNotEmpty()) {
            item(key = "completed-projects") { SectionHeader(strings.completedProjects) }
            completedGroups.forEach { group ->
                item(key = "group-${group.line}") {
                    ProjectHeader(
                        group = group,
                        collapsed = collapsed(group.line),
                        onToggleCollapse = { toggleCollapsed(group.line) },
                        onAdd = onAddToProject,
                        onComplete = onCompleteProject,
                        onReopen = onReopenProject,
                    )
                }
                if (!collapsed(group.line)) {
                    items(
                        tasks.filter { it.projectLine == group.line }.sortedWith(TASK_ORDER),
                        key = { it.line },
                    ) { task ->
                        SwipeableTaskRow(task, LocalDate.now(), onToggle, onOpen, onPostpone, Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectHeader(
    group: GroupUi,
    collapsed: Boolean,
    onToggleCollapse: () -> Unit,
    onAdd: (Int) -> Unit,
    onComplete: (Int) -> Unit,
    onReopen: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    Column(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val arrow by animateFloatAsState(if (collapsed) -90f else 0f, tween(150), label = "projectArrow")
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(arrow)
                    .clickable(onClick = onToggleCollapse),
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (group.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable(onClick = onToggleCollapse),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (group.completed) strings.completed else strings.listProgress(group.open, group.done),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))

            if (group.completed) {
                TextButton(onClick = { onReopen(group.line) }) { Text(strings.reopenProject) }
            } else {
                IconButton(onClick = { onAdd(group.line) }) {
                    Icon(Icons.Filled.Add, contentDescription = strings.newTask)
                }
                Box {
                    var menu by remember { mutableStateOf(false) }
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = strings.listActions)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.completeProject) },
                            onClick = { menu = false; onComplete(group.line) },
                        )
                    }
                }
            }
        }
        if (!group.completed && group.open == 0 && group.done > 0) {
            Text(
                text = strings.projectAllDone,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private class ListRowModel(
    val name: String,
    val open: Int,
    val done: Int,
    val actions: ListActions?,
    val onClick: () -> Unit,
)

@Composable
private fun ListsTab(
    state: UiState,
    onOpenList: (ListUi) -> Unit,
    onOpenUngrouped: () -> Unit,
    onRename: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
    onReorder: (Int, Int) -> Unit,
    onRefresh: () -> Unit,
) {
    val strings = LocalStrings.current
    val lists = state.lists
    if (lists.isEmpty() && state.ungrouped.isEmpty()) {
        EmptyHint(strings.noLists, Icons.AutoMirrored.Filled.List)
        return
    }

    val rows = buildList {
        if (state.ungrouped.isNotEmpty()) {
            add(
                ListRowModel(
                    name = strings.ungrouped,
                    open = state.ungrouped.count { !it.done },
                    done = state.ungrouped.count { it.done },
                    actions = null,
                    onClick = onOpenUngrouped,
                ),
            )
        }
        lists.forEachIndexed { index, list ->
            add(
                ListRowModel(
                    name = list.name,
                    open = list.open,
                    done = list.done,
                    actions = ListActions(
                        canUp = index > 0,
                        canDown = index < lists.lastIndex,
                        onUp = { onMove(list.line, -1) },
                        onDown = { onMove(list.line, 1) },
                        onRename = { onRename(list.line) },
                        onDelete = { onDelete(list.line) },
                    ),
                    onClick = { onOpenList(list) },
                ),
            )
        }
    }

    val ungroupedOffset = if (state.ungrouped.isNotEmpty()) 1 else 0
    var dragIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val rowHeightPx = with(LocalDensity.current) { 56.dp.toPx() }

    val finishDrag: () -> Unit = {
        if (dragIndex >= 0) {
            val targetRow = (dragIndex + (dragOffset / rowHeightPx).roundToInt()).coerceIn(0, rows.lastIndex)
            val from = dragIndex - ungroupedOffset
            val to = targetRow - ungroupedOffset
            if (from >= 0 && to >= 0 && from != to) onReorder(from, to)
        }
        dragIndex = -1
        dragOffset = 0f
    }

    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = state.loading,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 0.dp, top = 8.dp, bottom = 96.dp),
    ) {
        val grouped = LocalAppleStyle.current
        if (grouped) IosGroup {
            rows.forEachIndexed { index, row ->
                ReorderableRow(
                    dragging = dragIndex == index,
                    dragOffset = dragOffset,
                    enabled = row.actions != null,
                    onDragStart = { dragIndex = index; dragOffset = 0f },
                    onDrag = { dragOffset += it },
                    onDragEnd = finishDrag,
                ) {
                    ListRow(row.name, row.open, row.done, row.actions, row.onClick)
                }
                if (index != rows.lastIndex) IosDivider()
            }
        } else {
            rows.forEachIndexed { index, row ->
                ReorderableRow(
                    dragging = dragIndex == index,
                    dragOffset = dragOffset,
                    enabled = row.actions != null,
                    onDragStart = { dragIndex = index; dragOffset = 0f },
                    onDrag = { dragOffset += it },
                    onDragEnd = finishDrag,
                ) {
                    ListRow(row.name, row.open, row.done, row.actions, row.onClick)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }
        }
    }
    }
}

@Composable
private fun ReorderableRow(
    dragging: Boolean,
    dragOffset: Float,
    enabled: Boolean,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    content: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .zIndex(if (dragging) 1f else 0f)
            .offset { IntOffset(0, if (dragging) dragOffset.roundToInt() else 0) }
            .graphicsLayer {
                if (dragging) {
                    shadowElevation = with(density) { 10.dp.toPx() }
                    scaleX = 1.02f
                    scaleY = 1.02f
                }
            }
            .background(if (dragging) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent)
            .then(
                if (enabled) {
                    Modifier.pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDragStart()
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() },
                            onDrag = { change, amount ->
                                change.consume()
                                onDrag(amount.y)
                            },
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) { content() }
}


@Composable
private fun LogTab(
    state: UiState,
    onSaveLog: (String) -> Unit,
    onUpdateLogDay: (LocalDate, String) -> Unit,
    onDeleteLogDay: (LocalDate) -> Unit,
) {
    val strings = LocalStrings.current
    val today = LocalDate.now()
    var editingDay by remember { mutableStateOf<dev.orgtd.orgmode.LogDay?>(null) }
    var deletingDay by remember { mutableStateOf<dev.orgtd.orgmode.LogDay?>(null) }
    val existing = state.logDays.firstOrNull { it.date == today }
    var notes by rememberSaveable(existing?.notes?.joinToString("\n") ?: "") {
        mutableStateOf(existing?.notes?.joinToString("\n").orEmpty())
    }
    val done = state.tasks
        .filter { it.done && it.closed?.toLocalDate() == today }
        .sortedBy { it.closed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(strings.todayDoneTitle, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        if (done.isEmpty()) {
            Text(
                text = strings.noDoneToday,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            done.forEach { task ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    task.closed?.toLocalTime()?.let {
                        Text(
                            text = formatTime(it),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(52.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(task.title, style = MaterialTheme.typography.bodyMedium)
                        task.projectPath()?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(strings.logNotes, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            placeholder = { Text(strings.logNotesHint) },
            minLines = 3,
            maxLines = 8,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onSaveLog(notes) }) { Text(strings.saveTodayLog) }
        if (existing != null) {
            Text(
                text = strings.logAlreadySaved,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text(strings.logHistory, style = MaterialTheme.typography.titleMedium)
        val previous = state.logDays.filter { it.date != today }.sortedByDescending { it.date }
        if (previous.isEmpty()) {
            Text(
                text = strings.noLogHistory,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
        } else {
            previous.forEach { day ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = dev.orgtd.orgmode.OrgTime.formatDate(day.date),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { editingDay = day }) { Text(strings.editLog) }
                    TextButton(onClick = { deletingDay = day }) {
                        Text(strings.delete, color = MaterialTheme.colorScheme.error)
                    }
                }
                day.done.forEach { Text("· $it", style = MaterialTheme.typography.bodySmall) }
                day.notes.forEach { Text("· $it", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }

    editingDay?.let { day ->
        var notesText by rememberSaveable(day.date) {
            mutableStateOf(day.notes.joinToString("\n"))
        }
        AlertDialog(
            onDismissRequest = { editingDay = null },
            title = { Text(dev.orgtd.orgmode.OrgTime.formatDate(day.date)) },
            text = {
                Column {
                    day.done.forEach {
                        Text("· $it", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text(strings.logNotes) },
                        minLines = 3,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateLogDay(day.date, notesText)
                        editingDay = null
                    },
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { editingDay = null }) { Text(strings.cancel) }
            },
        )
    }

    deletingDay?.let { day ->
        AlertDialog(
            onDismissRequest = { deletingDay = null },
            title = { Text(strings.deleteLogTitle) },
            text = { Text(strings.deleteLogMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteLogDay(day.date)
                        deletingDay = null
                    },
                ) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { deletingDay = null }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun SearchTab(
    state: UiState,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(strings.searchFieldLabel) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = strings.clear)
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .focusRequester(focusRequester),
        )
        if (query.isBlank()) {
            EmptyHint(strings.searchPrompt, Icons.Filled.Search)
        } else {
            // DONE 和已完成项目的任务都可以被搜到；只有归档才彻底消失
            val hits = state.tasks.filter { it.matches(query) && !it.archived }
            TaskList(hits, LocalDate.now(), onToggle, onOpen, onPostpone, strings.noMatches)
        }
    }
}

// ------------------------------------------------------------------ 组件

@Composable
private fun RangeSelector(selected: Int, onSelect: (Int) -> Unit) {
    val strings = LocalStrings.current
    if (LocalAppleStyle.current) {
        IosSegmented(
            options = Range.entries.map { it.label(strings) },
            selected = selected,
            onSelect = onSelect,
        )
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Range.entries.forEachIndexed { index, range ->
            FilterChip(
                selected = selected == index,
                onClick = { onSelect(index) },
                label = { Text(range.label(strings)) },
            )
        }
    }
}

@Composable
private fun GroupedTaskList(
    tasks: List<TaskUi>,
    today: LocalDate,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
    emptyText: String,
) {
    val strings = LocalStrings.current
    if (tasks.isEmpty()) {
        EmptyHint(emptyText)
        return
    }

    var collapsed by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val groups = tasks.groupBy { it.groupingPath(strings.ungrouped) }
    LazyColumn(contentPadding = TASK_LIST_PADDING) {
        groups.forEach { (name, groupTasks) ->
            val isCollapsed = name in collapsed
            item(key = "header-$name") {
                CollapsibleHeader(
                    name = name,
                    count = groupTasks.size,
                    collapsed = isCollapsed,
                    onToggle = {
                        collapsed = if (isCollapsed) collapsed - name else collapsed + name
                    },
                )
            }
            if (!isCollapsed) {
                items(groupTasks.sortedWith(TASK_ORDER), key = { it.line }) { task ->
                    SwipeableTaskRow(task, today, onToggle, onOpen, onPostpone, Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun CollapsibleHeader(
    name: String,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val arrow by animateFloatAsState(if (collapsed) -90f else 0f, tween(150), label = "groupArrow")
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(20.dp)
                .rotate(arrow),
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TaskList(
    tasks: List<TaskUi>,
    today: LocalDate,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
    emptyText: String,
) {
    val strings = LocalStrings.current
    if (tasks.isEmpty()) {
        EmptyHint(emptyText)
        return
    }

    if (LocalAppleStyle.current) {
        LazyColumn(contentPadding = TASK_LIST_PADDING_APPLE) {
            itemsIndexed(tasks, key = { _, task -> task.line }) { index, task ->
                val first = index == 0
                val last = index == tasks.lastIndex
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .animateItem(),
                    shape = RoundedCornerShape(
                        topStart = if (first) 12.dp else 0.dp,
                        topEnd = if (first) 12.dp else 0.dp,
                        bottomStart = if (last) 12.dp else 0.dp,
                        bottomEnd = if (last) 12.dp else 0.dp,
                    ),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column {
                        SwipeableTaskRow(task, today, onToggle, onOpen, onPostpone)
                        if (!last) IosDivider()
                    }
                }
            }
        }
        return
    }

    LazyColumn(contentPadding = TASK_LIST_PADDING) {
        items(tasks, key = { it.line }) { task ->
            SwipeableTaskRow(task, today, onToggle, onOpen, onPostpone, Modifier.animateItem())
        }
    }
}

@Composable
private fun SwipeableTaskRow(
    task: TaskUi,
    today: LocalDate,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onPostpone: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var busy by remember(task.line) { mutableStateOf(false) }
    var dragging by remember(task.line) { mutableStateOf(false) }
    var offset by remember(task.line) { mutableFloatStateOf(0f) }
    var tappingDone by remember(task.line) { mutableStateOf(false) }
    val rowAlpha by animateFloatAsState(if (tappingDone) 0.45f else 1f, tween(120), label = "taskAlpha")

    BoxWithConstraints(modifier.fillMaxWidth().clipToBounds()) {
        val width = constraints.maxWidth.toFloat()
        val threshold = width * 0.28f
        val completeProgress = (-offset / threshold).coerceIn(0f, 1f)
        val postponeProgress = (offset / threshold).coerceIn(0f, 1f)

        if (offset < -4f) {
            SwipeActionBackground(SwipeAction.Complete, strings, completeProgress)
        } else if (offset > 4f && !task.done) {
            SwipeActionBackground(SwipeAction.Postpone, strings, postponeProgress)
        }

        // 拖拽时直接改 offset（同步、无协程），松手才用 animate() 做动画，避免每帧开协程造成卡顿
        suspend fun animateOffset(target: Float, spec: androidx.compose.animation.core.AnimationSpec<Float>) {
            androidx.compose.animation.core.animate(
                initialValue = offset,
                targetValue = target,
                animationSpec = spec,
            ) { value, _ ->
                offset = value
            }
        }

        fun settle(direction: SwipeAction?) {
            dragging = false
            if (direction != null) {
                busy = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                // 立即提交写操作，让 IO 与滑出动画并行；成功时这一行会被移除
                if (direction == SwipeAction.Complete) onToggle(task.line) else onPostpone(task.line)
            }
            scope.launch {
                when (direction) {
                    SwipeAction.Complete -> {
                        animateOffset(-width, tween(140))
                        delay(450)
                        offset = 0f
                        busy = false
                    }
                    SwipeAction.Postpone -> {
                        // 推迟后行还在列表里，弹回原位
                        animateOffset(0f, spring(dampingRatio = 0.72f, stiffness = 550f))
                    }
                    null -> animateOffset(0f, spring(dampingRatio = 0.72f, stiffness = 550f))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offset.roundToInt(), 0) }
                .graphicsLayer { alpha = rowAlpha }
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(strings.swipeComplete) {
                            onToggle(task.line)
                            true
                        },
                        CustomAccessibilityAction(strings.swipePostpone) {
                            onPostpone(task.line)
                            true
                        },
                    )
                }
                .pointerInput(task.line, width) {
                    detectHorizontalDragGestures(
                        onDragStart = { if (!busy) dragging = true },
                        onDragEnd = {
                            if (!dragging) return@detectHorizontalDragGestures
                            when {
                                offset < -threshold -> settle(SwipeAction.Complete)
                                offset > threshold && !task.done -> settle(SwipeAction.Postpone)
                                else -> settle(null)
                            }
                        },
                        onDragCancel = { settle(null) },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!dragging || busy) return@detectHorizontalDragGestures
                            change.consume()
                            offset = (offset + dragAmount).coerceIn(-width, width)
                        },
                    )
                },
        ) {
            TaskRow(
                task = task,
                today = today,
                onLongClick = LocalTaskLongPress.current?.let { callback -> { callback(task) } },
                onToggle = {
                    if (task.done) {
                        onToggle(task.line)
                    } else if (!busy && !tappingDone) {
                        // 点击勾选：先短暂显示删除线，再提交，避免瞬间消失
                        busy = true
                        tappingDone = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            delay(120)
                            onToggle(task.line)
                            // 写入失败、条目还在时恢复可点击状态
                            delay(700)
                            tappingDone = false
                            busy = false
                        }
                    }
                },
                onOpen = onOpen,
                strike = task.done || tappingDone || offset < -threshold * 0.3f,
            )
        }
    }
}

private enum class SwipeAction { Complete, Postpone }

private data class SwipePalette(
    /** 行的底色：渐变从这里开始，和卡片融为一体 */
    val base: Color,
    val complete: Color,
    val completeDeep: Color,
    val postpone: Color,
    val postponeDeep: Color,
)

@Composable
private fun swipePalette(): SwipePalette {
    // 用表面亮度判断深色模式（尊重 App 的"外观"设置，不只是系统）
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val apple = LocalAppleStyle.current
    // 行的底色：iOS 风格是白色卡片，Material 风格是页面背景
    val base = if (apple) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background

    return if (apple) {
        // Apple HIG system colors（iOS 浅色/深色成对）
        if (dark) {
            SwipePalette(
                base = base,
                complete = Color(0xFF30D158),
                completeDeep = Color(0xFF0B5E27),
                postpone = Color(0xFFFF9F0A),
                postponeDeep = Color(0xFF7A3E00),
            )
        } else {
            SwipePalette(
                base = base,
                complete = Color(0xFF34C759),
                completeDeep = Color(0xFF1B7A34),
                postpone = Color(0xFFFF9500),
                postponeDeep = Color(0xFFB45309),
            )
        }
    } else {
        // Material Design 3 的 tonal 绿/橙（500/800，深色用 300/800）
        if (dark) {
            SwipePalette(
                base = base,
                complete = Color(0xFF81C784),
                completeDeep = Color(0xFF2E7D32),
                postpone = Color(0xFFFFB74D),
                postponeDeep = Color(0xFFB45309),
            )
        } else {
            SwipePalette(
                base = base,
                complete = Color(0xFF4CAF50),
                completeDeep = Color(0xFF2E7D32),
                postpone = Color(0xFFFF9800),
                postponeDeep = Color(0xFFB45309),
            )
        }
    }
}

@Composable
private fun BoxScope.SwipeActionBackground(action: SwipeAction, strings: AppStrings, progress: Float) {
    val complete = action == SwipeAction.Complete
    val palette = swipePalette()
    val edge = if (complete) palette.complete else palette.postpone
    val deep = if (complete) palette.completeDeep else palette.postponeDeep
    val p = progress.coerceIn(0f, 1f)

    // 从行底色渐变到语义色，而不是渐变到透明：整行背景都参与变色
    // 随拉伸距离整体变深：p=0 时是行底色，p=1 时接近深色端；
    // 同时保留一点方向渐变（动作一侧更深），避免看起来是一整块纯色。
    val tint = lerp(palette.base, edge, p)
    val tintEdge = lerp(tint, deep, p)
    val gradient = if (complete) {
        Brush.horizontalGradient(listOf(tint, tintEdge))
    } else {
        Brush.horizontalGradient(listOf(tintEdge, tint))
    }

    // matchParentSize：背景和整行一样高，避免只覆盖一部分
    Box(
        modifier = Modifier
            .matchParentSize()
            .drawBehind { drawRect(gradient) },
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = if (complete) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val tint = Color.White.copy(alpha = p)
            val iconModifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = 0.7f + 0.3f * p
                    scaleY = 0.7f + 0.3f * p
                }
            if (complete) {
                Text(
                    text = strings.swipeComplete,
                    color = tint,
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.Check, contentDescription = null, tint = tint, modifier = iconModifier)
            } else {
                Icon(
                    Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = tint,
                    modifier = iconModifier,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.swipePostpone,
                    color = tint,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskRow(
    task: TaskUi,
    today: LocalDate,
    onToggle: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    strike: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val strings = LocalStrings.current
    val overdue = !task.done && task.date != null && task.date.isBefore(today)

    if (LocalAppleStyle.current) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = { onOpen(task.line) },
                    onLongClick = onLongClick,
                )
                .padding(
                    start = 4.dp + ((task.level - 1).coerceAtLeast(0) * 14).dp,
                    end = 16.dp,
                    top = 3.dp,
                    bottom = 3.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IosCheckbox(checked = task.done) { onToggle(task.line) }
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.done || strike) TextDecoration.LineThrough else null,
                    color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
                val meta = taskMeta(task, today, strings)
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            task.priority?.let { PriorityBadge(it) }
        }
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onOpen(task.line) },
                onLongClick = onLongClick,
            )
            .padding(
                start = ((task.level - 1).coerceAtLeast(0) * 14).dp,
                top = 8.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = task.done, onCheckedChange = { onToggle(task.line) })
        Column(Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (task.done) TextDecoration.LineThrough else null,
                color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            val meta = taskMeta(task, today, strings)
            if (meta.isNotEmpty()) {
                Text(
                    text = meta.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        task.priority?.let { PriorityBadge(it) }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
}

private fun formatTime(time: java.time.LocalTime): String =
    String.format(java.util.Locale.US, "%02d:%02d", time.hour, time.minute)

private fun taskMeta(task: TaskUi, today: LocalDate, strings: AppStrings): List<String> = buildList {
    if (!task.done) task.date?.let { date ->
        val day = strings.formatDate(date, today)
        add(if (task.time != null) "$day ${formatTime(task.time)}" else day)
    }
    task.closed?.let { add(strings.completedOn(strings.formatDate(it.toLocalDate(), today))) }
    task.repeater?.let { add(strings.repeats(it)) }
    if (task.children > 0) add(strings.subtasksProgress(task.childrenDone, task.children))
    task.projectPath()?.let { add(it) }
    if (task.tags.isNotEmpty()) add(task.tags.joinToString(" ") { "#$it" })
}

@Composable
private fun PriorityBadge(priority: Char) {
    val color = when (priority) {
        'A' -> Color(0xFFD64545)
        'B' -> Color(0xFFD98E2B)
        else -> Color(0xFF7A8B7F)
    }
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(priority.toString(), style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

private class ListActions(
    val canUp: Boolean,
    val canDown: Boolean,
    val onUp: () -> Unit,
    val onDown: () -> Unit,
    val onRename: () -> Unit,
    val onDelete: () -> Unit,
)

@Composable
private fun ListRow(
    name: String,
    open: Int,
    done: Int,
    actions: ListActions?,
    onClick: (() -> Unit)? = null,
) {
    val strings = LocalStrings.current
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            text = if (done > 0) strings.listProgress(open, done) else open.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actions != null) {
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = strings.listActions)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text(strings.moveUp) },
                        enabled = actions.canUp,
                        onClick = { expanded = false; actions.onUp() },
                    )
                    DropdownMenuItem(
                        text = { Text(strings.moveDown) },
                        enabled = actions.canDown,
                        onClick = { expanded = false; actions.onDown() },
                    )
                    DropdownMenuItem(
                        text = { Text(strings.rename) },
                        onClick = { expanded = false; actions.onRename() },
                    )
                    DropdownMenuItem(
                        text = { Text(strings.delete) },
                        onClick = { expanded = false; actions.onDelete() },
                    )
                }
            }
        }
    }
    if (!LocalAppleStyle.current) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
}

@Composable
private fun SectionHeader(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
    )
}

@Composable
private fun OfflineBanner(onRetry: () -> Unit) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.offlineBanner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text(strings.retry) }
    }
}

@Composable
private fun ExactAlarmBanner(onRequest: () -> Unit) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.exactAlarmBanner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRequest) { Text(strings.authorize) }
    }
}

@Composable
private fun ErrorBar(message: String, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDismiss) { Text(strings.dismiss) }
    }
}

@Composable
private fun FolderPrompt(onPickFolder: () -> Unit, onCreateInternalFile: () -> Unit) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(strings.noFolderTitle, style = MaterialTheme.typography.titleMedium)
        Text(
            text = strings.noFolderHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
        )
        Button(onClick = onCreateInternalFile) { Text(strings.startFresh) }
        Text(
            text = strings.startFreshHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
        )
        TextButton(onClick = onPickFolder) { Text(strings.chooseFolder) }
    }
}

@Composable
private fun MissingFile(
    fileName: String,
    onPickFolder: () -> Unit,
    onCreateFile: () -> Unit,
) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(strings.missingFileTitle(fileName), style = MaterialTheme.typography.titleMedium)
        Text(
            text = strings.missingFileHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
        )
        Button(onClick = onCreateFile) { Text(strings.createFileHere) }
        TextButton(onClick = onPickFolder) { Text(strings.reselectFolder) }
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun OrgtdFab(onClick: () -> Unit, description: String) {
    val apple = LocalAppleStyle.current
    FloatingActionButton(
        onClick = onClick,
        shape = if (apple) CircleShape else FloatingActionButtonDefaults.shape,
        containerColor = if (apple) MaterialTheme.colorScheme.primary else FloatingActionButtonDefaults.containerColor,
        contentColor = if (apple) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Icon(Icons.Filled.Add, contentDescription = description)
    }
}

@Composable
private fun IosTabBar(selected: Int, onSelect: (Int) -> Unit) {
    val strings = LocalStrings.current
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 6.dp, bottom = 4.dp),
            ) {
                Tab.entries.forEachIndexed { index, tab ->
                    val active = index == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(index) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = tab.label(strings),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String, icon: ImageVector = Icons.Filled.DateRange) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NameDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val strings = LocalStrings.current
    var value by rememberSaveable(initial) { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(strings.nameLabel) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (value.isNotBlank()) onConfirm(value.trim()) },
                enabled = value.isNotBlank(),
            ) { Text(strings.confirm) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
    )
}
