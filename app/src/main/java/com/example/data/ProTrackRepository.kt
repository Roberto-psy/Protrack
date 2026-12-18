package com.example.data

import android.content.Context
import com.example.data.local.AppBackgroundTheme
import com.example.data.local.ClassSectionEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.LocalAccountEntity
import com.example.data.local.LocalSession
import com.example.data.local.PerformanceTaskEntity
import com.example.data.local.ProTrackDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.StudentRecordEntity
import com.example.data.local.TaskReminderEntity
import com.example.data.local.TaskSubmissionEntity
import com.example.data.remote.CloudSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ProTrackRepository(
    context: Context
) {
    private val appContext = context.applicationContext
    private val db = ProTrackDatabase.getInstance(appContext)
    private val dao = db.dao()
    private val prefs = SessionPreferences(appContext)
    private val cloud = CloudSyncRepository(appContext)
    private val networkMonitor = NetworkMonitor(appContext)

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var realtimeSyncJob: Job? = null
    private var activeSyncKey: String? = null

    val onlineFlow: Flow<Boolean> = networkMonitor.onlineFlow
    val sessionFlow: Flow<LocalSession> = prefs.sessionFlow
    val classesFlow: Flow<List<ClassSectionEntity>> = dao.observeClasses()
    val studentsFlow: Flow<List<StudentRecordEntity>> = dao.observeStudents()
    val tasksFlow: Flow<List<PerformanceTaskEntity>> = dao.observeTasks()
    val submissionsFlow: Flow<List<TaskSubmissionEntity>> = dao.observeSubmissions()
    val remindersFlow: Flow<List<TaskReminderEntity>> = dao.observeReminders()
    val messagesFlow: Flow<List<DirectMessageEntity>> = dao.observeMessages()

    suspend fun ensureSeeded() {
        ProTrackDatabase.seedIfEmpty(dao)
    }

    fun startRealtimeCloudSync(role: UserRole) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val desiredKey = "${uid}_${role.name}"
        if (activeSyncKey == desiredKey && realtimeSyncJob?.isActive == true) return

        realtimeSyncJob?.cancel()
        activeSyncKey = desiredKey
        realtimeSyncJob = syncScope.launch {
            launch {
                cloud.observeWorkspaceClasses(uid)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            dao.upsertClasses(list.map {
                                ClassSectionEntity(it.id, it.name, it.tleFocus, it.studentCount.toInt(), synced = true)
                            })
                        }
                    }
            }
            launch {
                cloud.observeWorkspaceStudents(uid)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            dao.upsertStudents(list.map {
                                StudentRecordEntity(
                                    id = it.id,
                                    fullName = it.fullName,
                                    section = it.section,
                                    studentCode = it.studentCode,
                                    progressPercent = it.progressPercent.toInt(),
                                    completedCount = it.completedCount.toInt(),
                                    totalTasksCount = it.totalTasksCount.toInt(),
                                    synced = true,
                                    firebaseUid = it.userId,
                                    photoUri = it.photoUri
                                )
                            })
                        }
                    }
            }
            launch {
                cloud.observeWorkspaceTasks(uid)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        val cloudIds = list.map { it.id }.toSet()
                        if (list.isNotEmpty()) {
                            dao.upsertTasks(list.map {
                                PerformanceTaskEntity(
                                    id = it.id,
                                    tleArea = it.tleArea,
                                    title = it.title,
                                    instructions = it.instructions,
                                    section = it.section,
                                    deadlineText = it.deadlineText,
                                    deadlineMillis = it.deadlineMillis,
                                    status = it.status,
                                    synced = true
                                )
                            })
                            val localSyncedTasks = dao.getAllTasksSync()
                            localSyncedTasks.forEach { local ->
                                if (local.synced && local.id !in cloudIds && !local.id.startsWith("task_healthy") &&
                                    local.id != "task_baking_pastry" && local.id != "task_poster_layout" && local.id != "task_table_setting"
                                ) {
                                    dao.deleteTaskById(local.id)
                                }
                            }
                        }
                    }
            }
            launch {
                cloud.observeWorkspaceSubmissions(uid, role)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            dao.upsertSubmissions(list.map {
                                TaskSubmissionEntity(
                                    id = it.id,
                                    taskId = it.taskId,
                                    taskTitle = it.taskTitle,
                                    studentName = it.studentName,
                                    section = it.section,
                                    caption = it.caption,
                                    photoUri = it.photoUri,
                                    submittedAtText = it.submittedAtText,
                                    status = it.status,
                                    creativityScore = it.creativityScore.toInt(),
                                    presentationScore = it.presentationScore.toInt(),
                                    timelinessScore = it.timelinessScore.toInt(),
                                    qualityScore = it.qualityScore.toInt(),
                                    totalScore = it.totalScore.toInt(),
                                    feedback = it.feedback,
                                    rating = it.rating.toInt(),
                                    synced = true,
                                    studentUid = it.studentUid
                                )
                            })
                        }
                    }
            }
            launch {
                cloud.observeWorkspaceNotifications(uid)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            dao.upsertReminders(list.map {
                                TaskReminderEntity(
                                    id = it.id,
                                    taskId = it.taskId,
                                    title = it.title,
                                    message = it.message,
                                    badgeLabel = it.badgeLabel,
                                    reminderType = it.reminderType,
                                    acknowledged = it.acknowledged,
                                    synced = true
                                )
                            })
                        }
                    }
            }
            launch {
                cloud.observeWorkspaceMessages(uid, role)
                    .catch { e -> if (e is CancellationException) throw e }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            dao.upsertMessages(list.map {
                                DirectMessageEntity(
                                    id = it.id,
                                    conversationId = it.conversationId,
                                    teacherId = it.teacherId,
                                    teacherName = it.teacherName,
                                    studentId = it.studentId,
                                    studentName = it.studentName,
                                    section = it.section,
                                    senderRole = it.senderRole,
                                    senderName = it.senderName,
                                    messageText = it.messageText,
                                    sentAtMillis = it.sentAtMillis,
                                    sentAtText = it.sentAtText,
                                    readByReceiver = it.readByReceiver,
                                    synced = true,
                                    studentUid = it.studentUid
                                )
                            })
                        }
                    }
            }
        }
    }

    fun stopRealtimeCloudSync() {
        realtimeSyncJob?.cancel()
        realtimeSyncJob = null
        activeSyncKey = null
    }

    private fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(("protrack_v1:$raw").toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun matchesPassword(storedHash: String, enteredPassword: String): Boolean {
        if (storedHash.isBlank() || storedHash == "gmail_oauth") return false
        return storedHash == hashPassword(enteredPassword) ||
            (storedHash.length < 32 && storedHash == enteredPassword)
    }

    suspend fun loginLocal(role: UserRole, identifier: String, password: String): Result<LocalAccountEntity> {
        ensureSeeded()
        val trimmed = identifier.trim()
        if (trimmed.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your ${if (role == UserRole.TEACHER) "email" else "Student ID or email"} and password."))
        }
        val directMatch = dao.findAccount(trimmed, role.name)
        val existing = if (directMatch == null && role == UserRole.STUDENT) {
            val matchedStu = dao.getAllStudentsSync().firstOrNull {
                it.studentCode.isNotBlank() && it.studentCode.equals(trimmed, ignoreCase = true)
            }
            if (matchedStu != null && matchedStu.firebaseUid.isNotBlank()) {
                dao.getAccountsByRole(UserRole.STUDENT.name).firstOrNull {
                    it.id == "acc_STUDENT_${matchedStu.firebaseUid}" || it.id == "acc_${matchedStu.firebaseUid}"
                }
            } else {
                null
            }
        } else {
            directMatch
        }
        if (existing == null) {
            val msg = if (role == UserRole.TEACHER) {
                "No teacher account found for $trimmed. Log in with Gmail first, then set your Email & Password in Profile."
            } else {
                "No student account found for $trimmed. Please Register with Gmail or Log in with Gmail first."
            }
            return Result.failure(IllegalArgumentException(msg))
        }
        if (existing.passwordHash == "gmail_oauth") {
            return Result.failure(IllegalArgumentException("Please Log in with Gmail, or set a password first in Profile."))
        }
        if (!matchesPassword(existing.passwordHash, password)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Try again or Log in with Gmail."))
        }
        val account = existing

        prefs.saveSession(
            role = UserRole.fromRaw(account.role),
            displayName = account.fullName,
            emailOrCode = account.emailOrCode,
            section = account.section
        )
        val currentAuth = Firebase.auth.currentUser
        if (currentAuth != null) {
            val matchesCurrentFirebaseUser =
                account.id == "acc_${currentAuth.uid}" ||
                    account.id == "acc_${role.name}_${currentAuth.uid}" ||
                    (!currentAuth.email.isNullOrBlank() && account.emailOrCode.equals(currentAuth.email, ignoreCase = true))
            if (matchesCurrentFirebaseUser) {
                startRealtimeCloudSync(UserRole.fromRaw(account.role))
            } else {
                stopRealtimeCloudSync()
                Firebase.auth.signOut()
            }
        }
        return Result.success(account)
    }

    suspend fun registerStudentWithGmail(
        fullName: String,
        section: String,
        studentId: String,
        gmailEmail: String
    ): Result<StudentRecordEntity> {
        ensureSeeded()
        val cleanName = fullName.trim()
        val cleanSection = section.trim().ifBlank { "Grade 11 - TechPro" }
        val cleanCode = studentId.trim()
        if (cleanName.isBlank() || cleanSection.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter Full Name and Section / Grade."))
        }
        val uid = Firebase.auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In did not complete."))
        val loginIdentifier = cleanCode.ifBlank { gmailEmail.trim() }

        val acc = LocalAccountEntity(
            id = "acc_$uid",
            fullName = cleanName,
            emailOrCode = loginIdentifier,
            passwordHash = "gmail_oauth",
            role = UserRole.STUDENT.name,
            section = cleanSection,
            synced = true
        )
        dao.upsertAccount(acc)

        val totalTasks = dao.getAllTasksSync().size
        val studentEntity = StudentRecordEntity(
            id = "stu_$uid",
            fullName = cleanName,
            section = cleanSection,
            studentCode = cleanCode,
            progressPercent = 0,
            completedCount = 0,
            totalTasksCount = totalTasks,
            synced = false,
            firebaseUid = uid
        )
        dao.upsertStudent(studentEntity)

        prefs.saveSession(
            role = UserRole.STUDENT,
            displayName = cleanName,
            emailOrCode = loginIdentifier,
            section = cleanSection
        )

        if (networkMonitor.isCurrentlyOnline()) {
            cloud.upsertProfile(
                UserProfileModel(
                    userId = uid,
                    fullName = cleanName,
                    role = UserRole.STUDENT.name,
                    section = cleanSection,
                    studentNumber = cleanCode,
                    email = gmailEmail
                )
            )
            cloud.upsertWorkspaceMember(
                WorkspaceMemberModel(
                    userId = uid,
                    workspaceId = DEFAULT_WORKSPACE_ID,
                    role = UserRole.STUDENT.name,
                    fullName = cleanName,
                    section = cleanSection,
                    studentCode = cleanCode
                )
            )
            if (trySyncStudent(studentEntity)) {
                dao.upsertStudent(studentEntity.copy(synced = true))
            }
            syncAllToAndFromCloud(UserRole.STUDENT, cleanName, gmailEmail)
        }
        startRealtimeCloudSync(UserRole.STUDENT)
        return Result.success(studentEntity)
    }

    suspend fun resetLocalPassword(identifier: String): Result<String> {
        ensureSeeded()
        val trimmed = identifier.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter your email or Student ID."))
        }
        val account = dao.findAnyAccount(trimmed)
        return if (account != null) {
            val tempCode = (100000 + SecureRandom().nextInt(900000)).toString()
            dao.upsertAccount(account.copy(passwordHash = hashPassword(tempCode)))
            Result.success("Temporary password for ${account.emailOrCode}: $tempCode (change it in Profile after login).")
        } else {
            Result.failure(IllegalArgumentException("Account not found. Please Log in with Gmail first."))
        }
    }

    suspend fun onGoogleSignedIn(role: UserRole, fullName: String, email: String): Result<Unit> {
        ensureSeeded()
        val uid = Firebase.auth.currentUser?.uid
        val online = networkMonitor.isCurrentlyOnline()
        val cleanEmail = email.trim().ifBlank { Firebase.auth.currentUser?.email.orEmpty().trim() }

        var expectedTeacherEmail = DEFAULT_TEACHER_EMAIL
        var shouldSeedTeacherAuthConfig = false

        if (role == UserRole.TEACHER) {
            val localAuthorized = dao.getAccountsByRole(UserRole.TEACHER.name)
                .firstOrNull { it.emailOrCode.contains("@") }
                ?.emailOrCode
                ?.trim()
                ?: DEFAULT_TEACHER_EMAIL
            expectedTeacherEmail = localAuthorized

            if (!uid.isNullOrBlank() && online) {
                val authConfigRes = cloud.fetchTeacherAuthConfig()
                if (authConfigRes.isFailure) {
                    val fsEx = generateSequence(authConfigRes.exceptionOrNull()) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsEx?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                        !cleanEmail.equals(localAuthorized, ignoreCase = true)
                    ) {
                        stopRealtimeCloudSync()
                        Firebase.auth.signOut()
                        return Result.failure(
                            IllegalAccessException(
                                "Unauthorized Gmail: $cleanEmail is not authorized for Teacher access."
                            )
                        )
                    }
                } else {
                    val cfg = authConfigRes.getOrNull()
                    expectedTeacherEmail = cfg?.authorizedEmail?.trim()?.takeIf { it.isNotBlank() }
                        ?: localAuthorized
                    if (!cleanEmail.equals(expectedTeacherEmail, ignoreCase = true)) {
                        stopRealtimeCloudSync()
                        Firebase.auth.signOut()
                        return Result.failure(
                            IllegalAccessException(
                                "Unauthorized Gmail: Only $expectedTeacherEmail can access Teacher."
                            )
                        )
                    }
                    if (cfg == null) {
                        shouldSeedTeacherAuthConfig = true
                    }
                }
            } else {
                if (!cleanEmail.equals(localAuthorized, ignoreCase = true)) {
                    stopRealtimeCloudSync()
                    Firebase.auth.signOut()
                    return Result.failure(
                        IllegalAccessException(
                            "Unauthorized Gmail: Only $localAuthorized can access Teacher."
                        )
                    )
                }
            }
        }

        val emailNameFallback = cleanEmail.substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
        var resolvedName = fullName.ifBlank {
            if (role == UserRole.TEACHER) "Ma'am Elena Cruz" else emailNameFallback.ifBlank { "Student" }
        }
        var resolvedSection = "Grade 11 - TechPro"
        var resolvedCode = if (role == UserRole.TEACHER) expectedTeacherEmail else cleanEmail
        var resolvedPhoto = ""

        val localAcc = dao.getAccountsByRole(role.name).firstOrNull {
            (!uid.isNullOrBlank() && (it.id == "acc_${role.name}_$uid" || it.id == "acc_$uid")) ||
                (cleanEmail.isNotBlank() && it.emailOrCode.equals(cleanEmail, ignoreCase = true))
        }
        if (localAcc != null && localAcc.emailOrCode.isNotBlank()) {
            if (role == UserRole.STUDENT || localAcc.emailOrCode.equals(expectedTeacherEmail, ignoreCase = true)) {
                resolvedCode = localAcc.emailOrCode
            }
            if (localAcc.fullName.isNotBlank()) resolvedName = localAcc.fullName
            if (localAcc.section.isNotBlank()) resolvedSection = localAcc.section
        }

        if (!uid.isNullOrBlank() && online) {
            val profile = cloud.fetchUserProfile(uid).getOrNull()
            val member = cloud.fetchWorkspaceMember(uid).getOrNull()
            if (profile != null && profile.fullName.isNotBlank()) {
                resolvedName = profile.fullName
            } else if (member != null && member.fullName.isNotBlank()) {
                resolvedName = member.fullName
            }
            if (profile != null && profile.section.isNotBlank()) {
                resolvedSection = profile.section
            } else if (member != null && member.section.isNotBlank()) {
                resolvedSection = member.section
            }
            if (role == UserRole.STUDENT) {
                if (profile != null && profile.studentNumber.isNotBlank()) {
                    resolvedCode = profile.studentNumber
                } else if (member != null && member.studentCode.isNotBlank()) {
                    resolvedCode = member.studentCode
                }
            } else {
                resolvedCode = expectedTeacherEmail
            }
            resolvedPhoto = profile?.photoUri?.takeIf { it.isNotBlank() } ?: member?.photoUri.orEmpty()
        }

        if (role == UserRole.STUDENT && (resolvedCode.contains("@") || resolvedCode.isBlank()) && !uid.isNullOrBlank()) {
            val localStu = dao.getAllStudentsSync().firstOrNull { it.firebaseUid == uid }
            if (localStu != null) {
                resolvedName = localStu.fullName
                resolvedSection = localStu.section
                if (localStu.studentCode.isNotBlank()) {
                    resolvedCode = localStu.studentCode
                }
            }
        }

        if (!uid.isNullOrBlank()) {
            val accountId = "acc_${role.name}_$uid"
            val preservedHash = if (role == UserRole.TEACHER) {
                dao.getAccountsByRole(UserRole.TEACHER.name)
                    .firstOrNull { it.emailOrCode.equals(expectedTeacherEmail, ignoreCase = true) && it.passwordHash != "gmail_oauth" }
                    ?.passwordHash
                    ?: localAcc?.passwordHash
                    ?: "gmail_oauth"
            } else {
                localAcc?.passwordHash ?: "gmail_oauth"
            }
            if (role == UserRole.TEACHER) {
                dao.getAccountsByRole(UserRole.TEACHER.name).forEach { old ->
                    if (old.id != accountId && !old.emailOrCode.equals(expectedTeacherEmail, ignoreCase = true)) {
                        dao.deleteAccountById(old.id)
                    }
                }
            }
            dao.upsertAccount(
                LocalAccountEntity(
                    id = accountId,
                    fullName = resolvedName,
                    emailOrCode = resolvedCode.ifBlank { cleanEmail },
                    passwordHash = preservedHash,
                    role = role.name,
                    section = resolvedSection,
                    synced = true
                )
            )
        }

        prefs.saveSession(
            role = role,
            displayName = resolvedName,
            emailOrCode = resolvedCode.ifBlank { cleanEmail },
            section = resolvedSection
        )
        if (resolvedPhoto.isNotBlank()) {
            prefs.updateProfile(role, resolvedName, resolvedSection, resolvedPhoto)
        }

        if (!uid.isNullOrBlank() && online) {
            if (role == UserRole.TEACHER && shouldSeedTeacherAuthConfig) {
                cloud.upsertTeacherAuthConfig(expectedTeacherEmail.lowercase(Locale.US))
            }
            cloud.upsertProfile(
                UserProfileModel(
                    userId = uid,
                    fullName = resolvedName,
                    role = role.name,
                    section = resolvedSection,
                    studentNumber = resolvedCode,
                    email = resolvedCode.takeIf { it.contains("@") } ?: cleanEmail,
                    photoUri = resolvedPhoto
                )
            )
            cloud.upsertWorkspaceMember(
                WorkspaceMemberModel(
                    userId = uid,
                    workspaceId = DEFAULT_WORKSPACE_ID,
                    role = role.name,
                    fullName = resolvedName,
                    section = resolvedSection,
                    studentCode = resolvedCode,
                    photoUri = resolvedPhoto
                )
            )
            if (role == UserRole.STUDENT) {
                val studentEntity = StudentRecordEntity(
                    id = "stu_$uid",
                    fullName = resolvedName,
                    section = resolvedSection,
                    studentCode = if (resolvedCode.contains("@")) "" else resolvedCode,
                    progressPercent = 0,
                    completedCount = 0,
                    totalTasksCount = dao.getAllTasksSync().size,
                    synced = false,
                    firebaseUid = uid,
                    photoUri = resolvedPhoto
                )
                dao.upsertStudent(studentEntity)
                if (trySyncStudent(studentEntity)) {
                    dao.upsertStudent(studentEntity.copy(synced = true))
                }
            }
            syncAllToAndFromCloud(role, resolvedName, cleanEmail)
            startRealtimeCloudSync(role)
        }
        return Result.success(Unit)
    }

    suspend fun updateAccountCredentials(
        role: UserRole,
        newEmail: String,
        newPassword: String
    ): Result<String> {
        ensureSeeded()
        val cleanEmail = newEmail.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val currentSession = prefs.sessionFlow.first()
        val uid = Firebase.auth.currentUser?.uid.orEmpty()
        val targetId = if (uid.isNotBlank()) "acc_${role.name}_$uid" else "acc_${role.name}_local"
        val updatedAccount = LocalAccountEntity(
            id = targetId,
            fullName = currentSession.displayName.ifBlank { if (role == UserRole.TEACHER) "Teacher" else "Student" },
            emailOrCode = cleanEmail,
            passwordHash = hashPassword(newPassword),
            role = role.name,
            section = currentSession.section.ifBlank { "Grade 11 - TechPro" },
            synced = true
        )
        dao.getAccountsByRole(role.name).forEach { old ->
            val shouldRemove = if (role == UserRole.TEACHER) {
                old.id != targetId
            } else {
                old.id != targetId && (old.emailOrCode.equals(currentSession.emailOrCode, ignoreCase = true) || old.emailOrCode.equals(cleanEmail, ignoreCase = true))
            }
            if (shouldRemove) {
                dao.deleteAccountById(old.id)
            }
        }
        dao.upsertAccount(updatedAccount)
        prefs.updateLoginIdentifier(cleanEmail)

        if (uid.isNotBlank() && networkMonitor.isCurrentlyOnline()) {
            cloud.upsertProfile(
                UserProfileModel(
                    userId = uid,
                    fullName = updatedAccount.fullName,
                    role = role.name,
                    section = updatedAccount.section,
                    studentNumber = if (role == UserRole.STUDENT) currentSession.emailOrCode else cleanEmail,
                    email = cleanEmail,
                    photoUri = currentSession.activePhotoUri
                )
            )
            if (role == UserRole.TEACHER) {
                val rotateRes = cloud.upsertTeacherAuthConfig(cleanEmail.lowercase(Locale.US))
                if (rotateRes.isFailure) {
                    return Result.success(
                        "Saved locally for $cleanEmail, but cloud Gmail authorization could not be updated yet. Sign in with your previous authorized Gmail first to rotate cloud access."
                    )
                }
                return Result.success(
                    "Saved! $cleanEmail is now the only authorized Teacher email & Gmail across devices."
                )
            }
        } else if (role == UserRole.TEACHER) {
            return Result.success(
                "Saved locally! To also authorize $cleanEmail for Gmail login on all phones, log in with your current Teacher Gmail while online and save again."
            )
        }
        return Result.success("Saved! You can now log in using $cleanEmail and your new password.")
    }

    suspend fun switchRolePreview(): UserRole {
        val current = prefs.sessionFlow.first()
        if (current.role != UserRole.TEACHER) {
            return current.role
        }
        val nextRole = UserRole.STUDENT
        prefs.saveSession(
            role = nextRole,
            displayName = current.displayName.ifBlank { "Student" },
            emailOrCode = current.emailOrCode,
            section = current.section
        )
        if (Firebase.auth.currentUser != null) {
            startRealtimeCloudSync(nextRole)
        }
        return nextRole
    }

    suspend fun updateProfile(role: UserRole, displayName: String, section: String, photoUri: String? = null) {
        prefs.updateProfile(role, displayName, section, photoUri)
        val currentSession = prefs.sessionFlow.first()
        val uid = Firebase.auth.currentUser?.uid
        val effectivePhoto = photoUri ?: currentSession.activePhotoUri
        if (!uid.isNullOrBlank() && networkMonitor.isCurrentlyOnline()) {
            cloud.upsertProfile(
                UserProfileModel(
                    userId = uid,
                    fullName = displayName,
                    role = role.name,
                    section = section,
                    studentNumber = currentSession.emailOrCode,
                    email = Firebase.auth.currentUser?.email ?: "",
                    photoUri = effectivePhoto
                )
            )
            cloud.upsertWorkspaceMember(
                WorkspaceMemberModel(
                    userId = uid,
                    workspaceId = DEFAULT_WORKSPACE_ID,
                    role = role.name,
                    fullName = displayName,
                    section = section,
                    studentCode = currentSession.emailOrCode,
                    photoUri = effectivePhoto
                )
            )
            if (role == UserRole.STUDENT) {
                val existingCode = dao.getAllStudentsSync().firstOrNull { it.firebaseUid == uid }?.studentCode
                    ?: currentSession.emailOrCode.takeIf { !it.contains("@") }.orEmpty()
                val stu = StudentRecordEntity(
                    id = "stu_$uid",
                    fullName = displayName,
                    section = section,
                    studentCode = existingCode,
                    progressPercent = 0,
                    completedCount = 0,
                    totalTasksCount = dao.getAllTasksSync().size,
                    synced = false,
                    firebaseUid = uid,
                    photoUri = effectivePhoto
                )
                dao.upsertStudent(stu)
                trySyncStudent(stu)
            }
        }
    }

    suspend fun updateSettings(autoSync: Boolean, oneHour: Boolean, thirtyMin: Boolean, tenMin: Boolean) {
        prefs.updateSettings(autoSync, oneHour, thirtyMin, tenMin)
    }

    suspend fun updateBackgroundTheme(theme: AppBackgroundTheme) {
        prefs.updateBackgroundTheme(theme)
    }

    suspend fun logoutLocal() {
        stopRealtimeCloudSync()
        prefs.clearSession()
    }

    suspend fun createOrUpdateTask(
        existingId: String? = null,
        tleArea: String,
        title: String,
        instructions: String,
        section: String,
        deadlineText: String,
        endTimeText: String = "",
        status: TaskStatus = TaskStatus.ASSIGNED
    ): Result<PerformanceTaskEntity> {
        if (title.isBlank() || instructions.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and instructions are required."))
        }
        val id = existingId ?: "task_${UUID.randomUUID().toString().take(8)}"
        val formattedDeadline = formatDeadlineDisplay(deadlineText, endTimeText)
        val computedDeadlineMillis = parseDeadlineMillis(
            deadlineText.ifBlank { "Apr 30, 2025" },
            endTimeText
        )
        val entity = PerformanceTaskEntity(
            id = id,
            tleArea = tleArea.trim().take(40).ifBlank { TleArea.COOKERY.displayName },
            title = title.trim().take(120),
            instructions = instructions.trim().take(1000),
            section = section.trim().take(60).ifBlank { "Grade 11 - TechPro" },
            deadlineText = formattedDeadline,
            deadlineMillis = computedDeadlineMillis,
            status = status.name,
            synced = false
        )
        dao.upsertTask(entity)

        if (existingId == null) {
            val rem = TaskReminderEntity(
                id = "rem_${UUID.randomUUID().toString().take(8)}",
                taskId = id,
                title = "New Task: ${entity.title}",
                message = "Due ${entity.deadlineText} for ${entity.section}",
                badgeLabel = "1h",
                reminderType = ReminderType.ONE_HOUR.name,
                acknowledged = false
            )
            dao.upsertReminder(rem)
            trySyncReminder(rem)
        }

        val cloudSynced = trySyncTask(entity)
        if (cloudSynced) {
            dao.upsertTask(entity.copy(synced = true))
        }
        return Result.success(entity)
    }

    suspend fun deleteTask(taskId: String) {
        dao.deleteTaskById(taskId)
        val uid = Firebase.auth.currentUser?.uid
        if (!uid.isNullOrBlank() && networkMonitor.isCurrentlyOnline()) {
            cloud.deleteTask(taskId)
        }
    }

    suspend fun addClassSection(name: String, tleFocus: String) {
        if (name.isBlank()) return
        val entity = ClassSectionEntity(
            id = "cls_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            tleFocus = tleFocus.ifBlank { TleArea.COOKERY.displayName },
            studentCount = 1,
            synced = false
        )
        dao.upsertClass(entity)
        if (trySyncClass(entity)) {
            dao.upsertClass(entity.copy(synced = true))
        }
    }

    suspend fun submitEvidence(
        existingSubmissionId: String? = null,
        task: PerformanceTaskEntity,
        studentName: String,
        section: String,
        caption: String,
        photoUri: String
    ): Result<TaskSubmissionEntity> {
        val uid = Firebase.auth.currentUser?.uid.orEmpty()
        val id = existingSubmissionId
            ?: if (uid.isNotBlank()) "sub_${task.id.take(40)}_${uid.take(24)}"
            else "sub_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val isLate = task.deadlineMillis > 0L && now > task.deadlineMillis
        val baseTimestamp = SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.US).format(Date(now))
        val timestampText = (if (isLate) "$baseTimestamp (Late)" else baseTimestamp).take(50)
        val submission = TaskSubmissionEntity(
            id = id,
            taskId = task.id,
            taskTitle = task.title,
            studentName = studentName.ifBlank { "Student" },
            section = section.ifBlank { task.section },
            caption = caption.ifBlank { "Submitted performance task evidence." },
            photoUri = photoUri.ifBlank { "sample://salad" },
            submittedAtText = timestampText,
            status = SubmissionStatus.PENDING_REVIEW.name,
            creativityScore = 25,
            presentationScore = 25,
            timelinessScore = if (isLate) 18 else 25,
            qualityScore = 25,
            totalScore = if (isLate) 93 else 100,
            feedback = "",
            rating = 0,
            synced = false,
            studentUid = uid
        )
        dao.upsertSubmission(submission)

        // Update local task status only when offline/local preview; cloud tasks remain teacher-owned
        if (uid.isBlank()) {
            val updatedTask = task.copy(status = TaskStatus.SUBMITTED.name, synced = false)
            dao.upsertTask(updatedTask)
        }

        if (trySyncStudentSubmission(submission)) {
            dao.upsertSubmission(submission.copy(synced = true))
        }
        return Result.success(submission)
    }

    suspend fun evaluateSubmission(
        submission: TaskSubmissionEntity,
        creativity: Int,
        presentation: Int,
        timeliness: Int,
        quality: Int,
        approved: Boolean,
        feedback: String,
        rating: Int
    ) {
        val total = (creativity + presentation + timeliness + quality).coerceIn(0, 100)
        val newStatus = if (approved) SubmissionStatus.APPROVED else SubmissionStatus.REJECTED
        val updatedSub = submission.copy(
            status = newStatus.name,
            creativityScore = creativity.coerceIn(0, 25),
            presentationScore = presentation.coerceIn(0, 25),
            timelinessScore = timeliness.coerceIn(0, 25),
            qualityScore = quality.coerceIn(0, 25),
            totalScore = total,
            feedback = feedback.ifBlank { if (approved) "Good job! Keep it up!" else "Please review rubric criteria and resubmit." },
            rating = rating.coerceIn(1, 5),
            synced = false
        )
        dao.upsertSubmission(updatedSub)

        val uid = Firebase.auth.currentUser?.uid.orEmpty()
        val task = dao.getAllTasksSync().firstOrNull { it.id == submission.taskId }
        if (task != null) {
            val nextTaskStatus = if (approved) TaskStatus.COMPLETED else TaskStatus.NEEDS_REVISION
            val updatedTask = task.copy(status = nextTaskStatus.name, synced = false)
            dao.upsertTask(updatedTask)
            if (uid.isNotBlank()) trySyncTask(updatedTask)
        }

        // Update student progress record
        val matchedStudent = dao.getAllStudentsSync().firstOrNull {
            (submission.studentUid.isNotBlank() && it.firebaseUid == submission.studentUid) ||
                it.fullName.equals(submission.studentName, ignoreCase = true)
        }
        if (matchedStudent != null) {
            val allSubsForStu = dao.getAllSubmissionsSync().filter {
                (matchedStudent.firebaseUid.isNotBlank() && it.studentUid == matchedStudent.firebaseUid) ||
                    it.studentName.equals(matchedStudent.fullName, ignoreCase = true)
            }
            val totalTasks = dao.getAllTasksSync().size.coerceAtLeast(1)
            val completedCount = allSubsForStu.count { it.status == SubmissionStatus.APPROVED.name }
            val pct = ((completedCount.toFloat() / totalTasks) * 100).toInt().coerceIn(0, 100)
            val updatedStudent = matchedStudent.copy(
                completedCount = completedCount,
                totalTasksCount = totalTasks,
                progressPercent = pct,
                synced = false
            )
            dao.upsertStudent(updatedStudent)
            if (trySyncStudent(updatedStudent, byTeacher = true)) {
                dao.upsertStudent(updatedStudent.copy(synced = true))
            }
        }

        val reminder = TaskReminderEntity(
            id = "rem_fb_${UUID.randomUUID().toString().take(6)}",
            taskId = submission.taskId,
            title = if (approved) "Task Approved ($total%)" else "Revision Requested",
            message = "${submission.studentName}: ${updatedSub.feedback}",
            badgeLabel = "New",
            reminderType = ReminderType.FEEDBACK.name,
            acknowledged = false
        )
        dao.upsertReminder(reminder)
        trySyncReminder(reminder, targetUid = submission.studentUid)

        if (trySyncTeacherEvaluation(updatedSub)) {
            dao.upsertSubmission(updatedSub.copy(synced = true))
        }
    }

    suspend fun acknowledgeReminder(reminder: TaskReminderEntity) {
        val updated = reminder.copy(acknowledged = true, synced = false)
        dao.upsertReminder(updated)
        trySyncReminder(updated)
    }

    suspend fun sendDirectMessage(
        teacherId: String,
        teacherName: String,
        studentId: String,
        studentName: String,
        section: String,
        senderRole: UserRole,
        senderName: String,
        messageText: String
    ): Result<DirectMessageEntity> {
        val clean = messageText.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a message."))
        }
        val currentUid = Firebase.auth.currentUser?.uid.orEmpty()
        val matchedStudent = dao.getAllStudentsSync().firstOrNull {
            it.id == studentId || it.fullName.equals(studentName, ignoreCase = true)
        }
        val resolvedStudentUid = when {
            senderRole == UserRole.STUDENT && currentUid.isNotBlank() -> currentUid
            matchedStudent?.firebaseUid?.isNotBlank() == true -> matchedStudent.firebaseUid
            studentId.startsWith("stu_") && studentId.length > 10 -> studentId.removePrefix("stu_")
            else -> ""
        }
        val cleanTeacherId = teacherId.ifBlank { "teacher_elena" }
        val cleanStudentId = studentId.ifBlank {
            if (resolvedStudentUid.isNotBlank()) "stu_$resolvedStudentUid" else "stu_ana"
        }
        val conversationId = "${cleanTeacherId}__${cleanStudentId}"
        val now = System.currentTimeMillis()
        val timeText = SimpleDateFormat("h:mm a", Locale.US).format(Date(now))
        val entity = DirectMessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            conversationId = conversationId,
            teacherId = cleanTeacherId,
            teacherName = teacherName.ifBlank { "Ma'am Elena Cruz" },
            studentId = cleanStudentId,
            studentName = studentName.ifBlank { "Student" },
            section = section.ifBlank { "Grade 11 - TechPro" },
            senderRole = senderRole.name,
            senderName = senderName.ifBlank { if (senderRole == UserRole.TEACHER) teacherName else studentName },
            messageText = clean,
            sentAtMillis = now,
            sentAtText = timeText,
            readByReceiver = false,
            synced = false,
            studentUid = resolvedStudentUid
        )
        dao.upsertMessage(entity)
        if (trySyncMessage(entity)) {
            dao.upsertMessage(entity.copy(synced = true))
        }
        return Result.success(entity)
    }

    suspend fun markConversationRead(conversationId: String, viewerRole: UserRole) {
        dao.markConversationRead(conversationId, viewerRole.name)
        val updated = dao.getAllMessagesSync().filter {
            it.conversationId == conversationId && it.readByReceiver && !it.synced
        }
        updated.forEach { msg ->
            if (trySyncMessage(msg)) {
                dao.upsertMessage(msg.copy(synced = true))
            }
        }
    }

    suspend fun syncAllToAndFromCloud(
        role: UserRole,
        displayName: String,
        email: String
    ): Result<String> {
        val uid = Firebase.auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in with Gmail to sync to the cloud."))
        if (!networkMonitor.isCurrentlyOnline()) {
            return Result.failure(IllegalStateException("Offline mode active. Changes saved locally and will sync when online."))
        }

        val session = prefs.sessionFlow.first()
        cloud.upsertProfile(
            UserProfileModel(
                userId = uid,
                fullName = displayName,
                role = role.name,
                section = session.section,
                studentNumber = session.emailOrCode,
                email = email,
                photoUri = session.activePhotoUri
            )
        )
        cloud.upsertWorkspaceMember(
            WorkspaceMemberModel(
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                role = role.name,
                fullName = displayName,
                section = session.section,
                studentCode = session.emailOrCode,
                photoUri = session.activePhotoUri
            )
        )

        // Push only unsynced items allowed for this role
        if (role == UserRole.TEACHER) {
            dao.getAllClassesSync().filter { !it.synced }.forEach { cls ->
                if (trySyncClass(cls)) dao.upsertClass(cls.copy(synced = true))
            }
            dao.getAllTasksSync().filter { !it.synced }.forEach { task ->
                if (trySyncTask(task)) dao.upsertTask(task.copy(synced = true))
            }
            dao.getAllSubmissionsSync().filter { !it.synced }.forEach { sub ->
                if (trySyncTeacherEvaluation(sub)) dao.upsertSubmission(sub.copy(synced = true))
            }
        } else {
            dao.getAllStudentsSync().filter {
                !it.synced && (it.firebaseUid == uid || it.id == "stu_$uid" || (it.firebaseUid.isBlank() && it.studentCode.equals(session.emailOrCode, ignoreCase = true)))
            }.forEach { stu ->
                val fixedStu = if (stu.firebaseUid.isBlank()) stu.copy(id = "stu_$uid", firebaseUid = uid) else stu
                if (trySyncStudent(fixedStu)) dao.upsertStudent(fixedStu.copy(synced = true))
            }
            dao.getAllSubmissionsSync().filter {
                !it.synced && (it.studentUid == uid || it.studentUid.isBlank())
            }.forEach { sub ->
                val fixedSub = if (sub.studentUid.isBlank()) sub.copy(studentUid = uid) else sub
                if (trySyncStudentSubmission(fixedSub)) dao.upsertSubmission(fixedSub.copy(synced = true))
            }
        }
        dao.getAllRemindersSync().filter { !it.synced }.forEach { rem ->
            if (trySyncReminder(rem)) dao.upsertReminder(rem.copy(synced = true))
        }
        dao.getAllMessagesSync().filter { !it.synced }.forEach { msg ->
            val fixedMsg = if (role == UserRole.STUDENT && msg.studentUid.isBlank()) {
                msg.copy(studentUid = uid, studentId = "stu_$uid")
            } else {
                msg
            }
            if (trySyncMessage(fixedMsg)) dao.upsertMessage(fixedMsg.copy(synced = true))
        }

        // Pull cloud workspace state to merge updates from other devices
        val cloudResult = cloud.fetchAllCloudData(uid, role)
        cloudResult.onSuccess { bundle ->
            if (bundle.classes.isNotEmpty()) {
                dao.upsertClasses(bundle.classes.map {
                    ClassSectionEntity(it.id, it.name, it.tleFocus, it.studentCount.toInt(), synced = true)
                })
            }
            if (bundle.students.isNotEmpty()) {
                dao.upsertStudents(bundle.students.map {
                    StudentRecordEntity(
                        id = it.id,
                        fullName = it.fullName,
                        section = it.section,
                        studentCode = it.studentCode,
                        progressPercent = it.progressPercent.toInt(),
                        completedCount = it.completedCount.toInt(),
                        totalTasksCount = it.totalTasksCount.toInt(),
                        synced = true,
                        firebaseUid = it.userId,
                        photoUri = it.photoUri
                    )
                })
            }
            if (bundle.tasks.isNotEmpty()) {
                dao.upsertTasks(bundle.tasks.map {
                    PerformanceTaskEntity(
                        id = it.id,
                        tleArea = it.tleArea,
                        title = it.title,
                        instructions = it.instructions,
                        section = it.section,
                        deadlineText = it.deadlineText,
                        deadlineMillis = it.deadlineMillis,
                        status = it.status,
                        synced = true
                    )
                })
            }
            if (bundle.submissions.isNotEmpty()) {
                dao.upsertSubmissions(bundle.submissions.map {
                    TaskSubmissionEntity(
                        id = it.id,
                        taskId = it.taskId,
                        taskTitle = it.taskTitle,
                        studentName = it.studentName,
                        section = it.section,
                        caption = it.caption,
                        photoUri = it.photoUri,
                        submittedAtText = it.submittedAtText,
                        status = it.status,
                        creativityScore = it.creativityScore.toInt(),
                        presentationScore = it.presentationScore.toInt(),
                        timelinessScore = it.timelinessScore.toInt(),
                        qualityScore = it.qualityScore.toInt(),
                        totalScore = it.totalScore.toInt(),
                        feedback = it.feedback,
                        rating = it.rating.toInt(),
                        synced = true,
                        studentUid = it.studentUid
                    )
                })
            }
            if (bundle.reminders.isNotEmpty()) {
                dao.upsertReminders(bundle.reminders.map {
                    TaskReminderEntity(
                        id = it.id,
                        taskId = it.taskId,
                        title = it.title,
                        message = it.message,
                        badgeLabel = it.badgeLabel,
                        reminderType = it.reminderType,
                        acknowledged = it.acknowledged,
                        synced = true
                    )
                })
            }
            if (bundle.messages.isNotEmpty()) {
                dao.upsertMessages(bundle.messages.map {
                    DirectMessageEntity(
                        id = it.id,
                        conversationId = it.conversationId,
                        teacherId = it.teacherId,
                        teacherName = it.teacherName,
                        studentId = it.studentId,
                        studentName = it.studentName,
                        section = it.section,
                        senderRole = it.senderRole,
                        senderName = it.senderName,
                        messageText = it.messageText,
                        sentAtMillis = it.sentAtMillis,
                        sentAtText = it.sentAtText,
                        readByReceiver = it.readByReceiver,
                        synced = true,
                        studentUid = it.studentUid
                    )
                })
            }
        }
        startRealtimeCloudSync(role)
        return Result.success("Online cloud sync active!")
    }

    private suspend fun trySyncClass(cls: ClassSectionEntity): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertClass(
            ClassSectionModel(
                id = cls.id,
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                name = cls.name,
                tleFocus = cls.tleFocus,
                studentCount = cls.studentCount.toLong()
            )
        ).isSuccess
    }

    private suspend fun trySyncStudent(stu: StudentRecordEntity, byTeacher: Boolean = false): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertStudent(
            student = StudentRecordModel(
                id = stu.id,
                userId = stu.firebaseUid.ifBlank { uid },
                workspaceId = DEFAULT_WORKSPACE_ID,
                fullName = stu.fullName,
                section = stu.section,
                studentCode = stu.studentCode,
                progressPercent = stu.progressPercent.toLong(),
                completedCount = stu.completedCount.toLong(),
                totalTasksCount = stu.totalTasksCount.toLong(),
                photoUri = stu.photoUri
            ),
            byTeacher = byTeacher
        ).isSuccess
    }

    private suspend fun trySyncTask(task: PerformanceTaskEntity): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertTask(
            PerformanceTaskModel(
                id = task.id,
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                tleArea = task.tleArea,
                title = task.title,
                instructions = task.instructions,
                section = task.section,
                deadlineText = task.deadlineText,
                deadlineMillis = task.deadlineMillis,
                status = task.status
            )
        ).isSuccess
    }

    private suspend fun trySyncStudentSubmission(sub: TaskSubmissionEntity): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertStudentSubmission(
            TaskSubmissionModel(
                id = sub.id,
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                studentUid = sub.studentUid.ifBlank { uid },
                taskId = sub.taskId,
                taskTitle = sub.taskTitle,
                studentName = sub.studentName,
                section = sub.section,
                caption = sub.caption,
                photoUri = sub.photoUri,
                submittedAtText = sub.submittedAtText,
                status = sub.status,
                creativityScore = sub.creativityScore.toLong(),
                presentationScore = sub.presentationScore.toLong(),
                timelinessScore = sub.timelinessScore.toLong(),
                qualityScore = sub.qualityScore.toLong(),
                totalScore = sub.totalScore.toLong(),
                feedback = sub.feedback,
                rating = sub.rating.toLong()
            )
        ).isSuccess
    }

    private suspend fun trySyncTeacherEvaluation(sub: TaskSubmissionEntity): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.evaluateSubmissionAsTeacher(
            TaskSubmissionModel(
                id = sub.id,
                userId = sub.studentUid.ifBlank { uid },
                workspaceId = DEFAULT_WORKSPACE_ID,
                studentUid = sub.studentUid.ifBlank { uid },
                taskId = sub.taskId,
                taskTitle = sub.taskTitle,
                studentName = sub.studentName,
                section = sub.section,
                caption = sub.caption,
                photoUri = sub.photoUri,
                submittedAtText = sub.submittedAtText,
                status = sub.status,
                creativityScore = sub.creativityScore.toLong(),
                presentationScore = sub.presentationScore.toLong(),
                timelinessScore = sub.timelinessScore.toLong(),
                qualityScore = sub.qualityScore.toLong(),
                totalScore = sub.totalScore.toLong(),
                feedback = sub.feedback,
                rating = sub.rating.toLong(),
                teacherUid = uid
            )
        ).isSuccess
    }

    private suspend fun trySyncReminder(rem: TaskReminderEntity, targetUid: String = ""): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertReminder(
            TaskReminderModel(
                id = rem.id,
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                targetUid = targetUid,
                taskId = rem.taskId,
                title = rem.title,
                message = rem.message,
                badgeLabel = rem.badgeLabel,
                reminderType = rem.reminderType,
                acknowledged = rem.acknowledged
            )
        ).isSuccess
    }

    private suspend fun trySyncMessage(msg: DirectMessageEntity): Boolean {
        val uid = Firebase.auth.currentUser?.uid ?: return false
        if (!networkMonitor.isCurrentlyOnline()) return false
        return cloud.upsertMessage(
            DirectMessageModel(
                id = msg.id,
                userId = uid,
                workspaceId = DEFAULT_WORKSPACE_ID,
                conversationId = msg.conversationId,
                teacherId = msg.teacherId,
                teacherName = msg.teacherName,
                studentId = msg.studentId,
                studentUid = msg.studentUid,
                studentName = msg.studentName,
                section = msg.section,
                senderRole = msg.senderRole,
                senderName = msg.senderName,
                messageText = msg.messageText,
                sentAtMillis = msg.sentAtMillis,
                sentAtText = msg.sentAtText,
                readByReceiver = msg.readByReceiver
            )
        ).isSuccess
    }
}
