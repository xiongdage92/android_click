package com.example.autoclicker

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingWindowManager(private val context: Context) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var controlView: View? = null
    private var reticleView: View? = null
    
    private var isPlaying = false
    private val intervals = listOf(2000L, 1000L, 500L)
    private var intervalIndex = 1 // 默认为 1000L
    private var clickIntervalMs = intervals[intervalIndex]
    
    fun show() {
        // Show both the targeting reticle and the control panel
        // 同时显示目标靶心和控制面板
        if (controlView != null) return
        
        showReticle()
        showControlPanel()
    }
    
    private fun getSpeedText(interval: Long): String {
        return when (interval) {
            2000L -> "频率: 2s/次"
            1000L -> "频率: 1s/次"
            500L -> "频率: 0.5s/次"
            else -> "频率: ${interval}ms"
        }
    }
    
    @SuppressLint("ClickableViewAccessibility")
    private fun showControlPanel() {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC000000"))
            setPadding(16, 16, 16, 16)
        }
        
        val title = TextView(context).apply {
            text = "点击器"
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        layout.addView(title)
        
        val playPauseBtn = Button(context).apply {
            text = "开始"
        }
        
        playPauseBtn.setOnClickListener {
            isPlaying = !isPlaying
            playPauseBtn.text = if (isPlaying) "暂停" else "开始"
            
            // 解决靶心遮挡点击的问题
            // Resolve the issue of the reticle blocking the click events
            val reticleParams = reticleView?.layoutParams as? WindowManager.LayoutParams
            if (reticleParams != null) {
                if (isPlaying) {
                    // 开始连点时，让靶心不可点击（穿透触摸事件）
                    // Make the reticle un-clickable (pass-through touch events) when auto-clicking starts
                    reticleParams.flags = reticleParams.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                } else {
                    // 暂停连点时，恢复靶心可拖拽状态
                    // Restore the draggable state of the reticle when auto-clicking is paused
                    reticleParams.flags = reticleParams.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
                }
                windowManager.updateViewLayout(reticleView, reticleParams)
            }
            
            if (isPlaying) {
                // Calculate the center coordinates of the reticle
                // 计算靶心的中心坐标
                val location = IntArray(2)
                reticleView?.getLocationOnScreen(location)
                val width = reticleView?.width ?: 0
                val height = reticleView?.height ?: 0
                val centerX = location[0] + width / 2
                val centerY = location[1] + height / 2
                
                // We use half the width minus the stroke width as the maximum radius for random offset
                // 我们使用宽度的一半减去边框宽度作为随机偏移的最大半径
                val radius = (width / 2 - 8).coerceAtLeast(0).toFloat()
                
                AutoClickAccessibilityService.instance?.startClicking(
                    centerX.toFloat(), 
                    centerY.toFloat(), 
                    clickIntervalMs,
                    radius
                )
            } else {
                AutoClickAccessibilityService.instance?.stopClicking()
            }
        }
        layout.addView(playPauseBtn)
        
        val speedBtn = Button(context).apply {
            text = getSpeedText(clickIntervalMs)
            setOnClickListener {
                if (isPlaying) return@setOnClickListener
                intervalIndex = (intervalIndex + 1) % intervals.size
                clickIntervalMs = intervals[intervalIndex]
                text = getSpeedText(clickIntervalMs)
            }
        }
        layout.addView(speedBtn)
        
        val closeBtn = Button(context).apply {
            text = "关闭"
            setOnClickListener {
                hide()
            }
        }
        layout.addView(closeBtn)
        
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }
        
        // Make control panel draggable
        layout.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(layout, params)
                        return true
                    }
                }
                return false
            }
        })
        
        windowManager.addView(layout, params)
        controlView = layout
    }
    
    @SuppressLint("ClickableViewAccessibility")
    private fun showReticle() {
        val reticleSize = 120
        val reticle = View(context).apply {
            val shape = GradientDrawable()
            shape.shape = GradientDrawable.OVAL
            shape.setStroke(8, Color.RED)
            shape.setColor(Color.TRANSPARENT)
            background = shape
        }
        
        val params = WindowManager.LayoutParams(
            reticleSize,
            reticleSize,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
        
        reticle.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                if (isPlaying) return false // Lock reticle when playing
                
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(reticle, params)
                        return true
                    }
                }
                return false
            }
        })
        
        windowManager.addView(reticle, params)
        reticleView = reticle
    }
    
    fun hide() {
        AutoClickAccessibilityService.instance?.stopClicking()
        isPlaying = false
        
        controlView?.let {
            windowManager.removeView(it)
            controlView = null
        }
        reticleView?.let {
            windowManager.removeView(it)
            reticleView = null
        }
    }
}
