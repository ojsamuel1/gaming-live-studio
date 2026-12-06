package com.ojsamuel.gaminglivestudio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CaptureService : Service() {
    companion object {
        const val ACTION_START = "com.ojsamuel.gls.START"
        const val ACTION_STOP = "com.ojsamuel.gls.STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"
        const val EXTRA_FILE_PATH = "file_path"
        const val EXTRA_ERROR = "error"
        const val EVENT_STARTED = "com.ojsamuel.gls.EVENT_STARTED"
        const val EVENT_STOPPED = "com.ojsamuel.gls.EVENT_STOPPED"
        const val EVENT_ERROR = "com.ojsamuel.gls.EVENT_ERROR"
        private const val CHANNEL_ID = "gls_capture"
        private const val NOTIFICATION_ID = 4102
    }

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var isRecording = false
    private var isStopping = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopCapture()
            ACTION_START -> startCapture(intent)
        }
        return START_NOT_STICKY
    }

    private fun startCapture(intent: Intent) {
        if (projection != null || isRecording) return
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Preparing screen capture"))
        try {
            val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
            val resultData: Intent = if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(EXTRA_RESULT_DATA)
            } ?: error("Missing Android screen-capture permission data.")

            projection = getSystemService(MediaProjectionManager::class.java)
                .getMediaProjection(resultCode, resultData)
                ?: error("Android did not provide a screen-capture session.")

            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { stopCapture() }
            }, android.os.Handler(mainLooper))

            val metrics = getDisplayMetrics()
            val (width, height) = recordingSize(metrics.widthPixels, metrics.heightPixels)
            val moviesDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: File(filesDir, "Movies")
            if (!moviesDir.exists()) moviesDir.mkdirs()
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            outputFile = File(moviesDir, "GLS_$stamp.mp4")

            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this) else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder = mediaRecorder
            mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mediaRecorder.setOutputFile(outputFile!!.absolutePath)
            mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            mediaRecorder.setVideoSize(width, height)
            mediaRecorder.setVideoFrameRate(30)
            mediaRecorder.setVideoEncodingBitRate(if (width >= 1920) 8_000_000 else 5_000_000)
            mediaRecorder.prepare()

            virtualDisplay = projection!!.createVirtualDisplay(
                "GamingLiveStudioCapture", width, height, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                mediaRecorder.surface, null, null
            )
            mediaRecorder.start()
            isRecording = true
            sendEvent(EVENT_STARTED)
            getSystemService(NotificationManager::class.java).notify(
                NOTIFICATION_ID, buildNotification("Recording your screen")
            )
        } catch (e: Exception) {
            sendEvent(EVENT_ERROR, e.message ?: "Unable to start recording.")
            releaseResources(deleteFile = true)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun getDisplayMetrics(): DisplayMetrics {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        return metrics
    }

    private fun recordingSize(sourceWidth: Int, sourceHeight: Int): Pair<Int, Int> {
        val longSide = maxOf(sourceWidth, sourceHeight)
        val shortSide = minOf(sourceWidth, sourceHeight)
        val scale = minOf(1f, 1920f / longSide, 1080f / shortSide)
        val width = ((sourceWidth * scale).toInt() / 2) * 2
        val height = ((sourceHeight * scale).toInt() / 2) * 2
        require(width >= 2 && height >= 2) { "Unsupported display dimensions." }
        return width to height
    }

    private fun stopCapture() {
        if (isStopping) return
        isStopping = true
        var savedPath: String? = null
        try {
            if (isRecording) {
                recorder?.stop()
                savedPath = outputFile?.absolutePath
            }
        } catch (_: RuntimeException) {
            outputFile?.delete()
        } finally {
            releaseResources(deleteFile = savedPath == null)
            sendEvent(EVENT_STOPPED, savedPath)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun releaseResources(deleteFile: Boolean) {
        isRecording = false
        try { virtualDisplay?.release() } catch (_: Exception) {}
        virtualDisplay = null
        try { recorder?.reset() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
        try { projection?.stop() } catch (_: Exception) {}
        projection = null
        if (deleteFile) outputFile?.delete()
        outputFile = null
    }

    private fun sendEvent(action: String, value: String? = null) {
        val event = Intent(action).setPackage(packageName)
        if (action == EVENT_STOPPED) event.putExtra(EXTRA_FILE_PATH, value)
        if (action == EVENT_ERROR) event.putExtra(EXTRA_ERROR, value)
        sendBroadcast(event)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Screen recording", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(message: String): Notification {
        val stopIntent = Intent(this, CaptureService::class.java).apply { action = ACTION_STOP }
        val pending = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID)
        else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder.setContentTitle("Gaming Live Studio")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", pending)
            .build()
    }

    override fun onDestroy() {
        if (projection != null || recorder != null) releaseResources(deleteFile = isRecording)
        super.onDestroy()
    }
}
