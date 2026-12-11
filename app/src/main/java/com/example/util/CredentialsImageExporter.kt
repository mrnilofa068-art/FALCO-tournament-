package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CredentialsImageExporter {

    fun generateRecoveryCardBitmap(user: UserEntity): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep esports obsidian gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#0A0D14"),
                    Color.parseColor("#141C2B"),
                    Color.parseColor("#0D121C")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Outer neon border card
        val cardRect = RectF(56f, 56f, width - 56f, height - 56f)
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#121722")
        }
        canvas.drawRoundRect(cardRect, 40f, 40f, cardFillPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                56f, 56f, width - 56f, height - 56f,
                Color.parseColor("#FF5722"),
                Color.parseColor("#FFB300"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(cardRect, 40f, 40f, borderPaint)

        // Top fiery accent banner
        val headerRect = RectF(56f, 56f, width - 56f, 290f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                56f, 56f, width - 56f, 290f,
                Color.parseColor("#FF5722"),
                Color.parseColor("#D84315"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 40f, 40f, headerPaint)
        canvas.drawRect(56f, 220f, width - 56f, 290f, headerPaint)

        // Brand Header Text
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("FLCO TOURNAMENT", width / 2f, 165f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFE0B2")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("OFFICIAL PLAYER ARENA PASS", width / 2f, 232f, subtitlePaint)

        // Player info label
        val sectionLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9AA5BA")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 42f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }

        canvas.drawText("PLAYER NAME (IGN)", 112f, 385f, sectionLabelPaint)
        canvas.drawText(user.playerName.take(20), 112f, 440f, valuePaint)

        canvas.drawText("FREE FIRE UID", 640f, 385f, sectionLabelPaint)
        canvas.drawText(user.ffUid.take(18), 640f, 440f, valuePaint)

        // Fixed User ID Highlight Box
        val idBoxRect = RectF(104f, 510f, width - 104f, 745f)
        val boxBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A2232")
        }
        canvas.drawRoundRect(idBoxRect, 28f, 28f, boxBgPaint)

        val idBoxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#FFB300")
        }
        canvas.drawRoundRect(idBoxRect, 28f, 28f, idBoxStroke)

        val boxLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFB300")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("FIXED 10-DIGIT USER ID (GLOBAL)", width / 2f, 575f, boxLabelPaint)

        val monoBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 84f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(user.userId, width / 2f, 685f, monoBigPaint)

        // Linked Google Account Box
        val emailBoxRect = RectF(104f, 795f, width - 104f, 1020f)
        canvas.drawRoundRect(emailBoxRect, 28f, 28f, boxBgPaint)

        val emailBoxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#FF5722")
        }
        canvas.drawRoundRect(emailBoxRect, 28f, 28f, emailBoxStroke)

        val emailLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF784E")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("LINKED GOOGLE ACCOUNT", width / 2f, 860f, emailLabelPaint)

        val emailText = user.email.ifBlank { "Google Verified Account" }
        val emailValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (emailText.length > 28) 34f else 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(emailText, width / 2f, 955f, emailValuePaint)

        // Footer instructions
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date(user.createdAtMillis))
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E676")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("CLOUD SYNCED ACROSS ALL DEVICES", width / 2f, 1125f, footerPaint)

        val subFooterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9AA5BA")
            textSize = 25f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Sign in with Google anytime to access your wallet & matches.", width / 2f, 1178f, subFooterPaint)
        canvas.drawText("Player #${user.sequenceNumber}  •  Joined $dateStr", width / 2f, 1232f, subFooterPaint)

        return bitmap
    }

    suspend fun saveRecoveryCardToGallery(context: Context, user: UserEntity): Result<String> =
        withContext(Dispatchers.IO) {
            val bitmap = generateRecoveryCardBitmap(user)
            val fileName = "FLCO_ID_${user.userId}.png"
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/FLCO Tournament"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Could not create MediaStore entry.")

                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            throw IllegalStateException("Failed to write PNG image.")
                        }
                    } ?: throw IllegalStateException("Could not open output stream.")

                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)

                    Result.success("Pictures/FLCO Tournament/$fileName")
                } else {
                    val picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                        ?: context.filesDir
                    val folder = File(picturesDir, "FLCO Tournament").apply { mkdirs() }
                    val outFile = File(folder, fileName)
                    FileOutputStream(outFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    Result.success(outFile.absolutePath)
                }
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                bitmap.recycle()
            }
        }
}
