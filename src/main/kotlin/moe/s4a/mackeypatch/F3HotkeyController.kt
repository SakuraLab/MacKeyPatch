package moe.s4a.mackeypatch

interface HotkeyModeAccess {
    fun setGlobalHotKeyMode(mode: Int): Boolean
}

/** Keeps the SkyLight global-hotkey mode balanced across every F3 lifecycle path. */
class F3HotkeyController(private val native: HotkeyModeAccess) {
    companion object {
        const val DISABLE_GLOBAL_HOTKEYS = 1
        const val GLFW_PRESS = 1
        const val GLFW_RELEASE = 0
        const val GLFW_REPEAT = 2
        private const val ENABLE_GLOBAL_HOTKEYS = 0
    }

    private var held = false

    val isHeld: Boolean
        get() = held

    fun onF3Action(action: Int) {
        when (action) {
            GLFW_PRESS -> acquire()
            GLFW_RELEASE -> release()
            GLFW_REPEAT -> if (!isHeld) acquire()
        }
    }

    fun watchdog(isPhysicallyHeld: Boolean) {
        if (isHeld && !isPhysicallyHeld) release()
    }

    fun onFocusLost() = release()

    fun shutdown() = release()

    private fun acquire() {
        if (isHeld) return
        if (!native.setGlobalHotKeyMode(DISABLE_GLOBAL_HOTKEYS)) return
        held = true
    }

    private fun release() {
        if (!isHeld) return
        if (native.setGlobalHotKeyMode(ENABLE_GLOBAL_HOTKEYS)) {
            held = false
        }
    }

}
