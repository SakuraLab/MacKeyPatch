package moe.s4a.mackeypatch

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MacKeyPatchStateTest {
    @Test
    fun cancelsImeControlsOnlyWhileMarkedTextIsActive() {
        assertTrue(MacKeyPatchState.shouldCancelMarkedControl(259, 1, true, true))
        assertTrue(MacKeyPatchState.shouldCancelMarkedControl(256, 1, true, true))
        assertTrue(MacKeyPatchState.shouldCancelMarkedControl(257, 2, true, true))
        assertTrue(MacKeyPatchState.shouldCancelMarkedControl(262, 1, true, true))
        assertFalse(MacKeyPatchState.shouldCancelMarkedControl(259, 0, true, true))
        assertFalse(MacKeyPatchState.shouldCancelMarkedControl(259, 1, false, true))
        assertFalse(MacKeyPatchState.shouldCancelMarkedControl(259, 1, null, true))
    }

    @Test
    fun leavesNonBackspaceAndNonTextScreensUntouched() {
        assertFalse(MacKeyPatchState.shouldCancelMarkedControl(65, 1, true, true))
        assertFalse(MacKeyPatchState.shouldCancelMarkedControl(259, 1, true, false))
    }
}
