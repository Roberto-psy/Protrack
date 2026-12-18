package com.example.ui.student

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.ReminderType
import com.example.data.SubmissionStatus
import com.example.data.TaskStatus
import com.example.data.UserRole
import com.example.data.isSubmissionLate
import com.example.ui.ProTrackUiState
import com.example.ui.ProTrackViewModel
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.signOutGoogle
import com.example.ui.components.AvatarVariant
import com.example.ui.components.BoldProgressRing
import com.example.ui.components.ChangeCredentialsDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.EvidencePreviewImage
import com.example.ui.components.ProfileAvatarView
import com.example.ui.components.ProTrackTopBar
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.components.SectionCard
import com.example.ui.components.savePickedImageToInternal
import com.example.ui.teacher.ProfileMenuRow
import com.example.ui.teacher.SettingSwitchRow
import com.example.ui.theme.ProAmber
import com.example.ui.theme.ProAmberLight
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProBorder
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProGreenDark
import com.example.ui.theme.ProGreenLight
import com.example.ui.theme.ProMutedText
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProRed
import com.example.ui.theme.ProRedLight
import com.example.ui.theme.ProSlateText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

// 27. Teacher Feedback / Submission Details (Student View)
@Composable
fun TeacherFeedbackStudentScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val sub = state.submissions.firstOrNull { it.id == state.selectedSubmissionId }
        ?: state.submissions.firstOrNull()
    val subStatus = sub?.let { SubmissionStatus.fromRaw(it.status) } ?: SubmissionStatus.PENDING_REVIEW
    val isApproved = subStatus == SubmissionStatus.APPROVED

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Submission Details",
                    subtitle = if (isApproved) "Completed • Approved" else subStatus.label,
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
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
                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        if (sub != null) {
                            EvidencePreviewImage(
                                photoUri = sub.photoUri,
                                contentDescription = sub.taskTitle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = sub.taskTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = ProNavyText,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (subStatus) {
                                        SubmissionStatus.APPROVED -> ProGreenLight
                                        SubmissionStatus.REJECTED -> ProRedLight
                                        SubmissionStatus.PENDING_REVIEW -> ProAmberLight
                                    }
                                ) {
                                    Text(
                                        text = if (isApproved) "Completed" else subStatus.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = if (isApproved) ProGreenDark else ProNavyText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Submitted: ${sub.submittedAtText}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSubmissionLate(sub.submittedAtText)) ProRed else ProMutedText,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (isSubmissionLate(sub.submittedAtText)) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = ProRedLight) {
                                        Text(
                                            text = "Late Submission",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            color = ProRed,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = sub.caption.ifBlank { "Submitted performance task evidence." },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ProSlateText,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(color = ProBorder)
                        }

                        if (subStatus == SubmissionStatus.PENDING_REVIEW) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ProAmberLight,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Waiting for teacher confirmation & evaluation. You can still resubmit updated evidence below.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ProNavyText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Teacher Feedback",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = ProBlueDark
                            )
                            Text(
                                text = sub?.feedback?.ifBlank { "Good job! Keep it up!" } ?: "Good job!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ProNavyText,
                                textAlign = TextAlign.Center
                            )

                            val stars = (sub?.rating ?: 5).coerceIn(1, 5)
                            Row {
                                for (i in 1..5) {
                                    Icon(
                                        imageVector = if (i <= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = null,
                                        tint = ProAmber,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            if (sub != null) {
                                Surface(shape = RoundedCornerShape(12.dp), color = ProGreenLight, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Rubric Score: ${sub.totalScore} / 100",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProGreenDark,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        if (sub != null && !isApproved) {
                            Button(
                                onClick = { viewModel.openResubmitTask(sub.id, sub.taskId) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("go_to_resubmit_button")
                            ) {
                                Text("Resubmit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            }
                        } else if (isApproved) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ProGreenLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_completed_view_only")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProGreenDark)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Approved & Completed • View Only",
                                        style = MaterialTheme.typography.titleSmall,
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
}

// 28. Resubmit Task
@Composable
fun ResubmitTaskScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val existingSub = state.submissions.firstOrNull { it.id == state.selectedSubmissionId }
    val task = state.tasks.firstOrNull { it.id == (state.selectedTaskId ?: existingSub?.taskId) }
        ?: state.tasks.firstOrNull()
    var photoUri by remember(existingSub) { mutableStateOf(existingSub?.photoUri ?: "sample://salad") }
    var note by remember(existingSub) { mutableStateOf(existingSub?.caption ?: "") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                photoUri = savePickedImageToInternal(context, uri, "resubmit")
            }
        }
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Resubmit Task",
                    subtitle = "Submitted Task",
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Add new evidence (optional)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                }
                        ) {
                            EvidencePreviewImage(
                                photoUri = photoUri,
                                contentDescription = "New Evidence",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pick Updated Photo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Updated Notes", fontWeight = FontWeight.ExtraBold) },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (task != null) {
                                    viewModel.submitEvidence(task, note, photoUri, existingSubmissionId = existingSub?.id)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_resubmit_button")
                        ) {
                            Text("Resubmit", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

// 29. Completed Tasks
@Composable
fun CompletedTasksScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val completedTasks = remember(state.tasks, state.submissions, currentUid, state.session.displayName) {
        state.tasks.filter {
            effectiveStudentTaskStatus(it, state.submissions, currentUid, state.session.displayName) == TaskStatus.COMPLETED
        }
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Completed Tasks",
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
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(ProGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (completedTasks.size == state.tasks.size && state.tasks.isNotEmpty()) {
                                    "All tasks completed!"
                                } else {
                                    "${completedTasks.size} Tasks Completed!"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = ProNavyText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                items(completedTasks, key = { it.id }) { task ->
                    SectionCard(
                        onClick = { viewModel.openTaskDetails(task.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("completed_task_${task.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProGreen, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
                                Text("${task.tleArea} • Tap to view submitted details", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ProMutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 30. My Progress (Student)
@Composable
fun StudentProgressScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
    val total = state.tasks.size.coerceAtLeast(1)
    val done = state.tasks.count {
        val eff = effectiveStudentTaskStatus(it, state.submissions, currentUid, state.session.displayName)
        eff == TaskStatus.COMPLETED || eff == TaskStatus.SUBMITTED
    }
    val pct = if (state.tasks.isEmpty()) 0 else ((done.toFloat() / total) * 100).toInt().coerceIn(0, 100)

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "My Progress",
                    subtitle = "Mastery & Completion",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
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
                        BoldProgressRing(percent = pct, ringSize = 160.dp, primaryColor = ProGreen)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Overall Progress",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$done of ${state.tasks.size} performance tasks submitted or completed",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = ProSlateText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// 31. Notification Settings (tap any reminder card to preview Screens 33-35)
@Composable
fun StudentNotificationsScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Notification Settings",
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
                items(state.reminders, key = { it.id }) { rem ->
                    val type = ReminderType.fromRaw(rem.reminderType)
                    val badgeColor = when (type) {
                        ReminderType.ONE_HOUR -> ProAmber
                        ReminderType.THIRTY_MIN -> Color(0xFFF97316)
                        ReminderType.TEN_MIN -> ProRed
                        ReminderType.FEEDBACK -> ProGreen
                    }
                    SectionCard(
                        onClick = {
                            viewModel.acknowledgeReminder(rem)
                            viewModel.showPopupReminder(type)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_reminder_${rem.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(rem.badgeLabel, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rem.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
                                Text(rem.message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ProSlateText)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 32. Student Profile
@Composable
fun StudentProfileScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showCredentialsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val cloudUser = Firebase.auth.currentUser

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Student Profile",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        ProfileAvatarView(
                            photoUri = state.session.activePhotoUri,
                            fallbackVariant = AvatarVariant.STUDENT_GIRL,
                            size = 68.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.session.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = ProNavyText)
                            Text(state.session.section, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = ProMutedText)
                            val activeIdOrEmail = state.session.emailOrCode.ifBlank { cloudUser?.email.orEmpty() }
                            if (activeIdOrEmail.isNotBlank()) {
                                Text(activeIdOrEmail, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ProBlueDark)
                            }
                        }
                    }
                }

                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        ProfileMenuRow(Icons.Default.Edit, "Edit Profile", ProBlue) { showEditDialog = true }
                        HorizontalDivider(color = ProBorder)
                        ProfileMenuRow(Icons.Default.Lock, "Change Email & Password", ProBlue) { showCredentialsDialog = true }
                        HorizontalDivider(color = ProBorder)
                        ProfileMenuRow(Icons.Default.Settings, "Settings", ProBlue) { showSettingsDialog = true }
                        HorizontalDivider(color = ProBorder)
                        ProfileMenuRow(Icons.AutoMirrored.Filled.Logout, "Log Out", ProRed) {
                            viewModel.logout {}
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initialName = state.session.displayName,
            initialSection = state.session.section,
            initialPhotoUri = state.session.activePhotoUri,
            fallbackVariant = AvatarVariant.STUDENT_GIRL,
            sectionLabel = "Section",
            photoPrefix = "avatar_student",
            onDismiss = { showEditDialog = false },
            onSave = { name, sec, photoUri ->
                viewModel.updateProfile(name, sec, photoUri)
                showEditDialog = false
            }
        )
    }

    if (showCredentialsDialog) {
        ChangeCredentialsDialog(
            initialEmail = cloudUser?.email.orEmpty().ifBlank { state.session.emailOrCode },
            onDismiss = { showCredentialsDialog = false },
            onSave = { newEmail, newPass, confirmPass ->
                viewModel.updateAccountCredentials(newEmail, newPass, confirmPass) {
                    showCredentialsDialog = false
                }
            }
        )
    }

    if (showSettingsDialog) {
        var autoSync by remember { mutableStateOf(state.session.autoSyncEnabled) }
        var oneH by remember { mutableStateOf(state.session.oneHourAlertEnabled) }
        var thirtyM by remember { mutableStateOf(state.session.thirtyMinAlertEnabled) }
        var tenM by remember { mutableStateOf(state.session.tenMinAlertEnabled) }
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Settings & Cloud Sync", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    SettingSwitchRow("Auto Cloud Sync", autoSync) { autoSync = it }
                    SettingSwitchRow("1 Hour Deadline Alert", oneH) { oneH = it }
                    SettingSwitchRow("30 Minute Deadline Alert", thirtyM) { thirtyM = it }
                    SettingSwitchRow("10 Minute Final Alert", tenM) { tenM = it }
                    HorizontalDivider(color = ProBorder)
                    if (cloudUser == null) {
                        GoogleSignInButton(
                            label = "Sign in with Google (Cloud Sync)",
                            onAuthSuccess = { name, email -> viewModel.onGoogleAuthenticated(UserRole.STUDENT, name, email) },
                            onAuthError = {}
                        )
                    } else {
                        Button(
                            onClick = { viewModel.syncNow() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (state.isSyncing) "Syncing..." else "Sync Now", fontWeight = FontWeight.Black)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateReminderSettings(autoSync, oneH, thirtyM, tenM)
                    showSettingsDialog = false
                }) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showSettingsDialog = false }) { Text("Close") } }
        )
    }
}
