package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.ReminderType
import com.example.data.SubmissionStatus
import com.example.data.TaskStatus
import com.example.data.TleArea
import com.example.data.UserRole
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_accounts")
data class LocalAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val emailOrCode: String,
    val passwordHash: String,
    val role: String,
    val section: String,
    val synced: Boolean = false
)

@Entity(tableName = "class_sections")
data class ClassSectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tleFocus: String,
    val studentCount: Int,
    val synced: Boolean = false
)

@Entity(tableName = "student_records")
data class StudentRecordEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val section: String,
    val studentCode: String,
    val progressPercent: Int,
    val completedCount: Int,
    val totalTasksCount: Int,
    val synced: Boolean = false,
    val firebaseUid: String = "",
    val photoUri: String = ""
)

@Entity(tableName = "performance_tasks")
data class PerformanceTaskEntity(
    @PrimaryKey val id: String,
    val tleArea: String,
    val title: String,
    val instructions: String,
    val section: String,
    val deadlineText: String,
    val deadlineMillis: Long,
    val status: String,
    val synced: Boolean = false
)

@Entity(tableName = "task_submissions")
data class TaskSubmissionEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val taskTitle: String,
    val studentName: String,
    val section: String,
    val caption: String,
    val photoUri: String,
    val submittedAtText: String,
    val status: String,
    val creativityScore: Int,
    val presentationScore: Int,
    val timelinessScore: Int,
    val qualityScore: Int,
    val totalScore: Int,
    val feedback: String,
    val rating: Int,
    val synced: Boolean = false,
    val studentUid: String = ""
)

@Entity(tableName = "task_reminders")
data class TaskReminderEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val title: String,
    val message: String,
    val badgeLabel: String,
    val reminderType: String,
    val acknowledged: Boolean = false,
    val synced: Boolean = false
)

@Entity(tableName = "direct_messages")
data class DirectMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val teacherId: String,
    val teacherName: String,
    val studentId: String,
    val studentName: String,
    val section: String,
    val senderRole: String,
    val senderName: String,
    val messageText: String,
    val sentAtMillis: Long,
    val sentAtText: String,
    val readByReceiver: Boolean = false,
    val synced: Boolean = false,
    val studentUid: String = ""
)

@Dao
interface ProTrackDao {
    @Query("SELECT * FROM local_accounts")
    fun observeAccounts(): Flow<List<LocalAccountEntity>>

    @Query("SELECT * FROM local_accounts WHERE LOWER(emailOrCode) = LOWER(:identifier) AND role = :role LIMIT 1")
    suspend fun findAccount(identifier: String, role: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE LOWER(emailOrCode) = LOWER(:identifier) LIMIT 1")
    suspend fun findAnyAccount(identifier: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: LocalAccountEntity)

    @Query("SELECT * FROM local_accounts WHERE role = :role")
    suspend fun getAccountsByRole(role: String): List<LocalAccountEntity>

    @Query("DELETE FROM local_accounts WHERE id = :id")
    suspend fun deleteAccountById(id: String)

    @Query("SELECT * FROM class_sections ORDER BY name ASC")
    fun observeClasses(): Flow<List<ClassSectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClass(section: ClassSectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClasses(sections: List<ClassSectionEntity>)

    @Query("SELECT * FROM student_records ORDER BY fullName ASC")
    fun observeStudents(): Flow<List<StudentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentRecordEntity>)

    @Query("SELECT * FROM performance_tasks ORDER BY deadlineMillis ASC")
    fun observeTasks(): Flow<List<PerformanceTaskEntity>>

    @Query("SELECT * FROM performance_tasks")
    suspend fun getAllTasksSync(): List<PerformanceTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: PerformanceTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(tasks: List<PerformanceTaskEntity>)

    @Query("DELETE FROM performance_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)

    @Query("SELECT * FROM task_submissions ORDER BY id DESC")
    fun observeSubmissions(): Flow<List<TaskSubmissionEntity>>

    @Query("SELECT * FROM task_submissions")
    suspend fun getAllSubmissionsSync(): List<TaskSubmissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubmission(submission: TaskSubmissionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubmissions(submissions: List<TaskSubmissionEntity>)

    @Query("SELECT * FROM task_reminders ORDER BY id ASC")
    fun observeReminders(): Flow<List<TaskReminderEntity>>

    @Query("SELECT * FROM task_reminders")
    suspend fun getAllRemindersSync(): List<TaskReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: TaskReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminders(reminders: List<TaskReminderEntity>)

    @Query("SELECT COUNT(*) FROM performance_tasks")
    suspend fun countTasks(): Int

    @Query("SELECT * FROM class_sections")
    suspend fun getAllClassesSync(): List<ClassSectionEntity>

    @Query("SELECT * FROM student_records")
    suspend fun getAllStudentsSync(): List<StudentRecordEntity>

    @Query("SELECT * FROM direct_messages ORDER BY sentAtMillis ASC")
    fun observeMessages(): Flow<List<DirectMessageEntity>>

    @Query("SELECT * FROM direct_messages ORDER BY sentAtMillis ASC")
    suspend fun getAllMessagesSync(): List<DirectMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: DirectMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(messages: List<DirectMessageEntity>)

    @Query("UPDATE direct_messages SET readByReceiver = 1, synced = 0 WHERE conversationId = :conversationId AND senderRole != :viewerRole AND readByReceiver = 0")
    suspend fun markConversationRead(conversationId: String, viewerRole: String)

    @Query("SELECT COUNT(*) FROM direct_messages")
    suspend fun countMessages(): Int
}

@Database(
    entities = [
        LocalAccountEntity::class,
        ClassSectionEntity::class,
        StudentRecordEntity::class,
        PerformanceTaskEntity::class,
        TaskSubmissionEntity::class,
        TaskReminderEntity::class,
        DirectMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class ProTrackDatabase : RoomDatabase() {
    abstract fun dao(): ProTrackDao

    companion object {
        @Volatile
        private var INSTANCE: ProTrackDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `direct_messages` (
                        `id` TEXT NOT NULL,
                        `conversationId` TEXT NOT NULL,
                        `teacherId` TEXT NOT NULL,
                        `teacherName` TEXT NOT NULL,
                        `studentId` TEXT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `section` TEXT NOT NULL,
                        `senderRole` TEXT NOT NULL,
                        `senderName` TEXT NOT NULL,
                        `messageText` TEXT NOT NULL,
                        `sentAtMillis` INTEGER NOT NULL,
                        `sentAtText` TEXT NOT NULL,
                        `readByReceiver` INTEGER NOT NULL,
                        `synced` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `student_records` ADD COLUMN `firebaseUid` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_records` ADD COLUMN `photoUri` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `task_submissions` ADD COLUMN `studentUid` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `direct_messages` ADD COLUMN `studentUid` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): ProTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProTrackDatabase::class.java,
                    "protrack_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedIfEmpty(dao: ProTrackDao) {
            dao.deleteAccountById("acc_teacher_1")
            dao.deleteAccountById("acc_student_1")
            seedDefaultTeacherIfNeeded(dao)
            seedStarterMessagesIfNeeded(dao)
            if (dao.countTasks() > 0) return

            dao.upsertClasses(
                listOf(
                    ClassSectionEntity("cls_techpro", "Grade 11 - TechPro", TleArea.COOKERY.displayName, 24, synced = true),
                    ClassSectionEntity("cls_stem", "Grade 11 - STEM", TleArea.ICT.displayName, 28, synced = true),
                    ClassSectionEntity("cls_cookery", "Grade 11 - Cookery", TleArea.FOOD_SERVICES.displayName, 22, synced = true),
                    ClassSectionEntity("cls_ict", "Grade 10 - ICT", TleArea.ICT.displayName, 30, synced = true)
                )
            )

            dao.upsertStudents(
                listOf(
                    StudentRecordEntity("stu_juan", "Juan Dela Cruz", "Grade 11 - TechPro", "2025-1002", 85, 8, 10, synced = true),
                    StudentRecordEntity("stu_mara", "Mara Santos", "Grade 11 - TechPro", "2025-1003", 90, 9, 10, synced = true),
                    StudentRecordEntity("stu_pedro", "Pedro Reyes", "Grade 11 - TechPro", "2025-1004", 70, 7, 10, synced = true),
                    StudentRecordEntity("stu_ana", "Ana Santos", "Grade 11 - TechPro", "2025-1001", 85, 8, 10, synced = true)
                )
            )

            val now = System.currentTimeMillis()
            dao.upsertTasks(
                listOf(
                    PerformanceTaskEntity(
                        id = "task_healthy_salad",
                        tleArea = TleArea.COOKERY.displayName,
                        title = "Prepare a Healthy Salad",
                        instructions = "Follow the recipe, observe proper food safety and hygiene, plate attractively, and submit a clear photo.",
                        section = "Grade 11 - TechPro",
                        deadlineText = "Apr 30, 2025",
                        deadlineMillis = now + 3_600_000L,
                        status = TaskStatus.PENDING.name,
                        synced = true
                    ),
                    PerformanceTaskEntity(
                        id = "task_baking_pastry",
                        tleArea = TleArea.COOKERY.displayName,
                        title = "Baking Pastry Dishes",
                        instructions = "Prepare flaky crust pastry using accurate measurements and submit before/after photos.",
                        section = "Grade 11 - TechPro",
                        deadlineText = "May 1, 2025",
                        deadlineMillis = now + 86_400_000L,
                        status = TaskStatus.ASSIGNED.name,
                        synced = true
                    ),
                    PerformanceTaskEntity(
                        id = "task_poster_layout",
                        tleArea = TleArea.ICT.displayName,
                        title = "Digital Infographic Layout",
                        instructions = "Design a clean safety poster in Canva/Figma exporting PNG evidence.",
                        section = "Grade 11 - STEM",
                        deadlineText = "May 5, 2025",
                        deadlineMillis = now + 172_800_000L,
                        status = TaskStatus.COMPLETED.name,
                        synced = true
                    ),
                    PerformanceTaskEntity(
                        id = "task_table_setting",
                        tleArea = TleArea.FOOD_SERVICES.displayName,
                        title = "Formal Table Setting",
                        instructions = "Arrange complete cutlery, glassware, and folded napkin following standard service rules.",
                        section = "Grade 11 - Cookery",
                        deadlineText = "May 8, 2025",
                        deadlineMillis = now + 259_200_000L,
                        status = TaskStatus.ASSIGNED.name,
                        synced = true
                    )
                )
            )

            dao.upsertSubmissions(
                listOf(
                    TaskSubmissionEntity(
                        id = "sub_juan_salad",
                        taskId = "task_healthy_salad",
                        taskTitle = "Prepare a Healthy Salad",
                        studentName = "Juan Dela Cruz",
                        section = "Grade 11 - TechPro",
                        caption = "Fresh garden salad with cucumber, cherry tomatoes, lettuce, and lemon vinaigrette.",
                        photoUri = "sample://salad",
                        submittedAtText = "Apr 22, 2025 • 2:34 PM",
                        status = SubmissionStatus.PENDING_REVIEW.name,
                        creativityScore = 25,
                        presentationScore = 25,
                        timelinessScore = 25,
                        qualityScore = 25,
                        totalScore = 100,
                        feedback = "",
                        rating = 0,
                        synced = true
                    ),
                    TaskSubmissionEntity(
                        id = "sub_ana_poster",
                        taskId = "task_poster_layout",
                        taskTitle = "Digital Infographic Layout",
                        studentName = "Ana Santos",
                        section = "Grade 11 - TechPro",
                        caption = "Completed TLE workshop safety infographic with high-contrast labels.",
                        photoUri = "sample://salad",
                        submittedAtText = "Apr 19, 2025 • 4:10 PM",
                        status = SubmissionStatus.APPROVED.name,
                        creativityScore = 24,
                        presentationScore = 25,
                        timelinessScore = 25,
                        qualityScore = 24,
                        totalScore = 98,
                        feedback = "Excellent work! Clean presentation and timely submission.",
                        rating = 5,
                        synced = true
                    )
                )
            )

            dao.upsertReminders(
                listOf(
                    TaskReminderEntity(
                        id = "rem_1h",
                        taskId = "task_healthy_salad",
                        title = "Task deadline soon",
                        message = "Your performance task is due in 1 hour! Please submit.",
                        badgeLabel = "1h",
                        reminderType = ReminderType.ONE_HOUR.name,
                        acknowledged = false,
                        synced = true
                    ),
                    TaskReminderEntity(
                        id = "rem_30m",
                        taskId = "task_healthy_salad",
                        title = "30m Deadline reminder",
                        message = "Only 30 minutes left. Finish and submit now.",
                        badgeLabel = "30m",
                        reminderType = ReminderType.THIRTY_MIN.name,
                        acknowledged = false,
                        synced = true
                    ),
                    TaskReminderEntity(
                        id = "rem_10m",
                        taskId = "task_healthy_salad",
                        title = "10m Final reminder",
                        message = "Final reminder! Task is due in 10 minutes. Submit immediately.",
                        badgeLabel = "10m",
                        reminderType = ReminderType.TEN_MIN.name,
                        acknowledged = false,
                        synced = true
                    )
                )
            )
        }

        suspend fun seedDefaultTeacherIfNeeded(dao: ProTrackDao) {
            if (dao.getAccountsByRole(UserRole.TEACHER.name).isNotEmpty()) return
            dao.upsertAccount(
                LocalAccountEntity(
                    id = "acc_teacher_default",
                    fullName = "Teacher",
                    emailOrCode = "lumilisroberto@gmail.com",
                    passwordHash = "b3475cc6845f553ed536c58e6377aec2d49300e91a3700f55193b1f244d94a6a",
                    role = UserRole.TEACHER.name,
                    section = "Grade 11 - TechPro",
                    synced = true
                )
            )
        }

        suspend fun seedStarterMessagesIfNeeded(dao: ProTrackDao) {
            if (dao.countMessages() > 0) return
            val base = System.currentTimeMillis() - 1_800_000L
            dao.upsertMessages(
                listOf(
                    DirectMessageEntity(
                        id = "msg_seed_1",
                        conversationId = "teacher_elena__stu_ana",
                        teacherId = "teacher_elena",
                        teacherName = "Ma'am Elena Cruz",
                        studentId = "stu_ana",
                        studentName = "Ana Santos",
                        section = "Grade 11 - TechPro",
                        senderRole = UserRole.TEACHER.name,
                        senderName = "Ma'am Elena Cruz",
                        messageText = "Good morning Ana! Reminder to upload your Healthy Salad photo before 5 PM.",
                        sentAtMillis = base,
                        sentAtText = "9:15 AM",
                        readByReceiver = false,
                        synced = true
                    ),
                    DirectMessageEntity(
                        id = "msg_seed_2",
                        conversationId = "teacher_elena__stu_juan",
                        teacherId = "teacher_elena",
                        teacherName = "Ma'am Elena Cruz",
                        studentId = "stu_juan",
                        studentName = "Juan Dela Cruz",
                        section = "Grade 11 - TechPro",
                        senderRole = UserRole.STUDENT.name,
                        senderName = "Juan Dela Cruz",
                        messageText = "Good morning Ma'am! Na-submit na nako ang akong garden salad evidence.",
                        sentAtMillis = base + 300_000L,
                        sentAtText = "9:20 AM",
                        readByReceiver = false,
                        synced = true
                    )
                )
            )
        }
    }
}
