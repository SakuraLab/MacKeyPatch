package moe.s4a.mackeypatch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class F3HotkeyControllerTest {
    @Test
    fun disablesOnPressAndRestoresOnRelease() {
        val native = FakeHotkeyModeAccess()
        val controller = F3HotkeyController(native)

        controller.onF3Action(F3HotkeyController.GLFW_PRESS)
        assertTrue(controller.isHeld)
        assertEquals(listOf(1), native.writes)

        controller.onF3Action(F3HotkeyController.GLFW_RELEASE)
        assertFalse(controller.isHeld)
        assertEquals(listOf(1, 0), native.writes)
    }

    @Test
    fun restoresWhenReleaseEventIsLost() {
        val native = FakeHotkeyModeAccess()
        val controller = F3HotkeyController(native)

        controller.onF3Action(F3HotkeyController.GLFW_PRESS)
        controller.watchdog(isPhysicallyHeld = false)

        assertFalse(controller.isHeld)
        assertEquals(listOf(1, 0), native.writes)
    }

    @Test
    fun failsOpenWhenNativeAccessIsUnavailable() {
        val native = FakeHotkeyModeAccess()
        native.nextWriteSucceeds = false
        val controller = F3HotkeyController(native)

        controller.onF3Action(F3HotkeyController.GLFW_PRESS)

        assertFalse(controller.isHeld)
        assertEquals(listOf(1), native.writes)
    }

    @Test
    fun retriesAFailedRestore() {
        val native = FakeHotkeyModeAccess()
        val controller = F3HotkeyController(native)
        controller.onF3Action(F3HotkeyController.GLFW_PRESS)
        native.nextWriteSucceeds = false

        controller.onF3Action(F3HotkeyController.GLFW_RELEASE)
        assertTrue(controller.isHeld)

        native.nextWriteSucceeds = true
        controller.watchdog(isPhysicallyHeld = false)
        assertFalse(controller.isHeld)
        assertEquals(listOf(1, 0, 0), native.writes)
    }

    private class FakeHotkeyModeAccess : HotkeyModeAccess {
        val writes = mutableListOf<Int>()
        var nextWriteSucceeds = true

        override fun setGlobalHotKeyMode(mode: Int): Boolean {
            writes += mode
            return nextWriteSucceeds
        }
    }
}
