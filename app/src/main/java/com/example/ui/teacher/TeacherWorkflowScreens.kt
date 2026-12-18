package com.example.ui.teacher

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.isTaskDelayed
import com.example.data.local.TaskSubmissionEntity
import com.example.ui.ProTrackUiState
import com.example.ui.ProTrackViewModel
import com.example.ui.auth.GoogleSignInButton
import com.example.ui.auth.signOutGoogle
import com.example.ui.components.AvatarVariant
import com.example.ui.components.BoldProgressRing
import com.example.ui.components.CartoonAvatar
import com.example.ui.components.ChangeCredentialsDialog
import com.example.ui.components.EditProfileDialog
import com.example.ui.components.EvidencePreviewImage
import com.example.ui.components.ProfileAvatarView
import com.example.ui.components.ProTrackTopBar
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.components.SectionCard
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
import kotlin.math.roundToInt

// 15. View Submissions
@Composable
fun ViewSubmissionsScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var viewingSubmission by remember { mutableStateOf<TaskSubmissionEntity?>(null) }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "View Submissions",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(state.submissions, key = { it.id }) { sub ->
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CartoonAvatar(
                                    variant = if (sub.studentName.contains("Mara", true) || sub.studentName.contains("Ana", true)) {
                                        AvatarVariant.STUDENT_GIRL
                                    } else {
                                        AvatarVariant.STUDENT_BOY
                                    },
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
                                        text = sub.taskTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ProMutedText
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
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
                            }

                            Spacer(Modifier.height(12.dp))
                            EvidencePreviewImage(
                                photoUri = sub.photoUri,
                                contentDescription = sub.taskTitle,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Submitted ${sub.submittedAtText}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ProNavyText,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSubmissionLate(sub.submittedAtText)) {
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
                            if (sub.caption.isNotBlank()) {
                                Text(
                                    text = sub.caption,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ProSlateText
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewingSubmission = sub },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("view_submission_${sub.id}")
                                ) {
                                    Text("View", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                }
                                Button(
                                    onClick = { viewModel.openEvaluateSubmission(sub.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("evaluate_submission_${sub.id}")
                                ) {
                                    Text("Evaluate", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (viewingSubmission != null) {
        val sub = viewingSubmission!!
        AlertDialog(
            onDismissRequest = { viewingSubmission = null },
            title = { Text(sub.taskTitle, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    EvidencePreviewImage(
                        photoUri = sub.photoUri,
                        contentDescription = sub.taskTitle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    )
                    Text("Student: ${sub.studentName} (${sub.section})", fontWeight = FontWeight.Bold)
                    Text("Submitted: ${sub.submittedAtText}", fontWeight = FontWeight.SemiBold)
                    Text(sub.caption)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewingSubmission = null
                    viewModel.openEvaluateSubmission(sub.id)
                }) {
                    Text("Evaluate", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewingSubmission = null }) { Text("Close") }
            }
        )
    }
}

// 16. Evaluation & Rubrics
@Composable
fun EvaluationRubricsScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val submission = state.submissions.firstOrNull { it.id == state.selectedSubmissionId }
        ?: state.submissions.firstOrNull()

    var creativity by remember(submission) { mutableIntStateOf(submission?.creativityScore ?: 25) }
    var presentation by remember(submission) { mutableIntStateOf(submission?.presentationScore ?: 25) }
    var timeliness by remember(submission) { mutableIntStateOf(submission?.timelinessScore ?: 25) }
    var quality by remember(submission) { mutableIntStateOf(submission?.qualityScore ?: 25) }
    var rating by remember(submission) { mutableIntStateOf((submission?.rating ?: 5).coerceIn(1, 5)) }
    var feedbackNote by remember(submission) { mutableStateOf(submission?.feedback?.ifBlank { "Good job! Keep it up!" } ?: "Good job! Keep it up!") }
    val total = creativity + presentation + timeliness + quality
    val isLate = submission?.let { isSubmissionLate(it.submittedAtText) } == true

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Evaluation & Rubrics",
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
                        modifier = Modifier.padding(18.dp)
                    ) {
                        if (submission != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = submission.studentName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText
                                    )
                                    Text(
                                        text = "${submission.taskTitle} • ${submission.submittedAtText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ProMutedText
                                    )
                                }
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
                            HorizontalDivider(color = ProBorder)
                        }

                        Text(
                            text = "Performance Criteria",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ProGreenDark
                        )

                        RubricRow("Creativity (25%)", creativity) { creativity = it }
                        RubricRow("Presentation (25%)", presentation) { presentation = it }
                        RubricRow("Timeliness (25%)", timeliness) { timeliness = it }
                        RubricRow("Overall Quality (25%)", quality) { quality = it }

                        HorizontalDivider(color = ProBorder)
                        Text(
                            text = "Total: $total%",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (star in 1..5) {
                                IconButton(onClick = { rating = star }) {
                                    Icon(
                                        imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Rate $star stars",
                                        tint = ProAmber,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = feedbackNote,
                            onValueChange = { feedbackNote = it },
                            label = { Text("Teacher Feedback", fontWeight = FontWeight.Bold) },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    if (submission != null) {
                                        viewModel.evaluateSubmission(
                                            submission = submission,
                                            creativity = creativity,
                                            presentation = presentation,
                                            timeliness = timeliness,
                                            quality = quality,
                                            approved = true,
                                            feedback = feedbackNote,
                                            rating = rating
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("approve_submission_button")
                            ) {
                                Text("Approve", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            }
                            Button(
                                onClick = {
                                    if (submission != null) {
                                        viewModel.openFeedbackRevision(submission.id)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ProRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reject_submission_button")
                            ) {
                                Text("Reject", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RubricRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = ProNavyText)
            }
            Text("$value%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = ProBlue)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 0f..25f,
            colors = SliderDefaults.colors(thumbColor = ProGreen, activeTrackColor = ProGreen)
        )
    }
}

// 17. Feedback & Revision
@Composable
fun FeedbackRevisionScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val submission = state.submissions.firstOrNull { it.id == state.selectedSubmissionId }
        ?: state.submissions.firstOrNull()
    var comments by remember { mutableStateOf("Good job! Keep it up!") }
    var rating by remember { mutableIntStateOf(5) }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Feedback & Revision",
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
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Comments:",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ProNavyText
                        )
                        OutlinedTextField(
                            value = comments,
                            onValueChange = { comments = it },
                            minLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("feedback_comments_input")
                        )

                        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            for (star in 1..5) {
                                IconButton(onClick = { rating = star }) {
                                    Icon(
                                        imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Star $star",
                                        tint = ProAmber,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (submission != null) {
                                    viewModel.evaluateSubmission(
                                        submission = submission,
                                        creativity = submission.creativityScore,
                                        presentation = submission.presentationScore,
                                        timeliness = submission.timelinessScore,
                                        quality = submission.qualityScore,
                                        approved = false,
                                        feedback = comments,
                                        rating = rating
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_feedback_button")
                        ) {
                            Text("Send Feedback", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

// 18. Progress Monitoring
@Composable
fun ProgressMonitoringScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val completed = state.tasks.count { it.status == TaskStatus.COMPLETED.name }
    val delayed = state.tasks.count { isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) }
    val ongoing = state.tasks.count {
        !isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) &&
            (it.status == TaskStatus.SUBMITTED.name || it.status == TaskStatus.ASSIGNED.name)
    }
    val pending = state.tasks.count {
        !isTaskDelayed(it.status, it.deadlineMillis, state.currentTimeMillis) &&
            (it.status == TaskStatus.PENDING.name || it.status == TaskStatus.NEEDS_REVISION.name)
    }
    val avgPct = if (state.students.isEmpty()) 85 else state.students.map { it.progressPercent }.average().toInt()

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Progress Monitoring",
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
                            .padding(24.dp)
                    ) {
                        BoldProgressRing(percent = avgPct, ringSize = 160.dp, primaryColor = ProGreen)
                        Spacer(Modifier.height(22.dp))
                        LegendRow("Completed", completed, ProGreen)
                        Spacer(Modifier.height(12.dp))
                        LegendRow("Ongoing", ongoing, ProBlue)
                        Spacer(Modifier.height(12.dp))
                        LegendRow("Pending", pending, ProAmber)
                        Spacer(Modifier.height(12.dp))
                        LegendRow("Delayed", delayed, ProRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(label: String, count: Int, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = ProNavyText)
        }
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = ProNavyText)
    }
}

// 19. Generate Report
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateReportScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val context = LocalContext.current
    val reportTypes = listOf("Performance Report", "Submission Summary", "Rubric Score Sheet", "Pending Tasks Report")
    val classOptions = listOf("All Classes") + state.classes.map { it.name }

    var selectedType by remember { mutableStateOf(reportTypes.first()) }
    var selectedClass by remember { mutableStateOf(classOptions.first()) }
    var typeExpanded by remember { mutableStateOf(false) }
    var classExpanded by remember { mutableStateOf(false) }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Generate Report",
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
                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                            OutlinedTextField(
                                value = selectedType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Report Type", fontWeight = FontWeight.ExtraBold) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                                reportTypes.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t, fontWeight = FontWeight.Bold) },
                                        onClick = { selectedType = t; typeExpanded = false }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(expanded = classExpanded, onExpandedChange = { classExpanded = !classExpanded }) {
                            OutlinedTextField(
                                value = selectedClass,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Class", fontWeight = FontWeight.ExtraBold) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                                classOptions.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c, fontWeight = FontWeight.Bold) },
                                        onClick = { selectedClass = c; classExpanded = false }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.generateReport(selectedType, selectedClass) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_report_button")
                        ) {
                            Text("Generate Report", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                        }

                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ProGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Assessment, contentDescription = "Report Preview", tint = ProGreenDark, modifier = Modifier.size(26.dp))
                        }
                    }
                }

                if (state.generatedReportText != null) {
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = "Generated Preview",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = ProBlueDark
                            )
                            Text(
                                text = state.generatedReportText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ProNavyText
                            )
                            OutlinedButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "$selectedType - $selectedClass")
                                        putExtra(Intent.EXTRA_TEXT, state.generatedReportText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Report"))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Export / Share Report", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 20. Teacher Notifications
@Composable
fun TeacherNotificationsScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Notifications",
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
                        modifier = Modifier.fillMaxWidth()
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
                                Text(
                                    text = rem.badgeLabel,
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Spacer(Modifier.width(14.dp))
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

// 21. Teacher Profile
@Composable
fun TeacherProfileScreen(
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
                    title = "Teacher Profile",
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
                            fallbackVariant = AvatarVariant.TEACHER_WOMAN,
                            size = 68.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = state.session.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = ProNavyText
                            )
                            Text(
                                text = "TLE Teacher",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ProMutedText
                            )
                            val activeEmail = state.session.emailOrCode.ifBlank { cloudUser?.email.orEmpty() }
                            if (activeEmail.isNotBlank()) {
                                Text(
                                    text = activeEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ProBlueDark
                                )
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
            fallbackVariant = AvatarVariant.TEACHER_WOMAN,
            sectionLabel = "Advisory Section",
            photoPrefix = "avatar_teacher",
            onDismiss = { showEditDialog = false },
            onSave = { name, sec, photoUri ->
                viewModel.updateProfile(name, sec, photoUri)
                showEditDialog = false
            }
        )
    }

    if (showCredentialsDialog) {
        ChangeCredentialsDialog(
            initialEmail = state.session.emailOrCode.ifBlank { cloudUser?.email.orEmpty() },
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
                            onAuthSuccess = { name, email -> viewModel.onGoogleAuthenticated(UserRole.TEACHER, name, email) },
                            onAuthError = { viewModel.showBanner(it) }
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
                            Text(if (state.isSyncing) "Syncing..." else "Sync Now (${cloudUser.email ?: "Connected"})", fontWeight = FontWeight.Black)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showSettingsDialog = false
                            viewModel.switchRolePreview()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Switch to Student View", fontWeight = FontWeight.Bold)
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

@Composable
fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Black,
            color = if (tint == ProRed) ProRed else ProNavyText,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ProMutedText, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, fontWeight = FontWeight.Bold, color = ProNavyText)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
