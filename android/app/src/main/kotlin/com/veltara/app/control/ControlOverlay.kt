package com.veltara.app.control

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** The floating mic, Stop and close buttons shown over other apps while phone control is on. */
@SuppressLint("SetTextI18n", "ClickableViewAccessibility")
class ControlOverlay(
    private val service: AccessibilityService,
    onMic: () -> Unit,
    onStop: () -> Unit,
    onClose: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    private val manager = service.getSystemService(WindowManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val density = service.resources.displayMetrics.density
    private fun dp(value: Int) = (value * density).toInt()

    private val status = TextView(service).apply {
        setTextColor(Color.parseColor("#F1F5F9"))
        maxWidth = dp(220)
        maxLines = 4
        setPadding(dp(10), dp(8), dp(10), dp(8))
        background = box("#EE141826")
        visibility = View.GONE
    }
    private val mic = button("🎤", "Voice command", "#A78BFA", onMic)
    private val confirm = LinearLayout(service).apply {
        orientation = LinearLayout.HORIZONTAL
        addView(button("হ্যাঁ", "হ্যাঁ, চাপো", "#65E0AA") { onConfirm(true) })
        addView(button("না", "না", "#FF9B9B") { onConfirm(false) })
        visibility = View.GONE
    }
    private val handle = TextView(service).apply {
        text = "≡"
        contentDescription = "Button সরান"
        textSize = 20f
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor("#AAB4C8"))
        background = box("#CC141826")
    }
    private val root = LinearLayout(service).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.END
        addView(status)
        addView(confirm)
        addView(handle, LinearLayout.LayoutParams(dp(56), dp(28)))
        addView(mic, LinearLayout.LayoutParams(dp(56), dp(56)))
        addView(stopButton(onStop), LinearLayout.LayoutParams(dp(56), dp(48)))
        addView(button("✕", "Phone control বন্ধ করুন", "#AAB4C8", onClose), LinearLayout.LayoutParams(dp(56), dp(48)))
    }
    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.END or Gravity.CENTER_VERTICAL }

    private val hideStatus = Runnable { status.visibility = View.GONE }

    init {
        var startY = 0f
        var startOffset = 0
        handle.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.rawY
                    startOffset = params.y
                }
                MotionEvent.ACTION_MOVE -> {
                    params.y = startOffset + (event.rawY - startY).toInt()
                    manager.updateViewLayout(root, params)
                }
            }
            true
        }
    }

    fun show() = manager.addView(root, params)

    fun remove() {
        handler.removeCallbacks(hideStatus)
        runCatching { manager.removeView(root) }
    }

    fun say(message: String, keep: Boolean = false, millis: Long = 4_000) {
        handler.removeCallbacks(hideStatus)
        status.text = message
        status.visibility = View.VISIBLE
        if (!keep && confirm.visibility != View.VISIBLE) handler.postDelayed(hideStatus, millis)
    }

    fun clearStatus() = hideStatus.run()

    fun setListening(listening: Boolean) {
        mic.background = box(if (listening) "#67E8F9" else "#A78BFA")
        mic.text = if (listening) "●" else "🎤"
    }

    fun askConfirm() {
        handler.removeCallbacks(hideStatus)
        confirm.visibility = View.VISIBLE
    }

    fun hideConfirm() {
        confirm.visibility = View.GONE
    }

    private fun box(color: String) = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = 14 * density
    }

    /** Stops as soon as the finger lands: a routine's own swipe would cancel an unfinished tap. */
    private fun stopButton(onStop: () -> Unit) = button("■", "Stop", "#F8C779", onStop).apply {
        setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) onStop()
            true // handled here; accessibility clicks still use the click listener
        }
    }

    private fun button(label: String, description: String, color: String, onClick: () -> Unit) = Button(service).apply {
        text = label
        contentDescription = description
        isAllCaps = false
        textSize = 16f
        setTextColor(Color.parseColor("#0B0D15"))
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(8), 0, dp(8), 0)
        background = box(color)
        setOnClickListener { onClick() }
    }
}
