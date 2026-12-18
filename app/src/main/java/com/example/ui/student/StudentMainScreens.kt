package com.example.ui.student

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SubmissionStatus
import com.example.data.TaskStatus
import com.example.data.isSubmissionLate
import com.example.data.isTaskDelayed
import com.example.data.local.PerformanceTaskEntity
import com.example.data.local.TaskSubmissionEntity
import com.example.ui.AppScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.ProTrackUiState
import com.example.ui.ProTrackViewModel
import com.example.ui.components.AvatarVariant
import com.example.ui.components.BottomNavItem
import com.example.ui.components.EvidencePreviewImage
import com.example.ui.components.ProfileAvatarView
import com.example.ui.components.ProTrackBottomBar
import com.example.ui.components.ProTrackTopBar
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.components.SectionCard
import com.example.ui.components.ThemePickerDialog
import com.example.ui.components.savePickedImageToInternal
import com.example.ui.countUnreadMessagesForRole
import com.example.ui.theme.ProAmber
import com.example.ui.theme.ProAmberLight
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProBlueLight
import com.example.ui.theme.ProBorder
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProGreenDark
import com.example.ui.theme.ProGreenLight
import com.example.ui.theme.ProMutedText
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProRed
import com.example.ui.theme.ProRedLight
import com.example.ui.theme.ProSlateText

@Composable
fun studentBottomItems(
    currentScreen: AppScreen,
    viewModel: ProTrackViewModel
): List<BottomNavItem> = listOf(
    BottomNavItem(
        label = "Home",
        icon = Icons.Default.Home,
        selected = currentScreen == AppScreen.STUDENT_DASHBOARD,
        tag = "nav_student_home",
        onClick = { viewModel.navigateTo(AppScreen.STUDENT_DASHBOARD, resetStack = true) }
    ),
    BottomNavItem(
        label = "My Tasks",
        icon = Icons.AutoMirrored.Filled.Assignment,
        selected = currentScreen in setOf(
            AppScreen.STUDENT_MY_TASKS,
            AppScreen.TASK_DETAILS,
            AppScreen.EVIDENCE_SUBMISSION,
            AppScreen.SUBMISSION_HISTORY,
            AppScreen.TEACHER_FEEDBACK,
            AppScreen.RESUBMIT_TASK
        ),
        tag = "nav_student_tasks",
        onClick = { viewModel.navigateTo(AppScreen.STUDENT_MY_TASKS) }
    ),
    BottomNavItem(
        label = "Progress",
        icon = Icons.Default.BarChart,
        selected = currentScreen in setOf(AppScreen.STUDENT_PROGRESS, AppScreen.COMPLETED_TASKS),
        tag = "nav_student_progress",
        onClick = { viewModel.navigateTo(AppScreen.STUDENT_PROGRESS) }
    ),
    BottomNavItem(
        label = "Alerts",
        icon = Icons.Default.Notifications,
        selected = currentScreen == AppScreen.STUDENT_NOTIFICATIONS,
        tag = "nav_student_alerts",
        onClick = { viewModel.navigateTo(AppScreen.STUDENT_NOTIFICATIONS) }
    ),
    BottomNavItem(
        label = "Profile",
        icon = Icons.Default.Person,
        selected = currentScreen == AppScreen.STUDENT_PROFILE,
        tag = "nav_student_profile",
        onClick = { viewModel.navigateTo(AppScreen.STUDENT_PROFILE) }
    )
)

internal fun findStudentSubmissionForTask(
    taskId: String,
    submissions: List<TaskSubmissionEntity>,
    studentUid: String,
    studentName: String
): TaskSubmissionEntity? {
    return submissions.firstOrNull {
        it.taskId == taskId && (
            (studentUid.isNotBlank() && it.studentUid == studentUid) ||
                it.studentName.equals(studentName, ignoreCase = true)
            )
    }
}

internal fun effectiveStudentTaskStatus(
    task: PerformanceTaskEntity,
    submissions: List<TaskSubmissionEntity>,
    studentUid: String,
    studentName: String
): TaskStatus {
    val sub = findStudentSubmissionForTask(task.id, submissions, studentUid, studentName)
    if (sub != null) {
        return when (SubmissionStatus.fromRaw(sub.status)) {
            SubmissionStatus.APPROVED -> TaskStatus.COMPLETED
            SubmissionStatus.REJECTED -> TaskStatus.NEEDS_REVISION
            SubmissionStatus.PENDING_REVIEW -> TaskStatus.SUBMITTED
        }
    }
    if (studentUid.isNotBlank()) {
        val base = TaskStatus.fromRaw(task.status)
        return if (base == TaskStatus.PENDING) TaskStatus.PENDING else TaskStatus.ASSIGNED
    }
    return TaskStatus.fromRaw(task.status)
}

// 22. Student Dashboard
@Composable
fun StudentDashboardScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val unread = state.reminders.count { !it.acknowledged }
    val unreadMessages = countUnreadMessagesForRole(state)
    val effectiveTasks = remember(state.tasks, state.submissions, currentUid, state.session.displayName) {
        state.tasks.map { task ->
            task to effectiveStudentTaskStatus(task, state.submissions, currentUid, state.session.displayName)
        }
    }
    val delayedCount = effectiveTasks.count { (t, st) -> isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis) }
    val assignedCount = effectiveTasks.count { (t, st) ->
        st == TaskStatus.ASSIGNED && !isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis)
    }
    val pendingCount = effectiveTasks.count { (t, st) ->
        (st == TaskStatus.PENDING || st == TaskStatus.NEEDS_REVISION || st == TaskStatus.SUBMITTED) &&
            !isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis)
    }
    val completedCount = effectiveTasks.count { (_, st) -> st == TaskStatus.COMPLETED }
    val progressPct = if (effectiveTasks.isEmpty()) 0 else {
        val done = effectiveTasks.count { (_, st) -> st == TaskStatus.COMPLETED || st == TaskStatus.SUBMITTED }
        ((done.toFloat() / effectiveTasks.size) * 100).toInt().coerceIn(0, 100)
    }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    var showThemePicker by remember { mutableStateOf(false) }

    val studentDrawerItems = listOf(
        Triple("My Tasks", Icons.AutoMirrored.Filled.Assignment, AppScreen.STUDENT_MY_TASKS),
        Triple("Messages", Icons.AutoMirrored.Filled.Message, AppScreen.MESSAGES_INBOX),
        Triple("Submission History", Icons.Default.History, AppScreen.SUBMISSION_HISTORY),
        Triple("Teacher Feedback", Icons.Default.RateReview, AppScreen.TEACHER_FEEDBACK),
        Triple("Completed Tasks", Icons.Default.CheckCircle, AppScreen.COMPLETED_TASKS),
        Triple("My Progress", Icons.Default.BarChart, AppScreen.STUDENT_PROGRESS),
        Triple("Notification Settings", Icons.Default.Notifications, AppScreen.STUDENT_NOTIFICATIONS),
        Triple("Student Profile", Icons.Default.Person, AppScreen.STUDENT_PROFILE)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ProBlue)
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column {
                        Text("PRO-TRACK", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
                        Text(state.session.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.9f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    studentDrawerItems.forEach { (label, icon, screen) ->
                        NavigationDrawerItem(
                            label = { Text(label, fontWeight = FontWeight.ExtraBold) },
                            icon = { Icon(icon, contentDescription = label, tint = ProBlue) },
                            selected = state.currentScreen == screen,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                viewModel.navigateTo(screen)
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    ) {
        ProTrackWaveBackground {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    ProTrackTopBar(
                        title = "Student Dashboard",
                        showBack = false,
                        onBackOrMenuClick = { drawerScope.launch { drawerState.open() } },
                        unreadAlerts = unread,
                        onBellClick = { viewModel.navigateTo(AppScreen.STUDENT_NOTIFICATIONS) },
                        onThemeClick = { showThemePicker = true },
                        unreadMessages = unreadMessages,
                        onMessageClick = { viewModel.openMessagesInbox() }
                    )
                },
                bottomBar = { ProTrackBottomBar(studentBottomItems(state.currentScreen, viewModel)) }
            ) { padding ->
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    item {
                        SectionCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                ProfileAvatarView(
                                    photoUri = state.session.activePhotoUri,
                                    fallbackVariant = AvatarVariant.STUDENT_GIRL,
                                    size = 52.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hello, ${state.session.displayName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.session.section,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProMutedText
                                    )
                                }
                            }
                        }
                    }

                    // My Tasks 2x2 status grid including Delay
                    item {
                        Text(
                            text = "My Tasks",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StudentStatusTile(
                                    count = assignedCount.toString(),
                                    label = "Assigned",
                                    color = ProBlue,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.openStudentTasks("ACTIVE") }
                                )
                                StudentStatusTile(
                                    count = pendingCount.toString(),
                                    label = "Pending",
                                    color = ProAmber,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.openStudentTasks("ACTIVE") }
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StudentStatusTile(
                                    count = delayedCount.toString(),
                                    label = "Delay",
                                    color = ProRed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("student_delay_tile"),
                                    onClick = { viewModel.openStudentTasks("DELAYED") }
                                )
                                StudentStatusTile(
                                    count = completedCount.toString(),
                                    label = "Completed",
                                    color = ProGreen,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.navigateTo(AppScreen.COMPLETED_TASKS) }
                                )
                            }
                        }
                    }

                    // My Progress card matching Screen 22
                    item {
                        SectionCard(
                            onClick = { viewModel.navigateTo(AppScreen.STUDENT_PROGRESS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("My Progress", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = ProNavyText)
                                    Text("$progressPct%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = ProGreenDark)
                                }
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { progressPct / 100f },
                                    color = ProGreen,
                                    trackColor = ProBlueLight,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }

                    items(effectiveTasks.take(4), key = { it.first.id }) { (task, effectiveStatus) ->
                        val delayed = isTaskDelayed(effectiveStatus.name, task.deadlineMillis, state.currentTimeMillis)
                        SectionCard(
                            onClick = { viewModel.openTaskDetails(task.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = ProNavyText)
                                    Text("Due: ${task.deadlineText}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ProMutedText)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        delayed -> ProRedLight
                                        effectiveStatus == TaskStatus.COMPLETED -> ProGreenLight
                                        else -> ProBlueLight
                                    }
                                ) {
                                    Text(
                                        text = if (delayed) "Delay" else effectiveStatus.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            delayed -> ProRed
                                            effectiveStatus == TaskStatus.COMPLETED -> ProGreenDark
                                            else -> ProBlueDark
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showThemePicker) {
        ThemePickerDialog(
            currentTheme = state.session.backgroundTheme,
            onSelectTheme = { viewModel.setBackgroundTheme(it) },
            onDismiss = { showThemePicker = false }
        )
    }
}

@Composable
private fun StudentStatusTile(
    count: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(count, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 23. My Tasks (Student)
@Composable
fun StudentMyTasksScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val effectiveTasks = remember(state.tasks, state.submissions, currentUid, state.session.displayName) {
        state.tasks.map { task ->
            task to effectiveStudentTaskStatus(task, state.submissions, currentUid, state.session.displayName)
        }
    }
    val delayedCount = effectiveTasks.count { (t, st) -> isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis) }
    val filteredTasks = remember(effectiveTasks, state.studentTaskFilter, state.currentTimeMillis) {
        when (state.studentTaskFilter) {
            "DELAYED" -> effectiveTasks.filter { (t, st) -> isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis) }
            "ACTIVE" -> effectiveTasks.filter { (t, st) ->
                !isTaskDelayed(st.name, t.deadlineMillis, state.currentTimeMillis) &&
                    st != TaskStatus.COMPLETED
            }
            "COMPLETED" -> effectiveTasks.filter { (_, st) -> st == TaskStatus.COMPLETED }
            else -> effectiveTasks
        }
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "My Tasks",
                    subtitle = if (delayedCount > 0) "$delayedCount Delayed" else null,
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                item {
                    val filterOptions = listOf(
                        "ALL" to "All (${state.tasks.size})",
                        "ACTIVE" to "Active",
                        "DELAYED" to "Delay ($delayedCount)",
                        "COMPLETED" to "Done"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filterOptions) { (key, label) ->
                            val selected = state.studentTaskFilter == key
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setStudentTaskFilter(key) },
                                label = { Text(label, fontWeight = FontWeight.Black, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (key == "DELAYED") ProRed else ProBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("student_filter_${key.lowercase()}")
                            )
                        }
                    }
                }

                items(filteredTasks, key = { it.first.id }) { (task, statusEnum) ->
                    val delayed = isTaskDelayed(statusEnum.name, task.deadlineMillis, state.currentTimeMillis)
                    val badgeBg = when {
                        delayed -> ProRedLight
                        statusEnum == TaskStatus.COMPLETED -> ProGreenLight
                        statusEnum == TaskStatus.SUBMITTED -> ProAmberLight
                        statusEnum == TaskStatus.NEEDS_REVISION -> ProRedLight
                        else -> ProBlueLight
                    }
                    SectionCard(
                        onClick = { viewModel.openTaskDetails(task.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_task_${task.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = ProNavyText,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                                    Text(
                                        text = if (delayed) "Delay" else statusEnum.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = if (delayed) ProRed else ProNavyText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (delayed) ProRedLight else ProAmberLight
                            ) {
                                Text(
                                    text = if (delayed) "Past Due: ${task.deadlineText} • Submit Late" else "Due: ${task.deadlineText}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = if (delayed) ProRed else ProNavyText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 24. Task Details
@Composable
fun TaskDetailsScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val task = state.tasks.firstOrNull { it.id == state.selectedTaskId } ?: state.tasks.firstOrNull()
    val matchingSubmission = remember(task, state.submissions, currentUid, state.session.displayName) {
        if (task == null) null
        else findStudentSubmissionForTask(task.id, state.submissions, currentUid, state.session.displayName)
    }

    val taskStatus = if (task != null) {
        effectiveStudentTaskStatus(task, state.submissions, currentUid, state.session.displayName)
    } else {
        TaskStatus.ASSIGNED
    }
    val subStatus = matchingSubmission?.let { SubmissionStatus.fromRaw(it.status) }
    val isCompleted = taskStatus == TaskStatus.COMPLETED || subStatus == SubmissionStatus.APPROVED
    val isSubmittedAwaitingOrRevision = !isCompleted && (
        matchingSubmission != null ||
            taskStatus == TaskStatus.SUBMITTED ||
            taskStatus == TaskStatus.NEEDS_REVISION
        )
    val isDelayed = task != null && isTaskDelayed(taskStatus.name, task.deadlineMillis, state.currentTimeMillis)
    val isLate = matchingSubmission?.let { isSubmissionLate(it.submittedAtText) } == true

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Task Details",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (task != null) {
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            EvidencePreviewImage(
                                photoUri = matchingSubmission?.photoUri ?: "sample://salad",
                                contentDescription = task.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(155.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = ProNavyText,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isCompleted -> ProGreenLight
                                        isDelayed -> ProRedLight
                                        subStatus == SubmissionStatus.REJECTED || taskStatus == TaskStatus.NEEDS_REVISION -> ProRedLight
                                        isSubmittedAwaitingOrRevision -> ProAmberLight
                                        else -> ProBlueLight
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            isCompleted -> "Completed"
                                            isDelayed -> "Delay"
                                            subStatus == SubmissionStatus.REJECTED || taskStatus == TaskStatus.NEEDS_REVISION -> "Needs Revision"
                                            isSubmittedAwaitingOrRevision -> "Submitted"
                                            else -> taskStatus.label
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Black,
                                        color = when {
                                            isCompleted -> ProGreenDark
                                            isDelayed -> ProRed
                                            else -> ProNavyText
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = if (isDelayed) ProRed else ProAmber, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Deadline: ${task.deadlineText}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = if (isDelayed) ProRed else ProBlueDark
                                )
                            }
                            if (isDelayed) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ProRedLight,
                                    border = BorderStroke(1.dp, ProRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Past deadline (Delayed). You can still submit your work — it will be tagged as a Late Submission.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProRed,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Instructions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
                            Spacer(Modifier.height(4.dp))
                            Text(task.instructions, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = ProSlateText)
                            Spacer(Modifier.height(14.dp))
                            Text("Rubric Criteria", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
                            Spacer(Modifier.height(6.dp))
                            Text("• Creativity (25%) • Presentation (25%)\n• Timeliness (25%) • Overall Quality (25%)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold, color = ProSlateText)

                            if (isCompleted || isSubmittedAwaitingOrRevision) {
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = ProBorder)
                                Spacer(Modifier.height(14.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Your Submitted Details",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProBlueDark
                                    )
                                    if (isLate) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = ProRedLight) {
                                            Text(
                                                text = "Late Submission",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = ProRed,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isCompleted) ProGreenLight.copy(alpha = 0.55f) else ProAmberLight.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, if (isCompleted) ProGreen else ProAmber),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        Text(
                                            text = if (isCompleted) {
                                                "Status: Completed & Approved by Teacher"
                                            } else if (subStatus == SubmissionStatus.REJECTED || taskStatus == TaskStatus.NEEDS_REVISION) {
                                                "Status: Revision Requested by Teacher"
                                            } else {
                                                "Status: Submitted • Waiting for Teacher Confirmation"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black,
                                            color = ProNavyText
                                        )
                                        if (matchingSubmission != null) {
                                            Text(
                                                text = "Submitted: ${matchingSubmission.submittedAtText}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLate) ProRed else ProMutedText
                                            )
                                            Text(
                                                text = "Notes: ${matchingSubmission.caption.ifBlank { "Submitted performance task evidence." }}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ProSlateText
                                            )
                                            if (isCompleted || subStatus == SubmissionStatus.REJECTED) {
                                                HorizontalDivider(color = ProBorder)
                                                Text(
                                                    text = "Score: ${matchingSubmission.totalScore}/100",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isCompleted) ProGreenDark else ProNavyText
                                                )
                                                if (matchingSubmission.rating > 0) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        for (star in 1..5) {
                                                            Icon(
                                                                imageVector = if (star <= matchingSubmission.rating) Icons.Default.Star else Icons.Default.StarBorder,
                                                                contentDescription = null,
                                                                tint = ProAmber,
                                                                modifier = Modifier.size(22.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (matchingSubmission.feedback.isNotBlank()) {
                                                    Text(
                                                        text = "Teacher Feedback: ${matchingSubmission.feedback}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ProNavyText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            when {
                                isCompleted -> {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ProGreenLight,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("completed_view_only_badge")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(14.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProGreenDark)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Completed Task • View Only",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Black,
                                                color = ProGreenDark
                                            )
                                        }
                                    }
                                }
                                isSubmittedAwaitingOrRevision -> {
                                    Button(
                                        onClick = {
                                            if (matchingSubmission != null) {
                                                viewModel.openResubmitTask(matchingSubmission.id, task.id)
                                            } else {
                                                viewModel.openEvidenceSubmission(task.id)
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("resubmit_task_button")
                                    ) {
                                        Text("Resubmit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { viewModel.openEvidenceSubmission(task.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDelayed) ProRed else ProGreen
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("submit_evidence_button")
                                    ) {
                                        Text(
                                            text = if (isDelayed) "Submit Late Evidence" else "Submit Evidence",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 25. Evidence Submission (Zero-Permission Photo Picker)
@Composable
fun EvidenceSubmissionScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val task = state.tasks.firstOrNull { it.id == state.selectedTaskId } ?: state.tasks.firstOrNull()
    var pickedPhotoUri by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                pickedPhotoUri = savePickedImageToInternal(context, uri, "evidence")
            }
        }
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Evidence Submission",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (task != null) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = ProNavyText
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ProBlueLight.copy(alpha = 0.6f),
                        border = BorderStroke(1.5.dp, ProBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                            .testTag("upload_media_card")
                    ) {
                        if (pickedPhotoUri.isNotBlank()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                EvidencePreviewImage(
                                    photoUri = pickedPhotoUri,
                                    contentDescription = "Selected Evidence",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text("Tap to change Photo / Video", fontWeight = FontWeight.ExtraBold, color = ProBlueDark)
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = ProBlue, modifier = Modifier.size(40.dp))
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Tap to Upload\nPhoto or Video",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ProBlueDark
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Add Description", fontWeight = FontWeight.ExtraBold) },
                        placeholder = { Text("Describe your completed TLE performance task...") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("evidence_description_input")
                    )

                    Button(
                        onClick = {
                            if (task != null) {
                                viewModel.submitEvidence(task, description, pickedPhotoUri)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_evidence_confirm_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Submit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
    }
}

// 26. Submission History
@Composable
fun SubmissionHistoryScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val mySubmissions = remember(state.submissions, currentUid, state.session.displayName) {
        if (currentUid.isBlank()) state.submissions
        else state.submissions.filter {
            it.studentUid == currentUid || it.studentName.equals(state.session.displayName, ignoreCase = true)
        }
    }
    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Submission History",
                    subtitle = "Submissions",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(mySubmissions, key = { it.id }) { sub ->
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            EvidencePreviewImage(
                                photoUri = sub.photoUri,
                                contentDescription = sub.taskTitle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(sub.taskTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = ProNavyText, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when (SubmissionStatus.fromRaw(sub.status)) {
                                            SubmissionStatus.APPROVED -> ProGreenLight
                                            SubmissionStatus.REJECTED -> ProRedLight
                                            SubmissionStatus.PENDING_REVIEW -> ProAmberLight
                                        }
                                    ) {
                                        Text(
                                            text = SubmissionStatus.fromRaw(sub.status).label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = ProNavyText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isSubmissionLate(sub.submittedAtText)) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = ProRedLight) {
                                            Text(
                                                text = "Late Submission",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = ProRed,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Submitted ${sub.submittedAtText}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSubmissionLate(sub.submittedAtText)) ProRed else ProMutedText
                            )
                            Spacer(Modifier.height(12.dp))
                            val subStatus = SubmissionStatus.fromRaw(sub.status)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { viewModel.openStudentTeacherFeedback(sub.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("history_view_details_${sub.id}")
                                ) {
                                    Text("View Details", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                }
                                if (subStatus != SubmissionStatus.APPROVED) {
                                    OutlinedButton(
                                        onClick = { viewModel.openResubmitTask(sub.id, sub.taskId) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("history_resubmit_${sub.id}")
                                    ) {
                                        Text("Resubmit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = ProBlueDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
