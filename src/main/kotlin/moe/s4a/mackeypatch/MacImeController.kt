package moe.s4a.mackeypatch

interface MarkedTextAccess {
    fun markedTextLength(glfwWindow: Long): Int?
    fun clearMarkedText(glfwWindow: Long)
}

/** Repairs the stale one-character marked-text state left by GLFW on macOS. */
class MacImeController(private val native: MarkedTextAccess) {
    companion object {
        private const val GLFW_PRESS = 1
        private const val GLFW_REPEAT = 2
        private const val GLFW_KEY_BACKSPACE = 259
        private const val GLFW_KEY_DELETE = 261
    }

    private var pendingFinalDeletionWindow: Long? = null

    fun onSuppressedControl(window: Long, key: Int, action: Int, markedTextLength: Int?) {
        if ((action == GLFW_PRESS || action == GLFW_REPEAT) &&
            (key == GLFW_KEY_BACKSPACE || key == GLFW_KEY_DELETE) &&
            markedTextLength == 1
        ) {
            pendingFinalDeletionWindow = window
        }
    }

    /** Called after Cocoa has had a chance to process the suppressed key event. */
    fun finishPendingNativeEvent(window: Long) {
        val pendingWindow = pendingFinalDeletionWindow ?: return
        pendingFinalDeletionWindow = null
        if (pendingWindow != window) return

        val currentLength = native.markedTextLength(window) ?: return
        if (currentLength <= 1) {
            native.clearMarkedText(window)
        }
    }

    fun onChar(window: Long) {
        pendingFinalDeletionWindow = null
        native.clearMarkedText(window)
    }

    fun reset(window: Long) {
        pendingFinalDeletionWindow = null
        native.clearMarkedText(window)
    }
}
