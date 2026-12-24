package com.jarvis.abcd

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Display
import android.widget.Toast

class CaptureService : Service() {
    companion object { @Volatile var running = false }

    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var width = 0
    private var height = 0
    private var last: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, id: Int): Int {
        if (running || intent == null) return START_NOT_STICKY
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("j", "Jarvis", NotificationManager.IMPORTANCE_LOW))
        val note = Notification.Builder(this, "j").setContentTitle("ABCD chal raha hai")
            .setSmallIcon(android.R.drawable.ic_media_play).build()
        startForeground(1, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)

        @Suppress("DEPRECATION")
        val data = intent.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY
        val p = getSystemService(MediaProjectionManager::class.java)
            .getMediaProjection(intent.getIntExtra("code", Activity.RESULT_CANCELED), data) ?: return START_NOT_STICKY
        p.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { stopSelf() }
        }, Handler(Looper.getMainLooper()))
        projection = p
        running = true
        Thread { play() }.start()
        return START_NOT_STICKY
    }

    private fun say(text: String) =
        Handler(Looper.getMainLooper()).post { Toast.makeText(this, text, Toast.LENGTH_SHORT).show() }

    private fun resizeIfNeeded() {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(metrics)
        if (metrics.widthPixels == width && metrics.heightPixels == height) return
        width = metrics.widthPixels
        height = metrics.heightPixels
        val next = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        val current = display
        if (current == null) {
            display = projection!!.createVirtualDisplay("abcd", width, height, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, next.surface, null, null)
        } else {
            current.resize(width, height, metrics.densityDpi)
            current.surface = next.surface
        }
        reader?.close()
        reader = next
        last = null
    }

    // Board ki jagah aapke offline chess ke screenshot se li gayi hai
    private fun cell() = height * (1116f / 1159f) / 8f
    private fun left() = width / 2f - 4 * cell()
    private fun top() = height * (21f / 1159f)

    private fun read(image: Image): String {
        val plane = image.planes[0]
        val buffer = plane.buffer
        val size = cell()
        return String(CharArray(64) { i ->
            var white = 0
            var black = 0
            var total = 0
            var y = (top() + (i / 8 + 0.15f) * size).toInt()
            while (y < top() + (i / 8 + 0.85f) * size) {
                var x = (left() + (i % 8 + 0.15f) * size).toInt()
                while (x < left() + (i % 8 + 0.85f) * size) {
                    val at = y * plane.rowStride + x * plane.pixelStride
                    val r = buffer.get(at).toInt() and 255
                    val g = buffer.get(at + 1).toInt() and 255
                    val b = buffer.get(at + 2).toInt() and 255
                    if (r > 235 && g > 235 && b > 235) white++
                    if (r < 30 && g < 30 && b < 30) black++
                    total++
                    x += 3
                }
                y += 3
            }
            if (white > total * 0.19f) 'w' else if (black > total * 0.3f) 'b' else '.'
        })
    }

    // Screen sirf memory mein padhi jaati hai, kuch save nahi hota
    private fun look(): String? {
        resizeIfNeeded()
        if (width < height) return null
        reader?.acquireLatestImage()?.use { last = read(it) }
        return last
    }

    private fun play() {
        var engine: Engine? = null
        try {
            val e = Engine(applicationInfo.nativeLibraryDir + "/libstockfish.so")
            engine = e
            val start = Board.colors(Board.START)
            val moves = mutableListOf<String>()
            var board = Board.START
            var started = false
            var previous: String? = null
            var pending: String? = null
            var tappedAt = 0L
            var tries = 0
            say("Ready. Naya game kholo")

            while (running) {
                Thread.sleep(600)
                val seen = look() ?: continue
                val stable = seen == previous
                previous = seen
                if (!stable) continue
                val tap = TapService.me
                if (tap == null) { say("Accessibility OFF hai"); Thread.sleep(3000); continue }
                if (!tap.allowed()) continue

                if (seen == start && (!started || moves.size > 1)) {
                    moves.clear(); board = Board.START; pending = null; tries = 0
                    started = true
                }
                if (!started) continue

                if (seen != Board.colors(board)) {
                    // Kaunsi legal chaal se ye position bani?
                    val legal = e.legal(moves).sortedBy { if (it.endsWith("q")) 0 else 1 }
                    val one = legal.firstOrNull { Board.colors(Board.apply(board, it)) == seen }
                    val mine = pending
                    if (one != null) {
                        moves.add(one); board = Board.apply(board, one); pending = null; tries = 0
                    } else if (mine != null) {
                        // Saamne wale ne turant jawab de diya
                        val after = Board.apply(board, mine)
                        val reply = e.legal(moves + mine).firstOrNull { Board.colors(Board.apply(after, it)) == seen }
                        if (reply != null) {
                            moves.add(mine); moves.add(reply); board = Board.apply(after, reply)
                            pending = null; tries = 0
                        }
                    }
                    continue
                }

                // Jarvis White hai: uski baari even number par
                if (moves.size % 2 != 0 || System.currentTimeMillis() - tappedAt < 4000) continue
                if (tries >= 3) continue
                val best = e.best(moves)
                if (best == "(none)") { say("Game khatam"); started = false; continue }
                val size = cell()
                for (name in listOf(best.substring(0, 2), best.substring(2, 4))) {
                    val s = Board.square(name)
                    tap.tap(left() + (s % 8 + 0.5f) * size, top() + (s / 8 + 0.5f) * size)
                    Thread.sleep(500)
                }
                pending = best
                tappedAt = System.currentTimeMillis()
                tries++
                if (tries == 3) say("Chaal nahi chali: " + best)
            }
        } catch (x: Exception) {
            if (running) say("Error: " + x.message)
        } finally {
            engine?.close()
        }
    }

    override fun onDestroy() {
        running = false
        display?.release()
        projection?.stop()
        super.onDestroy()
    }
}
