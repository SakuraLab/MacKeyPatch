package moe.s4a.mackeypatch.client

import moe.s4a.mackeypatch.F3HotkeyController
import moe.s4a.mackeypatch.MacImeController
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.MinecraftClient
import org.lwjgl.glfw.GLFW

class MacKeyPatchClient : ClientModInitializer {

    /**
     * GLFW keeps the marked-text editor on the native view, not on the
     * Minecraft screen. Remembering the last screen lets us clean that state
     * when an edit box is closed or focus moves to another screen.
     */
    private var lastScreen: Any? = null

    override fun onInitializeClient() {
        client = MinecraftClient.getInstance()
        native = MacNativeAccess.create()
        ime = MacImeController(native)
        f3Hotkeys = F3HotkeyController(native)

        ClientTickEvents.END_CLIENT_TICK.register { minecraft ->
            val handle = minecraft.window.handle
            ime.finishPendingNativeEvent(handle)
            val currentScreen = minecraft.currentScreen
            if (currentScreen !== lastScreen) {
                if (lastScreen != null) {
                    ime.reset(handle)
                }
                lastScreen = currentScreen
            }

            val focused = minecraft.isWindowFocused
            if (!focused) {
                ime.reset(handle)
                f3Hotkeys.onFocusLost()
            } else {
                f3Hotkeys.watchdog(GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F3) == GLFW.GLFW_PRESS)
            }
        }
        ClientLifecycleEvents.CLIENT_STOPPING.register {
            f3Hotkeys.shutdown()
        }
    }

    companion object {
        lateinit var client: MinecraftClient
            private set
        lateinit var native: MacNativeAccess
            private set
        lateinit var ime: MacImeController
            private set
        lateinit var f3Hotkeys: F3HotkeyController
            private set
    }
}
