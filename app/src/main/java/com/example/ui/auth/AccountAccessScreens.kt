package com.example.ui.auth

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserRole
import com.example.ui.AppScreen
import com.example.ui.ProTrackUiState
import com.example.ui.ProTrackViewModel
import com.example.ui.components.AvatarVariant
import com.example.ui.components.CartoonAvatar
import com.example.ui.components.ProTrackLogoCrest
import com.example.ui.components.ProTrackTwoToneTitle
import com.example.ui.components.ProTrackWaveBackground
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueBright
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProGreenDark
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProSlateText
import kotlinx.coroutines.delay

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = ProBlue,
    unfocusedBorderColor = Color(0xFFBFDBFE),
    focusedTextColor = ProNavyText,
    unfocusedTextColor = ProNavyText
)

private val authInputTextStyle = TextStyle(
    fontSize = 14.5.sp,
    fontWeight = FontWeight.Bold
)

private fun isEmulatorEnvironment(): Boolean {
    return Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.MODEL.contains("google_sdk", ignoreCase = true) ||
        Build.MODEL.contains("emulator", ignoreCase = true) ||
        Build.MODEL.contains("Android SDK built for", ignoreCase = true) ||
        Build.MANUFACTURER.contains("Genymotion", ignoreCase = true) ||
        Build.HARDWARE.contains("goldfish", ignoreCase = true) ||
        Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
        Build.PRODUCT.contains("sdk", ignoreCase = true) ||
        Build.PRODUCT.contains("emulator", ignoreCase = true) ||
        (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
}

// 1. Splash Screen (Fits entire user-provided Splash Screen artwork cleanly on screen)
@Composable
fun SplashScreen(skipDelay: Boolean = false, onDone: () -> Unit) {
    LaunchedEffect(skipDelay) {
        if (!skipDelay) {
            delay(2500L)
        }
        onDone()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0048C8),
                        Color(0xFF0284C7),
                        Color(0xFF0B6BD6),
                        Color(0xFF00329E)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clickable { onDone() }
    ) {
        Image(
            painter = painterResource(id = R.drawable.pro_track_splash),
            contentDescription = "PRO-TRACK Splash Screen",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// 2. Welcome Screen (Keeps large Splash/Welcome sizes + adds small top-right Install pill in preview only)
@Composable
fun WelcomeScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    val context = LocalContext.current
    val showInstallButton = remember { isEmulatorEnvironment() }
    var showInstallGuide by remember { mutableStateOf(false) }

    ProTrackWaveBackground(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            if (showInstallButton) {
                Surface(
                    onClick = { showInstallGuide = true },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, ProBlue),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 12.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("welcome_install_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Install App",
                            tint = ProBlueDark,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Install",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = ProBlueDark
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 28.dp,
                        end = 28.dp,
                        top = if (showInstallButton) 52.dp else 24.dp,
                        bottom = 24.dp
                    )
            ) {
                ProTrackLogoCrest(size = 176.dp)
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "Welcome to",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = ProNavyText,
                    textAlign = TextAlign.Center
                )
                ProTrackTwoToneTitle(fontSize = 44.sp, italic = true)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Choose your role",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = ProSlateText,
                    modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.ROLE_SELECTION) }
                )
                Spacer(Modifier.height(28.dp))

                // Green Teacher Button
                Button(
                    onClick = { viewModel.chooseRole(UserRole.TEACHER) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .testTag("welcome_teacher_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Teacher",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = "Teacher",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Blue Student Button
                Button(
                    onClick = { viewModel.chooseRole(UserRole.STUDENT) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .testTag("welcome_student_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Student",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = "Student",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
                Spacer(Modifier.height(36.dp))
            }
        }
    }

    if (showInstallGuide) {
        AlertDialog(
            onDismissRequest = { showInstallGuide = false },
            title = {
                Text(
                    text = "Install PRO-TRACK on Phone",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = ProNavyText
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "1. In AI Studio, click the Download icon (top-right) to download the ZIP project.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ProSlateText
                    )
                    Text(
                        text = "2. Open the extracted folder in Android Studio, then select Build > Generate App Bundles or APKs > Build APK(s).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ProSlateText
                    )
                    Text(
                        text = "3. Send the APK to your Android phone and open it to install. Once installed on your phone, this Install button automatically disappears.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ProBlueDark
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showInstallGuide = false
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Install PRO-TRACK Android App"
                            )
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "PRO-TRACK Android App (TLE Performance Task Tracker). Build the APK from Android Studio (Build > Build APK(s)) and install on Android 10+ devices."
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Install Guide"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProGreen)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Steps", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInstallGuide = false }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// 3. Role Selection
@Composable
fun RoleSelectionScreen(viewModel: ProTrackViewModel) {
    BackHandler { viewModel.navigateBack() }
    AuthScaffold(
        title = "Select Account Type",
        subtitle = null,
        onBack = { viewModel.navigateBack() }
    ) {
        Text(
            text = "Select Account Type",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = ProNavyText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                onClick = { viewModel.navigateTo(AppScreen.TEACHER_LOGIN) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ProGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 186.dp)
                    .testTag("role_teacher_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    CartoonAvatar(
                        variant = AvatarVariant.TEACHER_MAN,
                        size = 84.dp,
                        bgColor = Color.White,
                        borderColor = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Teacher\nLogin",
                        fontSize = 17.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Card(
                onClick = { viewModel.navigateTo(AppScreen.STUDENT_REGISTER) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ProBlue),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 186.dp)
                    .testTag("role_student_register_card")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    CartoonAvatar(
                        variant = AvatarVariant.STUDENT_CAP,
                        size = 84.dp,
                        bgColor = Color.White,
                        borderColor = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Student\nRegister",
                        fontSize = 17.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        TextButton(
            onClick = { viewModel.navigateTo(AppScreen.STUDENT_LOGIN) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Already registered? Student Login",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = ProBlue
            )
        }
    }
}

// 4. Teacher Login
@Composable
fun TeacherLoginScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Teacher Login",
        subtitle = "Sign in with Gmail or your saved email & password",
        onBack = { viewModel.navigateBack() }
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address", fontWeight = FontWeight.Black) },
            placeholder = { Text("your.email@gmail.com") },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teacher_email_input")
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", fontWeight = FontWeight.Black) },
            placeholder = { Text("Enter password") },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password",
                        tint = ProBlueDark
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teacher_password_input")
        )

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { viewModel.loginLocal(UserRole.TEACHER, email, password) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("teacher_login_button")
        ) {
            Text(
                text = "Login",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { viewModel.navigateTo(AppScreen.FORGOT_PASSWORD) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "Forgot Password?",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Black,
                color = ProBlue
            )
        }

        Spacer(Modifier.height(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            GoogleSignInButton(
                label = "Log in with Gmail",
                compact = true,
                onAuthSuccess = { name, authEmail ->
                    viewModel.onGoogleAuthenticated(UserRole.TEACHER, name, authEmail)
                },
                onAuthError = { viewModel.showBanner(it) },
                modifier = Modifier.testTag("teacher_gmail_login_button")
            )
        }
    }
}

// 5. Student Register (Full Name, Student Section / Grade, Student ID + Register with Gmail)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentRegisterScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    val sectionSuggestions = remember(state.classes) {
        (state.classes.map { it.name } + listOf("Grade 11 - TechPro", "Grade 10 - Narra", "Grade 9 - Rizal"))
            .distinct()
    }
    var fullName by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(sectionSuggestions.firstOrNull() ?: "Grade 11 - TechPro") }
    var sectionMenuExpanded by remember { mutableStateOf(false) }
    var studentId by remember { mutableStateOf("") }

    AuthScaffold(
        title = "Student Registration",
        subtitle = "Create your account with Gmail",
        onBack = { viewModel.navigateBack() }
    ) {
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name", fontWeight = FontWeight.Black) },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_fullname_input")
        )
        Spacer(Modifier.height(12.dp))
        ExposedDropdownMenuBox(
            expanded = sectionMenuExpanded,
            onExpandedChange = { sectionMenuExpanded = !sectionMenuExpanded }
        ) {
            OutlinedTextField(
                value = section,
                onValueChange = { section = it },
                label = { Text("Student Section / Grade", fontWeight = FontWeight.Black) },
                textStyle = authInputTextStyle,
                leadingIcon = { Icon(Icons.Default.Class, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionMenuExpanded)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = authFieldColors(),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                    .fillMaxWidth()
                    .testTag("register_section_input")
            )
            ExposedDropdownMenu(
                expanded = sectionMenuExpanded,
                onDismissRequest = { sectionMenuExpanded = false }
            ) {
                sectionSuggestions.forEach { sec ->
                    DropdownMenuItem(
                        text = { Text(sec, fontWeight = FontWeight.Bold) },
                        onClick = {
                            section = sec
                            sectionMenuExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = studentId,
            onValueChange = { studentId = it },
            label = { Text("Student ID (Optional)", fontWeight = FontWeight.Black) },
            placeholder = { Text("Optional (e.g. 2025-1009)") },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_student_id_input")
        )
        Spacer(Modifier.height(20.dp))
        GoogleSignInButton(
            label = "Register with Gmail",
            filled = true,
            preCheck = {
                when {
                    fullName.isBlank() -> {
                        viewModel.showBanner("Please enter your Full Name.")
                        false
                    }
                    section.isBlank() -> {
                        viewModel.showBanner("Please enter your Student Section / Grade.")
                        false
                    }
                    else -> true
                }
            },
            onAuthSuccess = { _, email ->
                viewModel.registerStudentWithGmail(fullName, section, studentId, email)
            },
            onAuthError = { msg -> viewModel.showBanner(msg) },
            modifier = Modifier.testTag("student_register_gmail_button")
        )
    }
}

// 6. Student Login
@Composable
fun StudentLoginScreen(
    state: ProTrackUiState,
    viewModel: ProTrackViewModel
) {
    BackHandler { viewModel.navigateBack() }
    var studentIdOrEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AuthScaffold(
        title = "Student Login",
        subtitle = "Sign in with Gmail or your registered account",
        onBack = { viewModel.navigateBack() }
    ) {
        OutlinedTextField(
            value = studentIdOrEmail,
            onValueChange = { studentIdOrEmail = it },
            label = { Text("Student ID or Email", fontWeight = FontWeight.Black) },
            placeholder = { Text("Enter Student ID or Email") },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_id_login_input")
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", fontWeight = FontWeight.Black) },
            placeholder = { Text("Enter password") },
            textStyle = authInputTextStyle,
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password",
                        tint = ProBlueDark
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = authFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_password_login_input")
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { viewModel.loginLocal(UserRole.STUDENT, studentIdOrEmail, password) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("student_login_button")
        ) {
            Text(
                text = "Login",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(onClick = { viewModel.navigateTo(AppScreen.FORGOT_PASSWORD) }) {
                Text(
                    text = "Forgot Password?",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = ProBlue
                )
            }
            TextButton(onClick = { viewModel.navigateTo(AppScreen.STUDENT_REGISTER) }) {
                Text(
                    text = "Register",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = ProGreenDark
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            GoogleSignInButton(
                label = "Log in with Gmail",
                compact = true,
                onAuthSuccess = { name, email ->
                    viewModel.onGoogleAuthenticated(UserRole.STUDENT, name, email)
                },
                onAuthError = { viewModel.showBanner(it) },
                modifier = Modifier.testTag("student_gmail_login_button")
            )
        }
    }
}

// 7. Forgot Password
@Composable
fun ForgotPasswordScreen(viewModel: ProTrackViewModel) {
    BackHandler { viewModel.navigateBack() }
    var identifier by remember { mutableStateOf("") }

    AuthScaffold(
        title = "Forgot Password",
        subtitle = null,
        onBack = { viewModel.navigateBack() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(Modifier.height(6.dp))
            Icon(
                imageVector = Icons.Default.Email,
                contentDescription = "Reset Password",
                tint = ProBlue,
                modifier = Modifier.size(62.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Enter your email or Student ID to reset your password.",
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Black,
                color = ProNavyText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Email / Student ID", fontWeight = FontWeight.Black) },
                textStyle = authInputTextStyle,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ProBlueDark, modifier = Modifier.size(22.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = authFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forgot_password_input")
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { viewModel.sendPasswordReset(identifier) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ProGreen),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("send_reset_link_button")
            ) {
                Text(
                    text = "Send Reset Link",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ProTrackWaveBackground(
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(Brush.horizontalGradient(listOf(ProBlueDark, ProBlue, ProBlueBright)))
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White.copy(alpha = 0.94f),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    content = content
                )
                Spacer(Modifier.height(44.dp))
            }
        }
    }
}
