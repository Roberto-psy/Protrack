package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val DEFAULT_WORKSPACE_ID = "jh_high_school"
const val DEFAULT_TEACHER_EMAIL = "lumilisroberto@gmail.com"

enum class UserRole(val label: String) {
    TEACHER("Teacher"),
    STUDENT("Student");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class TleArea(val displayName: String) {
    COOKERY("Cookery"),
    ICT("ICT"),
    CARPENTRY("Carpentry"),
    HOUSEKEEPING("Housekeeping"),
    FOOD_SERVICES("Food Services"),
    OTHERS("Others");

    companion object {
        fun fromRaw(raw: String?): TleArea =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    it.displayName.equals(raw, ignoreCase = true)
            } ?: COOKERY
    }
}

enum class TaskStatus(val label: String) {
    ASSIGNED("Assigned"),
    PENDING("Pending"),
    SUBMITTED("Submitted"),
    NEEDS_REVISION("Needs Revision"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String?): TaskStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ASSIGNED
    }
}

enum class SubmissionStatus(val label: String) {
    PENDING_REVIEW("Pending Review"),
    APPROVED("Approved"),
    REJECTED("Needs Revision");

    companion object {
        fun fromRaw(raw: String?): SubmissionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING_REVIEW
    }
}

enum class ReminderType(val badge: String) {
    ONE_HOUR("1h"),
    THIRTY_MIN("30m"),
    TEN_MIN("10m"),
    FEEDBACK("New");

    companion object {
        fun fromRaw(raw: String?): ReminderType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ONE_HOUR
    }
}

fun formatDeadlineDisplay(dateText: String, endTimeText: String): String {
    val cleanDate = dateText.trim().ifBlank { "Apr 30, 2025" }
    val cleanTime = endTimeText.trim()
    val combined = if (cleanTime.isNotBlank()) "$cleanDate • $cleanTime" else cleanDate
    return combined.take(40)
}

fun splitDeadlineParts(deadlineDisplay: String): Pair<String, String> {
    return if ("•" in deadlineDisplay) {
        deadlineDisplay.substringBefore("•").trim() to deadlineDisplay.substringAfter("•").trim()
    } else {
        deadlineDisplay.trim() to ""
    }
}

fun parseDeadlineMillis(dateText: String, endTimeText: String): Long {
    val cleanDate = dateText.trim()
    val datePatterns = listOf("MMM dd, yyyy", "MMM d, yyyy", "MMMM dd, yyyy", "yyyy-MM-dd", "MM/dd/yyyy")
    var parsedDate: Date? = null
    for (pattern in datePatterns) {
        try {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
            parsedDate = fmt.parse(cleanDate)
            if (parsedDate != null) break
        } catch (_: Exception) {
        }
    }
    if (parsedDate == null) {
        return System.currentTimeMillis() + 3_600_000L
    }

    val cal = Calendar.getInstance().apply { time = parsedDate }
    val cleanTime = endTimeText.trim()
    var timeApplied = false
    if (cleanTime.isNotBlank()) {
        val timePatterns = listOf("h:mm a", "hh:mm a", "h:mma", "hh:mma", "H:mm", "HH:mm")
        for (pattern in timePatterns) {
            try {
                val tFmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsedTime = tFmt.parse(cleanTime.uppercase(Locale.US))
                if (parsedTime != null) {
                    val tCal = Calendar.getInstance().apply { time = parsedTime }
                    cal.set(Calendar.HOUR_OF_DAY, tCal.get(Calendar.HOUR_OF_DAY))
                    cal.set(Calendar.MINUTE, tCal.get(Calendar.MINUTE))
                    cal.set(Calendar.SECOND, 59)
                    cal.set(Calendar.MILLISECOND, 999)
                    timeApplied = true
                    break
                }
            } catch (_: Exception) {
            }
        }
    }
    if (!timeApplied) {
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
    }
    return cal.timeInMillis.coerceAtLeast(0L)
}

fun isTaskDelayed(
    statusRaw: String,
    deadlineMillis: Long,
    nowMillis: Long = System.currentTimeMillis()
): Boolean {
    if (statusRaw == TaskStatus.COMPLETED.name || statusRaw == TaskStatus.SUBMITTED.name) {
        return false
    }
    return deadlineMillis > 0L && nowMillis > deadlineMillis
}

fun isSubmissionLate(submittedAtText: String): Boolean =
    submittedAtText.contains("Late", ignoreCase = true)

@Keep
@IgnoreExtraProperties
data class UserProfileModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val role: String = UserRole.TEACHER.name,
    val section: String = "Grade 11 - TechPro",
    val studentNumber: String = "",
    val email: String = "",
    val photoUri: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "fullName" to fullName.take(80).ifBlank { "Pro-Track User" },
            "role" to UserRole.fromRaw(role).name,
            "section" to section.take(60),
            "studentNumber" to studentNumber.take(30),
            "email" to email.take(120),
            "photoUri" to photoUri.take(150000).takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class WorkspaceMemberModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val role: String = UserRole.STUDENT.name,
    val fullName: String = "",
    val section: String = "Grade 11 - TechPro",
    val studentCode: String = "",
    val photoUri: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "workspaceId" to wsId,
            "role" to UserRole.fromRaw(role).name,
            "fullName" to fullName.take(80).ifBlank { "Pro-Track User" },
            "section" to section.take(60).ifBlank { "Grade 11 - TechPro" },
            "studentCode" to studentCode.take(30),
            "photoUri" to photoUri.take(150000).takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class TeacherAuthConfigModel(
    @DocumentId val id: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val authorizedEmail: String = DEFAULT_TEACHER_EMAIL,
    val updatedByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> = mapOf(
        "workspaceId" to wsId,
        "authorizedEmail" to authorizedEmail.trim().lowercase(Locale.US).take(120).ifBlank { DEFAULT_TEACHER_EMAIL },
        "updatedByUid" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ClassSectionModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val name: String = "",
    val tleFocus: String = TleArea.COOKERY.displayName,
    val studentCount: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> = mapOf(
        "userId" to uid,
        "workspaceId" to wsId,
        "name" to name.take(80).ifBlank { "Grade 11 - TechPro" },
        "tleFocus" to tleFocus.take(40).ifBlank { "Cookery" },
        "studentCount" to studentCount.coerceIn(0L, 500L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StudentRecordModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val fullName: String = "",
    val section: String = "",
    val studentCode: String = "",
    val progressPercent: Long = 0L,
    val completedCount: Long = 0L,
    val totalTasksCount: Long = 0L,
    val photoUri: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "workspaceId" to wsId,
            "fullName" to fullName.take(80).ifBlank { "Student" },
            "section" to section.take(60).ifBlank { "Grade 11 - TechPro" },
            "studentCode" to studentCode.take(30).ifBlank { "2025-0001" },
            "progressPercent" to progressPercent.coerceIn(0L, 100L),
            "completedCount" to completedCount.coerceIn(0L, 500L),
            "totalTasksCount" to totalTasksCount.coerceIn(0L, 500L),
            "photoUri" to photoUri.take(150000).takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class PerformanceTaskModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val tleArea: String = TleArea.COOKERY.displayName,
    val title: String = "",
    val instructions: String = "",
    val section: String = "",
    val deadlineText: String = "",
    val deadlineMillis: Long = 0L,
    val status: String = TaskStatus.ASSIGNED.name,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> = mapOf(
        "userId" to uid,
        "workspaceId" to wsId,
        "tleArea" to tleArea.take(40).ifBlank { "Cookery" },
        "title" to title.take(120).ifBlank { "Performance Task" },
        "instructions" to instructions.take(1000).ifBlank { "Follow the instructions and submit photo evidence." },
        "section" to section.take(60).ifBlank { "Grade 11 - TechPro" },
        "deadlineText" to deadlineText.take(40).ifBlank { "Apr 30, 2025" },
        "deadlineMillis" to deadlineMillis.coerceAtLeast(0L),
        "status" to TaskStatus.fromRaw(status).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class TaskSubmissionModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val studentUid: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val studentName: String = "",
    val section: String = "",
    val caption: String = "",
    val photoUri: String = "",
    val submittedAtText: String = "",
    val status: String = SubmissionStatus.PENDING_REVIEW.name,
    val creativityScore: Long = 0L,
    val presentationScore: Long = 0L,
    val timelinessScore: Long = 0L,
    val qualityScore: Long = 0L,
    val totalScore: Long = 0L,
    val feedback: String = "",
    val rating: Long = 0L,
    val teacherUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> {
        val cleanStudentUid = studentUid.ifBlank { uid }.take(128)
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "workspaceId" to wsId,
            "studentUid" to cleanStudentUid,
            "taskId" to taskId.take(128).ifBlank { "task_default" },
            "taskTitle" to taskTitle.take(120).ifBlank { "Performance Task" },
            "studentName" to studentName.take(80).ifBlank { "Student" },
            "section" to section.take(60).ifBlank { "Grade 11 - TechPro" },
            "caption" to caption.take(500),
            "photoUri" to photoUri.take(150000),
            "submittedAtText" to submittedAtText.take(50).ifBlank { "Today" },
            "status" to SubmissionStatus.PENDING_REVIEW.name,
            "creativityScore" to creativityScore.coerceIn(0L, 25L),
            "presentationScore" to presentationScore.coerceIn(0L, 25L),
            "timelinessScore" to timelinessScore.coerceIn(0L, 25L),
            "qualityScore" to qualityScore.coerceIn(0L, 25L),
            "totalScore" to totalScore.coerceIn(0L, 100L),
            "feedback" to feedback.take(500),
            "rating" to rating.coerceIn(0L, 5L),
            "teacherUid" to teacherUid.take(128).takeIf { it.isNotBlank() },
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class TaskReminderModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val targetUid: String = "",
    val taskId: String = "",
    val title: String = "",
    val message: String = "",
    val badgeLabel: String = "1h",
    val reminderType: String = ReminderType.ONE_HOUR.name,
    val acknowledged: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "workspaceId" to wsId,
            "targetUid" to targetUid.take(128).takeIf { it.isNotBlank() },
            "taskId" to taskId.take(128).ifBlank { "task_default" },
            "title" to title.take(120).ifBlank { "Task Deadline Reminder" },
            "message" to message.take(300).ifBlank { "Your performance task is due soon." },
            "badgeLabel" to badgeLabel.take(10).ifBlank { "1h" },
            "reminderType" to ReminderType.fromRaw(reminderType).name,
            "acknowledged" to acknowledged,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class DirectMessageModel(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workspaceId: String = DEFAULT_WORKSPACE_ID,
    val conversationId: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val studentId: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val section: String = "",
    val senderRole: String = UserRole.STUDENT.name,
    val senderName: String = "",
    val messageText: String = "",
    val sentAtMillis: Long = 0L,
    val sentAtText: String = "",
    val readByReceiver: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String, wsId: String = DEFAULT_WORKSPACE_ID): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to uid,
            "workspaceId" to wsId,
            "conversationId" to conversationId.take(128).ifBlank { "teacher_elena__stu_ana" },
            "teacherId" to teacherId.take(64).ifBlank { "teacher_elena" },
            "teacherName" to teacherName.take(80).ifBlank { "Ma'am Elena Cruz" },
            "studentId" to studentId.take(128).ifBlank { "stu_ana" },
            "studentUid" to studentUid.take(128).takeIf { it.isNotBlank() },
            "studentName" to studentName.take(80).ifBlank { "Student" },
            "section" to section.take(60).ifBlank { "Grade 11 - TechPro" },
            "senderRole" to UserRole.fromRaw(senderRole).name,
            "senderName" to senderName.take(80).ifBlank { "Pro-Track User" },
            "messageText" to messageText.take(1000).ifBlank { "Hello!" },
            "sentAtMillis" to sentAtMillis.coerceAtLeast(0L),
            "sentAtText" to sentAtText.take(50).ifBlank { "Just now" },
            "readByReceiver" to readByReceiver,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
