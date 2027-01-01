package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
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
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

object QrCodeGenerator {

    /**
     * Generates a crisp raw QR code Bitmap using ZXing with high error correction.
     */
    fun generateQrBitmap(url: String, sizePx: Int = 900): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        val matrix = QRCodeWriter().encode(url.trim(), BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = IntArray(sizePx * sizePx)
        val darkGreen = Color.rgb(6, 64, 36)
        val white = Color.WHITE
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (matrix.get(x, y)) darkGreen else white
            }
        }
        return Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        }
    }

    /**
     * Renders a high-resolution print-ready branded HD TANI poster PNG (1200 x 1600 px)
     * suitable for banners, brochures, or seed/fertilizer packaging.
     */
    fun generatePrintPosterBitmap(url: String): Bitmap {
        val width = 1200
        val height = 1600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm cream background
        canvas.drawColor(Color.rgb(250, 247, 238))

        // Top emerald header band with gradient
        val headerHeight = 290f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), headerHeight,
                Color.rgb(6, 64, 36),
                Color.rgb(18, 108, 60),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, headerPaint)

        // Gold accent bar
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(229, 179, 53)
        }
        canvas.drawRect(0f, headerHeight, width.toFloat(), headerHeight + 18f, goldPaint)

        // Brand Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 208, 92)
            textSize = 96f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("HD TANI", width / 2f, 150f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Pendaftaran Resmi Petani Mitra", width / 2f, 222f, subtitlePaint)

        // White QR Card container with gold border
        val cardLeft = 140f
        val cardTop = 390f
        val cardRight = width - 140f
        val cardBottom = 1310f
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 6, 64, 36)
        }
        canvas.drawRoundRect(
            RectF(cardLeft + 8f, cardTop + 14f, cardRight + 8f, cardBottom + 14f),
            48f, 48f, shadowPaint
        )

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardBgPaint)

        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(212, 155, 30)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardBorderPaint)

        // High-res QR Bitmap inside card
        val qrSize = 800
        val qrBitmap = generateQrBitmap(url, qrSize)
        val qrLeft = (width - qrSize) / 2f
        val qrTop = cardTop + 60f
        canvas.drawBitmap(qrBitmap, qrLeft, qrTop, null)

        // Scan Instruction text
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(6, 64, 36)
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("PINDAI UNTUK DAFTAR", width / 2f, 1410f, ctaPaint)

        val helperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(66, 89, 75)
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Gratis • Tanpa Login • Mudah Diisi di HP", width / 2f, 1468f, helperPaint)

        // URL Footer
        val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(102, 124, 110)
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        val displayUrl = if (url.length > 62) url.take(59) + "..." else url
        canvas.drawText(displayUrl, width / 2f, 1538f, urlPaint)

        return bitmap
    }

    /**
     * Zero-permission save to Pictures/HD TANI on Android 10+ (MediaStore).
     * Falls back to app cache + FileProvider share on older API levels.
     */
    fun savePosterToGallery(context: Context, bitmap: Bitmap): Result<String> {
        return try {
            val fileName = "QR_HD_TANI_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/HD TANI"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(IllegalStateException("Gagal membuat file gambar di Galeri."))

                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } ?: return Result.failure(IllegalStateException("Gagal menulis PNG resolusi tinggi."))

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success("Tersimpan di Galeri/Pictures/HD TANI/$fileName")
            } else {
                sharePosterPng(context, bitmap)
                Result.success("Gambar QR siap dibagikan atau disimpan.")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun sharePosterPng(context: Context, bitmap: Bitmap): Result<Unit> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "QR_HD_TANI_Cetak.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Kode QR Pendaftaran Petani HD TANI")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Kode QR HD TANI"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
