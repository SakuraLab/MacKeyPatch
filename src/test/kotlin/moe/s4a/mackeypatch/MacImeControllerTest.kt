package moe.s4a.mackeypatch

import kotlin.test.Test
import kotlin.test.assertEquals

class MacImeControllerTest {
    @Test
    fun clearsStaleMarkedTextAfterDeletingTheFinalCharacter() {
        val native = FakeMarkedTextAccess(length = 1)
        val controller = MacImeController(native)

        controller.onSuppressedControl(window = 7, key = 259, action = 1, markedTextLength = 1)
        controller.finishPendingNativeEvent(window = 7)

        assertEquals(listOf(7L), native.clearedWindows)
    }

    @Test
    fun doesNotClearCompositionThatExpandedWhileCocoaHandledBackspace() {
        val native = FakeMarkedTextAccess(length = 2)
        val controller = MacImeController(native)

        controller.onSuppressedControl(window = 7, key = 259, action = 1, markedTextLength = 1)
        controller.finishPendingNativeEvent(window = 7)

        assertEquals(emptyList(), native.clearedWindows)
    }

    @Test
    fun doesNotScheduleCleanupBeforeTheLastMarkedCharacter() {
        val native = FakeMarkedTextAccess(length = 1)
        val controller = MacImeController(native)

        controller.onSuppressedControl(window = 7, key = 259, action = 1, markedTextLength = 2)
        controller.finishPendingNativeEvent(window = 7)

        assertEquals(emptyList(), native.clearedWindows)
    }

    private class FakeMarkedTextAccess(var length: Int?) : MarkedTextAccess {
        val clearedWindows = mutableListOf<Long>()

        override fun markedTextLength(glfwWindow: Long): Int? = length

        override fun clearMarkedText(glfwWindow: Long) {
            clearedWindows += glfwWindow
        }
    }
}
