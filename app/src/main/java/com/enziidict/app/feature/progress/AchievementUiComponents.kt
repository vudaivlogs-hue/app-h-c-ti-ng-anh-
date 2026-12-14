package com.enziidict.app.feature.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.database.AchievementCelebrationUi
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics
import kotlinx.coroutines.launch

private val CardTealDark = Color(0xFF0F766E)
private val CardTeal = Color(0xFF0D9488)
private val CardAmber = Color(0xFFF59E0B)
private val CardInk = Color(0xFF134E4A)

/**
 * Clean, minimalist Shareable Progress Card synchronized with Enzii Dict brand palette
 * (#0D9488 teal + #F59E0B warm amber + Chú Dúi HAPPY mascot).
 */
@Composable
fun ShareableProgressCard(
    data: ShareProgressCardData,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, CardAmber.copy(alpha = 0.65f)),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(CardTealDark, CardTeal)
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "ENZII DICT",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = data.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                DuiMascotView(
                    state = MascotState(
                        mood = MascotMood.HAPPY,
                        motionLevel = MascotMotionLevel.EXPRESSIVE,
                        action = MascotAction.CELEBRATE_JUMP,
                        actionTriggerKey = 1
                    ),
                    size = 86.dp
                )

                if (!data.badgeTitleVi.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardAmber
                    ) {
                        Text(
                            text = data.badgeTitleVi,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = CardInk
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = data.headlineVi,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = data.subtitleVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp)),
                    color = Color.White.copy(alpha = 0.96f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ShareStatItem(
                            value = "${data.streakDays} ngày",
                            label = "Streak",
                            valueColor = CardAmber,
                            modifier = Modifier.weight(1f)
                        )
                        ShareStatItem(
                            value = "${data.learnedWordsCount} từ",
                            label = "Đã học",
                            valueColor = CardTeal,
                            modifier = Modifier.weight(1f)
                        )
                        ShareStatItem(
                            value = "${data.totalXp}",
                            label = "Điểm XP",
                            valueColor = CardTealDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "Huy hiệu mở khóa: ${data.unlockedBadgesCount}/${data.totalBadgesCount} • Học mỗi ngày cùng Chú Dúi",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFEF3C7),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ShareStatItem(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CardInk.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Celebration dialog displayed when a learner unlocks a new milestone (or inspects a badge),
 * complete with Chú Dúi HAPPY mascot, achievement details, shareable card, and Intent.ACTION_SEND export.
 */
@Composable
fun AchievementCelebrationDialog(
    celebration: AchievementCelebrationUi,
    onDismiss: () -> Unit,
    headlineOverride: String = "Chúc mừng đạt cột mốc mới!"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberEnziiHaptics()
    var isSharing by remember { mutableStateOf(false) }
    var shareError by remember { mutableStateOf<String?>(null) }

    val cardData = remember(celebration, headlineOverride) {
        ShareProgressCardData(
            headlineVi = headlineOverride,
            subtitleVi = celebration.definition.descriptionVi,
            badgeTitleVi = celebration.definition.titleVi,
            streakDays = celebration.currentStreak,
            learnedWordsCount = celebration.learnedWordsCount,
            totalXp = celebration.totalXp,
            unlockedBadgesCount = celebration.unlockedBadgesCount,
            totalBadgesCount = celebration.totalBadgesCount,
            dateLabel = celebration.unlockedDate
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShareableProgressCard(data = cardData)
                shareError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSharing) return@Button
                    haptics.confirm()
                    isSharing = true
                    shareError = null
                    scope.launch {
                        val result = ProgressCardBitmapRenderer.shareProgressCard(context, cardData)
                        isSharing = false
                        result.onFailure { err ->
                            shareError = "Không thể tạo ảnh chia sẻ (${err.localizedMessage ?: "Lỗi"})."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
            ) {
                if (isSharing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đang tạo ảnh...")
                } else {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ thẻ")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tuyệt vời")
            }
        }
    )
}

@Composable
fun ShareProgressPreviewDialog(
    cardData: ShareProgressCardData,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberEnziiHaptics()
    var isSharing by remember { mutableStateOf(false) }
    var shareError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Thẻ chia sẻ tiến độ",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShareableProgressCard(data = cardData)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ảnh thẻ sẽ được tạo ở độ phân giải cao (1080×1350) để chia sẻ lên story hoặc gửi bạn bè.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                shareError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSharing) return@Button
                    haptics.confirm()
                    isSharing = true
                    shareError = null
                    scope.launch {
                        val result = ProgressCardBitmapRenderer.shareProgressCard(context, cardData)
                        isSharing = false
                        result.onFailure { err ->
                            shareError = "Không thể chia sẻ ảnh (${err.localizedMessage ?: "Lỗi"})."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CardTeal)
            ) {
                if (isSharing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đang xuất PNG...")
                } else {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ ngay")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}
