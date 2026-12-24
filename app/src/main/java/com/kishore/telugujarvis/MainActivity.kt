package com.kishore.telugujarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var router: TeluguCommandRouter
    private lateinit var statusText: TextView
    private var pendingStartService = false

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: ""
            statusText.text = router.handle(spoken)
        }
    }

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val micGranted = permissions[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        if (micGranted) {
            if (pendingStartService) {
                pendingStartService = false
                startJarvisService()
            } else {
                startListeningOnce()
            }
        } else {
            pendingStartService = false
            statusText.text = "Microphone permission is required."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        router = TeluguCommandRouter(this)

        statusText = TextView(this).apply {
            text = "Tap a button to speak once or start background listening."
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val speakButton = Button(this).apply {
            text = "Speak Telugu Command (Once)"
            setOnClickListener {
                if (hasMicPermission()) {
                    startListeningOnce()
                } else {
                    pendingStartService = false
                    requestNeededPermissions()
                }
            }
        }

        val startBgButton = Button(this).apply {
            text = "Start Background Listening"
            setOnClickListener {
                if (hasMicPermission() && hasNotificationPermission()) {
                    startJarvisService()
                } else {
                    pendingStartService = true
                    requestNeededPermissions()
                }
            }
        }

        val stopBgButton = Button(this).apply {
            text = "Stop Background Listening"
            setOnClickListener {
                stopService(Intent(this@MainActivity, JarvisListeningService::class.java))
                statusText.text = "Background listening stopped."
            }
        }

        val accessibilityButton = Button(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            addView(statusText)
            addView(speakButton)
            addView(startBgButton)
            addView(stopBgButton)
            addView(accessibilityButton)
        }

        setContentView(layout)
    }

    private fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestNeededPermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionsLauncher.launch(perms.toTypedArray())
    }

    private fun startJarvisService() {
        val intent = Intent(this, JarvisListeningService::class.java)
        ContextCompat.startForegroundService(this, intent)
        statusText.text = "TeluguJarvis is now listening in the background!\nYou can close this app or switch to another app."
    }

    private fun startListeningOnce() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a command in Telugu...")
        }
        speechLauncher.launch(intent)
    }
}
