package moe.s4a.mackeypatch

/** Pure keyboard decision shared by the client mixin and unit tests. */
object MacKeyPatchState {
    fun shouldCancelMarkedControl(
        key: Int,
        action: Int,
        markedText: Boolean?,
        hasTextInputScreen: Boolean
    ): Boolean = isImeControlKey(key) &&
        (action == 1 || action == 2) &&
        markedText == true &&
        hasTextInputScreen

    private fun isImeControlKey(key: Int): Boolean = key == 256 || // Escape
        key == 257 || // Enter
        key == 259 || // Backspace
        key == 261 || // Delete
        key in 262..265 // Arrow keys used to navigate candidates
}
