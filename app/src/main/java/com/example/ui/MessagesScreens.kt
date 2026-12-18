package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserRole
import com.example.data.local.DirectMessageEntity
import com.example.ui.components.AvatarVariant
import com.example.ui.components.CartoonAvatar
import com.example.ui.components.ProTrackTopBar
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.components.SectionCard
import com.example.ui.theme.ProAmber
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProBlueLight
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProMutedText
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProSlateText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private data class ChatThreadPreview(
    val teacherId: String,
    val teacherName: String,
    val studentId: String,
    val studentName: String,
    val section: String,
    val avatar: AvatarVariant,
    val displayTitle: String,
    val displaySubtitle: String,
    val lastMessage: String,
    val lastTime: String,
    val lastTimestamp: Long,
    val unreadCount: Int
)

fun countUnreadMessagesForRole(state: ProTrackUiState): Int {
    val isTeacher = state.session.role == UserRole.TEACHER
    return if (isTeacher) {
        state.messages.count { it.senderRole == UserRole.STUDENT.name && !it.readByReceiver }
    } else {
        val currentStudentId = resolveCurrentStudentId(state)
        state.messages.count {
            it.studentId == currentStudentId &&
                it.senderRole == UserRole.TEACHER.name &&
                !it.readByReceiver
        }
    }
}

private fun resolveCurrentStudentId(state: ProTrackUiState): String {
    val uid = Firebase.auth.currentUser?.uid.orEmpty()
    val matched = state.students.firstOrNull {
        (uid.isNotBlank() && (it.firebaseUid == uid || it.id == "stu_$uid")) ||
            it.studentCode.equals(state.session.emailOrCode, ignoreCase = true) ||
            it.fullName.equals(state.session.displayName, ignoreCase = true)
    }
    return when {
        matched != null -> matched.id
        uid.isNotBlank() -> "stu_$uid"
        else -> "stu_${state.session.emailOrCode.replace(Regex("[^a-zA-Z0-9]"), "_").ifBlank { "ana" }}"
    }
}

private fun resolveCurrentTeacherId(displayName: String): String =
    if (displayName.contains("Marco", ignoreCase = true)) "teacher_marco" else "teacher_elena"

@Composable
fun MessagesInboxScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val isTeacher = state.session.role == UserRole.TEACHER
    var query by remember { mutableStateOf("") }

    val threads: List<ChatThreadPreview> = remember(state.session, state.students, state.messages) {
        if (isTeacher) {
            val teacherId = resolveCurrentTeacherId(state.session.displayName)
            val teacherName = state.session.displayName.ifBlank { "Ma'am Elena Cruz" }
            val knownStudents = state.students.map {
                Triple(it.id, it.fullName, it.section)
            }.toMutableList()
            state.messages.forEach { msg ->
                if (knownStudents.none { it.first == msg.studentId }) {
                    knownStudents.add(Triple(msg.studentId, msg.studentName, msg.section))
                }
            }
            knownStudents.mapIndexed { idx, (stuId, stuName, sec) ->
                val convId = "${teacherId}__${stuId}"
                val threadMsgs = state.messages.filter { it.conversationId == convId }
                val latest = threadMsgs.maxByOrNull { it.sentAtMillis }
                val unread = threadMsgs.count { it.senderRole == UserRole.STUDENT.name && !it.readByReceiver }
                ChatThreadPreview(
                    teacherId = teacherId,
                    teacherName = teacherName,
                    studentId = stuId,
                    studentName = stuName,
                    section = sec,
                    avatar = if (idx % 2 == 0) AvatarVariant.STUDENT_GIRL else AvatarVariant.STUDENT_BOY,
                    displayTitle = stuName,
                    displaySubtitle = sec,
                    lastMessage = latest?.messageText ?: "Tap to message $stuName",
                    lastTime = latest?.sentAtText ?: "",
                    lastTimestamp = latest?.sentAtMillis ?: 0L,
                    unreadCount = unread
                )
            }.sortedWith(
                compareByDescending<ChatThreadPreview> { it.unreadCount }
                    .thenByDescending { it.lastTimestamp }
                    .thenBy { it.displayTitle }
            )
        } else {
            val studentId = resolveCurrentStudentId(state)
            val studentName = state.session.displayName.ifBlank { "Ana Santos" }
            val section = state.session.section.ifBlank { "Grade 11 - TechPro" }
            val defaultTeachers = mutableListOf(
                Triple("teacher_elena", "Ma'am Elena Cruz", "TLE Cookery & Food Services"),
                Triple("teacher_marco", "Sir Marco Villanueva", "TLE ICT & Carpentry")
            )
            state.messages.filter { it.studentId == studentId }.forEach { msg ->
                if (defaultTeachers.none { it.first == msg.teacherId }) {
                    defaultTeachers.add(Triple(msg.teacherId, msg.teacherName, "TLE Teacher"))
                }
            }
            defaultTeachers.mapIndexed { idx, (tId, tName, subject) ->
                val convId = "${tId}__${studentId}"
                val threadMsgs = state.messages.filter { it.conversationId == convId }
                val latest = threadMsgs.maxByOrNull { it.sentAtMillis }
                val unread = threadMsgs.count { it.senderRole == UserRole.TEACHER.name && !it.readByReceiver }
                ChatThreadPreview(
                    teacherId = tId,
                    teacherName = tName,
                    studentId = studentId,
                    studentName = studentName,
                    section = section,
                    avatar = if (idx % 2 == 0) AvatarVariant.TEACHER_WOMAN else AvatarVariant.TEACHER_MAN,
                    displayTitle = tName,
                    displaySubtitle = subject,
                    lastMessage = latest?.messageText ?: "Tap to send a message to $tName",
                    lastTime = latest?.sentAtText ?: "",
                    lastTimestamp = latest?.sentAtMillis ?: 0L,
                    unreadCount = unread
                )
            }.sortedWith(
                compareByDescending<ChatThreadPreview> { it.unreadCount }
                    .thenByDescending { it.lastTimestamp }
            )
        }
    }

    val filtered = threads.filter {
        query.isBlank() ||
            it.displayTitle.contains(query, ignoreCase = true) ||
            it.displaySubtitle.contains(query, ignoreCase = true) ||
            it.lastMessage.contains(query, ignoreCase = true)
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = "Messages",
                    subtitle = if (isTeacher) "Message Students" else "Message Teacher",
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ProBlue) },
                    placeholder = {
                        Text(
                            if (isTeacher) "Search student name or section..." else "Search teacher name...",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ProBlue,
                        unfocusedBorderColor = Color(0xFFBFDBFE)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("messages_search_input")
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = if (isTeacher) "Students (${filtered.size})" else "Teachers (${filtered.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = ProNavyText
                )
                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered, key = { "${it.teacherId}__${it.studentId}" }) { item ->
                        SectionCard(
                            onClick = {
                                viewModel.openChatConversation(
                                    teacherId = item.teacherId,
                                    teacherName = item.teacherName,
                                    studentId = item.studentId,
                                    studentName = item.studentName,
                                    section = item.section
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_thread_${if (isTeacher) item.studentId else item.teacherId}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                CartoonAvatar(
                                    variant = item.avatar,
                                    size = 46.dp,
                                    bgColor = if (isTeacher) ProBlueLight else Color(0xFFDCFCE7),
                                    borderColor = if (isTeacher) ProBlue else ProGreen
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = item.displayTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = ProNavyText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (item.lastTime.isNotBlank()) {
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = item.lastTime,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ProMutedText
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.displaySubtitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ProBlueDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = item.lastMessage,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (item.unreadCount > 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (item.unreadCount > 0) ProNavyText else ProSlateText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (item.unreadCount > 0) {
                                            Spacer(Modifier.width(8.dp))
                                            Badge(containerColor = ProAmber, contentColor = ProNavyText) {
                                                Text(
                                                    text = item.unreadCount.toString(),
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp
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
    }
}

@Composable
fun MessageChatScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val target = state.activeChatTarget
    val isTeacher = state.session.role == UserRole.TEACHER
    val peerName = if (isTeacher) target.studentName else target.teacherName
    val peerSubtitle = if (isTeacher) target.section else "TLE Teacher"

    val threadMessages = remember(state.messages, target.conversationId) {
        state.messages.filter { it.conversationId == target.conversationId }
            .sortedBy { it.sentAtMillis }
    }
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(threadMessages.size) {
        if (threadMessages.isNotEmpty()) {
            listState.animateScrollToItem(threadMessages.lastIndex)
        }
    }

    val quickReplies = if (isTeacher) {
        listOf("Good job!", "Please check the rubric", "Submit your photo before deadline")
    } else {
        listOf("Good morning Ma'am!", "Pwede mangutana sa task?", "Submitted na po!")
    }

    ProTrackWaveBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                ProTrackTopBar(
                    title = peerName,
                    subtitle = peerSubtitle,
                    showBack = true,
                    onBackOrMenuClick = { viewModel.navigateBack() }
                )
            },
            bottomBar = {
                Surface(
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickReplies) { preset ->
                                SuggestionChip(
                                    onClick = { viewModel.sendChatMessage(preset) },
                                    label = {
                                        Text(
                                            text = preset,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = ProBlueLight,
                                        labelColor = ProBlueDark
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                placeholder = {
                                    Text(
                                        text = "Message $peerName...",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                maxLines = 3,
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC),
                                    focusedBorderColor = ProBlue,
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input")
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = ProBlue,
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val msg = draft.trim()
                                        if (msg.isNotBlank()) {
                                            viewModel.sendChatMessage(msg)
                                            draft = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("chat_send_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send Message",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            if (threadMessages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp)
                ) {
                    SectionCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            CartoonAvatar(
                                variant = if (isTeacher) AvatarVariant.STUDENT_GIRL else AvatarVariant.TEACHER_WOMAN,
                                size = 58.dp
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Start chatting with $peerName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = ProNavyText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ask questions about TLE tasks, deadlines, or feedback.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ProSlateText
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    items(threadMessages, key = { it.id }) { msg ->
                        ChatBubble(
                            message = msg,
                            isMine = msg.senderRole == state.session.role.name
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: DirectMessageEntity,
    isMine: Boolean
) {
    Column(
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = if (isMine) ProBlue else Color.White,
            border = if (isMine) null else BorderStroke(1.5.dp, Color(0xFFBFDBFE)),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (!isMine) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = ProBlueDark
                    )
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    text = message.messageText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isMine) Color.White else ProNavyText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message.sentAtText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isMine) Color.White.copy(alpha = 0.85f) else ProMutedText,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
