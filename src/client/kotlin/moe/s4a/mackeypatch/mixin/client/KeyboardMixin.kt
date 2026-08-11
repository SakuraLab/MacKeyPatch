package moe.s4a.mackeypatch.mixin.client

import moe.s4a.mackeypatch.MacKeyPatchState
import moe.s4a.mackeypatch.client.MacKeyPatchClient
import net.minecraft.client.Keyboard
import net.minecraft.client.input.CharInput
import net.minecraft.client.input.KeyInput
import org.lwjgl.glfw.GLFW
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(Keyboard::class)
abstract class KeyboardMixin {
    @Inject(method = ["onChar"], at = [At("TAIL")])
    private fun `mackeypatch$onChar`(
        window: Long,
        input: CharInput,
        callback: CallbackInfo
    ) {
        MacKeyPatchClient.ime.onChar(window)
    }

    @Inject(method = ["onKey"], at = [At("HEAD")], cancellable = true)
    private fun `mackeypatch$onKey`(
        window: Long,
        action: Int,
        input: KeyInput,
        callback: CallbackInfo
    ) {
        if (input.key() == GLFW.GLFW_KEY_F3) {
            MacKeyPatchClient.f3Hotkeys.onF3Action(action)
        }

        val client = MacKeyPatchClient.client
        if (client.currentScreen == null) return
        val markedTextLength = MacKeyPatchClient.native.markedTextLength(client.window.handle)
        if (MacKeyPatchState.shouldCancelMarkedControl(
                input.key(), action, markedTextLength?.let { it > 0 }, hasTextInputScreen = true
            )
        ) {
            MacKeyPatchClient.ime.onSuppressedControl(
                window, input.key(), action, markedTextLength
            )
            callback.cancel()
        }
    }
}
