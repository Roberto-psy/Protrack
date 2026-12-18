package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ProTrackRepository
import com.example.data.ReminderType
import com.example.data.TaskStatus
import com.example.data.TleArea
import com.example.data.UserRole
import com.example.data.local.AppBackgroundTheme
import com.example.data.local.ClassSectionEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.LocalSession
import com.example.data.local.PerformanceTaskEntity
import com.example.data.local.StudentRecordEntity
import com.example.data.local.TaskReminderEntity
import com.example.data.local.TaskSubmissionEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    // A. Account & Access (1 - 7)
    SPLASH,
    WELCOME,
    ROLE_SELECTION,
    TEACHER_LOGIN,
    STUDENT_REGISTER,
    STUDENT_LOGIN,
    FORGOT_PASSWORD,

    // B. Teacher Interface (8 - 21)
    TEACHER_DASHBOARD,
    MY_CLASSES,
    STUDENT_LIST,
    TEACHER_STUDENT_PROFILE,
    TLE_AREA_SELECTION,
    CREATE_TASK,
    EDIT_DELETE_TASKS,
    VIEW_SUBMISSIONS,
    EVALUATION_RUBRICS,
    FEEDBACK_REVISION,
    PROGRESS_MONITORING,
    GENERATE_REPORT,
    TEACHER_NOTIFICATIONS,
    TEACHER_PROFILE,

    // C. Student Interface (22 - 32)
    STUDENT_DASHBOARD,
    STUDENT_MY_TASKS,
    TASK_DETAILS,
    EVIDENCE_SUBMISSION,
    SUBMISSION_HISTORY,
    TEACHER_FEEDBACK,
    RESUBMIT_TASK,
    COMPLETED_TASKS,
    STUDENT_PROGRESS,
    STUDENT_NOTIFICATIONS,
    STUDENT_PROFILE,

    // D. Teacher-Student Messaging
    MESSAGES_INBOX,
    MESSAGE_CHAT
}

data class ChatPeerTarget(
    val conversationId: String = "teacher_elena__stu_ana",
    val teacherId: String = "teacher_elena",
    val teacherName: String = "Ma'am Elena Cruz",
    val studentId: String = "stu_ana",
    val studentName: String = "Ana Santos",
    val section: String = "Grade 11 - TechPro"
)

data class ProTrackUiState(
    val isOnline: Boolean = false,
    val session: LocalSession = LocalSession(),
    val classes: List<ClassSectionEntity> = emptyList(),
    val students: List<StudentRecordEntity> = emptyList(),
    val tasks: List<PerformanceTaskEntity> = emptyList(),
    val submissions: List<TaskSubmissionEntity> = emptyList(),
    val reminders: List<TaskReminderEntity> = emptyList(),
    val messages: List<DirectMessageEntity> = emptyList(),
    val activeChatTarget: ChatPeerTarget = ChatPeerTarget(),
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val backStack: List<AppScreen> = emptyList(),
    val selectedRoleForAuth: UserRole = UserRole.TEACHER,
    val selectedClassFilter: String? = null,
    val selectedStudentId: String? = null,
    val selectedTleArea: TleArea = TleArea.COOKERY,
    val selectedTaskId: String? = null,
    val editingTaskId: String? = null,
    val selectedSubmissionId: String? = null,
    val activePopupReminder: ReminderType? = null,
    val popupTargetTaskId: String? = null,
    val statusBanner: String? = null,
    val isSyncing: Boolean = false,
    val generatedReportText: String? = null,
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val studentTaskFilter: String = "ALL",
    val teacherTaskFilter: String = "ALL"
)

class ProTrackViewModel(
    private val repository: ProTrackRepository
) : ViewModel() {

    private val _navState = MutableStateFlow(NavSelectionState())
    private val _popupState = MutableStateFlow<Pair<ReminderType?, String?>>(null to null)
    private val _bannerState = MutableStateFlow<String?>(null)
    private val _syncing = MutableStateFlow(false)
    private val _reportText = MutableStateFlow<String?>(null)
    private val clockFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    private data class NavSelectionState(
        val screen: AppScreen = AppScreen.SPLASH,
        val backStack: List<AppScreen> = emptyList(),
        val selectedRoleForAuth: UserRole = UserRole.TEACHER,
        val selectedClassFilter: String? = null,
        val selectedStudentId: String? = null,
        val selectedTleArea: TleArea = TleArea.COOKERY,
        val selectedTaskId: String? = null,
        val editingTaskId: String? = null,
        val selectedSubmissionId: String? = null,
        val activeChatTarget: ChatPeerTarget = ChatPeerTarget(),
        val studentTaskFilter: String = "ALL",
        val teacherTaskFilter: String = "ALL"
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val session = repository.sessionFlow.first()
            if (session.signedInLocally && Firebase.auth.currentUser != null) {
                repository.startRealtimeCloudSync(session.role)
            }
        }
    }

    val uiState: StateFlow<ProTrackUiState> = combine(
        repository.onlineFlow,
        repository.sessionFlow,
        repository.classesFlow,
        repository.studentsFlow,
        repository.tasksFlow,
        repository.submissionsFlow,
        repository.remindersFlow,
        repository.messagesFlow,
        _navState,
        _popupState,
        _bannerState,
        _syncing,
        _reportText,
        clockFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val online = values[0] as Boolean
        val session = values[1] as LocalSession
        @Suppress("UNCHECKED_CAST")
        val classes = values[2] as List<ClassSectionEntity>
        @Suppress("UNCHECKED_CAST")
        val students = values[3] as List<StudentRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val tasks = values[4] as List<PerformanceTaskEntity>
        @Suppress("UNCHECKED_CAST")
        val submissions = values[5] as List<TaskSubmissionEntity>
        @Suppress("UNCHECKED_CAST")
        val reminders = values[6] as List<TaskReminderEntity>
        @Suppress("UNCHECKED_CAST")
        val messages = values[7] as List<DirectMessageEntity>
        val nav = values[8] as NavSelectionState
        @Suppress("UNCHECKED_CAST")
        val popup = values[9] as Pair<ReminderType?, String?>
        val banner = values[10] as String?
        val syncing = values[11] as Boolean
        val report = values[12] as String?
        val nowMillis = values[13] as Long

        ProTrackUiState(
            isOnline = online,
            session = session,
            classes = classes,
            students = students,
            tasks = tasks,
            submissions = submissions,
            reminders = reminders,
            messages = messages,
            activeChatTarget = nav.activeChatTarget,
            currentScreen = nav.screen,
            backStack = nav.backStack,
            selectedRoleForAuth = nav.selectedRoleForAuth,
            selectedClassFilter = nav.selectedClassFilter,
            selectedStudentId = nav.selectedStudentId,
            selectedTleArea = nav.selectedTleArea,
            selectedTaskId = nav.selectedTaskId,
            editingTaskId = nav.editingTaskId,
            selectedSubmissionId = nav.selectedSubmissionId,
            activePopupReminder = popup.first,
            popupTargetTaskId = popup.second,
            statusBanner = banner,
            isSyncing = syncing,
            generatedReportText = report,
            currentTimeMillis = nowMillis,
            studentTaskFilter = nav.studentTaskFilter,
            teacherTaskFilter = nav.teacherTaskFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ProTrackUiState()
    )

    fun navigateTo(screen: AppScreen, resetStack: Boolean = false) {
        _navState.value = if (resetStack) {
            _navState.value.copy(screen = screen, backStack = emptyList())
        } else {
            val current = _navState.value.screen
            if (current == screen) _navState.value
            else _navState.value.copy(
                screen = screen,
                backStack = _navState.value.backStack + current
            )
        }
    }

    fun navigateBack(): Boolean {
        val stack = _navState.value.backStack
        if (stack.isNotEmpty()) {
            val previous = stack.last()
            _navState.value = _navState.value.copy(
                screen = previous,
                backStack = stack.dropLast(1)
            )
            return true
        }
        return when (_navState.value.screen) {
            AppScreen.SPLASH, AppScreen.WELCOME, AppScreen.TEACHER_DASHBOARD, AppScreen.STUDENT_DASHBOARD -> false
            AppScreen.ROLE_SELECTION, AppScreen.TEACHER_LOGIN, AppScreen.STUDENT_REGISTER, AppScreen.STUDENT_LOGIN, AppScreen.FORGOT_PASSWORD -> {
                navigateTo(AppScreen.WELCOME, resetStack = true)
                true
            }
            else -> {
                val home = if (uiState.value.session.role == UserRole.TEACHER) {
                    AppScreen.TEACHER_DASHBOARD
                } else {
                    AppScreen.STUDENT_DASHBOARD
                }
                navigateTo(home, resetStack = true)
                true
            }
        }
    }

    fun startRealtimeSyncIfReady() {
        val session = uiState.value.session
        if (session.signedInLocally && Firebase.auth.currentUser != null) {
            repository.startRealtimeCloudSync(session.role)
        }
    }

    fun showBanner(message: String) {
        _bannerState.value = message
    }

    fun finishSplashIfNeeded() {
        if (_navState.value.screen != AppScreen.SPLASH) return
        viewModelScope.launch {
            val session = repository.sessionFlow.first()
            if (session.signedInLocally) {
                if (Firebase.auth.currentUser != null) {
                    repository.startRealtimeCloudSync(session.role)
                }
                val home = if (session.role == UserRole.TEACHER) AppScreen.TEACHER_DASHBOARD else AppScreen.STUDENT_DASHBOARD
                navigateTo(home, resetStack = true)
            } else {
                navigateTo(AppScreen.WELCOME, resetStack = true)
            }
        }
    }

    fun chooseRole(role: UserRole) {
        _navState.value = _navState.value.copy(selectedRoleForAuth = role)
        if (role == UserRole.TEACHER) {
            navigateTo(AppScreen.TEACHER_LOGIN)
        } else {
            navigateTo(AppScreen.STUDENT_LOGIN)
        }
    }

    fun loginLocal(role: UserRole, identifier: String, password: String) {
        viewModelScope.launch {
            val result = repository.loginLocal(role, identifier, password)
            result.onSuccess { acc ->
                val home = if (role == UserRole.TEACHER) AppScreen.TEACHER_DASHBOARD else AppScreen.STUDENT_DASHBOARD
                _bannerState.value = "Welcome back, ${acc.fullName}!"
                navigateTo(home, resetStack = true)
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Login failed."
            }
        }
    }

    fun registerStudentWithGmail(
        fullName: String,
        section: String,
        studentId: String,
        gmailEmail: String
    ) {
        viewModelScope.launch {
            _syncing.value = true
            val result = repository.registerStudentWithGmail(fullName, section, studentId, gmailEmail)
            _syncing.value = false
            result.onSuccess { stu ->
                _bannerState.value = "Registered ${stu.fullName} with Gmail & synced online!"
                navigateTo(AppScreen.STUDENT_DASHBOARD, resetStack = true)
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Registration failed."
            }
        }
    }

    fun sendPasswordReset(identifier: String) {
        viewModelScope.launch {
            val result = repository.resetLocalPassword(identifier)
            result.onSuccess { msg ->
                _bannerState.value = msg
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Unable to reset password."
            }
        }
    }

    fun onGoogleAuthenticated(
        role: UserRole,
        displayName: String,
        email: String,
        navigateHome: Boolean = true
    ) {
        viewModelScope.launch {
            _syncing.value = true
            val result = repository.onGoogleSignedIn(role, displayName, email)
            _syncing.value = false
            result.onSuccess {
                _bannerState.value = "Synced with cloud!"
                if (navigateHome) {
                    val home = if (role == UserRole.TEACHER) AppScreen.TEACHER_DASHBOARD else AppScreen.STUDENT_DASHBOARD
                    navigateTo(home, resetStack = true)
                }
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Unauthorized Gmail account."
            }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _syncing.value = true
            val session = uiState.value.session
            val result = repository.syncAllToAndFromCloud(session.role, session.displayName, session.emailOrCode)
            _syncing.value = false
            _bannerState.value = result.getOrElse { it.message ?: "Saved locally in Offline Mode." }
        }
    }

    fun logout(clearGoogle: () -> Unit) {
        viewModelScope.launch {
            clearGoogle()
            repository.logoutLocal()
            navigateTo(AppScreen.WELCOME, resetStack = true)
            _bannerState.value = "Signed out."
        }
    }

    fun updateAccountCredentials(
        newEmail: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (newPassword != confirmPassword) {
            _bannerState.value = "Passwords do not match."
            return
        }
        val role = uiState.value.session.role
        viewModelScope.launch {
            val result = repository.updateAccountCredentials(role, newEmail, newPassword)
            result.onSuccess { msg ->
                _bannerState.value = msg
                onSuccess()
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Unable to update credentials."
            }
        }
    }

    fun switchRolePreview() {
        if (uiState.value.session.role != UserRole.TEACHER) return
        viewModelScope.launch {
            val nextRole = repository.switchRolePreview()
            navigateTo(
                if (nextRole == UserRole.TEACHER) AppScreen.TEACHER_DASHBOARD else AppScreen.STUDENT_DASHBOARD,
                resetStack = true
            )
        }
    }

    fun openClassStudents(className: String?) {
        _navState.value = _navState.value.copy(selectedClassFilter = className)
        navigateTo(AppScreen.STUDENT_LIST)
    }

    fun openStudentProfile(studentId: String) {
        _navState.value = _navState.value.copy(selectedStudentId = studentId)
        navigateTo(AppScreen.TEACHER_STUDENT_PROFILE)
    }

    fun selectTleAndCreateTask(area: TleArea) {
        _navState.value = _navState.value.copy(selectedTleArea = area, editingTaskId = null)
        navigateTo(AppScreen.CREATE_TASK)
    }

    fun openEditTask(taskId: String) {
        _navState.value = _navState.value.copy(editingTaskId = taskId)
        navigateTo(AppScreen.CREATE_TASK)
    }

    fun saveTask(
        tleArea: String,
        title: String,
        instructions: String,
        section: String,
        deadlineText: String,
        endTimeText: String = ""
    ) {
        viewModelScope.launch {
            val editId = _navState.value.editingTaskId
            val existingStatus = uiState.value.tasks.firstOrNull { it.id == editId }?.status
                ?.let { TaskStatus.fromRaw(it) } ?: TaskStatus.ASSIGNED
            val result = repository.createOrUpdateTask(
                existingId = editId,
                tleArea = tleArea,
                title = title,
                instructions = instructions,
                section = section,
                deadlineText = deadlineText,
                endTimeText = endTimeText,
                status = existingStatus
            )
            result.onSuccess {
                _navState.value = _navState.value.copy(editingTaskId = null)
                _bannerState.value = if (editId == null) "Task assigned successfully!" else "Task updated!"
                navigateBack()
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Failed to save task."
            }
        }
    }

    fun setTeacherTaskFilter(filter: String) {
        _navState.value = _navState.value.copy(teacherTaskFilter = filter)
    }

    fun openTeacherTasks(filter: String = "ALL") {
        _navState.value = _navState.value.copy(teacherTaskFilter = filter)
        navigateTo(AppScreen.EDIT_DELETE_TASKS)
    }

    fun setStudentTaskFilter(filter: String) {
        _navState.value = _navState.value.copy(studentTaskFilter = filter)
    }

    fun openStudentTasks(filter: String = "ALL") {
        _navState.value = _navState.value.copy(studentTaskFilter = filter)
        navigateTo(AppScreen.STUDENT_MY_TASKS)
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            _bannerState.value = "Task deleted."
        }
    }

    fun addClassSection(name: String, tleFocus: String) {
        viewModelScope.launch {
            repository.addClassSection(name, tleFocus)
            _bannerState.value = "Class $name added!"
        }
    }

    fun openTaskDetails(taskId: String) {
        _navState.value = _navState.value.copy(selectedTaskId = taskId)
        navigateTo(AppScreen.TASK_DETAILS)
    }

    fun openEvidenceSubmission(taskId: String) {
        _navState.value = _navState.value.copy(selectedTaskId = taskId)
        navigateTo(AppScreen.EVIDENCE_SUBMISSION)
    }

    fun submitEvidence(task: PerformanceTaskEntity, caption: String, photoUri: String, existingSubmissionId: String? = null) {
        viewModelScope.launch {
            val session = uiState.value.session
            val result = repository.submitEvidence(
                existingSubmissionId = existingSubmissionId,
                task = task,
                studentName = session.displayName,
                section = session.section,
                caption = caption,
                photoUri = photoUri
            )
            result.onSuccess { sub ->
                val late = com.example.data.isSubmissionLate(sub.submittedAtText)
                _bannerState.value = when {
                    late && existingSubmissionId == null -> "Submitted as Late Submission!"
                    late -> "Resubmitted as Late Submission!"
                    existingSubmissionId == null -> "Evidence submitted!"
                    else -> "Task resubmitted!"
                }
                navigateTo(AppScreen.SUBMISSION_HISTORY)
            }.onFailure { err ->
                _bannerState.value = err.message ?: "Submission failed."
            }
        }
    }

    fun openEvaluateSubmission(submissionId: String) {
        _navState.value = _navState.value.copy(selectedSubmissionId = submissionId)
        navigateTo(AppScreen.EVALUATION_RUBRICS)
    }

    fun openFeedbackRevision(submissionId: String) {
        _navState.value = _navState.value.copy(selectedSubmissionId = submissionId)
        navigateTo(AppScreen.FEEDBACK_REVISION)
    }

    fun openStudentTeacherFeedback(submissionId: String) {
        _navState.value = _navState.value.copy(selectedSubmissionId = submissionId)
        navigateTo(AppScreen.TEACHER_FEEDBACK)
    }

    fun openResubmitTask(submissionId: String, taskId: String) {
        _navState.value = _navState.value.copy(
            selectedSubmissionId = submissionId,
            selectedTaskId = taskId
        )
        navigateTo(AppScreen.RESUBMIT_TASK)
    }

    fun evaluateSubmission(
        submission: TaskSubmissionEntity,
        creativity: Int,
        presentation: Int,
        timeliness: Int,
        quality: Int,
        approved: Boolean,
        feedback: String,
        rating: Int
    ) {
        viewModelScope.launch {
            repository.evaluateSubmission(
                submission = submission,
                creativity = creativity,
                presentation = presentation,
                timeliness = timeliness,
                quality = quality,
                approved = approved,
                feedback = feedback,
                rating = rating
            )
            _bannerState.value = if (approved) "Submission approved!" else "Feedback & revision sent!"
            navigateTo(AppScreen.TEACHER_DASHBOARD, resetStack = true)
        }
    }

    fun generateReport(reportType: String, sectionFilter: String) {
        val state = uiState.value
        val filteredTasks = if (sectionFilter == "All Classes") state.tasks else state.tasks.filter { it.section == sectionFilter }
        val filteredSubs = if (sectionFilter == "All Classes") state.submissions else state.submissions.filter { it.section == sectionFilter }
        val completed = filteredTasks.count { it.status == TaskStatus.COMPLETED.name }
        val pending = filteredTasks.count { it.status != TaskStatus.COMPLETED.name }
        val avgScore = if (filteredSubs.isEmpty()) 0 else filteredSubs.map { it.totalScore }.average().toInt()
        val builder = StringBuilder().apply {
            appendLine("PRO-TRACK • $reportType")
            appendLine("Class: $sectionFilter")
            appendLine("Total Tasks: ${filteredTasks.size} (Completed: $completed, Pending: $pending)")
            appendLine("Total Submissions: ${filteredSubs.size} | Average Rubric Score: $avgScore%")
            appendLine("--- Task Breakdown ---")
            filteredTasks.forEach { t ->
                appendLine("• [${t.tleArea}] ${t.title} — ${TaskStatus.fromRaw(t.status).label} (Due ${t.deadlineText})")
            }
            if (filteredSubs.isNotEmpty()) {
                appendLine("--- Evaluations ---")
                filteredSubs.forEach { s ->
                    appendLine("• ${s.studentName}: ${s.taskTitle} (${s.totalScore}%, ${s.status})")
                }
            }
        }
        _reportText.value = builder.toString()
        _bannerState.value = "Report generated!"
    }

    fun updateProfile(name: String, section: String, photoUri: String? = null) {
        val role = uiState.value.session.role
        viewModelScope.launch {
            repository.updateProfile(role, name, section, photoUri)
            _bannerState.value = "Profile updated!"
        }
    }

    fun updateReminderSettings(autoSync: Boolean, oneHour: Boolean, thirtyMin: Boolean, tenMin: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(autoSync, oneHour, thirtyMin, tenMin)
            _bannerState.value = "Settings saved!"
        }
    }

    fun setBackgroundTheme(theme: AppBackgroundTheme) {
        viewModelScope.launch {
            repository.updateBackgroundTheme(theme)
            _bannerState.value = "Background theme: ${theme.displayName}"
        }
    }

    fun showPopupReminder(type: ReminderType, taskId: String? = null) {
        val targetId = taskId ?: uiState.value.tasks.firstOrNull()?.id
        _popupState.value = type to targetId
    }

    fun dismissPopupReminder() {
        _popupState.value = null to null
    }

    fun onPopupViewTask() {
        val targetTaskId = _popupState.value.second ?: uiState.value.tasks.firstOrNull()?.id
        _popupState.value = null to null
        if (uiState.value.session.role == UserRole.TEACHER) {
            navigateTo(AppScreen.VIEW_SUBMISSIONS)
        } else if (targetTaskId != null) {
            openTaskDetails(targetTaskId)
        } else {
            navigateTo(AppScreen.STUDENT_MY_TASKS)
        }
    }

    fun acknowledgeReminder(reminder: TaskReminderEntity) {
        viewModelScope.launch {
            repository.acknowledgeReminder(reminder)
        }
        val type = ReminderType.fromRaw(reminder.reminderType)
        if (type != ReminderType.FEEDBACK) {
            showPopupReminder(type, reminder.taskId)
        } else {
            val uid = Firebase.auth.currentUser?.uid.orEmpty()
            val name = uiState.value.session.displayName
            val matchingSub = uiState.value.submissions.firstOrNull {
                it.taskId == reminder.taskId &&
                    ((uid.isNotBlank() && it.studentUid == uid) || it.studentName.equals(name, ignoreCase = true))
            } ?: uiState.value.submissions.firstOrNull { it.taskId == reminder.taskId }
            if (matchingSub != null) {
                openStudentTeacherFeedback(matchingSub.id)
            }
        }
    }

    fun openMessagesInbox() {
        navigateTo(AppScreen.MESSAGES_INBOX)
    }

    fun openChatConversation(
        teacherId: String,
        teacherName: String,
        studentId: String,
        studentName: String,
        section: String
    ) {
        val conversationId = "${teacherId}__${studentId}"
        _navState.value = _navState.value.copy(
            activeChatTarget = ChatPeerTarget(
                conversationId = conversationId,
                teacherId = teacherId,
                teacherName = teacherName,
                studentId = studentId,
                studentName = studentName,
                section = section
            )
        )
        navigateTo(AppScreen.MESSAGE_CHAT)
        viewModelScope.launch {
            repository.markConversationRead(conversationId, uiState.value.session.role)
        }
    }

    fun sendChatMessage(messageText: String) {
        val session = uiState.value.session
        val target = uiState.value.activeChatTarget
        viewModelScope.launch {
            val result = repository.sendDirectMessage(
                teacherId = target.teacherId,
                teacherName = target.teacherName,
                studentId = target.studentId,
                studentName = target.studentName,
                section = target.section,
                senderRole = session.role,
                senderName = session.displayName,
                messageText = messageText
            )
            result.onFailure { err ->
                _bannerState.value = err.message ?: "Unable to send message."
            }
        }
    }

    fun clearBanner() {
        _bannerState.value = null
    }
}
