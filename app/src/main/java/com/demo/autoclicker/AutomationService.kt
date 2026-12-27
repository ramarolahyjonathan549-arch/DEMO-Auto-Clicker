package com.demo.autoclicker

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutomationService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var pending = false
    private var lastClickedAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        if (!prefs.getBoolean("armed", false) || pending) return

        val target = prefs.getString("button_text", "")?.trim().orEmpty()
        if (target.isEmpty()) return

        val root = rootInActiveWindow ?: return
        val node = findExactClickable(root, target) ?: return

        pending = true
        val delay = prefs.getInt("delay_seconds", 2).coerceIn(0, 60) * 1000L
        handler.postDelayed({
            val currentPrefs = getSharedPreferences("settings", MODE_PRIVATE)
            if (currentPrefs.getBoolean("armed", false)) {
                val freshRoot = rootInActiveWindow
                val freshNode = freshRoot?.let { findExactClickable(it, target) }
                if (freshNode != null) {
                    val clicked = freshNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    if (clicked) {
                        currentPrefs.edit().putBoolean("armed", false).apply()
                        lastClickedAt = System.currentTimeMillis()
                    }
                }
            }
            pending = false
        }, delay)
    }

    private fun findExactClickable(node: AccessibilityNodeInfo, target: String): AccessibilityNodeInfo? {
        val text = node.text?.toString()?.trim()
        val desc = node.contentDescription?.toString()?.trim()
        if ((text == target || desc == target) && node.isEnabled) {
            if (node.isClickable) return node
            var parent = node.parent
            while (parent != null) {
                if (parent.isClickable && parent.isEnabled) return parent
                val next = parent.parent
                parent.recycle()
                parent = next
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findExactClickable(child, target)
            if (found != null) return found
            child.recycle()
        }
        return null
    }

    override fun onInterrupt() {
        pending = false
        handler.removeCallbacksAndMessages(null)
    }
}
