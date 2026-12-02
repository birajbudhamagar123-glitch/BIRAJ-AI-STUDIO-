package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.resolveStudioDrawable
import java.io.File
import java.io.FileOutputStream

object ToolsExportHelper {
  fun exportTextAsPdf(
    context: Context,
    title: String,
    bodyText: String,
  ): Result<String> = runCatching {
    val pdf = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 44f
    val maxTextWidth = pageWidth - (margin * 2)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textSize = 18f
      isFakeBoldText = true
      color = android.graphics.Color.BLACK
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textSize = 11.5f
      color = android.graphics.Color.DKGRAY
    }

    val wrappedLines = wrapLines(bodyText, bodyPaint, maxTextWidth)
    var pageNumber = 1
    var lineIndex = 0

    while (lineIndex < wrappedLines.size || pageNumber == 1) {
      val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
      val page = pdf.startPage(pageInfo)
      val canvas = page.canvas
      var y = margin + 12f

      if (pageNumber == 1) {
        canvas.drawText(title.take(64), margin, y, titlePaint)
        y += 28f
      }

      while (lineIndex < wrappedLines.size && y < pageHeight - margin) {
        canvas.drawText(wrappedLines[lineIndex], margin, y, bodyPaint)
        y += 17f
        lineIndex++
      }
      pdf.finishPage(page)
      pageNumber++
      if (lineIndex >= wrappedLines.size) break
    }

    val safeName = sanitizeFilename(title)
    val fileName = "biraj_${safeName}_${System.currentTimeMillis()}.pdf"
    saveBytesToDownloads(context, fileName, "application/pdf") { out ->
      pdf.writeTo(out)
    }
    pdf.close()
    fileName
  }

  fun exportPlainTextFile(
    context: Context,
    title: String,
    extension: String,
    content: String,
  ): Result<String> = runCatching {
    val safeName = sanitizeFilename(title)
    val fileName = "biraj_${safeName}_${System.currentTimeMillis()}.$extension"
    saveBytesToDownloads(context, fileName, "text/plain") { out ->
      out.write(content.toByteArray(Charsets.UTF_8))
    }
    fileName
  }

  fun exportBitmapToGallery(
    context: Context,
    title: String,
    bitmap: Bitmap,
  ): Result<String> = runCatching {
    val safeName = sanitizeFilename(title)
    val fileName = "biraj_${safeName}_${System.currentTimeMillis()}.png"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Biraj AI Studio")
        put(MediaStore.Images.Media.IS_PENDING, 1)
      }
      val resolver = context.contentResolver
      val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: error("Unable to create MediaStore image")
      resolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      } ?: error("Unable to open image stream")
      values.clear()
      values.put(MediaStore.Images.Media.IS_PENDING, 0)
      resolver.update(uri, values, null, null)
    } else {
      val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Biraj AI Studio")
        .apply { mkdirs() }
      FileOutputStream(File(dir, fileName)).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      }
    }
    fileName
  }

  fun generateQrMatrixBitmap(payload: String, sizePx: Int = 640): Bitmap {
    val grid = 25
    val cell = sizePx / grid.toFloat()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.rgb(8, 8, 12))

    val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = android.graphics.Color.rgb(245, 183, 49)
    }
    val orangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = android.graphics.Color.rgb(255, 109, 31)
    }

    val hashSeed = payload.hashCode()
    for (r in 0 until grid) {
      for (c in 0 until grid) {
        val inFinder =
          (r < 7 && c < 7) || (r < 7 && c >= grid - 7) || (r >= grid - 7 && c < 7)
        val drawCell = if (inFinder) {
          val lr = if (r >= grid - 7) r - (grid - 7) else r
          val lc = if (c >= grid - 7) c - (grid - 7) else c
          lr == 0 || lr == 6 || lc == 0 || lc == 6 || (lr in 2..4 && lc in 2..4)
        } else {
          ((r * 31 + c * 17 + hashSeed) and 1) == 0
        }
        if (drawCell) {
          val paint = if (inFinder) orangePaint else goldPaint
          canvas.drawRoundRect(
            c * cell + 2f,
            r * cell + 2f,
            (c + 1) * cell - 2f,
            (r + 1) * cell - 2f,
            4f,
            4f,
            paint,
          )
        }
      }
    }
    return bitmap
  }

  fun loadResultBitmap(
    context: Context,
    sourceUri: String?,
    demoDrawableName: String,
    qrPayload: String? = null,
  ): Bitmap? {
    if (qrPayload != null) {
      return generateQrMatrixBitmap(qrPayload)
    }
    if (!sourceUri.isNullOrBlank()) {
      return runCatching {
        context.contentResolver.openInputStream(Uri.parse(sourceUri))?.use {
          BitmapFactory.decodeStream(it)
        }
      }.getOrNull()
    }
    val resId = resolveStudioDrawable(demoDrawableName) ?: return null
    return BitmapFactory.decodeResource(context.resources, resId)
  }

  fun inspectUploadedDocument(context: Context, uri: Uri): String {
    return runCatching {
      val mime = context.contentResolver.getType(uri).orEmpty()
      if (mime.contains("pdf", ignoreCase = true)) {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
          val renderer = PdfRenderer(pfd)
          val count = renderer.pageCount
          renderer.close()
          "PDF document ($count ${if (count == 1) "page" else "pages"})"
        } ?: "PDF document"
      } else {
        val snippet = context.contentResolver.openInputStream(uri)?.use { stream ->
          stream.bufferedReader().readText().take(280)
        }.orEmpty()
        if (snippet.isNotBlank()) "Text document: $snippet" else "Uploaded document"
      }
    }.getOrDefault("Uploaded document")
  }

  private fun saveBytesToDownloads(
    context: Context,
    fileName: String,
    mimeType: String,
    writer: (java.io.OutputStream) -> Unit,
  ) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, mimeType)
        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Biraj AI Studio")
        put(MediaStore.Downloads.IS_PENDING, 1)
      }
      val resolver = context.contentResolver
      val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        ?: error("Unable to create download file")
      resolver.openOutputStream(uri)?.use(writer) ?: error("Unable to open download stream")
      values.clear()
      values.put(MediaStore.Downloads.IS_PENDING, 0)
      resolver.update(uri, values, null, null)
    } else {
      val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Biraj AI Studio")
        .apply { mkdirs() }
      FileOutputStream(File(dir, fileName)).use(writer)
    }
  }

  private fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
    val result = mutableListOf<String>()
    text.lines().forEach { rawLine ->
      if (rawLine.isBlank()) {
        result.add("")
      } else {
        var remaining = rawLine
        while (remaining.isNotEmpty()) {
          val count = paint.breakText(remaining, true, maxWidth, null).coerceAtLeast(1)
          result.add(remaining.substring(0, count))
          remaining = remaining.substring(count)
        }
      }
    }
    return result
  }

  private fun sanitizeFilename(raw: String): String {
    return raw.lowercase()
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .ifBlank { "studio_export" }
  }
}
