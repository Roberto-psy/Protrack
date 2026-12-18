package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ProTrackRepository
import com.example.ui.AppScreen
import com.example.ui.MessageChatScreen
import com.example.ui.MessagesInboxScreen
import com.example.ui.ProTrackViewModel
import com.example.ui.auth.ForgotPasswordScreen
import com.example.ui.auth.RoleSelectionScreen
import com.example.ui.auth.SplashScreen
import com.example.ui.auth.StudentLoginScreen
import com.example.ui.auth.StudentRegisterScreen
import com.example.ui.auth.TeacherLoginScreen
import com.example.ui.auth.WelcomeScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.rememberCloudRefreshAction
import com.example.ui.components.LocalAppBackgroundTheme
import com.example.ui.components.LocalProTrackIsSyncing
import com.example.ui.components.LocalProTrackRefreshHandler
import com.example.ui.components.PopupNotificationDialog
import com.example.ui.student.CompletedTasksScreen
import com.example.ui.student.EvidenceSubmissionScreen
import com.example.ui.student.ResubmitTaskScreen
import com.example.ui.student.StudentDashboardScreen
import com.example.ui.student.StudentMyTasksScreen
import com.example.ui.student.StudentNotificationsScreen
import com.example.ui.student.StudentProfileScreen
import com.example.ui.student.StudentProgressScreen
import com.example.ui.student.SubmissionHistoryScreen
import com.example.ui.student.TaskDetailsScreen
import com.example.ui.student.TeacherFeedbackStudentScreen
import com.example.ui.teacher.CreateTaskScreen
import com.example.ui.teacher.EditDeleteTasksScreen
import com.example.ui.teacher.EvaluationRubricsScreen
import com.example.ui.teacher.FeedbackRevisionScreen
import com.example.ui.teacher.GenerateReportScreen
import com.example.ui.teacher.MyClassesScreen
import com.example.ui.teacher.ProgressMonitoringScreen
import com.example.ui.teacher.StudentListScreen
import com.example.ui.teacher.StudentProfileTeacherScreen
import com.example.ui.teacher.TeacherDashboardScreen
import com.example.ui.teacher.TeacherNotificationsScreen
import com.example.ui.teacher.TeacherProfileScreen
import com.example.ui.teacher.TleAreaSelectionScreen
import com.example.ui.teacher.ViewSubmissionsScreen
import com.example.ui.theme.ProTrackTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProTrackTheme {
                ProTrackRootApp()
            }
        }
    }
}

@Composable
fun ProTrackRootApp() {
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { _, _ -> },
            onUnauthenticated = {},
            scope = scope
        )
    }

    var splashCompleted by remember { mutableStateOf(false) }
    var previousUid by remember { mutableStateOf(firebaseUser?.uid) }
    var pendingCloudSyncBanner by remember { mutableStateOf(false) }

    LaunchedEffect(firebaseUser?.uid) {
        val currentUid = firebaseUser?.uid
        if (currentUid == null) {
            pendingCloudSyncBanner = false
        } else if (splashCompleted && previousUid == null) {
            pendingCloudSyncBanner = true
        }
        previousUid = currentUid
    }

    val sessionKey = firebaseUser?.uid ?: "offline_local_user"
    key(sessionKey) {
        val viewModel: ProTrackViewModel = viewModel(
            key = sessionKey,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    ProTrackViewModel(ProTrackRepository(app))
                }
            }
        )
        ProTrackAppHost(
            viewModel = viewModel,
            skipSplash = splashCompleted,
            onSplashDone = { splashCompleted = true },
            pendingCloudSyncBanner = pendingCloudSyncBanner,
            onCloudSyncBannerShown = { pendingCloudSyncBanner = false }
        )
    }
}

@Composable
private fun ProTrackAppHost(
    viewModel: ProTrackViewModel,
    skipSplash: Boolean,
    onSplashDone: () -> Unit,
    pendingCloudSyncBanner: Boolean,
    onCloudSyncBannerShown: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshAction = rememberCloudRefreshAction(role = state.session.role, viewModel = viewModel)

    LaunchedEffect(state.session.signedInLocally, state.session.role) {
        viewModel.startRealtimeSyncIfReady()
    }

    LaunchedEffect(pendingCloudSyncBanner, state.session.signedInLocally) {
        if (pendingCloudSyncBanner && state.session.signedInLocally) {
            viewModel.showBanner("Synced with cloud!")
            onCloudSyncBannerShown()
        }
    }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    CompositionLocalProvider(
        LocalAppBackgroundTheme provides state.session.backgroundTheme,
        LocalProTrackRefreshHandler provides refreshAction,
        LocalProTrackIsSyncing provides state.isSyncing
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val unused = innerPadding
                    when (state.currentScreen) {
                        // A. Account & Access (1-7)
                        AppScreen.SPLASH -> SplashScreen(
                            skipDelay = skipSplash,
                            onDone = {
                                onSplashDone()
                                viewModel.finishSplashIfNeeded()
                            }
                        )
                        AppScreen.WELCOME -> WelcomeScreen(state, viewModel)
                        AppScreen.ROLE_SELECTION -> RoleSelectionScreen(viewModel)
                        AppScreen.TEACHER_LOGIN -> TeacherLoginScreen(state, viewModel)
                        AppScreen.STUDENT_REGISTER -> StudentRegisterScreen(state, viewModel)
                        AppScreen.STUDENT_LOGIN -> StudentLoginScreen(state, viewModel)
                        AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(viewModel)

                        // B. Teacher Interface (8-21)
                        AppScreen.TEACHER_DASHBOARD -> TeacherDashboardScreen(state, viewModel)
                        AppScreen.MY_CLASSES -> MyClassesScreen(state, viewModel)
                        AppScreen.STUDENT_LIST -> StudentListScreen(state, viewModel)
                        AppScreen.TEACHER_STUDENT_PROFILE -> StudentProfileTeacherScreen(state, viewModel)
                        AppScreen.TLE_AREA_SELECTION -> TleAreaSelectionScreen(state, viewModel)
                        AppScreen.CREATE_TASK -> CreateTaskScreen(state, viewModel)
                        AppScreen.EDIT_DELETE_TASKS -> EditDeleteTasksScreen(state, viewModel)
                        AppScreen.VIEW_SUBMISSIONS -> ViewSubmissionsScreen(state, viewModel)
                        AppScreen.EVALUATION_RUBRICS -> EvaluationRubricsScreen(state, viewModel)
                        AppScreen.FEEDBACK_REVISION -> FeedbackRevisionScreen(state, viewModel)
                        AppScreen.PROGRESS_MONITORING -> ProgressMonitoringScreen(state, viewModel)
                        AppScreen.GENERATE_REPORT -> GenerateReportScreen(state, viewModel)
                        AppScreen.TEACHER_NOTIFICATIONS -> TeacherNotificationsScreen(state, viewModel)
                        AppScreen.TEACHER_PROFILE -> TeacherProfileScreen(state, viewModel)

                        // C. Student Interface (22-32)
                        AppScreen.STUDENT_DASHBOARD -> StudentDashboardScreen(state, viewModel)
                        AppScreen.STUDENT_MY_TASKS -> StudentMyTasksScreen(state, viewModel)
                        AppScreen.TASK_DETAILS -> TaskDetailsScreen(state, viewModel)
                        AppScreen.EVIDENCE_SUBMISSION -> EvidenceSubmissionScreen(state, viewModel)
                        AppScreen.SUBMISSION_HISTORY -> SubmissionHistoryScreen(state, viewModel)
                        AppScreen.TEACHER_FEEDBACK -> TeacherFeedbackStudentScreen(state, viewModel)
                        AppScreen.RESUBMIT_TASK -> ResubmitTaskScreen(state, viewModel)
                        AppScreen.COMPLETED_TASKS -> CompletedTasksScreen(state, viewModel)
                        AppScreen.STUDENT_PROGRESS -> StudentProgressScreen(state, viewModel)
                        AppScreen.STUDENT_NOTIFICATIONS -> StudentNotificationsScreen(state, viewModel)
                        AppScreen.STUDENT_PROFILE -> StudentProfileScreen(state, viewModel)

                        // D. Teacher-Student Messaging
                        AppScreen.MESSAGES_INBOX -> MessagesInboxScreen(state, viewModel)
                        AppScreen.MESSAGE_CHAT -> MessageChatScreen(state, viewModel)
                    }
                }
            }

            // D. Pop-up Notification System (33-35)
            state.activePopupReminder?.let { reminderType ->
                PopupNotificationDialog(
                    type = reminderType,
                    onViewTask = { viewModel.onPopupViewTask() },
                    onLater = { viewModel.dismissPopupReminder() }
                )
            }
        }
    }
}
