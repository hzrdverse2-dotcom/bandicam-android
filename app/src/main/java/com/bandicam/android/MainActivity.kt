package com.bandicam.android

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.bandicam.android.rec.RecordService
import com.bandicam.android.ui.AppRoot
import com.bandicam.android.ui.theme.BandiTheme

class MainActivity : ComponentActivity() {

    private lateinit var projectionManager: MediaProjectionManager
    private var pendingAction: String = ""

    // اجازه‌های زمان اجرا
    private val permsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        // بعد از گرفتن اجازه‌ها، اگر درخواست ضبط صفحه در جریان بود ادامه می‌دهیم
        if (pendingAction.isNotEmpty() && pendingAction != "audio") {
            requestProjection()
        } else if (pendingAction == "audio") {
            startServiceAction(RecordService.ACTION_START_AUDIO, null)
            pendingAction = ""
        }
    }

    private val projectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            val action = when (pendingAction) {
                "image" -> RecordService.ACTION_START_IMAGE
                else -> RecordService.ACTION_START_VIDEO
            }
            startServiceAction(action, data, result.resultCode)
        }
        pendingAction = ""
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        projectionManager = getSystemService(MediaProjectionManager::class.java)

        setContent {
            BandiTheme {
                AppRoot(
                    onRecordVideo = { requestRecording("video") },
                    onRecordAudio = { requestRecording("audio") },
                    onCaptureImage = { requestRecording("image") },
                    onStop = { stopRecording() },
                )
            }
        }
    }

    private fun requestRecording(action: String) {
        pendingAction = action
        val need = mutableListOf<String>()
        if (action != "image" &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) need += Manifest.permission.RECORD_AUDIO
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) need += Manifest.permission.POST_NOTIFICATIONS
        if (need.isNotEmpty()) {
            permsLauncher.launch(need.toTypedArray())
            return
        }
        if (action == "audio") {
            startServiceAction(RecordService.ACTION_START_AUDIO, null)
            pendingAction = ""
        } else {
            requestProjection()
        }
    }

    private fun requestProjection() {
        projectionLauncher.launch(projectionManager.createScreenCaptureIntent())
    }

    private fun startServiceAction(action: String, data: Intent?, resultCode: Int = 0) {
        val i = Intent(this, RecordService::class.java).setAction(action)
        if (data != null) {
            i.putExtra(RecordService.EXTRA_DATA, data)
            i.putExtra(RecordService.EXTRA_CODE, resultCode)
        }
        ContextCompat.startForegroundService(this, i)
    }

    private fun stopRecording() {
        val i = Intent(this, RecordService::class.java).setAction(RecordService.ACTION_STOP)
        startService(i)
    }
}
