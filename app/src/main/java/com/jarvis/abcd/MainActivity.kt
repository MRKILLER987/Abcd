package com.jarvis.abcd

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(48, 200, 48, 48)
        val info = TextView(this)
        info.text = "1. Accessibility ON\n2. START, phir 'Entire screen' chuno\n3. Offline chess mein NAYA game, aap White (neeche)"
        box.addView(info)
        button(box, "1. ACCESSIBILITY ON") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        button(box, "2. START") { ask() }
        button(box, "STOP") { stopService(Intent(this, CaptureService::class.java)) }
        setContentView(box)
        if (intent.getBooleanExtra("ask", false)) ask()
    }

    private fun button(box: LinearLayout, label: String, action: () -> Unit) {
        val b = Button(this)
        b.text = label
        b.setOnClickListener { action() }
        box.addView(b)
    }

    private fun ask() {
        val manager = getSystemService(MediaProjectionManager::class.java)
        startActivityForResult(manager.createScreenCaptureIntent(), 1)
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        if (request == 1 && result == RESULT_OK && data != null) {
            val service = Intent(this, CaptureService::class.java)
            service.putExtra("code", result).putExtra("data", data)
            startForegroundService(service)
            moveTaskToBack(true)
        }
    }
}
