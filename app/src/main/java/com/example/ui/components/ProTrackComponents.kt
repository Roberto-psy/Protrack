package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ReminderType
import com.example.data.local.AppBackgroundTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.example.ui.theme.ProAmber
import com.example.ui.theme.ProBlue
import com.example.ui.theme.ProBlueBright
import com.example.ui.theme.ProBlueDark
import com.example.ui.theme.ProBlueLight
import com.example.ui.theme.ProBorder
import com.example.ui.theme.ProGreen
import com.example.ui.theme.ProGreenBright
import com.example.ui.theme.ProGreenDark
import com.example.ui.theme.ProMutedText
import com.example.ui.theme.ProNavyText
import com.example.ui.theme.ProSlateText

enum class AvatarVariant {
    TEACHER_MAN,
    TEACHER_WOMAN,
    STUDENT_BOY,
    STUDENT_GIRL,
    STUDENT_CAP
}

val LocalAppBackgroundTheme = compositionLocalOf { AppBackgroundTheme.SKY_CLOUDS }
val LocalProTrackRefreshHandler = compositionLocalOf<(() -> Unit)?> { null }
val LocalProTrackIsSyncing = compositionLocalOf { false }

private enum class BackgroundMotif { NONE, COOKERY, TLE }

private data class BackgroundPalette(
    val skyStops: List<Color>,
    val beamColor: Color,
    val cloudAlphaScale: Float,
    val waveBack: List<Color>,
    val waveFront: List<Color>,
    val motif: BackgroundMotif = BackgroundMotif.NONE
)

private fun paletteForTheme(theme: AppBackgroundTheme): BackgroundPalette = when (theme) {
    AppBackgroundTheme.SKY_CLOUDS -> BackgroundPalette(
        skyStops = listOf(Color(0xFFBCE3FF), Color(0xFFE3F3FF), Color(0xFFF6FBFF), Color(0xFFD6EEFF)),
        beamColor = Color(0xFF60A5FA).copy(alpha = 0.45f),
        cloudAlphaScale = 1f,
        waveBack = listOf(ProGreen, ProGreenBright),
        waveFront = listOf(ProBlueDark, ProBlue, ProBlueBright)
    )
    AppBackgroundTheme.COOKERY_KITCHEN -> BackgroundPalette(
        skyStops = listOf(Color(0xFFFFE4C4), Color(0xFFFFF3E0), Color(0xFFFFFBF2), Color(0xFFFDE68A)),
        beamColor = Color(0xFFFB923C).copy(alpha = 0.30f),
        cloudAlphaScale = 0.65f,
        waveBack = listOf(Color(0xFF16A34A), Color(0xFF4ADE80)),
        waveFront = listOf(Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFFB923C)),
        motif = BackgroundMotif.COOKERY
    )
    AppBackgroundTheme.TLE_WORKSHOP -> BackgroundPalette(
        skyStops = listOf(Color(0xFFCCFBF1), Color(0xFFE0F2FE), Color(0xFFF0FDF4), Color(0xFFBAE6FD)),
        beamColor = Color(0xFF0EA5E9).copy(alpha = 0.32f),
        cloudAlphaScale = 0.60f,
        waveBack = listOf(Color(0xFF0D9488), Color(0xFF2DD4BF)),
        waveFront = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF38BDF8)),
        motif = BackgroundMotif.TLE
    )
    AppBackgroundTheme.EMERALD_WAVES -> BackgroundPalette(
        skyStops = listOf(Color(0xFFA7F3D0), Color(0xFFD1FAE5), Color(0xFFECFDF5), Color(0xFFBBF7D0)),
        beamColor = Color(0xFF34D399).copy(alpha = 0.45f),
        cloudAlphaScale = 0.9f,
        waveBack = listOf(Color(0xFF15803D), Color(0xFF22C55E)),
        waveFront = listOf(Color(0xFF065F46), Color(0xFF059669), Color(0xFF10B981))
    )
    AppBackgroundTheme.ROYAL_OCEAN -> BackgroundPalette(
        skyStops = listOf(Color(0xFF7DD3FC), Color(0xFFBAE6FD), Color(0xFFE0F2FE), Color(0xFF93C5FD)),
        beamColor = Color(0xFF2563EB).copy(alpha = 0.40f),
        cloudAlphaScale = 1f,
        waveBack = listOf(Color(0xFF0284C7), Color(0xFF38BDF8)),
        waveFront = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF2563EB))
    )
    AppBackgroundTheme.SUNSET_GLOW -> BackgroundPalette(
        skyStops = listOf(Color(0xFFFED7AA), Color(0xFFFFEDD5), Color(0xFFFFF7ED), Color(0xFFFDE68A)),
        beamColor = Color(0xFFF59E0B).copy(alpha = 0.35f),
        cloudAlphaScale = 0.95f,
        waveBack = listOf(Color(0xFFF59E0B), Color(0xFFFBBF24)),
        waveFront = listOf(Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFFB923C))
    )
    AppBackgroundTheme.LAVENDER_BREEZE -> BackgroundPalette(
        skyStops = listOf(Color(0xFFDDD6FE), Color(0xFFEDE9FE), Color(0xFFF5F3FF), Color(0xFFE0E7FF)),
        beamColor = Color(0xFF8B5CF6).copy(alpha = 0.35f),
        cloudAlphaScale = 0.95f,
        waveBack = listOf(Color(0xFF7C3AED), Color(0xFFA78BFA)),
        waveFront = listOf(Color(0xFF4C1D95), Color(0xFF6D28D9), Color(0xFF8B5CF6))
    )
    AppBackgroundTheme.CLEAN_WHITE -> BackgroundPalette(
        skyStops = listOf(Color.White, Color(0xFFF8FAFC), Color(0xFFF1F5F9), Color(0xFFE2E8F0)),
        beamColor = Color(0xFFCBD5E1).copy(alpha = 0.25f),
        cloudAlphaScale = 0f,
        waveBack = listOf(Color(0xFF86EFAC), Color(0xFF4ADE80)),
        waveFront = listOf(Color(0xFF60A5FA), Color(0xFF3B82F6), Color(0xFF93C5FD))
    )
}

@Composable
fun ProTrackWaveBackground(
    modifier: Modifier = Modifier,
    themeOverride: AppBackgroundTheme? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val activeTheme = themeOverride ?: LocalAppBackgroundTheme.current
    val palette = paletteForTheme(activeTheme)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.skyStops))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft top-left sunbeam streak
            val cornerBlue = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.45f, 0f)
                quadraticTo(w * 0.24f, h * 0.12f, 0f, h * 0.20f)
                close()
            }
            drawPath(
                path = cornerBlue,
                brush = Brush.linearGradient(
                    colors = listOf(palette.beamColor, Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.45f, h * 0.20f)
                )
            )

            // Fluffy multi-puff clouds when enabled for the theme
            if (palette.cloudAlphaScale > 0f) {
                fun drawCloud(cx: Float, cy: Float, scale: Float, alpha: Float) {
                    val c = Color.White.copy(alpha = (alpha * palette.cloudAlphaScale).coerceIn(0f, 1f))
                    drawCircle(color = c, radius = w * 0.12f * scale, center = Offset(cx, cy))
                    drawCircle(color = c, radius = w * 0.095f * scale, center = Offset(cx - w * 0.09f * scale, cy + w * 0.03f * scale))
                    drawCircle(color = c, radius = w * 0.10f * scale, center = Offset(cx + w * 0.095f * scale, cy + w * 0.025f * scale))
                    drawCircle(color = c, radius = w * 0.075f * scale, center = Offset(cx - w * 0.16f * scale, cy + w * 0.055f * scale))
                    drawCircle(color = c, radius = w * 0.075f * scale, center = Offset(cx + w * 0.16f * scale, cy + w * 0.055f * scale))
                    drawRoundRect(
                        color = c,
                        topLeft = Offset(cx - w * 0.20f * scale, cy + w * 0.02f * scale),
                        size = Size(w * 0.40f * scale, w * 0.11f * scale),
                        cornerRadius = CornerRadius(w * 0.06f * scale, w * 0.06f * scale)
                    )
                }

                drawCloud(cx = w * 0.16f, cy = h * 0.17f, scale = 1.05f, alpha = 0.85f)
                drawCloud(cx = w * 0.82f, cy = h * 0.22f, scale = 1.25f, alpha = 0.88f)
                drawCloud(cx = w * 0.50f, cy = h * 0.36f, scale = 0.90f, alpha = 0.65f)
                drawCloud(cx = w * 0.14f, cy = h * 0.58f, scale = 1.15f, alpha = 0.78f)
                drawCloud(cx = w * 0.86f, cy = h * 0.68f, scale = 1.10f, alpha = 0.82f)
                drawCloud(cx = w * 0.48f, cy = h * 0.82f, scale = 1.35f, alpha = 0.75f)
            }

            // Decorative Cookery (Pang-Luto) or TLE Workshop (Pang-TLE) motifs
            fun drawChefHat(cx: Float, cy: Float, s: Float, tint: Color) {
                drawCircle(color = tint, radius = s * 0.32f, center = Offset(cx - s * 0.24f, cy - s * 0.22f))
                drawCircle(color = tint, radius = s * 0.38f, center = Offset(cx, cy - s * 0.32f))
                drawCircle(color = tint, radius = s * 0.32f, center = Offset(cx + s * 0.24f, cy - s * 0.22f))
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.36f, cy - s * 0.02f),
                    size = Size(s * 0.72f, s * 0.34f),
                    cornerRadius = CornerRadius(s * 0.08f, s * 0.08f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(cx - s * 0.30f, cy + s * 0.12f),
                    end = Offset(cx + s * 0.30f, cy + s * 0.12f),
                    strokeWidth = s * 0.06f
                )
            }

            fun drawCookingPot(cx: Float, cy: Float, s: Float, tint: Color) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.44f, cy - s * 0.10f),
                    size = Size(s * 0.88f, s * 0.52f),
                    cornerRadius = CornerRadius(s * 0.14f, s * 0.14f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.58f, cy + s * 0.02f),
                    size = Size(s * 0.16f, s * 0.10f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx + s * 0.42f, cy + s * 0.02f),
                    size = Size(s * 0.16f, s * 0.10f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.48f, cy - s * 0.22f),
                    size = Size(s * 0.96f, s * 0.09f),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
                )
                drawCircle(color = tint, radius = s * 0.08f, center = Offset(cx, cy - s * 0.29f))
                val steamStroke = Stroke(width = s * 0.06f, cap = StrokeCap.Round)
                val s1 = Path().apply {
                    moveTo(cx - s * 0.18f, cy - s * 0.36f)
                    quadraticTo(cx - s * 0.26f, cy - s * 0.48f, cx - s * 0.14f, cy - s * 0.60f)
                }
                val s2 = Path().apply {
                    moveTo(cx + s * 0.16f, cy - s * 0.36f)
                    quadraticTo(cx + s * 0.24f, cy - s * 0.48f, cx + s * 0.12f, cy - s * 0.60f)
                }
                drawPath(s1, color = tint, style = steamStroke)
                drawPath(s2, color = tint, style = steamStroke)
            }

            fun drawUtensils(cx: Float, cy: Float, s: Float, tint: Color) {
                rotate(degrees = -28f, pivot = Offset(cx, cy)) {
                    drawOval(
                        color = tint,
                        topLeft = Offset(cx - s * 0.15f, cy - s * 0.50f),
                        size = Size(s * 0.30f, s * 0.38f)
                    )
                    drawLine(
                        color = tint,
                        start = Offset(cx, cy - s * 0.12f),
                        end = Offset(cx, cy + s * 0.48f),
                        strokeWidth = s * 0.10f,
                        cap = StrokeCap.Round
                    )
                }
                rotate(degrees = 28f, pivot = Offset(cx, cy)) {
                    drawLine(
                        color = tint,
                        start = Offset(cx, cy - s * 0.46f),
                        end = Offset(cx, cy + s * 0.48f),
                        strokeWidth = s * 0.10f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(cx - s * 0.12f, cy - s * 0.46f),
                        end = Offset(cx - s * 0.12f, cy - s * 0.22f),
                        strokeWidth = s * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(cx + s * 0.12f, cy - s * 0.46f),
                        end = Offset(cx + s * 0.12f, cy - s * 0.22f),
                        strokeWidth = s * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
            }

            fun drawSaladBowl(cx: Float, cy: Float, s: Float, leafTint: Color, bowlTint: Color) {
                drawCircle(color = leafTint, radius = s * 0.22f, center = Offset(cx - s * 0.18f, cy - s * 0.08f))
                drawCircle(color = leafTint, radius = s * 0.24f, center = Offset(cx + s * 0.06f, cy - s * 0.14f))
                drawCircle(color = bowlTint, radius = s * 0.13f, center = Offset(cx + s * 0.24f, cy - s * 0.05f))
                drawArc(
                    color = bowlTint,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - s * 0.45f, cy - s * 0.10f),
                    size = Size(s * 0.90f, s * 0.68f)
                )
            }

            fun drawTleGear(cx: Float, cy: Float, s: Float, tint: Color) {
                val rOuter = s * 0.44f
                for (i in 0 until 8) {
                    rotate(degrees = i * 45f, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(cx - s * 0.09f, cy - rOuter),
                            size = Size(s * 0.18f, s * 0.22f),
                            cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
                        )
                    }
                }
                drawCircle(color = tint, radius = s * 0.30f, center = Offset(cx, cy), style = Stroke(width = s * 0.14f))
            }

            fun drawSewingSpool(cx: Float, cy: Float, s: Float, tint: Color) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.34f, cy - s * 0.36f),
                    size = Size(s * 0.68f, s * 0.12f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.24f, cy - s * 0.24f),
                    size = Size(s * 0.48f, s * 0.48f),
                    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - s * 0.34f, cy + s * 0.24f),
                    size = Size(s * 0.68f, s * 0.12f),
                    cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
                )
            }

            fun drawWrenchTool(cx: Float, cy: Float, s: Float, tint: Color) {
                rotate(degrees = -35f, pivot = Offset(cx, cy)) {
                    drawLine(
                        color = tint,
                        start = Offset(cx - s * 0.36f, cy),
                        end = Offset(cx + s * 0.36f, cy),
                        strokeWidth = s * 0.16f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = tint, radius = s * 0.20f, center = Offset(cx - s * 0.36f, cy))
                    drawCircle(color = tint, radius = s * 0.18f, center = Offset(cx + s * 0.36f, cy))
                }
            }

            when (palette.motif) {
                BackgroundMotif.COOKERY -> {
                    val warmOrange = Color(0xFFEA580C).copy(alpha = 0.18f)
                    val warmAmber = Color(0xFFD97706).copy(alpha = 0.18f)
                    val freshGreen = Color(0xFF16A34A).copy(alpha = 0.18f)
                    drawChefHat(cx = w * 0.16f, cy = h * 0.24f, s = w * 0.20f, tint = warmOrange)
                    drawUtensils(cx = w * 0.84f, cy = h * 0.27f, s = w * 0.18f, tint = warmAmber)
                    drawCookingPot(cx = w * 0.82f, cy = h * 0.56f, s = w * 0.22f, tint = warmOrange)
                    drawSaladBowl(cx = w * 0.18f, cy = h * 0.63f, s = w * 0.22f, leafTint = freshGreen, bowlTint = warmOrange)
                    drawChefHat(cx = w * 0.50f, cy = h * 0.78f, s = w * 0.18f, tint = warmAmber)
                }
                BackgroundMotif.TLE -> {
                    val tleTeal = Color(0xFF0D9488).copy(alpha = 0.18f)
                    val tleBlue = Color(0xFF1D4ED8).copy(alpha = 0.17f)
                    val tleOrange = Color(0xFFEA580C).copy(alpha = 0.16f)
                    val tleGreen = Color(0xFF15803D).copy(alpha = 0.17f)
                    drawTleGear(cx = w * 0.16f, cy = h * 0.24f, s = w * 0.20f, tint = tleBlue)
                    drawChefHat(cx = w * 0.84f, cy = h * 0.25f, s = w * 0.19f, tint = tleOrange)
                    drawSewingSpool(cx = w * 0.17f, cy = h * 0.58f, s = w * 0.18f, tint = tleTeal)
                    drawWrenchTool(cx = w * 0.84f, cy = h * 0.62f, s = w * 0.20f, tint = tleBlue)
                    drawUtensils(cx = w * 0.50f, cy = h * 0.79f, s = w * 0.17f, tint = tleGreen)
                }
                BackgroundMotif.NONE -> Unit
            }

            // Back wave at bottom
            val backWave = Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.25f, h * 0.85f, w * 0.62f, h * 0.96f, w, h * 0.89f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = backWave,
                brush = Brush.horizontalGradient(palette.waveBack)
            )

            // Front wave at bottom
            val frontWave = Path().apply {
                moveTo(0f, h * 0.93f)
                cubicTo(w * 0.32f, h * 0.97f, w * 0.68f, h * 0.88f, w, h * 0.93f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = frontWave,
                brush = Brush.horizontalGradient(palette.waveFront)
            )
        }
        content()
    }
}

@Composable
fun ProTrackTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean = true,
    onBackOrMenuClick: () -> Unit,
    isOnline: Boolean = true,
    isCloudSignedIn: Boolean = false,
    unreadAlerts: Int = 0,
    onBellClick: (() -> Unit)? = null,
    onThemeClick: (() -> Unit)? = null,
    unreadMessages: Int = 0,
    onMessageClick: (() -> Unit)? = null,
    onSyncPillClick: (() -> Unit)? = null,
    isSyncing: Boolean = false,
    onRefreshClick: (() -> Unit)? = null
) {
    val localRefresh = LocalProTrackRefreshHandler.current
    val localSyncing = LocalProTrackIsSyncing.current
    val effectiveRefresh = onRefreshClick ?: localRefresh ?: onSyncPillClick
    val effectiveSyncing = isSyncing || localSyncing
    val hasRightCluster = onThemeClick != null || onMessageClick != null || (onBellClick != null && effectiveRefresh != null)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(ProBlueDark, ProBlue, ProBlueBright)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBackOrMenuClick,
                modifier = Modifier.testTag(if (showBack) "top_back_button" else "top_menu_button")
            ) {
                Icon(
                    imageVector = if (showBack) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Menu,
                    contentDescription = if (showBack) "Navigate back" else "Open menu",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = if (hasRightCluster) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    fontSize = if (hasRightCluster) 15.sp else 17.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (effectiveRefresh != null || onThemeClick != null || onMessageClick != null || onBellClick != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-4).dp)
                ) {
                    if (effectiveRefresh != null) {
                        IconButton(
                            onClick = { if (!effectiveSyncing) effectiveRefresh() },
                            modifier = Modifier.testTag("top_refresh_button")
                        ) {
                            if (effectiveSyncing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh and sync with cloud",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (onThemeClick != null) {
                        IconButton(
                            onClick = onThemeClick,
                            modifier = Modifier.testTag("top_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Change Background Theme",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (onMessageClick != null) {
                        IconButton(
                            onClick = onMessageClick,
                            modifier = Modifier.testTag("top_message_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadMessages > 0) {
                                        Badge(containerColor = ProAmber, contentColor = ProNavyText) {
                                            Text(
                                                text = unreadMessages.toString(),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Message,
                                    contentDescription = "Messages",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (onBellClick != null) {
                        IconButton(
                            onClick = onBellClick,
                            modifier = Modifier.testTag("top_bell_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadAlerts > 0) {
                                        Badge(containerColor = ProAmber, contentColor = ProNavyText) {
                                            Text(
                                                text = unreadAlerts.toString(),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProTrackTwoToneTitle(
    fontSize: androidx.compose.ui.unit.TextUnit = 44.sp,
    italic: Boolean = true
) {
    val styleFont = if (italic) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal
    val annotated = androidx.compose.ui.text.buildAnnotatedString {
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                color = ProBlueDark,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontStyle = styleFont
            )
        )
        append("PRO-")
        pop()
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                color = ProGreen,
                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontStyle = styleFont
            )
        )
        append("TRACK")
        pop()
    }
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = annotated,
            fontSize = fontSize,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(
                drawStyle = Stroke(
                    width = 6f,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                )
            )
        )
        Text(
            text = annotated,
            fontSize = fontSize,
            letterSpacing = 1.2.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ProTrackLogoCrest(size: Dp = 186.dp) {
    Image(
        painter = painterResource(id = R.drawable.jh_high_school_logo),
        contentDescription = "JH High School Poblacion Lakewood Logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Composable
fun SplashCampusBottomScene(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(195.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Distant green trees left & background
            drawCircle(color = ProGreenDark, radius = w * 0.07f, center = Offset(w * 0.32f, h * 0.56f))
            drawCircle(color = ProGreen, radius = w * 0.055f, center = Offset(w * 0.19f, h * 0.62f))

            // Modern school building angled across right-center
            val wallPath = Path().apply {
                moveTo(w * 0.18f, h * 0.66f)
                lineTo(w * 0.92f, h * 0.38f)
                lineTo(w * 0.94f, h * 0.72f)
                lineTo(w * 0.18f, h * 0.78f)
                close()
            }
            drawPath(wallPath, color = Color(0xFFE2E8F0))

            // Teal pitched school roof
            val roofPath = Path().apply {
                moveTo(w * 0.14f, h * 0.67f)
                lineTo(w * 0.95f, h * 0.32f)
                lineTo(w * 0.97f, h * 0.41f)
                lineTo(w * 0.17f, h * 0.71f)
                close()
            }
            drawPath(roofPath, color = Color(0xFF0D9488))
            drawLine(
                color = Color(0xFF115E59),
                start = Offset(w * 0.15f, h * 0.69f),
                end = Offset(w * 0.96f, h * 0.39f),
                strokeWidth = 6f
            )

            // Windows along school facade
            val cols = 6
            for (i in 0 until cols) {
                val t = 0.24f + i * 0.105f
                val topY = h * (0.69f - (t - 0.18f) * 0.37f)
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(w * t, topY),
                    size = Size(w * 0.075f, h * 0.12f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            // Left green lawn hill
            val hillPath = Path().apply {
                moveTo(0f, h * 0.58f)
                quadraticTo(w * 0.14f, h * 0.66f, w * 0.28f, h * 0.80f)
                lineTo(0f, h * 0.85f)
                close()
            }
            drawPath(hillPath, color = ProGreenBright)

            // Lush green bush/tree on bottom right
            drawCircle(color = ProGreenDark, radius = w * 0.11f, center = Offset(w * 0.84f, h * 0.68f))
            drawCircle(color = ProGreen, radius = w * 0.09f, center = Offset(w * 0.78f, h * 0.72f))
            drawCircle(color = ProGreenBright, radius = w * 0.075f, center = Offset(w * 0.90f, h * 0.70f))

            // Dark blue bottom curved ribbon behind "Track. Monitor. Achieve."
            val bannerPath = Path().apply {
                moveTo(0f, h * 0.74f)
                quadraticTo(w * 0.50f, h * 0.66f, w, h * 0.73f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                bannerPath,
                brush = Brush.horizontalGradient(listOf(ProBlueDark, ProBlue, ProBlueDark))
            )
        }

        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "Track. Monitor. Achieve.",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CartoonAvatar(
    variant: AvatarVariant,
    size: Dp = 56.dp,
    bgColor: Color = ProBlueLight,
    borderColor: Color = ProBlueBright,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            val skin = when (variant) {
                AvatarVariant.STUDENT_GIRL, AvatarVariant.TEACHER_WOMAN -> Color(0xFFFCD5B5)
                else -> Color(0xFFF5C198)
            }
            val hair = when (variant) {
                AvatarVariant.TEACHER_MAN -> Color(0xFF334155)
                AvatarVariant.TEACHER_WOMAN -> Color(0xFF3E2723)
                AvatarVariant.STUDENT_GIRL -> Color(0xFF1E293B)
                else -> Color(0xFF0F172A)
            }
            val shirt = when (variant) {
                AvatarVariant.TEACHER_MAN -> ProGreenDark
                AvatarVariant.TEACHER_WOMAN -> ProBlue
                AvatarVariant.STUDENT_CAP -> ProBlueDark
                AvatarVariant.STUDENT_GIRL -> Color(0xFF0284C7)
                AvatarVariant.STUDENT_BOY -> ProBlue
            }

            // Shoulders / uniform collar
            drawOval(
                color = shirt,
                topLeft = Offset(cx - w * 0.36f, h * 0.68f),
                size = Size(w * 0.72f, h * 0.44f)
            )
            // White shirt collar
            val collar = Path().apply {
                moveTo(cx - w * 0.14f, h * 0.68f)
                lineTo(cx, h * 0.80f)
                lineTo(cx + w * 0.14f, h * 0.68f)
                close()
            }
            drawPath(collar, color = Color.White)

            // Back hair for female avatars
            if (variant == AvatarVariant.TEACHER_WOMAN || variant == AvatarVariant.STUDENT_GIRL) {
                drawOval(
                    color = hair,
                    topLeft = Offset(cx - w * 0.28f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.55f)
                )
            }

            // Neck
            drawRect(
                color = skin,
                topLeft = Offset(cx - w * 0.08f, h * 0.58f),
                size = Size(w * 0.16f, h * 0.14f)
            )

            // Head
            drawCircle(
                color = skin,
                radius = w * 0.23f,
                center = Offset(cx, cy * 0.86f)
            )

            // Hair crown / bangs
            drawArc(
                color = hair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.24f, cy * 0.86f - w * 0.25f),
                size = Size(w * 0.48f, w * 0.30f)
            )

            // Graduation cap for STUDENT_CAP (Screen 3)
            if (variant == AvatarVariant.STUDENT_CAP) {
                val cap = Path().apply {
                    moveTo(cx, h * 0.07f)
                    lineTo(cx + w * 0.34f, h * 0.19f)
                    lineTo(cx, h * 0.30f)
                    lineTo(cx - w * 0.34f, h * 0.19f)
                    close()
                }
                drawPath(cap, color = ProNavyText)
                drawLine(
                    color = ProAmber,
                    start = Offset(cx + w * 0.26f, h * 0.20f),
                    end = Offset(cx + w * 0.28f, h * 0.36f),
                    strokeWidth = w * 0.03f
                )
            }

            // Eyes
            val eyeY = cy * 0.88f
            drawCircle(color = ProNavyText, radius = w * 0.028f, center = Offset(cx - w * 0.085f, eyeY))
            drawCircle(color = ProNavyText, radius = w * 0.028f, center = Offset(cx + w * 0.085f, eyeY))

            // Glasses for teacher avatars
            if (variant == AvatarVariant.TEACHER_MAN || variant == AvatarVariant.TEACHER_WOMAN) {
                drawCircle(
                    color = ProNavyText,
                    radius = w * 0.068f,
                    center = Offset(cx - w * 0.085f, eyeY),
                    style = Stroke(width = w * 0.022f)
                )
                drawCircle(
                    color = ProNavyText,
                    radius = w * 0.068f,
                    center = Offset(cx + w * 0.085f, eyeY),
                    style = Stroke(width = w * 0.022f)
                )
                drawLine(
                    color = ProNavyText,
                    start = Offset(cx - w * 0.017f, eyeY),
                    end = Offset(cx + w * 0.017f, eyeY),
                    strokeWidth = w * 0.022f
                )
            }

            // Warm smile
            drawArc(
                color = Color(0xFFB45309),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.08f, eyeY + w * 0.03f),
                size = Size(w * 0.16f, w * 0.10f),
                style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun rememberDecodedDataImage(photoUri: String): ImageBitmap? {
    return remember(photoUri) {
        if (!photoUri.startsWith("data:image")) return@remember null
        try {
            val base64Part = photoUri.substringAfter("base64,", "")
            if (base64Part.isBlank()) return@remember null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun EvidencePreviewImage(
    photoUri: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = rememberDecodedDataImage(photoUri)
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, Color(0xFFBFDBFE), RoundedCornerShape(14.dp))
        )
    } else if (photoUri.isNotBlank() && !photoUri.startsWith("sample://") && !photoUri.startsWith("data:image")) {
        AsyncImage(
            model = photoUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, Color(0xFFBFDBFE), RoundedCornerShape(14.dp))
        )
    } else {
        SaladSampleIllustration(modifier = modifier)
    }
}

@Composable
fun SaladSampleIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFFBEB), Color(0xFFECFCCB))
                )
            )
            .border(1.5.dp, Color(0xFFA7F3D0), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val bowlR = minOf(w, h) * 0.42f

            drawCircle(
                color = Color(0x28166534),
                radius = bowlR * 1.12f,
                center = Offset(cx + w * 0.01f, cy + h * 0.05f)
            )
            drawCircle(color = Color.White, radius = bowlR, center = Offset(cx, cy))
            drawCircle(
                color = Color(0xFFCBD5E1),
                radius = bowlR,
                center = Offset(cx, cy),
                style = Stroke(width = 5f)
            )
            drawCircle(
                color = Color(0xFFF1F5F9),
                radius = bowlR * 0.86f,
                center = Offset(cx, cy)
            )

            drawCircle(color = Color(0xFF16A34A), radius = bowlR * 0.68f, center = Offset(cx - bowlR * 0.14f, cy - bowlR * 0.06f))
            drawCircle(color = Color(0xFF22C55E), radius = bowlR * 0.64f, center = Offset(cx + bowlR * 0.16f, cy + bowlR * 0.10f))
            drawCircle(color = Color(0xFF4ADE80), radius = bowlR * 0.56f, center = Offset(cx, cy - bowlR * 0.14f))
            drawCircle(color = Color(0xFF86EFAC), radius = bowlR * 0.42f, center = Offset(cx - bowlR * 0.22f, cy + bowlR * 0.18f))

            drawCircle(color = Color(0xFF65A30D), radius = bowlR * 0.22f, center = Offset(cx - bowlR * 0.34f, cy + bowlR * 0.16f))
            drawCircle(color = Color(0xFFBEF264), radius = bowlR * 0.15f, center = Offset(cx - bowlR * 0.34f, cy + bowlR * 0.16f))

            drawCircle(color = Color(0xFF15803D), radius = bowlR * 0.18f, center = Offset(cx + bowlR * 0.34f, cy - bowlR * 0.16f))
            drawCircle(color = Color(0xFFD9F99D), radius = bowlR * 0.13f, center = Offset(cx + bowlR * 0.34f, cy - bowlR * 0.16f))

            drawCircle(color = Color(0xFFEF4444), radius = bowlR * 0.16f, center = Offset(cx + bowlR * 0.12f, cy - bowlR * 0.32f))
            drawCircle(color = Color(0xFFDC2626), radius = bowlR * 0.15f, center = Offset(cx - bowlR * 0.28f, cy - bowlR * 0.24f))
            drawCircle(color = Color(0xFFEF4444), radius = bowlR * 0.15f, center = Offset(cx + bowlR * 0.08f, cy + bowlR * 0.30f))
            drawCircle(color = Color(0xFFFCA5A5), radius = bowlR * 0.05f, center = Offset(cx + bowlR * 0.09f, cy - bowlR * 0.35f))

            drawCircle(color = Color(0xFFF59E0B), radius = bowlR * 0.12f, center = Offset(cx - bowlR * 0.04f, cy))
            drawCircle(color = Color(0xFFFBBF24), radius = bowlR * 0.11f, center = Offset(cx + bowlR * 0.32f, cy + bowlR * 0.18f))
            drawCircle(color = Color(0xFFF97316), radius = bowlR * 0.10f, center = Offset(cx - bowlR * 0.38f, cy - bowlR * 0.04f))
            drawCircle(color = Color(0xFFFBBF24), radius = bowlR * 0.08f, center = Offset(cx + bowlR * 0.14f, cy + bowlR * 0.06f))

            drawCircle(color = Color(0xFF9333EA), radius = bowlR * 0.09f, center = Offset(cx - bowlR * 0.14f, cy + bowlR * 0.24f))
            drawCircle(color = Color(0xFFA855F7), radius = bowlR * 0.08f, center = Offset(cx + bowlR * 0.22f, cy - bowlR * 0.04f))
        }
    }
}

@Composable
fun BoldProgressRing(
    percent: Int,
    ringSize: Dp = 156.dp,
    primaryColor: Color = ProGreen
) {
    val clamped = percent.coerceIn(0, 100)
    val animated by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 700),
        label = "progress_ring"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(ringSize)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = size.width * 0.15f
            val pad = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = Color(0xFFE2E8F0),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor, ProBlueBright, primaryColor)),
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(pad, pad),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$clamped%",
            style = MaterialTheme.typography.displaySmall,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = ProNavyText
        )
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun ProTrackBottomBar(items: List<BottomNavItem>) {
    NavigationBar(
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            val iconTint = if (item.selected) Color(0xFFFDE047) else Color.White.copy(alpha = 0.94f)
            val labelColor = if (item.selected) Color(0xFFFDE047) else Color.White
            NavigationBarItem(
                selected = item.selected,
                onClick = item.onClick,
                icon = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = Color(0x880F172A),
                                modifier = Modifier
                                    .size(22.dp)
                                    .offset(x = 0.8.dp, y = 1.4.dp)
                            )
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (item.selected) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFFDE047))
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontWeight = if (item.selected) FontWeight.Black else FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 10.sp,
                        style = TextStyle(
                            color = labelColor,
                            shadow = Shadow(
                                color = Color(0xDE0F172A),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 6f
                            )
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFDE047),
                    selectedTextColor = Color(0xFFFDE047),
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color.White.copy(alpha = 0.94f),
                    unselectedTextColor = Color.White
                ),
                modifier = Modifier.testTag(item.tag)
            )
        }
    }
}

suspend fun savePickedImageToInternal(
    context: Context,
    uri: Uri,
    prefix: String
): String = withContext(Dispatchers.IO) {
    try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@withContext uri.toString()
        val dir = File(context.filesDir, "protrack_media").apply { mkdirs() }
        val dest = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        dest.writeBytes(rawBytes)

        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
        if (decoded != null) {
            val maxDim = 420f
            val scale = minOf(1f, maxDim / maxOf(decoded.width, decoded.height).coerceAtLeast(1))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }
            var quality = 65
            var jpegBytes: ByteArray
            do {
                val out = java.io.ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                jpegBytes = out.toByteArray()
                quality -= 15
            } while (jpegBytes.size > 75_000 && quality >= 20)

            val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            if (b64.length <= 130_000) {
                return@withContext "data:image/jpeg;base64,$b64"
            }
        }
        Uri.fromFile(dest).toString()
    } catch (_: Exception) {
        uri.toString()
    }
}

@Composable
fun ProfileAvatarView(
    photoUri: String,
    fallbackVariant: AvatarVariant,
    size: Dp = 56.dp,
    contentDescription: String = "Profile Picture",
    borderColor: Color = ProBlueBright,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = rememberDecodedDataImage(photoUri)
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(ProBlueLight)
                .border(2.5.dp, borderColor, CircleShape)
        )
    } else if (photoUri.isNotBlank() && !photoUri.startsWith("data:image")) {
        AsyncImage(
            model = photoUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(ProBlueLight)
                .border(2.5.dp, borderColor, CircleShape)
        )
    } else {
        CartoonAvatar(
            variant = fallbackVariant,
            size = size,
            borderColor = borderColor,
            modifier = modifier
        )
    }
}

@Composable
fun EditProfileDialog(
    initialName: String,
    initialSection: String,
    initialPhotoUri: String,
    fallbackVariant: AvatarVariant,
    sectionLabel: String,
    photoPrefix: String,
    onDismiss: () -> Unit,
    onSave: (name: String, section: String, photoUri: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initialName) }
    var section by remember { mutableStateOf(initialSection) }
    var draftPhotoUri by remember { mutableStateOf(initialPhotoUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                draftPhotoUri = savePickedImageToInternal(context, uri, photoPrefix)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("edit_profile_avatar_picker")
                ) {
                    ProfileAvatarView(
                        photoUri = draftPhotoUri,
                        fallbackVariant = fallbackVariant,
                        size = 92.dp
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ProBlue)
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Change Picture",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("change_profile_picture_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Change Picture", fontWeight = FontWeight.ExtraBold)
                    }
                    if (draftPhotoUri.isNotBlank()) {
                        TextButton(
                            onClick = { draftPhotoUri = "" },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_profile_picture_button")
                        ) {
                            Text("Default", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text(sectionLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, section, draftPhotoUri) },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ChangeCredentialsDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (email: String, password: String, confirmPassword: String) -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Email & Password", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Set your real email and password so you can also log in directly with them anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = ProSlateText
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Login Email / Username") },
                    placeholder = { Text("your.email@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ProBlue) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_credentials_email_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("New Password (min 6 chars)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ProBlue) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_credentials_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ProBlue) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_credentials_confirm_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(email, password, confirmPassword) },
                modifier = Modifier.testTag("save_credentials_button")
            ) {
                Text("Save Login Info", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PopupNotificationDialog(
    type: ReminderType,
    onViewTask: () -> Unit,
    onLater: () -> Unit
) {
    val (title, body, accentColor) = when (type) {
        ReminderType.ONE_HOUR -> Triple(
            "Task Deadline Reminder",
            "Your performance task is due in 1 hour! Please submit.",
            ProBlue
        )
        ReminderType.THIRTY_MIN -> Triple(
            "Deadline Approaching!",
            "Only 30 minutes left. Finish and submit now.",
            ProAmber
        )
        ReminderType.TEN_MIN -> Triple(
            "10 Minute Reminder!",
            "Final reminder! Task is due in 10 minutes. Submit immediately.",
            Color(0xFFEA580C)
        )
        ReminderType.FEEDBACK -> Triple(
            "Teacher Feedback",
            "Your teacher has evaluated your submission.",
            ProGreen
        )
    }

    Dialog(onDismissRequest = onLater) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("popup_reminder_dialog")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(ProBlueDark, ProBlue, ProBlueBright))
                        )
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Deadline Alert",
                            tint = accentColor,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = ProNavyText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ProSlateText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onViewTask,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ProBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("popup_view_task_button")
                    ) {
                        Text(
                            text = "View Task",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = onLater,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("popup_later_button")
                    ) {
                        Text(
                            text = "Later",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = ProSlateText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, Color(0xFFBFDBFE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    ) {
        content()
    }
}

@Composable
fun HomeThemeChipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(2.dp, ProBlue),
        shadowElevation = 3.dp,
        modifier = modifier
            .height(48.dp)
            .testTag("home_theme_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = "Change Background Theme",
                tint = ProBlue,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Theme",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = ProNavyText
            )
        }
    }
}

@Composable
fun ThemePickerDialog(
    currentTheme: AppBackgroundTheme,
    onSelectTheme: (AppBackgroundTheme) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_picker_dialog")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = ProBlue,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Choose Background Design",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = ProNavyText
                    )
                }
                Spacer(Modifier.height(14.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    AppBackgroundTheme.entries.forEach { theme ->
                        val selected = theme == currentTheme
                        val palette = paletteForTheme(theme)
                        Card(
                            onClick = {
                                onSelectTheme(theme)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) ProBlueLight else Color(0xFFF8FAFC)
                            ),
                            border = BorderStroke(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) ProBlue else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("theme_option_${theme.name}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                // Live miniature preview of the background sky & wave
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.verticalGradient(palette.skyStops))
                                        .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(12.dp))
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        if (palette.cloudAlphaScale > 0f) {
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.9f),
                                                radius = size.width * 0.18f,
                                                center = Offset(size.width * 0.35f, size.height * 0.32f)
                                            )
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.9f),
                                                radius = size.width * 0.15f,
                                                center = Offset(size.width * 0.56f, size.height * 0.36f)
                                            )
                                        }
                                        if (palette.motif == BackgroundMotif.COOKERY) {
                                            drawCircle(
                                                color = Color(0xFFEA580C).copy(alpha = 0.72f),
                                                radius = size.width * 0.15f,
                                                center = Offset(size.width * 0.50f, size.height * 0.34f)
                                            )
                                            drawRoundRect(
                                                color = Color(0xFFEA580C).copy(alpha = 0.80f),
                                                topLeft = Offset(size.width * 0.32f, size.height * 0.42f),
                                                size = Size(size.width * 0.36f, size.height * 0.16f),
                                                cornerRadius = CornerRadius(4f, 4f)
                                            )
                                        } else if (palette.motif == BackgroundMotif.TLE) {
                                            drawCircle(
                                                color = Color(0xFF0D9488).copy(alpha = 0.78f),
                                                radius = size.width * 0.17f,
                                                center = Offset(size.width * 0.50f, size.height * 0.38f),
                                                style = Stroke(width = size.width * 0.08f)
                                            )
                                        }
                                        drawRect(
                                            brush = Brush.horizontalGradient(palette.waveBack),
                                            topLeft = Offset(0f, size.height * 0.65f),
                                            size = Size(size.width, size.height * 0.18f)
                                        )
                                        drawRect(
                                            brush = Brush.horizontalGradient(palette.waveFront),
                                            topLeft = Offset(0f, size.height * 0.76f),
                                            size = Size(size.width, size.height * 0.24f)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = theme.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = ProNavyText
                                    )
                                    Text(
                                        text = theme.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ProSlateText
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = ProBlue,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(48.dp)
                ) {
                    Text("Close", fontWeight = FontWeight.Black, color = ProBlue)
                }
            }
        }
    }
}
