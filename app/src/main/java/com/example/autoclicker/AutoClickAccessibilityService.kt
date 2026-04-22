package com.example.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import kotlin.random.Random

class AutoClickAccessibilityService : AccessibilityService() {

    companion object {
        @JvmStatic
        var instance: AutoClickAccessibilityService? = null
            private set
    }

    private var isClicking = false
    private val handler = Handler(Looper.getMainLooper())
    private var clickRunnable: Runnable? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not used, but required to override
    }

    override fun onInterrupt() {
        stopClicking()
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        stopClicking()
    }

    fun startClicking(x: Float, y: Float, intervalMs: Long, radius: Float = 0f) {
        // Prevent multiple click tasks from running simultaneously
        // 防止多个点击任务同时运行
        if (isClicking) return
        isClicking = true

        clickRunnable = object : Runnable {
            override fun run() {
                if (!isClicking) return
                
                // Add random coordinate offset within the radius to simulate human tap
                // 在设定的半径内添加随机坐标偏移，以模拟真实的人类点击
                val angle = Random.nextDouble(0.0, 2 * Math.PI)
                val r = Random.nextDouble(0.0, radius.toDouble())
                val targetX = (x + r * Math.cos(angle)).toFloat()
                val targetY = (y + r * Math.sin(angle)).toFloat()
                
                // Execute the accessibility click gesture
                // 执行无障碍点击手势
                performClick(targetX, targetY)
                
                // Add random interval offset (50ms - 200ms) to avoid fixed patterns
                // 添加随机的时间间隔偏移量（50ms - 200ms）以避免固定模式
                val offsetSign = if (Random.nextBoolean()) 1 else -1
                val randomOffset = Random.nextLong(50, 201)
                var nextInterval = intervalMs + (offsetSign * randomOffset)
                if (nextInterval < 50) nextInterval = 50 // prevent negative or too small interval
                
                // Schedule the next click
                // 安排下一次点击
                handler.postDelayed(this, nextInterval)
            }
        }
        handler.post(clickRunnable!!)
    }

    fun stopClicking() {
        // Stop the clicking loop and clean up callbacks
        // 停止点击循环并清理回调
        isClicking = false
        clickRunnable?.let { handler.removeCallbacks(it) }
        clickRunnable = null
    }

    private fun performClick(x: Float, y: Float) {
        // Create a single point path for the tap gesture
        // 为点击手势创建一个单点路径
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x, y)
        }
        
        // 50ms stroke duration to emulate a quick tap
        // 设置 50ms 的划动持续时间来模拟快速点击
        val stroke = GestureDescription.StrokeDescription(path, 0, 50)
        val gestureBuilder = GestureDescription.Builder().apply {
            addStroke(stroke)
        }
        
        // Dispatch the gesture to the Android system
        // 将手势分发给 Android 系统
        dispatchGesture(gestureBuilder.build(), null, null)
    }
}
