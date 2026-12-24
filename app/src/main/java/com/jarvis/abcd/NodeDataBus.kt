package com.jarvis.abcd

import android.graphics.Rect

/**
 * Ek box jo screen par dikhana hai.
 * hasText = true -> green (element ka text/label mila)
 * hasText = false -> red (element mila but khaali/unclear)
 */
data class Box(val rect: Rect, val hasText: Boolean)

/**
 * ScreenReaderService yahan latest boxes likhta hai,
 * OverlayService yahan se padh ke draw karta hai.
 * Simple in-memory shared object hai (same app ke andar hi chalta hai).
 */
object NodeDataBus {
    @Volatile
    var latestBoxes: List<Box> = emptyList()

    var listener: (() -> Unit)? = null

    fun update(boxes: List<Box>) {
        latestBoxes = boxes
        listener?.invoke()
    }
}
