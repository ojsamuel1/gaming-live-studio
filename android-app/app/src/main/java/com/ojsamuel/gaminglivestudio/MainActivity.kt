package com.ojsamuel.gaminglivestudio

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    companion object { private const val REQUEST_CAPTURE = 701 }
    private lateinit var statusText: TextView
    private lateinit var detailText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button


    private val captureReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                CaptureService.EVENT_STARTED -> setUiState(
                    "Recording",
                    "Your screen is being recorded. Switch to your game. Stop from this app or its notification."
                )
                CaptureService.EVENT_STOPPED -> {
                    val path = intent.getStringExtra(CaptureService.EXTRA_FILE_PATH).orEmpty()
                    setUiState("Recording stopped", if (path.isNotBlank()) "Saved in app storage:\n$path" else "The recording session has ended.")
                }
                CaptureService.EVENT_ERROR -> setUiState(
                    "Capture error",
                    intent.getStringExtra(CaptureService.EXTRA_ERROR) ?: "Android could not start capture."
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        val filter = IntentFilter().apply {
            addAction(CaptureService.EVENT_STARTED)
            addAction(CaptureService.EVENT_STOPPED)
            addAction(CaptureService.EVENT_ERROR)
        }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(captureReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        else {
            @Suppress("DEPRECATION")
            registerReceiver(captureReceiver, filter)
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 38, 28, 32)
        }
        fun text(value: String, size: Float, color: Int, top: Int = 0) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(0, top, 0, 10)
        }
        column.addView(text("GAMING LIVE STUDIO", 13f, 0xFFB8A4FF.toInt()))
        column.addView(text("Android Capture", 30f, 0xFFFFFFFF.toInt(), 12))
        column.addView(text("Native gameplay recording • No added watermark", 14f, 0xFFB7C0D3.toInt()))
        statusText = text("Not recording", 22f, 0xFF8B5CF6.toInt(), 28)
        detailText = text("Choose Start Recording and approve Android's screen-capture prompt.", 14f, 0xFFB7C0D3.toInt())
        startButton = Button(this).apply {
            text = "START SCREEN RECORDING"
            setOnClickListener { requestCapture() }
        }
        stopButton = Button(this).apply {
            text = "STOP RECORDING"
            isEnabled = false
            setOnClickListener {
                startService(Intent(this@MainActivity, CaptureService::class.java).apply { action = CaptureService.ACTION_STOP })
                setUiState("Stopping…", "Finalizing your video.")
            }
        }
        val info = text(
            "QUALITY\nBalanced Full HD target: up to 1920 x 1080 at 30 FPS. The app uses your display's actual resolution and does not upscale. A 720p screen cannot produce genuine 1080p detail.\n\n" +
            "AUDIO\nThis first capture foundation records video only. Microphone and internal game-audio mixing will be added in a later tested phase. Android and individual games may restrict audio capture.\n\n" +
            "PRIVACY\nAndroid displays its own screen-sharing indicator. Protected content and secure screens may appear blank. Recording only starts after your explicit approval.",
            13f, 0xFF9CA8BE.toInt(), 26
        )
        column.addView(statusText)
        column.addView(detailText)
        column.addView(startButton)
        column.addView(stopButton)
        column.addView(info)
        scroll.addView(column)
        setContentView(scroll)
    }

    private fun requestCapture() {
        val manager = getSystemService(MediaProjectionManager::class.java)
        @Suppress("DEPRECATION")
        startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE)
    }

    @Deprecated("Uses Android's screen-capture consent activity")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CAPTURE) return
        if (resultCode == Activity.RESULT_OK && data != null) {
            val serviceIntent = Intent(this, CaptureService::class.java).apply {
                action = CaptureService.ACTION_START
                putExtra(CaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(CaptureService.EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
            else startService(serviceIntent)
            setUiState("Starting capture…", "Android is preparing your screen recording.")
        } else {
            Toast.makeText(this, "Screen capture permission was not granted.", Toast.LENGTH_LONG).show()
            setUiState("Not recording", "Allow screen sharing when Android asks.")
        }
    }

    private fun setUiState(status: String, detail: String) {
        statusText.text = status
        detailText.text = detail
        val active = status == "Recording" || status.startsWith("Starting")
        startButton.isEnabled = !active
        stopButton.isEnabled = active
    }

    override fun onDestroy() {
        try { unregisterReceiver(captureReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }
}
