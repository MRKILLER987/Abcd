package com.jarvis.abcd

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Ye service screenshot NAHI leti. Ye sirf Android ke Accessibility Tree
 * (jo TalkBack jaise screen-reader bhi use karte hain) se elements padhti hai:
 * har element ka position (bounds) aur text/label.
 */
class ScreenReaderService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val boxes = mutableListOf<Box>()
        collectNodes(root, boxes)
        NodeDataBus.update(boxes)
    }

    private fun collectNodes(node: AccessibilityNodeInfo, boxes: MutableList<Box>, depth: Int = 0) {
        if (depth > 40) return // bahut gehri tree se bachne ke liye safety limit

        val rect = Rect()
        node.getBoundsInScreen(rect)

        // Khaali/zero-size boxes skip karo
        if (rect.width() > 0 && rect.height() > 0) {
            val text = node.text?.toString() ?: node.contentDescription?.toString() ?: ""
            boxes.add(Box(Rect(rect), text.isNotBlank()))
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectNodes(child, boxes, depth + 1)
            child.recycle()
        }
    }

    override fun onInterrupt() {
        // Kuch karne ki zaroorat nahi
    }
}
