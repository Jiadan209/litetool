# LiteTool · 投影工具物品

用 **MaLiLib** 的配置界面，把投影（Litematica）默认的“手持木棍”工具物品换成**任意物品**。

- Minecraft **1.21.1 / 1.21.4 / 1.21.8 / 1.21.11**
- Fabric Loader 0.20.1（0.16+ 即可）
- Java 21
- 前置：MaLiLib + Litematica（按 MC 版本选对应版本，见下表）
- Fabric API 可选

## 支持版本

| MC 版本 | MaLiLib | Yarn | Mod Menu | 产物 |
| --- | --- | --- | --- | --- |
| 1.21.1 | 0.21.10 | 1.21.1+build.3 | 11.0.5 | `litetool-1.21.1-1.0.0.jar` |
| 1.21.4 | 0.23.5 | 1.21.4+build.8 | 13.0.4 | `litetool-1.21.4-1.0.0.jar` |
| 1.21.8 | 0.25.7 | 1.21.8+build.1 | 15.0.2 | `litetool-1.21.8-1.0.0.jar` |
| 1.21.11 | 0.27.21 | 1.21.11+build.6 | 17.0.1 | `litetool-1.21.11-1.0.0.jar` |

每个 jar 的 `fabric.mod.json` 里 `minecraft` 已展开成对应的 `~<版本>`，四个 jar 互不冲突，只能装其中一个。

**1.20.1 暂不支持**：那一代还是旧 NBT 体系，本模组用到的物品组件 API 和 malilib / litematica 的旧接口都不兼容，需要单独开移植分支。

## 它做了什么

投影判断“手里拿的是不是工具物品”走的是
`fi.dy.masa.litematica.util.EntityUtils#hasToolItemInHand(LivingEntity, Hand)`。
本模组用 Mixin 在这个方法最前面接管判定：只要主手/副手拿着你配置的物品，就按工具物品处理。

所以选区、放置投影、Easy Place、工具 HUD 这些功能都会跟着换成新物品，
不需要改投影自己的配置文件。关掉本模组（或把 `enabled` 设为 false）就完全回到投影原版行为。

判定直接比对手持栈与当前激活预设里的条目；`keepLitematicaTool` 开启时，
没命中配置条目就交还投影自己的判定，关闭则是纯替换。

## 使用

1. 把对应版本的 `litetool-<mc版本>-1.0.0.jar` 丢进 `.minecraft/mods`（需要 MaLiLib + Litematica）。
2. 三种入口都能打开配置界面：
   - Mod Menu 的模组列表里点 LiteTool 的「配置」按钮（装了 Mod Menu 才有这个按钮）；
   - 游戏内按 **M + G**；
   - 投影 / MaLiLib 自己的配置界面里，用模组下拉列表切到 LiteTool。
3. 在「通用」页选择当前激活的预设，填写该预设的工具物品列表：
   - 普通物品写物品 ID（如 `minecraft:blaze_rod`）；
   - 标签以 `#` 开头（如 `#minecraft:axes`），标签下任意物品都算工具；
   - 多条目用逗号 / 分号 / 空格分隔。
   也可以站在主手拿着目标物品时按一次“用主手物品设为工具物品”的快捷键（默认未绑定），
   会把物品加入当前激活预设。

配置项：

| 配置项 | 说明 |
| --- | --- |
| `enabled` | 是否启用本模组的接管，关掉即恢复投影原版 |
| `keepLitematicaTool` | 保留投影原工具物品：没拿自定义物品时交还投影判定（木棍照常能用）；关闭则纯替换，只有配置里的物品算工具 |
| `showHudStatus` | 左上角常驻面板列出当前工具物品 / 标签，手持的一项高亮标出 |
| `highlightHeldTool` | 手持工具物品时，给快捷栏当前槽位描一圈彩色边框 |
| `matchMode` | 匹配模式：仅物品 / 物品+组件 / 整栈完全一致（含耐久、附魔、NBT 等） |
| `activePreset` | 当前激活的预设（三组之一），判定时只读这一组的列表 |
| `preset1` / `preset2` / `preset3` | 三组预设各自的工具物品列表，支持物品 ID 与 `#标签` |
| `openConfigGui` | 打开配置界面的快捷键，默认 `M + G` |
| `setToolItemFromHand` | 把主手物品加入当前激活预设，默认未绑定 |
| `toggleEnabled` | 一键启停本模组（切换 `enabled` 并保存），默认未绑定 |
| `cyclePreset` | 在三组预设之间向后切换一组并保存，默认未绑定 |

配置文件：`.minecraft/config/litetool.json`

配置界面分两页，顶部「通用 / 快捷键」按钮切换：通用页放开关、匹配模式、预设与三组列表，
快捷键页放热键。两页写的是同一个 `litetool.json`。

## 从源码构建

需要 **JDK 21**。仓库自带 Gradle Wrapper（**Gradle 9.7.1**），Loom 版本 **1.17.21**。

默认是 **1.21.8**，直接构建：

```
gradlew.bat build          # Windows
./gradlew build            # macOS / Linux
```

编译其他版本时，改 `gradle.properties` 里的四个属性后重跑：

```properties
minecraft_version=1.21.11
yarn_mappings=1.21.11+build.6
malilib_version=0.27.21
modmenu_version=17.0.1
```

各版本取值见上面的「支持版本」表。

> **不要用 `-P` 命令行传版本号**：在 Windows PowerShell 5.1 下，
> `-Pminecraft_version=1.21.11` 里的点分版本号会被截断成 `1`，
> 报 `Failed to find minecraft version: 1`。改 `gradle.properties` 最稳。

产物在 `build/libs/litetool-<mc版本>-1.0.0.jar`，文件名带 MC 版本，多版本构建时互不覆盖。

> 说明：`build.gradle` 里 Loom 用 1.17.21，因为 MaLiLib 0.27.21（1.21.11）的 jar 是用这个版本的
> Loom 构建的，用更老的 Loom 会直接报 “Mod was built with a newer version of Loom”。
> 而 Loom 1.17.21 要求 Gradle 9.5+，所以 Wrapper 用的是 9.7.1。

Wrapper 默认从 `services.gradle.org` 下载 Gradle，国内可能很慢；已经指向腾讯云镜像
（见 `gradle/wrapper/gradle-wrapper.properties`），换网络环境时按需改回去。

## 代码结构

```
src/main/java/dev/litetool/
├── LiteToolMod.java            入口（ClientModInitializer）
├── InitHandler.java            注册配置 / 配置界面 / 快捷键
├── config/Configs.java         配置项（匹配模式 / 三预设）与 litetool.json 读写
├── config/MatchMode.java       匹配模式枚举（仅物品 / 物品+组件 / 整栈一致）
├── config/PresetSlot.java      三预设枚举
├── gui/GuiConfigs.java         MaLiLib 配置界面
├── event/InputHandler.java     快捷键回调（启停 / 设物品 / 切换预设）
├── render/HudRenderer.java      HUD 状态面板 + 手持工具物品高亮
├── util/ToolItemHelper.java    物品 / 标签解析 + 匹配模式判定
├── compat/ModMenuIntegration.java  Mod Menu 列表里的「配置」按钮
└── mixin/
    ├── EntityUtilsMixin.java      注入 litematica 的工具物品判定
    └── LiteToolMixinPlugin.java   没装投影时不应用 Mixin
```

模组图标是 `src/main/resources/assets/litetool/icon.png`（32×32，透明底），
在 `fabric.mod.json` 里用 `"icon"` 指过去。Mod Menu 集成靠 `modmenu` 入口点，
依赖是 `modCompileOnly`——只编译期需要 Mod Menu 的接口，运行时玩家没装 Mod Menu 也不会报错。

## 跨版本适配注意事项

同一份源码要跨 1.21.1 ~ 1.21.11 编译，有两处必须按版本切换：

1. **HUD 渲染回调参数**（`HudRenderer.java` → `IRenderer.onRenderGameOverlayPost`）
   - malilib ≤ 0.25.7（1.21.1 / 1.21.4 / 1.21.8）：参数是 `net.minecraft.client.gui.DrawContext`。
   - malilib 0.27.21（1.21.11）：参数改成 `fi.dy.masa.malilib.render.GuiContext`（继承自 DrawContext），
     需要额外 `import fi.dy.masa.malilib.render.GuiContext;`。
   - 当前源码是 **旧版（DrawContext）写法**；编 1.21.11 前先改这两处，编完改回来。

2. **快捷栏选中槽位**
   - 旧版（1.21.1 / 1.21.4）只有 `selectedSlot` 字段，新版（1.21.8 / 1.21.11）用 `getSelectedSlot()`。
   - 早期版本用字符串反射同时兼容两种名字，这在开发环境能跑，但 **Loom 打包重映射后必然失效**：
     运行时字段/方法名已经变成 `field_xxx` / `method_xxx`，反射找不到，描边会永远画在第 1 格。
   - 现改为 `HudRenderer.findHotbarSlot()`：在快捷栏 0~8 格里找与主手**同一个 `ItemStack` 实例**的那一格，
     不依赖任何版本相关名字，四个版本通用；找不到就跳过描边。

## 兼容性注意

`EntityUtilsMixin` 用的是**字符串目标 + intermediary 描述符**：

```
fi.dy.masa.litematica.util.EntityUtils
hasToolItemInHand(Lnet/minecraft/class_1309;Lnet/minecraft/class_1268;)Z
```

签名是照着 Litematica 1.21.8-0.23.7 的 jar 核对过的，1.21.1 ~ 1.21.11 之间该方法签名没有变化。
如果投影以后改了这个方法，Mixin 会应用失败（日志里有报错），此时把 `EntityUtilsMixin` 里的
方法名/描述符按新版本改一下即可。
`litetool.mixins.json` 里的 `required: false` + `LiteToolMixinPlugin` 保证在没装投影时不会崩游戏。

`LiteToolMixinPlugin` 里把 `IMixinConfigPlugin` 的 7 个方法全部显式实现了，别顺手删掉：
新版 Mixin（0.8.7 起）给这些方法加了 `default` 实现，只写两个也能编译过，
但旧版 Mixin 的接口里它们是抽象的，运行时会在启动阶段抛
`AbstractMethodError: ... does not define ... getRefMapperConfig()`。
