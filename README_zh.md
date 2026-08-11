# MacKeyPatch

[English](README.md)

MacKeyPatch 是一个适用于 macOS 的 Minecraft Fabric 客户端模组，用于改善键盘输入行为。它修复了中文输入法组合输入期间的重复按键处理，并防止 macOS 全局快捷键抢占 Minecraft 的 F3 调试组合键。

## 功能

- 输入法存在预编辑文本时，将退格、Delete、Enter、Escape 和方向键保留给 macOS 输入法处理。
- 防止编辑输入法预编辑内容时，同时修改 Minecraft 文本框中已经提交的内容。
- 提交文字或删除最后一个预编辑字符后，修复 GLFW 残留的预编辑状态。
- 按住 F3 时临时停用 macOS 全局快捷键，保留 `F3+A`、`F3+H` 等 Minecraft 调试组合键。
- 松开 F3、游戏失去焦点或客户端退出时，恢复 macOS 全局快捷键。
- native API 不可用时采用 fail-open 行为，避免影响普通键盘输入。

## 兼容性

| 组件 | 支持版本 |
| --- | --- |
| Minecraft | 1.21.11 |
| 模组加载器 | Fabric Loader 0.18.4 或更高版本 |
| Fabric API | 0.141.6+1.21.11 |
| Fabric Language Kotlin | 1.13.9+kotlin.2.3.10 或更高版本 |
| 操作系统 | macOS |

目前仅支持 Minecraft 1.21.11。完成该版本的充分验证后，再考虑适配其他游戏版本。

## 安装

1. 为 Minecraft 1.21.11 安装 Fabric Loader。
2. 安装 Fabric API 和 Fabric Language Kotlin。
3. 将 MacKeyPatch jar 放入游戏实例的 `mods` 目录。
4. 启动游戏前删除旧版 MacKeyPatch jar。

MacKeyPatch 仅需安装在客户端，不需要服务器安装，也不会生成配置文件。

## 使用

正常使用 Minecraft 文本框和 F3 调试组合键即可。如果键盘功能键行默认控制 macOS 功能，请在按 F3 时同时按住 `Fn`。

输入法候选窗口或预编辑文本存在时，相关编辑键由 macOS 处理。预编辑结束后，这些按键会重新交给当前聚焦的 Minecraft 文本框。

## 构建

环境要求：

- JDK 21
- 使用 macOS 测试 native 集成

构建模组：

```shell
./gradlew build
```

运行单元测试：

```shell
./gradlew test
```

重映射后的模组 jar 位于 `build/libs/`。

## 实现原理

Minecraft 会先收到 GLFW 的按键回调，之后 Cocoa 才会将同一个事件交给当前输入法处理。MacKeyPatch 读取 GLFW 原生内容视图中的预编辑状态，仅取消相关控制键在 Minecraft 一侧的回调。

对于 F3 组合键，模组会在 F3 按住期间切换 macOS CoreGraphics 的全局快捷键运行模式，并在按键释放、窗口失焦和客户端退出时恢复系统状态。

native 桥接使用 Minecraft 已提供的 JNA。模组不会额外打包 native 库，不收集遥测数据，也不会发起网络请求。

## 故障排查

- 确认 `mods` 目录中只存在一个版本的 MacKeyPatch jar。
- 如果输入或 F3 修复没有生效，在 `logs/latest.log` 中搜索 `MacKeyPatch`。
- 如果 Minecraft 生成了 `hs_err_pid*.log`，报告 native 崩溃时请同时提供该文件和 `latest.log`。
- macOS 系统更新可能改变 F3 修复所使用的私有 CoreGraphics 行为。native 调用失败时会写入日志，并在不阻塞键盘输入的情况下回退。

## 参考资料

- [IMBlocker issue #104](https://github.com/reserveword/IMBlocker/issues/104)：记录了 Linux 上类似的输入事件重复派发问题。
- [GLFW Cocoa window 实现](https://github.com/glfw/glfw/blob/3.3.10/src/cocoa_window.m)：用于确认 native 按键与预编辑文本的事件顺序。

## 许可证

MacKeyPatch 使用 [MIT License](LICENSE.txt) 开源。
