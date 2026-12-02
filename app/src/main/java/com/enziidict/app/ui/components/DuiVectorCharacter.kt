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

@Composable
fun DuiVectorCharacter(
    mood: MascotMood,
    motionLevel: MascotMotionLevel,
    wavePhase: Float,
    tapBurst: Float,
    speakingAmplitude: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val blinkAnim = remember { Animatable(0f) }

    LaunchedEffect(motionLevel, mood) {
        blinkAnim.snapTo(0f)
        if (motionLevel == MascotMotionLevel.OFF || mood == MascotMood.SLEEPY) {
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
        speakingAmplitude = speakingAmplitude
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // 1. Soft studio warmth backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFCF5),
                    Color(0xFFF6EFE0)
                ),
                center = Offset(cx, h * 0.44f),
                radius = w * 0.65f
            )
        )

        // 2. Ground shadow shrinks gently as Chú Dúi hops up
        val liftFactor = (-pose.bodyBobFraction * 8f).coerceIn(0f, 0.45f)
        val shadowW = w * (0.46f - 0.14f * liftFactor)
        val shadowH = h * (0.075f - 0.02f * liftFactor)
        drawOval(
            color = Color(0xFF6B4F35).copy(alpha = 0.18f - 0.07f * liftFactor),
            topLeft = Offset(cx - shadowW / 2f, h * 0.865f),
            size = Size(shadowW, shadowH)
        )

        val bobPx = pose.bodyBobFraction * h
        val bodyPivot = Offset(cx, h * 0.84f)

        // 3. Rigged Character Root (squash/stretch + vertical hop)
        withTransform({
            translate(top = bobPx)
            scale(
                scaleX = pose.bodySquashX,
                scaleY = pose.bodySquashY,
                pivot = bodyPivot
            )
        }) {
            // Chubby rounded body
            val bodyW = w * 0.47f
            val bodyH = h * 0.36f
            val bodyTop = h * 0.545f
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
            val bellyW = bodyW * 0.66f
            val bellyH = bodyH * 0.72f
            drawOval(
                color = DuiCreamBelly,
                topLeft = Offset(cx - bellyW / 2f, bodyTop + bodyH * 0.18f),
                size = Size(bellyW, bellyH)
            )

            // Cute little feet peeking at bottom
            val footW = w * 0.115f
            val footH = h * 0.068f
            val footY = h * 0.84f
            drawOval(
                color = DuiFurDark,
                topLeft = Offset(cx - w * 0.165f, footY),
                size = Size(footW, footH)
            )
            drawOval(
                color = DuiFurDark,
                topLeft = Offset(cx + w * 0.05f, footY),
                size = Size(footW, footH)
            )

            // Enzii Teal Scarf + Gold Charm around neck
            val scarfW = w * 0.38f
            val scarfH = h * 0.095f
            val scarfY = h * 0.555f
            drawRoundRect(
                color = DuiScarfTeal,
                topLeft = Offset(cx - scarfW / 2f, scarfY),
                size = Size(scarfW, scarfH),
                cornerRadius = CornerRadius(scarfH / 2f, scarfH / 2f)
            )
            // Scarf tail
            withTransform({
                rotate(degrees = 14f, pivot = Offset(cx + w * 0.11f, scarfY + scarfH * 0.7f))
            }) {
                drawRoundRect(
                    color = Color(0xFF0F766E),
                    topLeft = Offset(cx + w * 0.08f, scarfY + scarfH * 0.45f),
                    size = Size(w * 0.075f, h * 0.11f),
                    cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
                )
            }
            // Gold bell/charm
            drawCircle(
                color = DuiAmberGold,
                radius = w * 0.032f,
                center = Offset(cx, scarfY + scarfH * 0.85f)
            )

            // Left & Right Articulated Paws
            drawArticulatedPaw(
                shoulder = Offset(cx - w * 0.21f, h * 0.625f),
                pawWidth = w * 0.115f,
                pawLength = h * 0.175f,
                rotationDeg = 32f - (pose.pawsRaised * 98f) + pose.leftPawDeg,
                isLeft = true
            )
            drawArticulatedPaw(
                shoulder = Offset(cx + w * 0.21f, h * 0.625f),
                pawWidth = w * 0.115f,
                pawLength = h * 0.175f,
                rotationDeg = -32f + (pose.pawsRaised * 98f) + pose.rightPawDeg,
                isLeft = false
            )

            // 4. Articulated Head Group (rotates independently around neck pivot)
            val headPivot = Offset(cx, h * 0.555f)
            withTransform({
                rotate(degrees = pose.headTiltDeg, pivot = headPivot)
            }) {
                val headW = w * 0.54f
                val headH = h * 0.43f
                val headCx = cx
                val headCy = h * 0.375f

                // Left & Right Articulated Round Ears (behind head)
                drawArticulatedEar(
                    pivot = Offset(headCx - headW * 0.34f, headCy - headH * 0.34f),
                    radius = w * 0.098f,
                    rotationDeg = pose.leftEarDeg,
                    isLeft = true
                )
                drawArticulatedEar(
                    pivot = Offset(headCx + headW * 0.34f, headCy - headH * 0.34f),
                    radius = w * 0.098f,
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
                val tuftPath = Path().apply {
                    moveTo(headCx - w * 0.045f, headCy - headH * 0.48f)
                    quadraticTo(headCx, headCy - headH * 0.62f, headCx + w * 0.025f, headCy - headH * 0.49f)
                    quadraticTo(headCx + w * 0.06f, headCy - headH * 0.58f, headCx + w * 0.065f, headCy - headH * 0.46f)
                    close()
                }
                drawPath(path = tuftPath, color = DuiFurHighlight)

                // Soft cream cheek/muzzle mask (bamboo rat face!)
                val muzzleW = headW * 0.68f
                val muzzleH = headH * 0.44f
                drawOval(
                    color = DuiMuzzleCream,
                    topLeft = Offset(headCx - muzzleW / 2f, headCy + headH * 0.03f),
                    size = Size(muzzleW, muzzleH)
                )

                // Rosy Blush Cheeks
                val blushW = w * 0.095f
                val blushH = h * 0.048f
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
                val eyeRadius = w * 0.056f
                val eyeOffsetX = headW * 0.22f
                val eyeY = headCy - headH * 0.055f
                drawExpressiveEye(
                    center = Offset(headCx - eyeOffsetX, eyeY),
                    radius = eyeRadius,
                    pose = pose
                )
                drawExpressiveEye(
                    center = Offset(headCx + eyeOffsetX, eyeY),
                    radius = eyeRadius,
                    pose = pose
                )

                // Inquisitive raised eyebrow cue
                if (mood == MascotMood.INQUISITIVE) {
                    drawLine(
                        color = DuiFurDark,
                        start = Offset(headCx - eyeOffsetX - eyeRadius * 0.9f, eyeY - eyeRadius * 1.45f),
                        end = Offset(headCx - eyeOffsetX + eyeRadius * 0.7f, eyeY - eyeRadius * 1.75f),
                        strokeWidth = w * 0.022f,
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
                    strokeWidth = w * 0.02f
                )

                // Mood Props attached to head rig
                if (pose.showGlasses) {
                    drawScholarGlasses(
                        leftEyeCenter = Offset(headCx - eyeOffsetX, eyeY),
                        rightEyeCenter = Offset(headCx + eyeOffsetX, eyeY),
                        lensRadius = eyeRadius * 1.65f,
                        strokeW = w * 0.024f,
                        gleamPhase = wavePhase
                    )
                }
                if (pose.showHeadphones) {
                    drawFocusHeadphones(
                        headCx = headCx,
                        headCy = headCy,
                        headW = headW,
                        headH = headH,
                        bandStroke = w * 0.044f
                    )
                }
            }
        }

        // 5. Floating Ambient Mood Accents (Sparkles / Zzz / Question dot)
        if (pose.showSparkles) {
            val pulse = 0.5f + 0.5f * sin(wavePhase * 2f * PI.toFloat())
            drawFourPointSparkle(
                center = Offset(w * 0.85f, h * 0.16f - h * 0.03f * pulse),
                radius = w * 0.068f * (0.7f + 0.35f * pulse),
                color = DuiAmberGold.copy(alpha = 0.7f + 0.3f * pulse)
            )
            drawFourPointSparkle(
                center = Offset(w * 0.14f, h * 0.21f + h * 0.025f * pulse),
                radius = w * 0.048f * (0.7f + 0.35f * (1f - pulse)),
                color = Color(0xFFFBBF24).copy(alpha = 0.65f + 0.3f * (1f - pulse))
            )
        }
        if (pose.showCuriousMark) {
            val bob = sin(wavePhase * 2f * PI.toFloat())
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = w * 0.034f,
                center = Offset(w * 0.86f, h * 0.16f - h * 0.02f * bob)
            )
        }
        if (pose.showSleepZzz) {
            val drift = wavePhase
            drawSleepZ(
                origin = Offset(w * 0.77f, h * (0.21f - 0.06f * drift)),
                sizePx = w * 0.078f,
                color = Color(0xFF64748B).copy(alpha = 0.85f - 0.45f * drift),
                strokeW = w * 0.02f
            )
            drawSleepZ(
                origin = Offset(w * 0.86f, h * (0.14f - 0.05f * drift)),
                sizePx = w * 0.056f,
                color = Color(0xFF64748B).copy(alpha = 0.65f - 0.35f * drift),
                strokeW = w * 0.016f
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
    pose: DuiRigPose
) {
    if (pose.happyEyeArc) {
        val arcPath = Path().apply {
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

    val eyeClip = Path().apply {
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
        // Primary white catchlight
        drawCircle(
            color = Color.White,
            radius = radius * 0.38f,
            center = Offset(center.x - radius * 0.26f + gazeX, center.y - radius * 0.28f + gazeY)
        )
        // Secondary tiny catchlight
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = radius * 0.16f,
            center = Offset(center.x + radius * 0.28f + gazeX, center.y + radius * 0.26f + gazeY)
        )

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
    strokeWidth: Float
) {
    // Open articulated mouth (talking / happy cheering / yawn)
    if (mouthOpen > 0.14f) {
        val mouthW = headW * 0.18f
        val mouthH = headH * (0.08f + 0.13f * mouthOpen.coerceIn(0f, 1f))
        val mouthLeft = noseCenter.x - mouthW / 2f
        val mouthTop = noseCenter.y + headH * 0.045f

        val mouthPath = Path().apply {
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
        val wPath = Path().apply {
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
    color: Color
) {
    val inner = radius * 0.3f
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

private fun DrawScope.drawSleepZ(
    origin: Offset,
    sizePx: Float,
    color: Color,
    strokeW: Float
) {
    val path = Path().apply {
        moveTo(origin.x, origin.y)
        lineTo(origin.x + sizePx, origin.y)
        lineTo(origin.x, origin.y + sizePx)
        lineTo(origin.x + sizePx, origin.y + sizePx)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
