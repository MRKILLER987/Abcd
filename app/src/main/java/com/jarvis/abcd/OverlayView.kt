package com.jarvis.abcd

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class OverlayView(context: Context) : View(context) {

    private val greenPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val redPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val boxes = NodeDataBus.latestBoxes
        for (box in boxes) {
            val paint = if (box.hasText) greenPaint else redPaint
            canvas.drawRect(box.rect, paint)
        }
    }
}
