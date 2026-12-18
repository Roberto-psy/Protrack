package com.example.ui.teacher

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskStatus
import com.example.data.TleArea
import com.example.data.isSubmissionLate
import com.example.data.isTaskDelayed
import com.example.data.local.PerformanceTaskEntity
import com.example.data.splitDeadlineParts
import com.example.ui.AppScreen
import com.example.ui.ProTrackUiState
import com.example.ui.ProTrackViewModel
import com.example.ui.components.AvatarVariant
import com.example.ui.components.BottomNavItem
import com.example.ui.components.CartoonAvatar
import com.example.ui.components.ProfileAvatarView
import com.example.ui.components.ProTrackBottomBar
import com.example.ui.components.ProTrackTopBar
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.components.SectionCard
import com.example.ui.components.ThemePickerDialog
import com.example.ui.countUnreadMessagesForRole
import com.example.ui.theme.ProAmber
import com.example.ui.theme.ProAmberLight
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProBlueLight
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProGreenDark
import com.example.ui.theme.ProGreenLight
import com.example.ui.theme.ProMutedText
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProPurple
import com.example.ui.theme.ProRed
import com.example.ui.theme.ProRedLight
import com.example.ui.theme.ProSlateText
import com.example.ui.theme.ProTeal
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun teacherBottomItems(
    currentScreen: AppScreen,
    viewModel: ProTrackViewModel
): List<BottomNavItem> = listOf(
    BottomNavItem(
        label = "Home",
        icon = Icons.Default.Home,
        selected = currentScreen == AppScreen.TEACHER_DASHBOARD,
        tag = "nav_teacher_home",
        onClick = { viewModel.navigateTo(AppScreen.TEACHER_DASHBOARD, resetStack = true) }
    ),
    BottomNavItem(
        label = "Tasks",
        icon = Icons.AutoMirrored.Filled.Assignment,
        selected = currentScreen in setOf(
            AppScreen.EDIT_DELETE_TASKS,
            AppScreen.TLE_AREA_SELECTION,
            AppScreen.CREATE_TASK,
            AppScreen.VIEW_SUBMISSIONS
        ),
        tag = "nav_teacher_tasks",
        onClick = { viewModel.navigateTo(AppScreen.EDIT_DELETE_TASKS) }
    ),
    BottomNavItem(
        label = "Students",
        icon = Icons.Default.Groups,
        selected = currentScreen in setOf(AppScreen.MY_CLASSES, AppScreen.STUDENT_LIST, AppScreen.TEACHER_STUDENT_PROFILE),
        tag = "nav_teacher_students",
        onClick = { viewModel.navigateTo(AppScreen.MY_CLASSES) }
    ),
    BottomNavItem(
        label = "Reports",
        icon = Icons.Default.BarChart,
        selected = currentScreen in setOf(AppScreen.PROGRESS_MONITORING, AppScreen.GENERATE_REPORT),
        tag = "nav_teacher_reports",
        onClick = { viewModel.navigateTo(AppScreen.PROGRESS_MONITORING) }
    ),
    BottomNavItem(
        label = "Profile",
        icon = Icons.Default.Person,
        selected = currentScreen == AppScreen.TEACHER_PROFILE,
        tag = "nav_teacher_profile",
        onClick = { viewModel.navigateTo(AppScreen.TEACHER_PROFILE) }
    )
)

// 8. Teacher Dashboard
@Composable
fun TeacherDashboardScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    val unread = state.reminders.count { !it.acknowledged }
    val unreadMessages = countUnreadMessagesForRole(state)
    val cloudSignedIn = Firebase.auth.currentUser != null
    val totalTasks = state.tasks.size
    val totalStudents = state.students.size
    val delayedCount = state.tasks.count { isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) }
    val pendingCount = state.tasks.count {
        !isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) &&
            (it.status == TaskStatus.PENDING.name || it.status == TaskStatus.ASSIGNED.name || it.status == TaskStatus.SUBMITTED.name)
    }
    val completedCount = state.tasks.count { it.status == TaskStatus.COMPLETED.name }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    var showThemePicker by remember { mutableStateOf(false) }

    val drawerItems = listOf(
        Triple("My Classes", Icons.AutoMirrored.Filled.MenuBook, AppScreen.MY_CLASSES),
        Triple("Student List", Icons.Default.Groups, AppScreen.STUDENT_LIST),
        Triple("Messages", Icons.AutoMirrored.Filled.Message, AppScreen.MESSAGES_INBOX),
        Triple("TLE Area Selection", Icons.Default.Category, AppScreen.TLE_AREA_SELECTION),
        Triple("Create Performance Task", Icons.Default.Add, AppScreen.CREATE_TASK),
        Triple("Edit / Delete Task", Icons.Default.Edit, AppScreen.EDIT_DELETE_TASKS),
        Triple("View Submissions", Icons.AutoMirrored.Filled.Assignment, AppScreen.VIEW_SUBMISSIONS),
        Triple("Evaluation & Rubrics", Icons.Default.RateReview, AppScreen.EVALUATION_RUBRICS),
        Triple("Progress Monitoring", Icons.Default.BarChart, AppScreen.PROGRESS_MONITORING),
        Triple("Generate Report", Icons.Default.Summarize, AppScreen.GENERATE_REPORT),
        Triple("Notifications", Icons.Default.Notifications, AppScreen.TEACHER_NOTIFICATIONS),
        Triple("Teacher Profile", Icons.Default.Person, AppScreen.TEACHER_PROFILE)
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
                        Text(
                            text = "PRO-TRACK",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = state.session.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    drawerItems.forEach { (label, icon, screen) ->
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
                        title = "Teacher Dashboard",
                        showBack = false,
                        onBackOrMenuClick = { drawerScope.launch { drawerState.open() } },
                        isOnline = state.isOnline,
                        isCloudSignedIn = cloudSignedIn,
                        unreadAlerts = unread,
                        onBellClick = { viewModel.navigateTo(AppScreen.TEACHER_NOTIFICATIONS) },
                        onThemeClick = { showThemePicker = true },
                        unreadMessages = unreadMessages,
                        onMessageClick = { viewModel.openMessagesInbox() },
                        onSyncPillClick = { viewModel.syncNow() }
                    )
                },
                bottomBar = { ProTrackBottomBar(teacherBottomItems(state.currentScreen, viewModel)) }
            ) { padding ->
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProfileAvatarView(
                                photoUri = state.session.activePhotoUri,
                                fallbackVariant = AvatarVariant.TEACHER_MAN,
                                size = 52.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Good Morning\n${state.session.displayName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = ProNavyText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 2x2 Stat Grid matching Screen 8
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                DashboardMetricCard(
                                    count = totalTasks.toString(),
                                    label = "Tasks",
                                    icon = Icons.Default.CalendarMonth,
                                    color = ProBlue,
                                    modifier = Modifier.weight(1f),
                                    tag = "metric_tasks_card",
                                    onClick = { viewModel.navigateTo(AppScreen.EDIT_DELETE_TASKS) }
                                )
                                DashboardMetricCard(
                                    count = totalStudents.toString(),
                                    label = "Students",
                                    icon = Icons.Default.Groups,
                                    color = ProGreen,
                                    modifier = Modifier.weight(1f),
                                    tag = "metric_students_card",
                                    onClick = { viewModel.openClassStudents(null) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                DashboardMetricCard(
                                    count = pendingCount.toString(),
                                    label = "Pending",
                                    icon = Icons.Default.Schedule,
                                    color = ProAmber,
                                    modifier = Modifier.weight(1f),
                                    tag = "metric_pending_card",
                                    onClick = { viewModel.navigateTo(AppScreen.VIEW_SUBMISSIONS) }
                                )
                                DashboardMetricCard(
                                    count = completedCount.toString(),
                                    label = "Completed",
                                    icon = Icons.Default.Verified,
                                    color = ProPurple,
                                    modifier = Modifier.weight(1f),
                                    tag = "metric_completed_card",
                                    onClick = { viewModel.navigateTo(AppScreen.PROGRESS_MONITORING) }
                                )
                            }
                            DashboardMetricCard(
                                count = delayedCount.toString(),
                                label = "Delayed Tasks (Total)",
                                icon = Icons.Default.WarningAmber,
                                color = ProRed,
                                modifier = Modifier.fillMaxWidth(),
                                tag = "metric_delayed_card",
                                onClick = { viewModel.openTeacherTasks("DELAYED") }
                            )
                        }
                    }

                    // Recent Activities matching Screen 8
                    item {
                        Text(
                            text = "Recent Activities",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                    }

                    items(state.submissions, key = { it.id }) { sub ->
                        val isLate = isSubmissionLate(sub.submittedAtText)
                        SectionCard(
                            onClick = { viewModel.openEvaluateSubmission(sub.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_activity_${sub.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                CartoonAvatar(
                                    variant = AvatarVariant.STUDENT_BOY,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sub.studentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText
                                    )
                                    Text(
                                        text = "Submitted: ${sub.taskTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ProSlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ProAmberLight
                                    ) {
                                        Text(
                                            text = sub.submittedAtText.substringBefore("•").trim(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = ProNavyText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isLate) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ProRedLight
                                        ) {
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
private fun DashboardMetricCard(
    count: String,
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .heightIn(min = 76.dp)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = count,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Unused QuickActionButton removed to match exact Screen 8 layout

// 9. My Classes
@Composable
fun MyClassesScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var showAddDialog by remember { mutableStateOf(false) }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "My Classes",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = ProBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_class_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Class")
                }
            }
        ) { padding ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
            items(state.classes, key = { it.id }) { section ->
                SectionCard(
                    onClick = { viewModel.openClassStudents(section.name) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("class_card_${section.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ProBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ProBlue, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = ProNavyText
                            )
                            Text(
                                text = "${section.tleFocus} • ${section.studentCount} Students",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ProMutedText
                            )
                        }
                    }
                }
                }
            }
        }
    }

    if (showAddDialog) {
        var className by remember { mutableStateOf("") }
        var tleFocus by remember { mutableStateOf(TleArea.COOKERY.displayName) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Class Section", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Class Name (e.g. Grade 11 - HomeEco)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = tleFocus,
                        onValueChange = { tleFocus = it },
                        label = { Text("TLE Focus") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addClassSection(className, tleFocus)
                        showAddDialog = false
                    }
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 10. Student List
@Composable
fun StudentListScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var search by remember { mutableStateOf("") }
    val filtered = state.students.filter { stu ->
        val matchesClass = state.selectedClassFilter == null || stu.section == state.selectedClassFilter
        val matchesQuery = search.isBlank() || stu.fullName.contains(search, ignoreCase = true) ||
            stu.section.contains(search, ignoreCase = true)
        matchesClass && matchesQuery
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Student List",
                    subtitle = state.selectedClassFilter,
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search Student...", fontWeight = FontWeight.ExtraBold) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ProBlue, modifier = Modifier.size(22.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(14.dp))
                        .testTag("search_student_input")
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { student ->
                        val avatarVariant = if (student.fullName.contains("Mara", ignoreCase = true) ||
                            student.fullName.contains("Ana", ignoreCase = true)
                        ) AvatarVariant.STUDENT_GIRL else AvatarVariant.STUDENT_BOY
                        SectionCard(
                            onClick = { viewModel.openStudentProfile(student.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_card_${student.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                CartoonAvatar(
                                    variant = avatarVariant,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText
                                    )
                                    Text(
                                        text = student.section,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ProMutedText
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ProGreenLight
                                ) {
                                    Text(
                                        text = "${student.progressPercent}%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = ProGreenDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

// 11. Student Profile (Teacher View)
@Composable
fun StudentProfileTeacherScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val student = state.students.firstOrNull { it.id == state.selectedStudentId }
        ?: state.students.firstOrNull()

    val avatarVariant = if ((student?.fullName ?: "").contains("Mara", ignoreCase = true) ||
        (student?.fullName ?: "").contains("Ana", ignoreCase = true)
    ) AvatarVariant.STUDENT_GIRL else AvatarVariant.STUDENT_BOY

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Student Profile",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
                )
            }
        ) { padding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        CartoonAvatar(
                            variant = avatarVariant,
                            size = 78.dp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = student?.fullName ?: "Juan Dela Cruz",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                        Text(
                            text = student?.section ?: "Grade 11 - TechPro",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ProMutedText
                        )
                        Spacer(Modifier.height(18.dp))

                        val pct = student?.progressPercent ?: 85
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
                            Text("$pct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProBlue)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { pct / 100f },
                            color = ProGreen,
                            trackColor = ProBlueLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ProBlueLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = "Completed Tasks",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ProBlueDark
                                )
                                Text(
                                    text = "${student?.completedCount ?: 8} / ${student?.totalTasksCount ?: 10}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = ProGreenDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 12. TLE Area Selection
@Composable
fun TleAreaSelectionScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val areas = listOf(
        Triple(TleArea.COOKERY, Icons.Default.Restaurant, ProAmber),
        Triple(TleArea.ICT, Icons.Default.Computer, ProBlue),
        Triple(TleArea.CARPENTRY, Icons.Default.Build, Color(0xFFEA580C)),
        Triple(TleArea.HOUSEKEEPING, Icons.Default.CleaningServices, ProTeal),
        Triple(TleArea.FOOD_SERVICES, Icons.Default.RestaurantMenu, ProBlueDark),
        Triple(TleArea.OTHERS, Icons.Default.Category, ProPurple)
    )

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "TLE Area Selection",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                areas.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        rowItems.forEach { (area, icon, color) ->
                            Card(
                                onClick = { viewModel.selectTleAndCreateTask(area) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.16f)),
                                border = BorderStroke(2.dp, color),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 124.dp)
                                    .testTag("tle_area_${area.name}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(color),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = area.displayName, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = area.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText,
                                        textAlign = TextAlign.Center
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

// 13. Create / Edit Performance Task
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val editingTask = state.tasks.firstOrNull { it.id == state.editingTaskId }
    val (initialDatePart, initialEndTimePart) = remember(editingTask) {
        splitDeadlineParts(editingTask?.deadlineText ?: "Apr 30, 2025")
    }
    var tleArea by remember(editingTask, state.selectedTleArea) {
        mutableStateOf(editingTask?.tleArea ?: state.selectedTleArea.displayName)
    }
    var section by remember(editingTask) {
        mutableStateOf(editingTask?.section ?: state.classes.firstOrNull()?.name ?: "Grade 11 - TechPro")
    }
    var title by remember(editingTask) { mutableStateOf(editingTask?.title ?: "") }
    var instructions by remember(editingTask) { mutableStateOf(editingTask?.instructions ?: "") }
    var deadlineText by remember(editingTask) { mutableStateOf(initialDatePart) }
    var endTimeText by remember(editingTask) { mutableStateOf(initialEndTimePart) }

    var tleExpanded by remember { mutableStateOf(false) }
    var classExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = if (editingTask == null) "Create Performance Task" else "Edit Performance Task",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = tleExpanded,
                            onExpandedChange = { tleExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = tleArea,
                                onValueChange = { tleArea = it },
                                readOnly = false,
                                singleLine = true,
                                label = { Text("TLE Area (Type or Choose)", fontWeight = FontWeight.Bold) },
                                placeholder = { Text("Type custom TLE or choose...") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tleExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .fillMaxWidth()
                                    .testTag("task_tle_area_input")
                            )
                            ExposedDropdownMenu(
                                expanded = tleExpanded,
                                onDismissRequest = { tleExpanded = false }
                            ) {
                                TleArea.entries.forEach { area ->
                                    DropdownMenuItem(
                                        text = { Text(area.displayName, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            tleArea = area.displayName
                                            tleExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = classExpanded,
                            onExpandedChange = { classExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = section,
                                onValueChange = { section = it },
                                readOnly = false,
                                singleLine = true,
                                label = { Text("Class / Section (Type or Choose)", fontWeight = FontWeight.Bold) },
                                placeholder = { Text("Type custom class or choose...") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .fillMaxWidth()
                                    .testTag("task_section_input")
                            )
                            ExposedDropdownMenu(
                                expanded = classExpanded,
                                onDismissRequest = { classExpanded = false }
                            ) {
                                state.classes.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text(cls.name, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            section = cls.name
                                            classExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Task Title", fontWeight = FontWeight.Bold) },
                            placeholder = { Text("Prepare a Healthy Salad") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_title_input")
                        )

                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = { Text("Instructions", fontWeight = FontWeight.Bold) },
                            placeholder = { Text("Follow the Recipe and Submit a photo") },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_instructions_input")
                        )

                        OutlinedTextField(
                            value = deadlineText,
                            onValueChange = { deadlineText = it },
                            label = { Text("Deadline", fontWeight = FontWeight.Bold) },
                            placeholder = { Text("e.g. Dec 17, 2026") },
                            trailingIcon = {
                                TextButton(onClick = { showDatePicker = true }) {
                                    Text("Pick", fontWeight = FontWeight.ExtraBold)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_deadline_input")
                        )

                        OutlinedTextField(
                            value = endTimeText,
                            onValueChange = { endTimeText = it },
                            label = { Text("End Time (Optional)", fontWeight = FontWeight.Bold) },
                            placeholder = { Text("Optional • e.g. 5:00 PM") },
                            leadingIcon = {
                                Icon(Icons.Default.AccessTime, contentDescription = null, tint = ProBlue)
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (endTimeText.isNotBlank()) {
                                        IconButton(onClick = { endTimeText = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear End Time")
                                        }
                                    }
                                    TextButton(onClick = { showTimePicker = true }) {
                                        Text("Pick", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("task_end_time_input")
                        )

                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = {
                                viewModel.saveTask(tleArea, title, instructions, section, deadlineText, endTimeText)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("assign_task_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (editingTask == null) "Assign Task" else "Update Task",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            deadlineText = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(initialHour = 17, initialMinute = 0, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select End Time (Optional)", fontWeight = FontWeight.ExtraBold) },
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timeState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cal = java.util.Calendar.getInstance().apply {
                            set(java.util.Calendar.HOUR_OF_DAY, timeState.hour)
                            set(java.util.Calendar.MINUTE, timeState.minute)
                        }
                        endTimeText = SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
                        showTimePicker = false
                    }
                ) { Text("OK", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

// 14. Edit / Delete Task
@Composable
fun EditDeleteTasksScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var taskPendingDelete by remember { mutableStateOf<PerformanceTaskEntity?>(null) }
    val delayedCount = state.tasks.count { isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) }
    val filteredTasks = remember(state.tasks, state.teacherTaskFilter, state.currentTimeMillis) {
        when (state.teacherTaskFilter) {
            "DELAYED" -> state.tasks.filter { isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) }
            "PENDING" -> state.tasks.filter {
                !isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) &&
                    it.status != TaskStatus.COMPLETED.name
            }
            "COMPLETED" -> state.tasks.filter { it.status == TaskStatus.COMPLETED.name }
            else -> state.tasks
        }
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Performance Tasks",
                    subtitle = "$delayedCount Delayed",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() },
                    isOnline = state.isOnline,
                    isCloudSignedIn = Firebase.auth.currentUser != null,
                    onSyncPillClick = { viewModel.syncNow() }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.navigateTo(AppScreen.TLE_AREA_SELECTION) },
                    containerColor = ProGreen,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Task")
                }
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
                        "DELAYED" to "Delay ($delayedCount)",
                        "PENDING" to "Active",
                        "COMPLETED" to "Done"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filterOptions) { (key, label) ->
                            val selected = state.teacherTaskFilter == key
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setTeacherTaskFilter(key) },
                                label = { Text(label, fontWeight = FontWeight.Black, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (key == "DELAYED") ProRed else ProBlue,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("teacher_filter_${key.lowercase()}")
                            )
                        }
                    }
                }
                items(filteredTasks, key = { it.id }) { task ->
                    val delayed = isTaskDelayed(task.status, task.deadlineMillis, state.currentTimeMillis)
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ProBlueLight
                                ) {
                                    Text(
                                        text = task.tleArea,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProBlueDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (delayed) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ProRedLight
                                    ) {
                                        Text(
                                            text = "Delay • ${task.deadlineText}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = ProRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Due: ${task.deadlineText}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ProMutedText
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CartoonAvatar(variant = AvatarVariant.STUDENT_BOY, size = 40.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText
                                    )
                                    Text(
                                        text = "${task.section} • ${if (delayed) "Delayed" else TaskStatus.fromRaw(task.status).label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (delayed) ProRed else ProSlateText
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.openEditTask(task.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("edit_task_${task.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                }
                                Button(
                                    onClick = { taskPendingDelete = task },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProRed),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("delete_task_${task.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Delete", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (taskPendingDelete != null) {
        AlertDialog(
            onDismissRequest = { taskPendingDelete = null },
            title = { Text("Delete Task?", fontWeight = FontWeight.ExtraBold) },
            text = { Text("Are you sure you want to delete \"${taskPendingDelete!!.title}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTask(taskPendingDelete!!.id)
                        taskPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProRed)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskPendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}
