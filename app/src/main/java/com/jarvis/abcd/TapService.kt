package com.jarvis.abcd

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class TapService : AccessibilityService() {
    companion object { var me: TapService? = null }

    // In apps mein kabhi tap nahi karega (online chess, Gmail, payment)
    private val blocked = listOf("com.chess", "org.lichess", "com.google.android.gm",
        "com.phonepe", "com.google.android.apps.nbu.paisa", "net.one97.paytm")

    override fun onServiceConnected() { me = this }
    override fun onDestroy() { me = null; super.onDestroy() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun allowed(): Boolean {
        val app = rootInActiveWindow?.packageName?.toString() ?: return true
        return blocked.none { app.startsWith(it) }
    }

    fun tap(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        val stroke = GestureDescription.StrokeDescription(path, 0, 80)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
