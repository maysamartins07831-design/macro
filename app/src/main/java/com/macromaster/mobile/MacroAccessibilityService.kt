package com.macromaster.mobile

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.*

class MacroAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var macroJob: Job? = null
    @Volatile private var paused = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() { stopMacro() }

    fun startMacro(x: Int, y: Int, holdMs: Long, intervalMs: Long, repetitions: Int) {
        stopMacro()
        paused = false
        val sx = x.coerceIn(0, resources.displayMetrics.widthPixels - 1)
        val sy = y.coerceIn(0, resources.displayMetrics.heightPixels - 1)
        val duration = holdMs.coerceIn(20L, 10_000L)
        val gap = intervalMs.coerceIn(50L, 60_000L)
        macroJob = serviceScope.launch {
            var count = 0
            while (isActive && (repetitions == 0 || count < repetitions)) {
                while (paused && isActive) delay(100)
                if (!isActive) break
                val path = Path().apply { moveTo(sx.toFloat(), sy.toFloat()); lineTo(sx.toFloat() + 1f, sy.toFloat()) }
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
                    .build()
                dispatchGesture(gesture, null, Handler(Looper.getMainLooper()))
                delay(duration + gap)
                count++
            }
        }
    }

    fun pauseMacro() { paused = true }
    fun resumeMacro() { paused = false }
    fun stopMacro() {
        paused = false
        macroJob?.cancel()
        macroJob = null
    }

    override fun onDestroy() {
        stopMacro()
        serviceScope.cancel()
        if (instance === this) instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: MacroAccessibilityService? = null
            private set
    }
}
