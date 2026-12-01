package com.enziidict.app.feature.progress

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.enziidict.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ShareProgressCardData(
    val headlineVi: String,
    val subtitleVi: String,
    val badgeTitleVi: String?,
    val streakDays: Int,
    val learnedWordsCount: Int,
    val totalXp: Int,
    val unlockedBadgesCount: Int,
    val totalBadgesCount: Int,
    val dateLabel: String
)

object ProgressCardBitmapRenderer {

    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1350
    private const val CACHE_SUBDIR = "shared_cards"
    private const val MAX_CACHED_FILES = 3

    private const val TEAL_DARK = 0xFF0F766E.toInt()
    private const val TEAL_PRIMARY = 0xFF0D9488.toInt()
    private const val TEAL_DEEP = 0xFF115E59.toInt()
    private const val AMBER_ACCENT = 0xFFF59E0B.toInt()
    private const val AMBER_SOFT = 0xFFFEF3C7.toInt()
    private const val INK_DARK = 0xFF134E4A.toInt()

    /**
     * Renders a clean, minimalist 1080x1350 Shareable Progress Card into a software ARGB_8888 Bitmap.
     * Caller owns the returned Bitmap and must call [Bitmap.recycle] when done writing/encoding.
     */
    fun renderBitmap(context: Context, data: ShareProgressCardData): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background gradient (Teal #0F766E -> #0D9488 -> #115E59)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(),
                intArrayOf(TEAL_DARK, TEAL_PRIMARY, TEAL_DEEP),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // Subtle decorative warm amber & light teal orbs
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(38, 245, 158, 11)
        }
        canvas.drawCircle(950f, 160f, 220f, orbPaint)
        orbPaint.color = Color.argb(26, 255, 255, 255)
        canvas.drawCircle(110f, 1180f, 260f, orbPaint)

        // Inner crisp card frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(55, 255, 255, 255)
        }
        canvas.drawRoundRect(RectF(42f, 42f, CARD_WIDTH - 42f, CARD_HEIGHT - 42f), 48f, 48f, framePaint)

        // 2. Top Header: Brand Pill & Date
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 255, 255, 255)
        }
        canvas.drawRoundRect(RectF(84f, 88f, 520f, 150f), 31f, 31f, pillPaint)

        val brandTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        canvas.drawText("ENZII DICT", 118f, 129f, brandTextPaint)

        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 255, 255, 255)
            textSize = 28f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        canvas.drawText(data.dateLabel, CARD_WIDTH - 88f, 129f, datePaint)

        // 3. Mascot Avatar Circle (Chú Dúi HAPPY)
        val mascotCenterX = CARD_WIDTH / 2f
        val mascotCenterY = 395f
        val mascotRadius = 166f

        val ringGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AMBER_ACCENT
            style = Paint.Style.FILL
        }
        canvas.drawCircle(mascotCenterX, mascotCenterY, mascotRadius + 12f, ringGlowPaint)

        val avatarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AMBER_SOFT
        }
        canvas.drawCircle(mascotCenterX, mascotCenterY, mascotRadius, avatarBgPaint)

        val decodeOpts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val mascotBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.mascot_dui_happy, decodeOpts)
        }.getOrNull()

        try {
            if (mascotBitmap != null) {
                val clipPath = Path().apply {
                    addCircle(mascotCenterX, mascotCenterY, mascotRadius - 4f, Path.Direction.CW)
                }
                canvas.save()
                canvas.clipPath(clipPath)
                val dstSize = (mascotRadius - 4f) * 2f
                val left = mascotCenterX - dstSize / 2f
                val top = mascotCenterY - dstSize / 2f
                canvas.drawBitmap(
                    mascotBitmap,
                    null,
                    RectF(left, top, left + dstSize, top + dstSize),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                )
                canvas.restore()
            }
        } finally {
            mascotBitmap?.recycle()
        }

        // 4. Optional Milestone Pill
        var textTopY = 610f
        if (!data.badgeTitleVi.isNullOrBlank()) {
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = INK_DARK
                textSize = 31f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val badgeText = data.badgeTitleVi.trim()
            val badgeTextWidth = badgePaint.measureText(badgeText)
            val pillW = (badgeTextWidth + 76f).coerceIn(280f, 880f)
            val pillRect = RectF(
                mascotCenterX - pillW / 2f,
                textTopY,
                mascotCenterX + pillW / 2f,
                textTopY + 64f
            )
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AMBER_ACCENT
            }
            canvas.drawRoundRect(pillRect, 32f, 32f, badgeBgPaint)
            val textX = mascotCenterX - badgeTextWidth / 2f
            canvas.drawText(badgeText, textX, textTopY + 43f, badgePaint)
            textTopY += 98f
        } else {
            textTopY += 16f
        }

        // 5. Headline & Subtitle (wrapped cleanly with StaticLayout)
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headlineLayout = StaticLayout.Builder
            .obtain(data.headlineVi, 0, data.headlineVi.length, headlinePaint, CARD_WIDTH - 168)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(4f, 1.05f)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(84f, textTopY)
        headlineLayout.draw(canvas)
        canvas.restore()

        val subtitleTopY = textTopY + headlineLayout.height + 16f
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val subtitleLayout = StaticLayout.Builder
            .obtain(data.subtitleVi, 0, data.subtitleVi.length, subtitlePaint, CARD_WIDTH - 180)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(4f, 1.08f)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(90f, subtitleTopY)
        subtitleLayout.draw(canvas)
        canvas.restore()

        // 6. Clean 3-Stat Surface Panel
        val statsTop = 940f
        val statsBottom = 1168f
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(245, 255, 255, 255)
        }
        canvas.drawRoundRect(
            RectF(84f, statsTop, CARD_WIDTH - 84f, statsBottom),
            36f,
            36f,
            panelPaint
        )

        val panelInnerWidth = (CARD_WIDTH - 168f)
        val colWidth = panelInnerWidth / 3f
        val statItems = listOf(
            Triple("${data.streakDays} ngày", "Chuỗi Streak", AMBER_ACCENT),
            Triple("${data.learnedWordsCount} từ", "Đã học", TEAL_PRIMARY),
            Triple("${data.totalXp}", "Điểm XP", TEAL_DARK)
        )
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(35, 19, 78, 74)
            strokeWidth = 2f
        }

        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 46f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 19, 78, 74)
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        statItems.forEachIndexed { idx, (valStr, lblStr, accentColor) ->
            val cx = 84f + colWidth * idx + colWidth / 2f
            valuePaint.color = accentColor
            canvas.drawText(valStr, cx, statsTop + 106f, valuePaint)
            canvas.drawText(lblStr, cx, statsTop + 162f, labelPaint)
            if (idx < statItems.lastIndex) {
                val divX = 84f + colWidth * (idx + 1)
                canvas.drawLine(divX, statsTop + 44f, divX, statsBottom - 44f, dividerPaint)
            }
        }

        // 7. Footer bar
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 254, 243, 199)
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "Huy hiệu mở khóa: ${data.unlockedBadgesCount}/${data.totalBadgesCount} • Học mỗi ngày cùng Chú Dúi",
            mascotCenterX,
            1248f,
            footerPaint
        )

        return bitmap
    }

    /**
     * Renders the progress card off the main thread, writes a PNG to app cache, and always
     * recycles the native Bitmap inside `finally` to avoid memory leaks.
     */
    suspend fun renderAndWriteCacheFile(
        context: Context,
        data: ShareProgressCardData
    ): Result<File> = withContext(Dispatchers.Default) {
        runCatching {
            val cacheFolder = File(context.cacheDir, CACHE_SUBDIR).apply { mkdirs() }
            cleanupOldCacheFiles(cacheFolder)
            val outputFile = File(cacheFolder, "enzii_progress_${System.currentTimeMillis()}.png")

            val bitmap = renderBitmap(context, data)
            try {
                FileOutputStream(outputFile).use { stream ->
                    val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                    if (!ok) {
                        error("Không thể nén ảnh PNG cho thẻ tiến độ.")
                    }
                    stream.flush()
                }
            } finally {
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
            outputFile
        }
    }

    suspend fun shareProgressCard(
        context: Context,
        data: ShareProgressCardData
    ): Result<Unit> {
        val fileResult = renderAndWriteCacheFile(context, data)
        val file = fileResult.getOrElse { return Result.failure(it) }

        return withContext(Dispatchers.Main) {
            runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareText = buildString {
                    append(data.headlineVi)
                    append(" — ")
                    append("${data.streakDays} ngày Streak, ${data.learnedWordsCount} từ đã học, ${data.totalXp} XP cùng Enzii Dict!")
                }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    clipData = ClipData.newRawUri("Enzii Progress Card", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, "Chia sẻ thẻ tiến độ Enzii Dict").apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    if (context !is Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(chooser)
            }
        }
    }

    private fun cleanupOldCacheFiles(cacheFolder: File) {
        val existing = cacheFolder.listFiles()
            ?.filter { it.isFile && it.extension.equals("png", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        existing.drop(MAX_CACHED_FILES - 1).forEach { stale ->
            runCatching { stale.delete() }
        }
    }
}
