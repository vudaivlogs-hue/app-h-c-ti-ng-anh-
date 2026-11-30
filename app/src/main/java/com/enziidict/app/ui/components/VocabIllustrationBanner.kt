package com.enziidict.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.enziidict.app.core.database.VocabVisualMeta

@Composable
fun FlashcardIllustrationCard(
    imageUrl: String?,
    isResolving: Boolean,
    visualMeta: VocabVisualMeta?,
    fallbackWord: String,
    partOfSpeech: String,
    levelCode: String?,
    topicIcon: ImageVector,
    modifier: Modifier = Modifier,
    height: Dp = 140.dp
) {
    val accent = parseFolderColor(
        colorHex = visualMeta?.accentHex.orEmpty(),
        fallback = Color(0xFF0D9488)
    )
    val sceneHint = visualMeta?.imageQuery?.takeIf { it.isNotBlank() } ?: fallbackWord
    val cleanUrl = imageUrl?.trim().orEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))
    ) {
        when {
            cleanUrl.isNotEmpty() -> {
                val context = LocalContext.current
                val request = ImageRequest.Builder(context)
                    .data(cleanUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build()

                Box(modifier = Modifier.fillMaxSize()) {
                    SubcomposeAsyncImage(
                        model = request,
                        contentDescription = sceneHint,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            IllustrationShimmerPlaceholder(accent = accent)
                        },
                        error = {
                            AestheticVectorIllustrationFallback(
                                accent = accent,
                                sceneHint = sceneHint,
                                partOfSpeech = partOfSpeech,
                                levelCode = levelCode,
                                topicIcon = topicIcon
                            )
                        }
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                )
                            )
                    )

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.48f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = topicIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = sceneHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            isResolving -> {
                IllustrationShimmerPlaceholder(accent = accent)
            }

            else -> {
                AestheticVectorIllustrationFallback(
                    accent = accent,
                    sceneHint = sceneHint,
                    partOfSpeech = partOfSpeech,
                    levelCode = levelCode,
                    topicIcon = topicIcon
                )
            }
        }
    }
}

@Composable
private fun IllustrationShimmerPlaceholder(
    accent: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "flashcard_img_shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val baseColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    val highlightColor = accent.copy(alpha = 0.18f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 320f, 180f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(shimmerBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            )
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            )
        }
    }
}

@Composable
private fun AestheticVectorIllustrationFallback(
    accent: Color,
    sceneHint: String,
    partOfSpeech: String,
    levelCode: String?,
    topicIcon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.16f),
                        accent.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .align(Alignment.TopEnd)
                .offset(x = 26.dp, y = (-26).dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.10f))
        )
        Box(
            modifier = Modifier
                .size(74.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-18).dp, y = 20.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.08f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(54.dp),
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = topicIcon,
                        contentDescription = sceneHint,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = sceneHint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                levelCode?.takeIf { it.isNotBlank() }?.let { CefrPill(it) }
                if (levelCode.isNullOrBlank() && partOfSpeech.isNotBlank()) {
                    PosPill(partOfSpeech)
                }
            }
        }
    }
}

@Composable
fun VocabIllustrationBanner(
    visualMeta: VocabVisualMeta?,
    fallbackWord: String,
    levelCode: String?,
    topicIcon: ImageVector,
    modifier: Modifier = Modifier
) {
    FlashcardIllustrationCard(
        imageUrl = visualMeta?.imageUrl,
        isResolving = false,
        visualMeta = visualMeta,
        fallbackWord = fallbackWord,
        partOfSpeech = "",
        levelCode = levelCode,
        topicIcon = topicIcon,
        modifier = modifier,
        height = 132.dp
    )
}
