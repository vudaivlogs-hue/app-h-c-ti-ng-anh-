package com.enziidict.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.enziidict.app.R
import com.enziidict.app.core.model.SpeakingLevel
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrToeicFg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MascotMood(
    @DrawableRes val drawableRes: Int,
    val contentDescriptionVi: String
) {
    INQUISITIVE(R.drawable.mascot_dui_inquisitive, "Chú Dúi tò mò tra từ"),
    FOCUSED(R.drawable.mascot_dui_focused, "Chú Dúi tập trung nghe nói"),
    HAPPY(R.drawable.mascot_dui_happy, "Chú Dúi ăn mừng thành tích"),
    SLEEPY(R.drawable.mascot_dui_sleepy, "Chú Dúi nhắc lịch học"),
    SMART(R.drawable.mascot_dui_smart, "Chú Dúi học giả nâng cao")
}

enum class MascotLevel(
    val labelVi: String,
    val cefrBadge: String,
    val accentColor: Color
) {
    BASIC("Cơ bản", "A1–A2", Color(0xFF0D9488)),
    INTERMEDIATE("Trung cấp", "B1–B2", Color(0xFFF59E0B)),
    ADVANCED("Nâng cao", "C1–C2", Color(0xFF7C3AED));

    companion object {
        fun fromSpeakingLevel(level: SpeakingLevel): MascotLevel = when (level) {
            SpeakingLevel.BEGINNER -> BASIC
            SpeakingLevel.INTERMEDIATE -> INTERMEDIATE
            SpeakingLevel.ADVANCED -> ADVANCED
        }

        fun fromMasteredCount(masteredCount: Int): MascotLevel = when {
            masteredCount >= 30 -> ADVANCED
            masteredCount >= 10 -> INTERMEDIATE
            else -> BASIC
        }
    }
}

@Immutable
data class MascotState(
    val mood: MascotMood = MascotMood.INQUISITIVE,
    val level: MascotLevel? = null,
    val badgeOverride: String? = null,
    val motionLevel: MascotMotionLevel = MascotMotionLevel.STANDARD,
    val lottieAssetPath: String? = null,
    val speakingAmplitude: Float = 0f
)

fun mascotStateForVocabFilter(levelCode: String?): MascotState {
    val normalized = levelCode?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
    return when {
        VocabPackLevel.isHighLevelCode(normalized) -> MascotState(
            mood = MascotMood.SMART,
            level = MascotLevel.ADVANCED,
            badgeOverride = normalized
        )
        normalized == "A1" || normalized == "A2" -> MascotState(
            mood = MascotMood.INQUISITIVE,
            level = MascotLevel.BASIC,
            badgeOverride = normalized
        )
        normalized == "B1" -> MascotState(
            mood = MascotMood.INQUISITIVE,
            level = MascotLevel.INTERMEDIATE,
            badgeOverride = "B1"
        )
        else -> MascotState(
            mood = MascotMood.INQUISITIVE,
            level = null
        )
    }
}

@Immutable
private data class MascotFrameMotion(
    val translationYDp: Float = 0f,
    val rotationDeg: Float = 0f,
    val scale: Float = 1f,
    val accentPhase: Float = 0f
)

@Composable
private fun rememberMascotFrameMotion(
    mood: MascotMood,
    effectiveLevel: MascotMotionLevel
): MascotFrameMotion {
    if (effectiveLevel == MascotMotionLevel.OFF) {
        return MascotFrameMotion()
    }

    val profile = remember(mood, effectiveLevel) {
        MascotMotionSpecs.profileFor(mood, effectiveLevel)
    }
    val transition = rememberInfiniteTransition(label = "dui_mascot_idle_${mood.name}")

    val floatDp by transition.animateFloat(
        initialValue = 0f,
        targetValue = -profile.floatAmplitudeDp,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = profile.cycleDurationMs,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_float_y"
    )

    val tiltDeg by transition.animateFloat(
        initialValue = profile.tiltMinDeg,
        targetValue = profile.tiltMaxDeg,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (profile.cycleDurationMs * 1.15f).toInt(),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_tilt_deg"
    )

    val idleScale by transition.animateFloat(
        initialValue = profile.scaleMin,
        targetValue = profile.scaleMax,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (profile.cycleDurationMs * 0.9f).toInt(),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_idle_scale"
    )

    val accentPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = profile.cycleDurationMs.coerceAtLeast(1200),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "mascot_accent_phase"
    )

    return MascotFrameMotion(
        translationYDp = floatDp,
        rotationDeg = tiltDeg,
        scale = idleScale,
        accentPhase = accentPhase
    )
}

@Composable
fun DuiMascotView(
    state: MascotState,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    messageBubble: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onDismissBubble: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    motionLevel: MascotMotionLevel = state.motionLevel,
    enableTapReaction: Boolean = true
) {
    val globalAnimationEnabled = LocalMascotAnimationEnabled.current
    val visualStyle = LocalMascotVisualStyle.current
    val effectiveMotion = if (!globalAnimationEnabled) MascotMotionLevel.OFF else motionLevel
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = rememberEnziiHaptics()
    val coroutineScope = rememberCoroutineScope()

    var isPressed by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var tapNonce by remember { mutableIntStateOf(0) }
    var activeQuip by remember { mutableStateOf<String?>(null) }
    var temporaryMood by remember { mutableStateOf<MascotMood?>(null) }

    val tapHopAnim = remember { Animatable(0f) }
    val tapWiggleAnim = remember { Animatable(0f) }
    val tapBurstAnim = remember { Animatable(0f) }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mascot_press_scale"
    )

    LaunchedEffect(tapNonce) {
        if (tapNonce > 0) {
            delay(1_200L)
            temporaryMood = null
            delay(1_500L)
            activeQuip = null
        }
    }

    val effectiveMood = temporaryMood ?: state.mood
    val frameMotion = rememberMascotFrameMotion(
        mood = effectiveMood,
        effectiveLevel = effectiveMotion
    )
    val profile = remember(effectiveMood, effectiveMotion) {
        MascotMotionSpecs.profileFor(effectiveMood, effectiveMotion)
    }

    val badgeAccentColor = when {
        state.badgeOverride.equals("IELTS", ignoreCase = true) -> CefrIeltsFg
        state.badgeOverride.equals("TOEIC", ignoreCase = true) -> CefrToeicFg
        else -> state.level?.accentColor
    }

    val borderColor = badgeAccentColor ?: when (effectiveMood) {
        MascotMood.HAPPY -> Color(0xFFF59E0B)
        MascotMood.FOCUSED, MascotMood.INQUISITIVE -> Color(0xFF0D9488)
        MascotMood.SLEEPY -> Color(0xFF64748B)
        MascotMood.SMART -> Color(0xFF7C3AED)
    }

    val lottieAssetPath = remember(effectiveMood, state.lottieAssetPath, effectiveMotion) {
        if (effectiveMotion == MascotMotionLevel.OFF) {
            null
        } else {
            MascotLottieResolver.resolveExistingAsset(context, effectiveMood, state.lottieAssetPath)
        }
    }

    val canInteract = onClick != null || enableTapReaction
    val useVectorCharacter = lottieAssetPath == null && visualStyle == MascotVisualStyle.VECTOR_ANIMATED

    val avatarBox: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    if (useVectorCharacter) {
                        // Internal vector rig drives hop, squash/stretch, ears, head tilt, and paws cleanly
                        scaleX = pressScale
                        scaleY = pressScale
                    } else {
                        val totalScale = pressScale * frameMotion.scale
                        scaleX = totalScale
                        scaleY = totalScale
                        translationY = with(density) {
                            (frameMotion.translationYDp + tapHopAnim.value).dp.toPx()
                        }
                        rotationZ = frameMotion.rotationDeg + tapWiggleAnim.value
                    }
                }
                .let { base ->
                    if (!canInteract) {
                        base
                    } else {
                        base.pointerInput(onClick, enableTapReaction, state.mood, effectiveMotion) {
                            detectTapGestures(
                                onPress = {
                                    isPressed = true
                                    tryAwaitRelease()
                                    isPressed = false
                                },
                                onTap = {
                                    haptics.lightTap()
                                    if (effectiveMotion != MascotMotionLevel.OFF) {
                                        coroutineScope.launch {
                                            tapBurstAnim.snapTo(1f)
                                            tapBurstAnim.animateTo(
                                                targetValue = 0f,
                                                animationSpec = tween(
                                                    durationMillis = 650,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                        }
                                        if (!useVectorCharacter) {
                                            coroutineScope.launch {
                                                tapHopAnim.snapTo(0f)
                                                tapHopAnim.animateTo(
                                                    targetValue = -6f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessHigh
                                                    )
                                                )
                                                tapHopAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                            coroutineScope.launch {
                                                tapWiggleAnim.snapTo(0f)
                                                tapWiggleAnim.animateTo(6f, tween(80))
                                                tapWiggleAnim.animateTo(-5f, tween(90))
                                                tapWiggleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    if (onClick != null) {
                                        onClick()
                                    } else if (enableTapReaction) {
                                        val nextCount = tapCount + 1
                                        tapCount = nextCount
                                        val reacted = MascotQuipCatalog.reactionMoodFor(state.mood)
                                        if (effectiveMotion != MascotMotionLevel.OFF &&
                                            effectiveMotion != MascotMotionLevel.SUBTLE
                                        ) {
                                            temporaryMood = reacted
                                        }
                                        if (messageBubble.isNullOrBlank()) {
                                            activeQuip = MascotQuipCatalog.quipFor(state.mood, nextCount)
                                        }
                                        tapNonce++
                                    }
                                }
                            )
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(elevation = 6.dp, shape = CircleShape, clip = false),
                shape = CircleShape,
                color = Color(0xFFFDF8EE),
                border = BorderStroke(2.dp, borderColor.copy(alpha = 0.85f))
            ) {
                if (lottieAssetPath != null) {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.Asset(lottieAssetPath)
                    )
                    if (composition != null) {
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else if (useVectorCharacter) {
                        DuiVectorCharacter(
                            mood = effectiveMood,
                            motionLevel = effectiveMotion,
                            wavePhase = frameMotion.accentPhase,
                            tapBurst = tapBurstAnim.value,
                            speakingAmplitude = state.speakingAmplitude,
                            accentColor = borderColor,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        MascotPortraitImage(mood = effectiveMood)
                    }
                } else if (useVectorCharacter) {
                    DuiVectorCharacter(
                        mood = effectiveMood,
                        motionLevel = effectiveMotion,
                        wavePhase = frameMotion.accentPhase,
                        tapBurst = tapBurstAnim.value,
                        speakingAmplitude = state.speakingAmplitude,
                        accentColor = borderColor,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    MascotPortraitImage(mood = effectiveMood)
                }
            }

            if (profile.showVectorAccent && !useVectorCharacter) {
                MascotVectorAccentOverlay(
                    mood = effectiveMood,
                    accentPhase = frameMotion.accentPhase,
                    accentColor = borderColor,
                    size = size,
                    modifier = Modifier.fillMaxSize()
                )
            }

            val bottomBadgeText = state.badgeOverride ?: state.level?.cefrBadge
            val bottomBadgeBg = badgeAccentColor ?: state.level?.accentColor
            if (bottomBadgeText != null && bottomBadgeBg != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 1.dp),
                    shape = RoundedCornerShape(50),
                    color = bottomBadgeBg,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = bottomBadgeText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            val quipText = activeQuip
            if (!quipText.isNullOrBlank() && messageBubble.isNullOrBlank()) {
                val popupOffsetY = with(density) { (-10).dp.roundToPx() }
                Popup(
                    alignment = Alignment.TopCenter,
                    offset = IntOffset(0, popupOffsetY),
                    onDismissRequest = { activeQuip = null },
                    properties = PopupProperties(focusable = false)
                ) {
                    Surface(
                        modifier = Modifier
                            .widthIn(min = 140.dp, max = 230.dp)
                            .padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = quipText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (messageBubble.isNullOrBlank()) {
        Box(modifier = modifier) {
            avatarBox()
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            avatarBox()
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(
                    topStart = 6.dp,
                    topEnd = 18.dp,
                    bottomEnd = 18.dp,
                    bottomStart = 18.dp
                ),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.35f)),
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = messageBubble,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (onDismissBubble != null) {
                            IconButton(
                                onClick = onDismissBubble,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Đóng gợi ý",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                        TextButton(
                            onClick = onActionClick,
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = borderColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MascotPortraitImage(mood: MascotMood) {
    AnimatedContent(
        targetState = mood,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )).togetherWith(fadeOut(tween(140)))
        },
        label = "mascot_mood_transition"
    ) { targetMood ->
        Image(
            painter = painterResource(id = targetMood.drawableRes),
            contentDescription = targetMood.contentDescriptionVi,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
private fun MascotVectorAccentOverlay(
    mood: MascotMood,
    accentPhase: Float,
    accentColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val angleRad = (accentPhase * 2f * PI).toFloat()
    val pulse = 0.5f + 0.5f * sin(angleRad)

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            when (mood) {
                MascotMood.HAPPY -> {
                    val r1 = w * 0.11f * (0.65f + 0.45f * pulse)
                    val r2 = w * 0.08f * (0.65f + 0.45f * (1f - pulse))
                    drawSparkle(
                        center = Offset(w * 0.88f, h * 0.14f - h * 0.04f * pulse),
                        radius = r1,
                        color = Color(0xFFF59E0B).copy(alpha = 0.55f + 0.4f * pulse)
                    )
                    drawSparkle(
                        center = Offset(w * 0.12f, h * 0.2f + h * 0.03f * pulse),
                        radius = r2,
                        color = Color(0xFFFBBF24).copy(alpha = 0.45f + 0.45f * (1f - pulse))
                    )
                }
                MascotMood.SMART -> {
                    drawArc(
                        color = accentColor.copy(alpha = 0.3f + 0.35f * pulse),
                        startAngle = accentPhase * 360f - 45f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(-w * 0.04f, -h * 0.04f),
                        size = Size(w * 1.08f, h * 1.08f),
                        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
                    )
                    drawSparkle(
                        center = Offset(w * 0.86f, h * 0.16f),
                        radius = w * 0.085f * (0.7f + 0.3f * pulse),
                        color = Color(0xFF7C3AED).copy(alpha = 0.6f + 0.3f * pulse)
                    )
                }
                MascotMood.FOCUSED -> {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.18f + 0.24f * pulse),
                        radius = (w * 0.52f) + (w * 0.025f * pulse),
                        center = Offset(w / 2f, h / 2f),
                        style = Stroke(width = w * 0.035f)
                    )
                }
                MascotMood.INQUISITIVE -> {
                    val dotY = h * 0.13f - (h * 0.04f * cos(angleRad))
                    drawCircle(
                        color = Color(0xFF0D9488).copy(alpha = 0.7f),
                        radius = w * 0.055f,
                        center = Offset(w * 0.88f, dotY)
                    )
                }
                MascotMood.SLEEPY -> {
                    drawCircle(
                        color = Color(0xFF94A3B8).copy(alpha = 0.25f + 0.25f * pulse),
                        radius = w * 0.045f,
                        center = Offset(w * 0.84f, h * 0.18f - h * 0.06f * accentPhase)
                    )
                }
            }
        }

        if (mood == MascotMood.SLEEPY && size >= 44.dp) {
            Text(
                text = "z",
                fontSize = if (size >= 68.dp) 12.sp else 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B).copy(alpha = 0.55f + 0.45f * (1f - accentPhase)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = ((-4) * accentPhase).dp)
            )
        } else if (mood == MascotMood.INQUISITIVE && size >= 52.dp) {
            Text(
                text = "?",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0D9488).copy(alpha = 0.55f + 0.45f * pulse),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-3 * pulse).dp)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.32f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
fun EnziiSplashOverlay(
    onFinished: () -> Unit
) {
    val animationsEnabled = LocalMascotAnimationEnabled.current
    var visible by remember { mutableStateOf(!animationsEnabled) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_logo_scale"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1_150L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F766E),
                        Color(0xFF0D9488),
                        Color(0xFF134E4A)
                    )
                )
            )
            .clickable(onClick = onFinished)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = if (animationsEnabled) scale else 1f
                    scaleY = if (animationsEnabled) scale else 1f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 14.dp,
                border = BorderStroke(2.dp, Color(0xFFF59E0B).copy(alpha = 0.8f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_enzii_banner),
                    contentDescription = "Logo Enzii Dict",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = "Enzii Dict",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.16f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Chú Dúi đã sẵn sàng — cùng học tiếng Anh nhé!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFEF3C7),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
