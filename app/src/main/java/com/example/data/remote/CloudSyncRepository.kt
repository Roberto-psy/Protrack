package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.ClassSectionModel
import com.example.data.DEFAULT_WORKSPACE_ID
import com.example.data.DirectMessageModel
import com.example.data.PerformanceTaskModel
import com.example.data.StudentRecordModel
import com.example.data.TaskReminderModel
import com.example.data.TaskSubmissionModel
import com.example.data.TeacherAuthConfigModel
import com.example.data.UserProfileModel
import com.example.data.UserRole
import com.example.data.WorkspaceMemberModel
import java.util.Locale
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun wsDoc(workspaceId: String = DEFAULT_WORKSPACE_ID) =
        db.collection("workspaces").document(workspaceId)

    private inline fun <reified T> observeQuery(
        path: String,
        expectedUid: String,
        query: Query
    ): Flow<List<T>> = flow {
        require(expectedUid.isNotBlank()) { "User ID must not be blank" }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == expectedUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkspaceClasses(
        expectedUid: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<ClassSectionModel>> = observeQuery(
        path = "workspaces/$workspaceId/classes",
        expectedUid = expectedUid,
        query = wsDoc(workspaceId).collection("classes").whereEqualTo("workspaceId", workspaceId)
    )

    fun observeWorkspaceStudents(
        expectedUid: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<StudentRecordModel>> = observeQuery(
        path = "workspaces/$workspaceId/students",
        expectedUid = expectedUid,
        query = wsDoc(workspaceId).collection("students").whereEqualTo("workspaceId", workspaceId)
    )

    fun observeWorkspaceTasks(
        expectedUid: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<PerformanceTaskModel>> = observeQuery(
        path = "workspaces/$workspaceId/tasks",
        expectedUid = expectedUid,
        query = wsDoc(workspaceId).collection("tasks").whereEqualTo("workspaceId", workspaceId)
    )

    fun observeWorkspaceSubmissions(
        expectedUid: String,
        role: UserRole,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<TaskSubmissionModel>> {
        val base = wsDoc(workspaceId).collection("submissions")
        val query = if (role == UserRole.TEACHER) {
            base.whereEqualTo("workspaceId", workspaceId)
        } else {
            base.whereEqualTo("studentUid", expectedUid)
        }
        return observeQuery(
            path = "workspaces/$workspaceId/submissions",
            expectedUid = expectedUid,
            query = query
        )
    }

    fun observeWorkspaceNotifications(
        expectedUid: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<TaskReminderModel>> = observeQuery(
        path = "workspaces/$workspaceId/notifications",
        expectedUid = expectedUid,
        query = wsDoc(workspaceId).collection("notifications").whereEqualTo("workspaceId", workspaceId)
    )

    fun observeWorkspaceMessages(
        expectedUid: String,
        role: UserRole,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Flow<List<DirectMessageModel>> {
        val base = wsDoc(workspaceId).collection("messages")
        val query = if (role == UserRole.TEACHER) {
            base.whereEqualTo("workspaceId", workspaceId)
        } else {
            base.whereEqualTo("studentUid", expectedUid)
        }
        return observeQuery(
            path = "workspaces/$workspaceId/messages",
            expectedUid = expectedUid,
            query = query
        )
    }

    suspend fun fetchUserProfile(userId: String): Result<UserProfileModel?> {
        val path = "users/$userId/profile/info"
        return try {
            requireUserId()
            val snap = db.document(path).get().await()
            val model = snap.toObject(UserProfileModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(model)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun fetchWorkspaceMember(
        userId: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<WorkspaceMemberModel?> {
        val path = "workspaces/$workspaceId/members/$userId"
        return try {
            requireUserId()
            val snap = wsDoc(workspaceId).collection("members").document(userId).get().await()
            val model = snap.toObject(WorkspaceMemberModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(model)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun fetchTeacherAuthConfig(
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<TeacherAuthConfigModel?> {
        val path = "workspaces/$workspaceId/config/teacher_auth"
        return try {
            requireUserId()
            val snap = wsDoc(workspaceId).collection("config").document("teacher_auth").get().await()
            val model = snap.toObject(
                TeacherAuthConfigModel::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(model)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTeacherAuthConfig(
        newAuthorizedEmail: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanEmail = newAuthorizedEmail.trim().lowercase(Locale.US).take(120)
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Invalid teacher email."))
        }
        val path = "workspaces/$workspaceId/config/teacher_auth"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("config").document("teacher_auth")
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "authorizedEmail" to cleanEmail,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    TeacherAuthConfigModel(
                        workspaceId = workspaceId,
                        authorizedEmail = cleanEmail,
                        updatedByUid = uid
                    ).toCreateMap(uid, workspaceId)
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProfile(profile: UserProfileModel): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/profile/info"
        return try {
            requireUserId()
            val docRef = db.document(path)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "fullName" to profile.fullName.take(80).ifBlank { "Pro-Track User" },
                    "role" to UserRole.fromRaw(profile.role).name,
                    "section" to profile.section.take(60),
                    "studentNumber" to profile.studentNumber.take(30),
                    "email" to profile.email.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (profile.photoUri.isNotBlank()) {
                    updates["photoUri"] = profile.photoUri.take(150000)
                }
                docRef.update(updates).await()
            } else {
                docRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertWorkspaceMember(
        member: WorkspaceMemberModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "workspaces/$workspaceId/members/$uid"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("members").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "role" to UserRole.fromRaw(member.role).name,
                    "fullName" to member.fullName.take(80).ifBlank { "Pro-Track User" },
                    "section" to member.section.take(60).ifBlank { "Grade 11 - TechPro" },
                    "studentCode" to member.studentCode.take(30),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (member.photoUri.isNotBlank()) {
                    updates["photoUri"] = member.photoUri.take(150000)
                }
                docRef.update(updates).await()
            } else {
                docRef.set(member.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertClass(
        section: ClassSectionModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(section.id)
        val path = "workspaces/$workspaceId/classes/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("classes").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to section.name.take(80).ifBlank { "Grade 11 - TechPro" },
                        "tleFocus" to section.tleFocus.take(40).ifBlank { "Cookery" },
                        "studentCount" to section.studentCount.coerceIn(0L, 500L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(section.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudent(
        student: StudentRecordModel,
        byTeacher: Boolean = false,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(student.id)
        val path = "workspaces/$workspaceId/students/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("students").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = if (byTeacher) {
                    mutableMapOf<String, Any>(
                        "fullName" to student.fullName.take(80).ifBlank { "Student" },
                        "section" to student.section.take(60).ifBlank { "Grade 11 - TechPro" },
                        "progressPercent" to student.progressPercent.coerceIn(0L, 100L),
                        "completedCount" to student.completedCount.coerceIn(0L, 500L),
                        "totalTasksCount" to student.totalTasksCount.coerceIn(0L, 500L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mutableMapOf<String, Any>(
                        "fullName" to student.fullName.take(80).ifBlank { "Student" },
                        "section" to student.section.take(60).ifBlank { "Grade 11 - TechPro" },
                        "studentCode" to student.studentCode.take(30),
                        "progressPercent" to student.progressPercent.coerceIn(0L, 100L),
                        "completedCount" to student.completedCount.coerceIn(0L, 500L),
                        "totalTasksCount" to student.totalTasksCount.coerceIn(0L, 500L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).also {
                        if (student.photoUri.isNotBlank()) {
                            it["photoUri"] = student.photoUri.take(150000)
                        }
                    }
                }
                docRef.update(updates).await()
            } else {
                val ownerUid = student.userId.ifBlank { uid }
                docRef.set(student.toCreateMap(ownerUid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTask(
        task: PerformanceTaskModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(task.id)
        val path = "workspaces/$workspaceId/tasks/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("tasks").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "tleArea" to task.tleArea.take(40).ifBlank { "Cookery" },
                        "title" to task.title.take(120).ifBlank { "Performance Task" },
                        "instructions" to task.instructions.take(1000).ifBlank { "Submit task photo." },
                        "section" to task.section.take(60).ifBlank { "Grade 11 - TechPro" },
                        "deadlineText" to task.deadlineText.take(40).ifBlank { "Apr 30, 2025" },
                        "deadlineMillis" to task.deadlineMillis.coerceAtLeast(0L),
                        "status" to task.status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(task.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(
        taskId: String,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val safeId = sanitizeId(taskId)
        val path = "workspaces/$workspaceId/tasks/$safeId"
        return try {
            requireUserId()
            wsDoc(workspaceId).collection("tasks").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudentSubmission(
        submission: TaskSubmissionModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(submission.id)
        val path = "workspaces/$workspaceId/submissions/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("submissions").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "studentName" to submission.studentName.take(80).ifBlank { "Student" },
                        "section" to submission.section.take(60).ifBlank { "Grade 11 - TechPro" },
                        "caption" to submission.caption.take(500),
                        "photoUri" to submission.photoUri.take(150000),
                        "submittedAtText" to submission.submittedAtText.take(50).ifBlank { "Today" },
                        "status" to "PENDING_REVIEW",
                        "timelinessScore" to submission.timelinessScore.coerceIn(0L, 25L),
                        "totalScore" to submission.totalScore.coerceIn(0L, 100L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(submission.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun evaluateSubmissionAsTeacher(
        submission: TaskSubmissionModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(submission.id)
        val path = "workspaces/$workspaceId/submissions/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("submissions").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to submission.status,
                        "creativityScore" to submission.creativityScore.coerceIn(0L, 25L),
                        "presentationScore" to submission.presentationScore.coerceIn(0L, 25L),
                        "timelinessScore" to submission.timelinessScore.coerceIn(0L, 25L),
                        "qualityScore" to submission.qualityScore.coerceIn(0L, 25L),
                        "totalScore" to submission.totalScore.coerceIn(0L, 100L),
                        "feedback" to submission.feedback.take(500),
                        "rating" to submission.rating.coerceIn(0L, 5L),
                        "teacherUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                // Local-only record not yet in cloud; cannot create under another student's UID unless owned
                docRef.set(submission.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertReminder(
        reminder: TaskReminderModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(reminder.id)
        val path = "workspaces/$workspaceId/notifications/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("notifications").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to reminder.title.take(120).ifBlank { "Reminder" },
                        "message" to reminder.message.take(300).ifBlank { "Task due soon" },
                        "badgeLabel" to reminder.badgeLabel.take(10).ifBlank { "1h" },
                        "reminderType" to reminder.reminderType,
                        "acknowledged" to reminder.acknowledged,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(reminder.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertMessage(
        message: DirectMessageModel,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = sanitizeId(message.id)
        val path = "workspaces/$workspaceId/messages/$safeId"
        return try {
            requireUserId()
            val docRef = wsDoc(workspaceId).collection("messages").document(safeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "readByReceiver" to message.readByReceiver,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(message.toCreateMap(uid, workspaceId)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllCloudData(
        userId: String,
        role: UserRole,
        workspaceId: String = DEFAULT_WORKSPACE_ID
    ): Result<CloudBundle> {
        val path = "workspaces/$workspaceId"
        return try {
            requireUserId()
            val ws = wsDoc(workspaceId)
            val classes = ws.collection("classes").whereEqualTo("workspaceId", workspaceId).get().await()
                .toObjects(ClassSectionModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val students = ws.collection("students").whereEqualTo("workspaceId", workspaceId).get().await()
                .toObjects(StudentRecordModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val tasks = ws.collection("tasks").whereEqualTo("workspaceId", workspaceId).get().await()
                .toObjects(PerformanceTaskModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val subsQuery = if (role == UserRole.TEACHER) {
                ws.collection("submissions").whereEqualTo("workspaceId", workspaceId)
            } else {
                ws.collection("submissions").whereEqualTo("studentUid", userId)
            }
            val submissions = subsQuery.get().await()
                .toObjects(TaskSubmissionModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val reminders = ws.collection("notifications").whereEqualTo("workspaceId", workspaceId).get().await()
                .toObjects(TaskReminderModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val msgsQuery = if (role == UserRole.TEACHER) {
                ws.collection("messages").whereEqualTo("workspaceId", workspaceId)
            } else {
                ws.collection("messages").whereEqualTo("studentUid", userId)
            }
            val messages = msgsQuery.get().await()
                .toObjects(DirectMessageModel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(CloudBundle(classes, students, tasks, submissions, reminders, messages))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_item" }
}

data class CloudBundle(
    val classes: List<ClassSectionModel>,
    val students: List<StudentRecordModel>,
    val tasks: List<PerformanceTaskModel>,
    val submissions: List<TaskSubmissionModel>,
    val reminders: List<TaskReminderModel>,
    val messages: List<DirectMessageModel> = emptyList()
)
