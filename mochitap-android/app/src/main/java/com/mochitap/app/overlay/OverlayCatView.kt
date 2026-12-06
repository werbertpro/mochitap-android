package com.mochitap.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.mochitap.app.animation.CatMood
import com.mochitap.app.animation.MoodController
import com.mochitap.app.data.CatSettings
import com.mochitap.app.data.CatSkin
import com.mochitap.app.keyboard.PawTap
import com.mochitap.app.keyboard.TypingBus
import kotlin.math.sin

class OverlayCatView(context: Context) : View(context) {
    var settings = CatSettings()
    var onDragEnd: ((Int, Int) -> Unit)? = null

    private val mood = MoodController()
    private val body = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = 0xFF2A241F.toInt()
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val eye = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blush = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66FF8FA3 }
    private var lastFrame = 0L
    private var downRawX = 0f
    private var downRawY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false
    private val listener: (PawTap) -> Unit = { tap ->
        post { mood.onTap(tap.atMs, tap.paw) }
    }

    init {
        setBackgroundColor(0x00000000)
        TypingBus.add(listener)
    }

    fun releaseBus() {
        TypingBus.remove(listener)
    }

    override fun onDetachedFromWindow() {
        releaseBus()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.currentTimeMillis()
        val frame = SystemClock.uptimeMillis()
        val idle = mood.mood == CatMood.IDLE || mood.mood == CatMood.SLEEP
        if (frame - lastFrame >= if (idle) 80L else 33L) {
            mood.tick(now, settings.restSleep, settings.speed)
            lastFrame = frame
        }
        drawCat(canvas, now)
        postInvalidateDelayed(if (idle) 80L else 33L)
    }

    private fun drawCat(canvas: Canvas, now: Long) {
        val w = width.toFloat()
        val h = height.toFloat()
        val bob = if (mood.mood == CatMood.SLEEP) 0f else sin(now / 420.0).toFloat() * 6f
        val cx = w * 0.5f
        val cy = h * 0.56f + bob
        val s = w.coerceAtMost(h)
        val fur = when (settings.skin) {
            CatSkin.BRANCO -> 0xFFFFF6EE.toInt()
            CatSkin.CINZA -> 0xFFD5D3DC.toInt()
            CatSkin.CALICO -> 0xFFFFF6EE.toInt()
            CatSkin.NOITE -> 0xFF3A3550.toInt()
        }
        ink.color = if (settings.skin == CatSkin.NOITE) 0xFFE7D7C3.toInt() else 0xFF2A241F.toInt()
        body.color = fur
        fill.color = fur
        canvas.drawOval(RectF(cx - s * 0.34f, cy - s * 0.46f, cx - s * 0.08f, cy - s * 0.16f), fill)
        canvas.drawOval(RectF(cx + s * 0.08f, cy - s * 0.46f, cx + s * 0.34f, cy - s * 0.16f), fill)
        fill.color = 0xFFFFB7C5.toInt()
        canvas.drawCircle(cx - s * 0.22f, cy - s * 0.30f, s * 0.06f, fill)
        canvas.drawCircle(cx + s * 0.22f, cy - s * 0.30f, s * 0.06f, fill)
        canvas.drawCircle(cx, cy, s * 0.30f, body)
        canvas.drawCircle(cx, cy, s * 0.30f, ink)
        if (settings.skin == CatSkin.CALICO) {
            fill.color = 0xFFE7A15A.toInt()
            canvas.drawCircle(cx - s * 0.12f, cy - s * 0.08f, s * 0.08f, fill)
            fill.color = 0xFF5C4636.toInt()
            canvas.drawCircle(cx + s * 0.14f, cy + s * 0.04f, s * 0.07f, fill)
        }
        canvas.drawCircle(cx - s * 0.16f, cy + s * 0.04f, s * 0.045f, blush)
        canvas.drawCircle(cx + s * 0.16f, cy + s * 0.04f, s * 0.045f, blush)
        drawEyes(canvas, cx, cy, s, now)
        fill.color = 0xFFFF8FA3.toInt()
        canvas.drawCircle(cx, cy + s * 0.08f, s * 0.025f, fill)
        val liftL = mood.leftLift * s * 0.12f
        val liftR = mood.rightLift * s * 0.12f
        val pawY = cy + s * 0.30f
        fill.color = fur
        val left = RectF(cx - s * 0.34f, pawY - liftL, cx - s * 0.08f, pawY + s * 0.12f - liftL)
        val right = RectF(cx + s * 0.08f, pawY - liftR, cx + s * 0.34f, pawY + s * 0.12f - liftR)
        canvas.drawOval(left, fill)
        canvas.drawOval(left, ink)
        canvas.drawOval(right, fill)
        canvas.drawOval(right, ink)
        if (settings.effects) drawFx(canvas, cx, cy, s, now)
    }

    private fun drawEyes(canvas: Canvas, cx: Float, cy: Float, s: Float, now: Long) {
        val blink = (now / 90) % 48 == 0L
        val night = settings.skin == CatSkin.NOITE
        eye.color = if (night) 0xFFFFE08A.toInt() else 0xFF2A241F.toInt()
        val y = cy - s * 0.04f
        when (mood.mood) {
            CatMood.SLEEP -> {
                ink.strokeWidth = 5f
                canvas.drawArc(RectF(cx - s * 0.20f, y - 8, cx - s * 0.06f, y + 10), 200f, 140f, false, ink)
                canvas.drawArc(RectF(cx + s * 0.06f, y - 8, cx + s * 0.20f, y + 10), 200f, 140f, false, ink)
                ink.strokeWidth = 6f
            }
            CatMood.LOVE -> {
                eye.color = 0xFFFF5D73.toInt()
                canvas.drawCircle(cx - s * 0.12f, y, s * 0.045f, eye)
                canvas.drawCircle(cx + s * 0.12f, y, s * 0.045f, eye)
            }
            CatMood.SURPRISE -> {
                canvas.drawCircle(cx - s * 0.12f, y, s * 0.06f, eye)
                canvas.drawCircle(cx + s * 0.12f, y, s * 0.06f, eye)
            }
            else -> {
                if (blink) {
                    canvas.drawLine(cx - s * 0.18f, y, cx - s * 0.06f, y, ink)
                    canvas.drawLine(cx + s * 0.06f, y, cx + s * 0.18f, y, ink)
                } else {
                    canvas.drawCircle(cx - s * 0.12f, y, s * 0.04f, eye)
                    canvas.drawCircle(cx + s * 0.12f, y, s * 0.04f, eye)
                }
            }
        }
    }

    private fun drawFx(canvas: Canvas, cx: Float, cy: Float, s: Float, now: Long) {
        fill.textSize = s * 0.12f
        when (mood.mood) {
            CatMood.SLEEP -> {
                fill.color = ink.color
                canvas.drawText("z", cx + s * 0.28f, cy - s * 0.28f - (now / 30 % 12), fill)
            }
            CatMood.CELEBRATE, CatMood.HAPPY -> {
                fill.color = 0xFFFF6B4A.toInt()
                canvas.drawCircle(cx - s * 0.4f, cy - s * 0.2f, 7f, fill)
                canvas.drawCircle(cx + s * 0.4f, cy - s * 0.28f, 5f, fill)
            }
            CatMood.LOVE -> {
                fill.color = 0xFFFF5D73.toInt()
                canvas.drawCircle(cx + s * 0.36f, cy - s * 0.36f, 8f, fill)
            }
            else -> Unit
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragging = true
                downRawX = event.rawX
                downRawY = event.rawY
                val lp = layoutParams as? WindowManager.LayoutParams
                if (lp != null) {
                    startX = lp.x
                    startY = lp.y
                }
                if (settings.touchReact) mood.force(CatMood.TOUCH, System.currentTimeMillis(), 700)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragging) return false
                val lp = layoutParams as? WindowManager.LayoutParams ?: return true
                lp.x = startX + (event.rawX - downRawX).toInt()
                lp.y = startY + (event.rawY - downRawY).toInt()
                wm.updateViewLayout(this, lp)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                dragging = false
                val lp = layoutParams as? WindowManager.LayoutParams
                if (lp != null) onDragEnd?.invoke(lp.x, lp.y)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun previewMood(target: CatMood) {
        mood.force(target, System.currentTimeMillis(), 2200)
        invalidate()
    }
}
