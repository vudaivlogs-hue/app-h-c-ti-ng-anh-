package com.enziidict.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private val DuiFurDark = Color(0xFF8C5C38)
private val DuiFurMain = Color(0xFFB48358)
private val DuiFurHighlight = Color(0xFFC9986B)
private val DuiCreamBelly = Color(0xFFFBF0DF)
private val DuiMuzzleCream = Color(0xFFFFF8EE)
private val DuiEarPink = Color(0xFFF3B8A0)
private val DuiNoseDark = Color(0xFF3E2723)
private val DuiEyeInk = Color(0xFF1F1A17)
private val DuiMouthInside = Color(0xFF5A2A27)
private val DuiTonguePink = Color(0xFFF472B6)
private val DuiBlushCoral = Color(0xFFFB7185)
private val DuiScarfTeal = Color(0xFF0D9488)
private val DuiAmberGold = Color(0xFFF59E0B)
private val DuiSlateGlass = Color(0xFF1E293B)

private class DuiVectorPaths {
    val tuft = Path()
    val eyeArc = Path()
    val eyeClip = Path()
    val mouth = Path()
    val smileW = Path()
    val sparkle = Path()
    val sleepZ = Path()
    val sweat = Path()
}

@Composable
fun DuiVectorCharacter(
    mood: MascotMood,
    motionLevel: MascotMotionLevel,
    wavePhase: Float,
    tapBurst: Float,
    speakingAmplitude: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
    action: MascotAction = MascotAction.IDLE,
    actionProgress: Float = 0f
) {
    val blinkAnim = remember { Animatable(0f) }

    LaunchedEffect(motionLevel, mood, action) {
        blinkAnim.snapTo(0f)
        if (motionLevel == MascotMotionLevel.OFF || mood == MascotMood.SLEEPY || action == MascotAction.SLEEPY_YAWN) {
            return@LaunchedEffect
        }
        var cycle = 0
        while (true) {
            val waitMs = when (cycle % 3) {
                0 -> 2_900L
                1 -> 3_800L
                else -> 2_350L
            }
            delay(waitMs)
            blinkAnim.animateTo(1f, tween(durationMillis = 85))
            blinkAnim.animateTo(0f, tween(durationMillis = 115))
            if (cycle % 4 == 2) {
                delay(140L)
                blinkAnim.animateTo(1f, tween(durationMillis = 75))
                blinkAnim.animateTo(0f, tween(durationMillis = 100))
            }
            cycle++
        }
    }

    val pose = DuiRigPoseCalculator.computePose(
        mood = mood,
        level = motionLevel,
        wavePhase = wavePhase,
        blinkProgress = blinkAnim.value,
        tapBurst = tapBurst,
        speakingAmplitude = speakingAmplitude,
        action = action,
        actionProgress = actionProgress
    )

    val paths = remember { DuiVectorPaths() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // 1. Frameless transparent Canvas — only a grounded dynamic floor shadow
        val liftFactor = (-pose.bodyBobFraction * 5.5f).coerceIn(0f, 0.55f)
        val shadowW = w * (0.50f - 0.19f * liftFactor)
        val shadowH = h * (0.072f - 0.024f * liftFactor)
        val shadowShiftX = pose.bodyOffsetXFraction * w * 0.45f
        drawOval(
            color = Color.Black.copy(alpha = (0.24f - 0.14f * liftFactor).coerceIn(0.06f, 0.24f)),
            topLeft = Offset(cx + shadowShiftX - shadowW / 2f, h * 0.895f),
            size = Size(shadowW, shadowH)
        )

        val bobPx = pose.bodyBobFraction * h
        val offsetX = pose.bodyOffsetXFraction * w
        val bodyPivot = Offset(cx, h * 0.87f)

        // 2. Rigged Character Root (~10% fuller silhouette in frameless bounds)
        withTransform({
            translate(left = offsetX, top = bobPx)
            scale(
                scaleX = pose.bodySquashX,
                scaleY = pose.bodySquashY,
                pivot = bodyPivot
            )
        }) {
            // Chubby rounded body
            val bodyW = w * 0.52f
            val bodyH = h * 0.39f
            val bodyTop = h * 0.525f
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(DuiFurMain, DuiFurDark),
                    startY = bodyTop,
                    endY = bodyTop + bodyH
                ),
                topLeft = Offset(cx - bodyW / 2f, bodyTop),
                size = Size(bodyW, bodyH)
            )

            // Cream tummy patch
            val bellyW = bodyW * 0.67f
            val bellyH = bodyH * 0.72f
            drawOval(
                color = DuiCreamBelly,
                topLeft = Offset(cx - bellyW / 2f, bodyTop + bodyH * 0.18f),
                size = Size(bellyW, bellyH)
            )

            // Cute little feet peeking at bottom
            val footW = w * 0.125f
            val footH = h * 0.072f
            val footY = h * 0.855f
            drawOval(
                color = DuiFurDark,
                topLeft = Offset(cx - w * 0.18f, footY),
                size = Size(footW, footH)
            )
            drawOval(
                color = DuiFurDark,
                topLeft = Offset(cx + w * 0.055f, footY),
                size = Size(footW, footH)
            )

            // Enzii Teal Scarf + Gold Charm around neck
            val scarfW = w * 0.42f
            val scarfH = h * 0.098f
            val scarfY = h * 0.54f
            drawRoundRect(
                color = DuiScarfTeal,
                topLeft = Offset(cx - scarfW / 2f, scarfY),
                size = Size(scarfW, scarfH),
                cornerRadius = CornerRadius(scarfH / 2f, scarfH / 2f)
            )
            // Scarf tail
            withTransform({
                rotate(degrees = 14f, pivot = Offset(cx + w * 0.12f, scarfY + scarfH * 0.7f))
            }) {
                drawRoundRect(
                    color = Color(0xFF0F766E),
                    topLeft = Offset(cx + w * 0.09f, scarfY + scarfH * 0.45f),
                    size = Size(w * 0.08f, h * 0.115f),
                    cornerRadius = CornerRadius(w * 0.038f, w * 0.038f)
                )
            }
            // Gold bell/charm
            drawCircle(
                color = DuiAmberGold,
                radius = w * 0.035f,
                center = Offset(cx, scarfY + scarfH * 0.85f)
            )

            // Left & Right Articulated Paws
            val leftShoulder = Offset(cx - w * 0.23f, h * 0.61f)
            val rightShoulder = Offset(cx + w * 0.23f, h * 0.61f)
            val pawW = w * 0.125f
            val pawL = h * 0.185f
            val leftPawRot = 32f - (pose.pawsRaised * 98f) + pose.leftPawDeg
            val rightPawRot = -32f + (pose.pawsRaised * 98f) + pose.rightPawDeg

            drawArticulatedPaw(
                shoulder = leftShoulder,
                pawWidth = pawW,
                pawLength = pawL,
                rotationDeg = leftPawRot,
                isLeft = true
            )
            drawArticulatedPaw(
                shoulder = rightShoulder,
                pawWidth = pawW,
                pawLength = pawL,
                rotationDeg = rightPawRot,
                isLeft = false
            )

            // Props held/lifted by paws
            if (pose.showBookProp) {
                drawMiniStudyBook(
                    center = Offset(cx + w * 0.29f, h * 0.68f - pose.pawsRaised * h * 0.07f),
                    bookW = w * 0.17f,
                    bookH = h * 0.15f
                )
            }
            if (pose.showMagnifierProp) {
                drawMagnifierProp(
                    center = Offset(cx + w * 0.28f, h * 0.47f),
                    lensRadius = w * 0.08f,
                    strokeW = w * 0.022f
                )
            }
            if (pose.showTrophyStarProp) {
                val starLift = h * (0.24f - 0.04f * (-pose.bodyBobFraction * 4f).coerceIn(0f, 1f))
                drawTrophyStarProp(
                    center = Offset(cx + w * 0.34f, starLift),
                    radius = w * 0.092f,
                    pulse = 0.5f + 0.5f * sin(wavePhase * 2f * PI.toFloat()),
                    sparklePath = paths.sparkle
                )
            }

            // 3. Articulated Head Group (rotates independently around neck pivot)
            val headPivot = Offset(cx, h * 0.535f)
            withTransform({
                rotate(degrees = pose.headTiltDeg, pivot = headPivot)
            }) {
                val headW = w * 0.59f
                val headH = h * 0.46f
                val headCx = cx
                val headCy = h * 0.355f

                // Left & Right Articulated Round Ears (behind head)
                drawArticulatedEar(
                    pivot = Offset(headCx - headW * 0.34f, headCy - headH * 0.34f),
                    radius = w * 0.105f,
                    rotationDeg = pose.leftEarDeg,
                    isLeft = true
                )
                drawArticulatedEar(
                    pivot = Offset(headCx + headW * 0.34f, headCy - headH * 0.34f),
                    radius = w * 0.105f,
                    rotationDeg = pose.rightEarDeg,
                    isLeft = false
                )

                // Main chubby head
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(DuiFurHighlight, DuiFurMain),
                        startY = headCy - headH / 2f,
                        endY = headCy + headH / 2f
                    ),
                    topLeft = Offset(headCx - headW / 2f, headCy - headH / 2f),
                    size = Size(headW, headH)
                )

                // Cute forehead fur tuft
                val tuftPath = paths.tuft.apply {
                    reset()
                    moveTo(headCx - w * 0.048f, headCy - headH * 0.48f)
                    quadraticTo(headCx, headCy - headH * 0.62f, headCx + w * 0.028f, headCy - headH * 0.49f)
                    quadraticTo(headCx + w * 0.064f, headCy - headH * 0.58f, headCx + w * 0.07f, headCy - headH * 0.46f)
                    close()
                }
                drawPath(path = tuftPath, color = DuiFurHighlight)

                // Soft cream cheek/muzzle mask
                val muzzleW = headW * 0.68f
                val muzzleH = headH * 0.44f
                drawOval(
                    color = DuiMuzzleCream,
                    topLeft = Offset(headCx - muzzleW / 2f, headCy + headH * 0.03f),
                    size = Size(muzzleW, muzzleH)
                )

                // Rosy Blush Cheeks
                val blushW = w * 0.102f
                val blushH = h * 0.052f
                val blushY = headCy + headH * 0.085f
                drawOval(
                    color = DuiBlushCoral.copy(alpha = pose.blushAlpha),
                    topLeft = Offset(headCx - headW * 0.35f, blushY),
                    size = Size(blushW, blushH)
                )
                drawOval(
                    color = DuiBlushCoral.copy(alpha = pose.blushAlpha),
                    topLeft = Offset(headCx + headW * 0.35f - blushW, blushY),
                    size = Size(blushW, blushH)
                )

                // Eyes (Left & Right)
                val eyeRadius = w * 0.060f
                val eyeOffsetX = headW * 0.22f
                val eyeY = headCy - headH * 0.055f
                drawExpressiveEye(
                    center = Offset(headCx - eyeOffsetX, eyeY),
                    radius = eyeRadius,
                    pose = pose,
                    paths = paths
                )
                drawExpressiveEye(
                    center = Offset(headCx + eyeOffsetX, eyeY),
                    radius = eyeRadius,
                    pose = pose,
                    paths = paths
                )

                // Inquisitive raised eyebrow cue
                if (mood == MascotMood.INQUISITIVE || action == MascotAction.THINKING_PEEK) {
                    drawLine(
                        color = DuiFurDark,
                        start = Offset(headCx - eyeOffsetX - eyeRadius * 0.9f, eyeY - eyeRadius * 1.45f),
                        end = Offset(headCx - eyeOffsetX + eyeRadius * 0.7f, eyeY - eyeRadius * 1.75f),
                        strokeWidth = w * 0.024f,
                        cap = StrokeCap.Round
                    )
                }

                // Nose + Signature Cute Mouth + Buck Tooth
                val noseCenter = Offset(headCx, headCy + headH * 0.085f)
                drawMouthAndNose(
                    noseCenter = noseCenter,
                    headW = headW,
                    headH = headH,
                    mouthOpen = pose.mouthOpen,
                    strokeWidth = w * 0.021f,
                    paths = paths
                )

                // Mood/Action Props attached to head rig
                if (pose.showGlasses) {
                    drawScholarGlasses(
                        leftEyeCenter = Offset(headCx - eyeOffsetX, eyeY),
                        rightEyeCenter = Offset(headCx + eyeOffsetX, eyeY),
                        lensRadius = eyeRadius * 1.62f,
                        strokeW = w * 0.025f,
                        gleamPhase = wavePhase
                    )
                }
                if (pose.showHeadphones) {
                    drawFocusHeadphones(
                        headCx = headCx,
                        headCy = headCy,
                        headW = headW,
                        headH = headH,
                        bandStroke = w * 0.045f
                    )
                }
                if (pose.showSweatDrop) {
                    drawSweatDrop(
                        origin = Offset(headCx - headW * 0.44f, headCy - headH * 0.22f),
                        dropW = w * 0.068f,
                        sweatPath = paths.sweat
                    )
                }
            }
        }

        // 4. Floating Ambient & Action Particle Accents
        if (pose.confettiProgress > 0.05f && pose.confettiProgress < 0.96f) {
            drawConfettiBurst(
                w = w,
                h = h,
                progress = pose.confettiProgress,
                sparklePath = paths.sparkle
            )
        }
        if (pose.showSparkles) {
            val pulse = 0.5f + 0.5f * sin(wavePhase * 2f * PI.toFloat())
            drawFourPointSparkle(
                center = Offset(w * 0.87f, h * 0.14f - h * 0.03f * pulse),
                radius = w * 0.072f * (0.7f + 0.35f * pulse),
                color = DuiAmberGold.copy(alpha = 0.72f + 0.28f * pulse),
                sparklePath = paths.sparkle
            )
            drawFourPointSparkle(
                center = Offset(w * 0.12f, h * 0.19f + h * 0.025f * pulse),
                radius = w * 0.052f * (0.7f + 0.35f * (1f - pulse)),
                color = Color(0xFFFBBF24).copy(alpha = 0.65f + 0.3f * (1f - pulse)),
                sparklePath = paths.sparkle
            )
        }
        if (pose.showMusicNotes) {
            val float1 = sin(wavePhase * 2f * PI.toFloat())
            val float2 = sin((wavePhase + 0.35f) * 2f * PI.toFloat())
            drawMusicNote(
                origin = Offset(w * 0.85f, h * (0.20f - 0.04f * float1)),
                noteSize = w * 0.085f,
                color = DuiScarfTeal
            )
            drawMusicNote(
                origin = Offset(w * 0.13f, h * (0.24f - 0.035f * float2)),
                noteSize = w * 0.068f,
                color = DuiAmberGold
            )
        }
        if (pose.showCuriousMark) {
            val bob = sin(wavePhase * 2f * PI.toFloat())
            drawCircle(
                color = accentColor.copy(alpha = 0.9f),
                radius = w * 0.036f,
                center = Offset(w * 0.87f, h * 0.14f - h * 0.025f * bob)
            )
        }
        if (pose.showSleepZzz) {
            val drift = wavePhase
            drawSleepZ(
                origin = Offset(w * 0.78f, h * (0.18f - 0.06f * drift)),
                sizePx = w * 0.082f,
                color = Color(0xFF64748B).copy(alpha = 0.88f - 0.45f * drift),
                strokeW = w * 0.021f,
                sleepPath = paths.sleepZ
            )
            drawSleepZ(
                origin = Offset(w * 0.88f, h * (0.11f - 0.05f * drift)),
                sizePx = w * 0.058f,
                color = Color(0xFF64748B).copy(alpha = 0.68f - 0.35f * drift),
                strokeW = w * 0.017f,
                sleepPath = paths.sleepZ
            )
        }
    }
}

private fun DrawScope.drawArticulatedEar(
    pivot: Offset,
    radius: Float,
    rotationDeg: Float,
    isLeft: Boolean
) {
    val tiltBase = if (isLeft) -16f else 16f
    withTransform({
        rotate(degrees = tiltBase + rotationDeg, pivot = pivot)
    }) {
        drawCircle(
            color = DuiFurDark,
            radius = radius,
            center = pivot
        )
        drawCircle(
            color = DuiEarPink,
            radius = radius * 0.56f,
            center = Offset(pivot.x, pivot.y + radius * 0.08f)
        )
    }
}

private fun DrawScope.drawArticulatedPaw(
    shoulder: Offset,
    pawWidth: Float,
    pawLength: Float,
    rotationDeg: Float,
    isLeft: Boolean
) {
    withTransform({
        rotate(degrees = rotationDeg, pivot = shoulder)
    }) {
        val leftX = if (isLeft) shoulder.x - pawWidth * 0.55f else shoulder.x - pawWidth * 0.45f
        drawRoundRect(
            color = DuiFurDark,
            topLeft = Offset(leftX, shoulder.y - pawWidth * 0.25f),
            size = Size(pawWidth, pawLength),
            cornerRadius = CornerRadius(pawWidth / 2f, pawWidth / 2f)
        )
        // Soft paw pad tip
        drawOval(
            color = DuiEarPink.copy(alpha = 0.72f),
            topLeft = Offset(leftX + pawWidth * 0.2f, shoulder.y + pawLength - pawWidth * 0.62f),
            size = Size(pawWidth * 0.6f, pawWidth * 0.45f)
        )
    }
}

private fun DrawScope.drawExpressiveEye(
    center: Offset,
    radius: Float,
    pose: DuiRigPose,
    paths: DuiVectorPaths
) {
    if (pose.happyEyeArc) {
        val arcPath = paths.eyeArc.apply {
            reset()
            moveTo(center.x - radius, center.y + radius * 0.15f)
            quadraticTo(center.x, center.y - radius * 0.9f, center.x + radius, center.y + radius * 0.15f)
        }
        drawPath(
            path = arcPath,
            color = DuiEyeInk,
            style = Stroke(width = radius * 0.42f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        return
    }

    val eyeClip = paths.eyeClip.apply {
        reset()
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - radius,
                top = center.y - radius,
                right = center.x + radius,
                bottom = center.y + radius
            )
        )
    }

    clipPath(eyeClip) {
        // Sclera / Dark eye base
        drawCircle(
            color = DuiEyeInk,
            radius = radius,
            center = center
        )

        val gazeX = pose.pupilOffsetX * radius * 0.35f
        val gazeY = pose.pupilOffsetY * radius * 0.35f
        // Primary white catchlight (extra big & glossy when sparkleEyes is active)
        val mainCatchRadius = if (pose.sparkleEyes) radius * 0.48f else radius * 0.38f
        drawCircle(
            color = Color.White,
            radius = mainCatchRadius,
            center = Offset(center.x - radius * 0.24f + gazeX, center.y - radius * 0.26f + gazeY)
        )
        // Secondary tiny catchlight
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = if (pose.sparkleEyes) radius * 0.22f else radius * 0.16f,
            center = Offset(center.x + radius * 0.28f + gazeX, center.y + radius * 0.26f + gazeY)
        )
        if (pose.sparkleEyes) {
            drawFourPointSparkle(
                center = Offset(center.x + radius * 0.18f + gazeX, center.y - radius * 0.24f + gazeY),
                radius = radius * 0.34f,
                color = Color(0xFFFEF08A),
                sparklePath = paths.sparkle
            )
        }

        // Animated Top Eyelid Cover
        if (pose.eyelidCover > 0.02f) {
            val coverHeight = radius * 2.1f * pose.eyelidCover.coerceIn(0f, 1f)
            drawRect(
                color = DuiFurMain,
                topLeft = Offset(center.x - radius * 1.1f, center.y - radius * 1.05f),
                size = Size(radius * 2.2f, coverHeight)
            )
            // Eyelash rim line
            val lidY = (center.y - radius * 1.05f + coverHeight).coerceAtMost(center.y + radius * 0.7f)
            drawLine(
                color = DuiEyeInk,
                start = Offset(center.x - radius, lidY),
                end = Offset(center.x + radius, lidY),
                strokeWidth = radius * 0.26f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawMouthAndNose(
    noseCenter: Offset,
    headW: Float,
    headH: Float,
    mouthOpen: Float,
    strokeWidth: Float,
    paths: DuiVectorPaths
) {
    // Open articulated mouth (talking / happy cheering / yawn)
    if (mouthOpen > 0.14f) {
        val mouthW = headW * 0.18f
        val mouthH = headH * (0.08f + 0.13f * mouthOpen.coerceIn(0f, 1f))
        val mouthLeft = noseCenter.x - mouthW / 2f
        val mouthTop = noseCenter.y + headH * 0.045f

        val mouthPath = paths.mouth.apply {
            reset()
            addOval(
                androidx.compose.ui.geometry.Rect(
                    left = mouthLeft,
                    top = mouthTop,
                    right = mouthLeft + mouthW,
                    bottom = mouthTop + mouthH
                )
            )
        }
        clipPath(mouthPath) {
            drawRect(color = DuiMouthInside, topLeft = Offset(mouthLeft, mouthTop), size = Size(mouthW, mouthH))
            // Pink tongue at bottom of mouth
            drawOval(
                color = DuiTonguePink,
                topLeft = Offset(mouthLeft + mouthW * 0.18f, mouthTop + mouthH * 0.5f),
                size = Size(mouthW * 0.64f, mouthH * 0.65f)
            )
            // Cute single white top tooth peeking neatly
            val toothW = mouthW * 0.34f
            val toothH = mouthH * 0.3f
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(noseCenter.x - toothW / 2f, mouthTop - toothH * 0.15f),
                size = Size(toothW, toothH),
                cornerRadius = CornerRadius(toothW * 0.2f, toothW * 0.2f)
            )
        }
    } else {
        // Signature cute "w" bamboo rat smile + tiny peeking white buck tooth
        val smileY = noseCenter.y + headH * 0.06f
        val toothW = headW * 0.048f
        val toothH = headH * 0.036f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(noseCenter.x - toothW / 2f, smileY - toothH * 0.1f),
            size = Size(toothW, toothH),
            cornerRadius = CornerRadius(toothW * 0.25f, toothW * 0.25f)
        )
        val wPath = paths.smileW.apply {
            reset()
            moveTo(noseCenter.x - headW * 0.075f, smileY)
            quadraticTo(noseCenter.x - headW * 0.038f, smileY + headH * 0.048f, noseCenter.x, smileY + headH * 0.01f)
            quadraticTo(noseCenter.x + headW * 0.038f, smileY + headH * 0.048f, noseCenter.x + headW * 0.075f, smileY)
        }
        drawPath(
            path = wPath,
            color = DuiNoseDark,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Little rounded triangle nose on top
    val noseW = headW * 0.088f
    val noseH = headH * 0.062f
    drawOval(
        color = DuiNoseDark,
        topLeft = Offset(noseCenter.x - noseW / 2f, noseCenter.y - noseH / 2f),
        size = Size(noseW, noseH)
    )
}

private fun DrawScope.drawScholarGlasses(
    leftEyeCenter: Offset,
    rightEyeCenter: Offset,
    lensRadius: Float,
    strokeW: Float,
    gleamPhase: Float
) {
    // Lens glass tint
    drawCircle(color = Color(0xFFDBEAFE).copy(alpha = 0.22f), radius = lensRadius, center = leftEyeCenter)
    drawCircle(color = Color(0xFFDBEAFE).copy(alpha = 0.22f), radius = lensRadius, center = rightEyeCenter)

    // Animated diagonal white gleam across lenses
    val gleamAlpha = (0.25f + 0.35f * sin(gleamPhase * 2f * PI.toFloat())).coerceIn(0.1f, 0.6f)
    drawLine(
        color = Color.White.copy(alpha = gleamAlpha),
        start = Offset(leftEyeCenter.x - lensRadius * 0.45f, leftEyeCenter.y - lensRadius * 0.45f),
        end = Offset(leftEyeCenter.x + lensRadius * 0.35f, leftEyeCenter.y + lensRadius * 0.35f),
        strokeWidth = strokeW * 0.8f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = gleamAlpha),
        start = Offset(rightEyeCenter.x - lensRadius * 0.45f, rightEyeCenter.y - lensRadius * 0.45f),
        end = Offset(rightEyeCenter.x + lensRadius * 0.35f, rightEyeCenter.y + lensRadius * 0.35f),
        strokeWidth = strokeW * 0.8f,
        cap = StrokeCap.Round
    )

    // Frame rims & nose bridge
    drawCircle(
        color = DuiSlateGlass,
        radius = lensRadius,
        center = leftEyeCenter,
        style = Stroke(width = strokeW)
    )
    drawCircle(
        color = DuiSlateGlass,
        radius = lensRadius,
        center = rightEyeCenter,
        style = Stroke(width = strokeW)
    )
    drawLine(
        color = DuiSlateGlass,
        start = Offset(leftEyeCenter.x + lensRadius * 0.92f, leftEyeCenter.y - lensRadius * 0.1f),
        end = Offset(rightEyeCenter.x - lensRadius * 0.92f, rightEyeCenter.y - lensRadius * 0.1f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFocusHeadphones(
    headCx: Float,
    headCy: Float,
    headW: Float,
    headH: Float,
    bandStroke: Float
) {
    // Overhead headband arc
    drawArc(
        color = DuiScarfTeal,
        startAngle = 192f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(headCx - headW * 0.56f, headCy - headH * 0.58f),
        size = Size(headW * 1.12f, headH * 1.04f),
        style = Stroke(width = bandStroke, cap = StrokeCap.Round)
    )
    // Ear cups
    val cupW = headW * 0.14f
    val cupH = headH * 0.34f
    val cupY = headCy - cupH * 0.48f
    drawRoundRect(
        color = Color(0xFF0F766E),
        topLeft = Offset(headCx - headW * 0.57f, cupY),
        size = Size(cupW, cupH),
        cornerRadius = CornerRadius(cupW / 2f, cupW / 2f)
    )
    drawRoundRect(
        color = Color(0xFF0F766E),
        topLeft = Offset(headCx + headW * 0.57f - cupW, cupY),
        size = Size(cupW, cupH),
        cornerRadius = CornerRadius(cupW / 2f, cupW / 2f)
    )
    // Amber LED dot on headphone cup
    drawCircle(
        color = DuiAmberGold,
        radius = cupW * 0.24f,
        center = Offset(headCx + headW * 0.57f - cupW * 0.45f, cupY + cupH * 0.5f)
    )
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
    sparklePath: Path
) {
    val inner = radius * 0.3f
    sparklePath.apply {
        reset()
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
    drawPath(path = sparklePath, color = color)
}

private fun DrawScope.drawSleepZ(
    origin: Offset,
    sizePx: Float,
    color: Color,
    strokeW: Float,
    sleepPath: Path
) {
    sleepPath.apply {
        reset()
        moveTo(origin.x, origin.y)
        lineTo(origin.x + sizePx, origin.y)
        lineTo(origin.x, origin.y + sizePx)
        lineTo(origin.x + sizePx, origin.y + sizePx)
    }
    drawPath(
        path = sleepPath,
        color = color,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawMiniStudyBook(
    center: Offset,
    bookW: Float,
    bookH: Float
) {
    withTransform({
        rotate(degrees = -12f, pivot = center)
    }) {
        // Cover
        drawRoundRect(
            color = DuiScarfTeal,
            topLeft = Offset(center.x - bookW / 2f, center.y - bookH / 2f),
            size = Size(bookW, bookH),
            cornerRadius = CornerRadius(bookW * 0.18f, bookW * 0.18f)
        )
        // Cream pages stripe
        drawRoundRect(
            color = Color(0xFFFFFBEB),
            topLeft = Offset(center.x - bookW * 0.22f, center.y - bookH * 0.38f),
            size = Size(bookW * 0.56f, bookH * 0.76f),
            cornerRadius = CornerRadius(bookW * 0.08f, bookW * 0.08f)
        )
        // Amber spine bookmark
        drawRoundRect(
            color = DuiAmberGold,
            topLeft = Offset(center.x - bookW * 0.42f, center.y - bookH * 0.46f),
            size = Size(bookW * 0.16f, bookH * 0.92f),
            cornerRadius = CornerRadius(bookW * 0.06f, bookW * 0.06f)
        )
    }
}

private fun DrawScope.drawMagnifierProp(
    center: Offset,
    lensRadius: Float,
    strokeW: Float
) {
    // Handle
    drawLine(
        color = Color(0xFF92400E),
        start = Offset(center.x - lensRadius * 0.5f, center.y + lensRadius * 0.7f),
        end = Offset(center.x - lensRadius * 1.35f, center.y + lensRadius * 1.55f),
        strokeWidth = strokeW * 1.6f,
        cap = StrokeCap.Round
    )
    // Glass fill + highlight + gold rim
    drawCircle(
        color = Color(0xFFBAE6FD).copy(alpha = 0.42f),
        radius = lensRadius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = lensRadius * 0.26f,
        center = Offset(center.x - lensRadius * 0.32f, center.y - lensRadius * 0.32f)
    )
    drawCircle(
        color = DuiAmberGold,
        radius = lensRadius,
        center = center,
        style = Stroke(width = strokeW * 1.25f)
    )
}

private fun DrawScope.drawTrophyStarProp(
    center: Offset,
    radius: Float,
    pulse: Float,
    sparklePath: Path
) {
    // Outer glow halo
    drawCircle(
        color = DuiAmberGold.copy(alpha = 0.22f + 0.18f * pulse),
        radius = radius * (1.28f + 0.15f * pulse),
        center = center
    )
    // Gold medal backing + star sparkle
    drawCircle(
        color = DuiAmberGold,
        radius = radius * 0.85f,
        center = center
    )
    drawFourPointSparkle(
        center = center,
        radius = radius * 0.68f,
        color = Color(0xFFFFFBEB),
        sparklePath = sparklePath
    )
}

private fun DrawScope.drawMusicNote(
    origin: Offset,
    noteSize: Float,
    color: Color
) {
    drawCircle(
        color = color,
        radius = noteSize * 0.26f,
        center = Offset(origin.x, origin.y + noteSize * 0.55f)
    )
    drawLine(
        color = color,
        start = Offset(origin.x + noteSize * 0.18f, origin.y + noteSize * 0.52f),
        end = Offset(origin.x + noteSize * 0.18f, origin.y - noteSize * 0.28f),
        strokeWidth = noteSize * 0.16f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(origin.x + noteSize * 0.18f, origin.y - noteSize * 0.28f),
        end = Offset(origin.x + noteSize * 0.62f, origin.y - noteSize * 0.08f),
        strokeWidth = noteSize * 0.18f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSweatDrop(
    origin: Offset,
    dropW: Float,
    sweatPath: Path
) {
    sweatPath.apply {
        reset()
        moveTo(origin.x, origin.y)
        quadraticTo(origin.x - dropW * 0.55f, origin.y + dropW * 0.85f, origin.x, origin.y + dropW * 1.15f)
        quadraticTo(origin.x + dropW * 0.55f, origin.y + dropW * 0.85f, origin.x, origin.y)
        close()
    }
    drawPath(path = sweatPath, color = Color(0xFF38BDF8))
    drawCircle(
        color = Color.White.copy(alpha = 0.78f),
        radius = dropW * 0.13f,
        center = Offset(origin.x - dropW * 0.12f, origin.y + dropW * 0.72f)
    )
}

private fun DrawScope.drawConfettiBurst(
    w: Float,
    h: Float,
    progress: Float,
    sparklePath: Path
) {
    val spread = sin(progress.coerceIn(0f, 1f) * PI.toFloat())
    val alpha = (1f - progress * 0.75f).coerceIn(0f, 1f)
    val colors = listOf(DuiAmberGold, DuiScarfTeal, Color(0xFFF472B6), Color(0xFF38BDF8))
    val dirs = listOf(
        Offset(-0.38f, -0.34f),
        Offset(0.38f, -0.36f),
        Offset(-0.42f, -0.06f),
        Offset(0.42f, -0.08f),
        Offset(-0.26f, -0.44f),
        Offset(0.28f, -0.42f)
    )
    val cx = w * 0.5f
    val cy = h * 0.42f
    dirs.forEachIndexed { idx, dir ->
        val pos = Offset(cx + dir.x * w * spread, cy + dir.y * h * spread)
        val c = colors[idx % colors.size].copy(alpha = alpha)
        if (idx % 2 == 0) {
            drawFourPointSparkle(
                center = pos,
                radius = w * 0.042f * (0.6f + 0.4f * spread),
                color = c,
                sparklePath = sparklePath
            )
        } else {
            drawCircle(color = c, radius = w * 0.025f, center = pos)
        }
    }
}
