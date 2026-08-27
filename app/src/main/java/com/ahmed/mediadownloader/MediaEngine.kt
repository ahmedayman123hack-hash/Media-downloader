package com.ahmed.mediadownloader

import android.content.Context
import android.util.Log
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred

/**
 * Single initialization gate for yt-dlp, FFmpeg and aria2c.
 * Download operations await this gate, preventing the
 * "instance not initialized" race on cold app startup.
 */
object MediaEngine {
    private const val TAG = "MediaEngine"
    private val ready = CompletableDeferred<Result<Unit>>()

    fun initialize(context: Context) {
        if (ready.isCompleted) return

        try {
            YoutubeDL.getInstance().init(context.applicationContext)
            FFmpeg.getInstance().init(context.applicationContext)
            Aria2c.getInstance().init(context.applicationContext)
            ready.complete(Result.success(Unit))
            Log.i(TAG, "Media engine initialized")
        } catch (e: YoutubeDLException) {
            val result = Result.failure<Unit>(e)
            ready.complete(result)
            Log.e(TAG, "Media engine initialization failed", e)
        } catch (e: Exception) {
            val result = Result.failure<Unit>(e)
            ready.complete(result)
            Log.e(TAG, "Media engine initialization failed", e)
        }
    }

    suspend fun awaitReady(): Result<Unit> = ready.await()

    fun readiness(): Deferred<Result<Unit>> = ready
}
