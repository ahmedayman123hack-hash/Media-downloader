package com.ahmed.mediadownloader

import android.content.Context
import android.os.Environment
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import java.io.File

sealed class DownloadResult {
    data class Success(val file: File) : DownloadResult()
    data class Failure(val message: String) : DownloadResult()
}

/**
 * Thin wrapper around youtubedl-android (yt-dlp compiled for Android).
 * The engine is awaited before any yt-dlp API is touched, avoiding the
 * cold-start "instance not initialized" race.
 */
object Downloader {

    fun downloadsDir(context: Context): File {
        val dir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            "MediaGrab"
        )
        if (!dir.exists() && !dir.mkdirs()) {
            throw IllegalStateException("تعذر إنشاء مجلد التحميل")
        }
        return dir
    }

    suspend fun download(
        context: Context,
        url: String,
        onProgress: (Float, String) -> Unit
    ): DownloadResult {
        return try {
            val engineResult = MediaEngine.awaitReady()
            engineResult.getOrElse { error ->
                return DownloadResult.Failure(
                    "فشل تجهيز محرك التحميل: ${error.message ?: "خطأ غير معروف"}"
                )
            }

            val cleanUrl = url.trim()
            if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                return DownloadResult.Failure("الرابط يجب أن يبدأ بـ http:// أو https://")
            }

            val outDir = downloadsDir(context)
            val randomName = RandomName.generate()

            onProgress(0f, "جاري فحص الرابط...")
            val info: VideoInfo = YoutubeDL.getInstance().getInfo(cleanUrl)
            val ext = info.ext?.takeIf { it.isNotBlank() } ?: "mp4"

            val outputTemplate = File(outDir, "$randomName.%(ext)s").absolutePath
            val request = YoutubeDLRequest(cleanUrl).apply {
                addOption("-o", outputTemplate)
                addOption("-f", "bestvideo+bestaudio/best")
                addOption("--merge-output-format", "mp4")
                addOption("--no-mtime")
                addOption("--no-playlist")
                addOption("--newline")
            }

            YoutubeDL.getInstance().execute(request) { progress, _, line ->
                onProgress(progress, line)
            }

            val produced = outDir.listFiles()
                ?.filter { it.isFile && it.nameWithoutExtension == randomName && it.length() > 0L }
                ?.maxByOrNull { it.lastModified() }

            if (produced == null) {
                return DownloadResult.Failure("انتهى التنفيذ لكن لم يتم العثور على الملف الناتج")
            }

            DownloadResult.Success(produced)
        } catch (e: Exception) {
            DownloadResult.Failure(e.message ?: "تعذر إتمام التحميل")
        }
    }
}
