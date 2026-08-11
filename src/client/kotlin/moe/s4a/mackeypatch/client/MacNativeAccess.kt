package moe.s4a.mackeypatch.client

import com.sun.jna.Function
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import moe.s4a.mackeypatch.HotkeyModeAccess
import moe.s4a.mackeypatch.MarkedTextAccess
import org.lwjgl.glfw.GLFWNativeCocoa
import org.slf4j.LoggerFactory

/** Small, fail-open bridge for the macOS APIs needed by the client patch. */
interface MacNativeAccess : HotkeyModeAccess, MarkedTextAccess {

    companion object {
        private val logger = LoggerFactory.getLogger("MacKeyPatch")

        fun create(): MacNativeAccess =
            if (System.getProperty("os.name").contains("mac", ignoreCase = true)) {
                runCatching { JnaMacNativeAccess() }.getOrElse {
                    logger.warn("macOS native input bridge is unavailable; patches will fail open", it)
                    UnsupportedMacNativeAccess
                }
            } else {
                UnsupportedMacNativeAccess
            }
    }
}

private object UnsupportedMacNativeAccess : MacNativeAccess {
    override fun markedTextLength(glfwWindow: Long): Int? = null
    override fun clearMarkedText(glfwWindow: Long) = Unit
    override fun setGlobalHotKeyMode(mode: Int): Boolean = false
}

private class JnaMacNativeAccess : MacNativeAccess {
    private val logger = LoggerFactory.getLogger("MacKeyPatch")
    private val objc: NativeLibrary
    private val coreGraphics: NativeLibrary
    private val objcMsgSend: Function
    private val selRegisterName: Function
    private val objectGetClass: Function
    private val classGetInstanceVariable: Function
    private val objectGetIvar: Function
    private val connectionId: Int
    private val setHotKeyMode: Function
    private val contentViewSelector: Pointer
    private val hasMarkedTextSelector: Pointer
    private val lengthSelector: Pointer
    private val unmarkTextSelector: Pointer
    private var markedTextIvar: Pointer? = null
    private var markedTextIvarResolved = false
    private var markedTextFailureLogged = false
    private var hotkeyFailureLogged = false

    init {
        objc = NativeLibrary.getInstance("objc")
        coreGraphics = NativeLibrary.getInstance(
            "/System/Library/Frameworks/CoreGraphics.framework/CoreGraphics"
        )
        objcMsgSend = objc.getFunction("objc_msgSend")
        selRegisterName = objc.getFunction("sel_registerName")
        objectGetClass = objc.getFunction("object_getClass")
        classGetInstanceVariable = objc.getFunction("class_getInstanceVariable")
        objectGetIvar = objc.getFunction("object_getIvar")
        connectionId = coreGraphics.getFunction("_CGSDefaultConnection").invokeInt(emptyArray())
        setHotKeyMode = coreGraphics.getFunction("CGSSetGlobalHotKeyOperatingMode")
        contentViewSelector = selector("contentView")
        hasMarkedTextSelector = selector("hasMarkedText")
        lengthSelector = selector("length")
        unmarkTextSelector = selector("unmarkText")
    }

    private fun selector(name: String): Pointer =
        selRegisterName.invokePointer(arrayOf(name))

    private fun contentView(glfwWindow: Long): Pointer? {
        val window = GLFWNativeCocoa.glfwGetCocoaWindow(glfwWindow)
        if (window == 0L) return null
        return objcMsgSend.invokePointer(arrayOf(Pointer(window), contentViewSelector))
    }

    private fun resolveMarkedTextIvar(view: Pointer): Pointer? {
        if (!markedTextIvarResolved) {
            markedTextIvarResolved = true
            val viewClass = objectGetClass.invokePointer(arrayOf(view)) ?: return null
            markedTextIvar = classGetInstanceVariable.invokePointer(arrayOf(viewClass, "markedText"))
        }
        return markedTextIvar
    }

    override fun markedTextLength(glfwWindow: Long): Int? {
        if (glfwWindow == 0L) return 0
        return try {
            val view = contentView(glfwWindow) ?: return 0
            val ivar = resolveMarkedTextIvar(view) ?: return if (
                objcMsgSend.invokeInt(arrayOf(view, hasMarkedTextSelector)) != 0
            ) {
                Int.MAX_VALUE
            } else {
                0
            }
            val markedText = objectGetIvar.invokePointer(arrayOf(view, ivar)) ?: return 0
            objcMsgSend.invokeLong(arrayOf(markedText, lengthSelector)).toInt()
        } catch (_: Throwable) {
            if (!markedTextFailureLogged) {
                markedTextFailureLogged = true
                logger.warn("Unable to query macOS marked-text state; text controls will fail open")
            }
            null
        }
    }

    override fun clearMarkedText(glfwWindow: Long) {
        if (glfwWindow == 0L) return
        try {
            val view = contentView(glfwWindow) ?: return
            objcMsgSend.invokeVoid(arrayOf(view, unmarkTextSelector))
        } catch (_: Throwable) {
            // Fail open: text input must keep working when native access is unavailable.
        }
    }

    override fun setGlobalHotKeyMode(mode: Int): Boolean {
        return try {
            val result = setHotKeyMode.invokeInt(arrayOf(connectionId, mode))
            if (result != 0 && !hotkeyFailureLogged) {
                hotkeyFailureLogged = true
                logger.warn("macOS global hotkey mode change returned status {}", result)
            }
            result == 0
        } catch (failure: Throwable) {
            if (!hotkeyFailureLogged) {
                hotkeyFailureLogged = true
                logger.warn("Unable to change macOS global hotkey mode; F3 shortcuts may reach the system", failure)
            }
            false
        }
    }
}
