# MacKeyPatch

[简体中文](README_zh.md)

MacKeyPatch is a client-side Fabric mod that improves Minecraft keyboard behavior on macOS. It fixes duplicate input handling during Chinese IME composition and prevents macOS global shortcuts from taking over Minecraft's F3 debug combinations.

## Features

- Keeps Backspace, Delete, Enter, Escape, and arrow keys inside the macOS input method while marked text is active.
- Prevents IME editing keys from also modifying text already committed to a Minecraft text field.
- Repairs stale GLFW marked-text state after committing or deleting the final composition character.
- Temporarily disables macOS global shortcuts while F3 is held, preserving Minecraft debug shortcuts such as `F3+A` and `F3+H`.
- Restores macOS global shortcuts when F3 is released, the game loses focus, or the client exits.
- Fails open if a native macOS API is unavailable, so normal keyboard input remains usable.

## Compatibility

| Component | Supported version |
| --- | --- |
| Minecraft | 1.21.11 |
| Mod loader | Fabric Loader 0.18.4 or newer |
| Fabric API | 0.141.6+1.21.11 |
| Fabric Language Kotlin | 1.13.9+kotlin.2.3.10 or newer |
| Operating system | macOS |

Only Minecraft 1.21.11 is currently supported. Multi-version support will be considered after this version has been fully validated.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install Fabric API and Fabric Language Kotlin.
3. Place the MacKeyPatch jar in the instance's `mods` directory.
4. Remove older MacKeyPatch jars before starting the game.

MacKeyPatch is client-side only and does not need to be installed on a server. There are no configuration files.

## Usage

Use Minecraft text fields and F3 debug shortcuts normally. On keyboards where the function row controls macOS features, hold `Fn` when pressing F3.

While an input method candidate or composition is active, editing keys are handled by macOS. Once composition ends, those keys return to the focused Minecraft text field.

## Building

Requirements:

- JDK 21
- macOS for runtime testing of the native integration

Build the mod:

```shell
./gradlew build
```

Run the unit tests:

```shell
./gradlew test
```

The remapped mod jar is written to `build/libs/`.

## How It Works

Minecraft receives GLFW key callbacks before Cocoa finishes processing the same event through the active input method. MacKeyPatch checks the native GLFW content view's marked-text state and cancels only the Minecraft side of relevant control-key callbacks.

For F3 combinations, the mod uses the macOS CoreGraphics global-hotkey operating mode while F3 is held. Calls are balanced across key release, focus loss, and client shutdown so the system mode is restored.

The native bridge uses JNA already provided by Minecraft. The mod does not bundle another native library, collect telemetry, or make network requests.

## Troubleshooting

- Ensure only one MacKeyPatch jar is present in the `mods` directory.
- Check `logs/latest.log` for messages containing `MacKeyPatch` if input or F3 handling is inactive.
- If Minecraft produces an `hs_err_pid*.log`, include it together with `latest.log` when reporting a native crash.
- macOS system updates may change the private CoreGraphics behavior used for F3 handling. Native failures are logged and the mod falls back without blocking keyboard input.

## References

- [IMBlocker issue #104](https://github.com/reserveword/IMBlocker/issues/104), which documents a similar duplicate input-event problem on Linux.
- [GLFW Cocoa window implementation](https://github.com/glfw/glfw/blob/3.3.10/src/cocoa_window.m), used to verify native key and marked-text event ordering.

## License

MacKeyPatch is licensed under the [MIT License](LICENSE.txt).
