# DebrisClient1.12 代码约定

## 入口与平台

- 根包存放模组常量、`Platform` 和 `ModReference`，`forge.ModImpl` 负责 Forge 生命周期和事件注册。
- 使用 `ModReference.hasMod` 检查可选模组是否存在，将可选模组的调用封装在对应的集成包或 `unsafe.mod` 中。
- 本文未覆盖的写法优先参考同模块中的现有实现。形成可复用的约定后再补充到本文。

## Mixin 与方法

- 禁用反射。私有成员优先使用 `@Accessor`、`@Invoker` 或 `@Shadow`，针对明确的调用点使用 Mixin 注入。
- 禁用 `@Redirect`。包装或延后调用时优先使用 `@WrapOperation`，保留的调用通过 `Operation.call` 执行。只调整表达式结果时使用 `@ModifyExpressionValue`。
- 优先复用 Minecraft 和 Forge 的公开 API 或事件，需要改动内部行为时使用 Mixin。
- 用短方法描述独立职责，及早返回，避免在钩子中堆叠分支。注入点应明确对应目标版本，更新依赖时检查签名和时序。
- 使用 Java 8 语法、四空格缩进和显式导入。

## 构建

- 使用仓库中的 Gradle Wrapper 和已有的 RetroFuturaGradle、Minecraft 映射及 MixinBooter 版本。本机绝对路径只用于本地验证。

## 客户端冒烟测试

- 用独立的 Gradle init 脚本配置 `JavaExec` 客户端任务。测试代码、模组、存档、日志和截图放在 `.agent` 下，测试模组通过 Forge 事件在客户端线程执行场景，并用 Minecraft 截图接口保留实测画面。
- 导出给其他 Forge 1.12.2 开发环境时，随包附上 init 脚本、启动脚本、通用测试类、独立示例和运行说明。通过参数接收客户端任务、场景源码、依赖模组和输出目录，使用目标项目的 Gradle Wrapper、Java 工具链与编译类路径。

## 配置与界面

- 在 `DCConfig` 或 `InventoryConfig` 中声明热键并加入对应的 `HOTKEY` 列表，在 `Callbacks` 中绑定行为。
- 界面类放在 `gui.screen`。新界面优先使用原版 `GuiScreen`、`GuiButton`、`GuiTextField` 和 `GuiSlot`，需要扩展行为时继承原版控件。打开子界面时传入父界面，供返回操作使用。
- 新界面的自定义文案放入 `assets/debrisclient/lang` 的中英文语言文件，通用按钮复用原版语言键。
- 导航和实体选择等客户端配置界面应允许游戏继续运行。拼音搜索通过 `PinYinSupport.available()` 判断可选依赖是否加载，再复用现有匹配逻辑。
- 自定义列表编辑界面通过 `ConfigStringList#setStrings` 提交变更，以触发配置回调，再通过 `ConfigManager#onConfigsChanged` 保存。
