# 开发指南

## 1. 环境

| 项 | 版本 | 说明 |
| --- | --- | --- |
| JDK | **21**（必需） | 编译目标 `--release 21`；Minecraft 1.21.11 需要 Java 21。安装 JDK 21 并把 `JAVA_HOME` 指向其安装目录 |
| Gradle | 9.9.4（wrapper 自带） | 不需要单独安装 Gradle |
| Fabric Loom | 1.15.5 | 固定在 `gradle.properties` 的 `loom_version` |
| Yarn 映射 | `1.21.11+build.6` | 名字以 Yarn 为准（`net.minecraft.*`） |
| Fabric Loader | 0.18.4 | `fabric.mod.json` 依赖 `>=0.18.0` |
| Fabric API | `0.141.7+1.21.11` | 只直接用了生命周期事件，其余为将来预留 |

> **为什么 Loom 固定在 1.15.5？** 更新的 Loom（1.20.x 起）要求 Gradle 运行在 JDK 25 上。1.21.11 的游戏代码目标仍是 Java 21，为了整个工具链统一在 JDK 21，这里选用与 1.21.11 配套的 Loom 1.15.5。升级到 26.x 等新版本时再按 [Version-Upgrade.md](Version-Upgrade.md) 调整。

设置 `JAVA_HOME` 后使用 wrapper：

```powershell
$env:JAVA_HOME = "<JDK21_HOME>"    # 指向 JDK 21 安装目录
.\gradlew.bat test         # 只跑 JUnit 单元测试
.\gradlew.bat build        # 测试 + 编译 + 打包 build/libs/dango-1.21.11-<version>.jar
.\gradlew.bat runClient    # 启动开发客户端（run/ 目录）
.\gradlew.bat clean build
```

```bash
export JAVA_HOME="<JDK21_HOME>"    # 指向 JDK 21 安装目录
./gradlew test
./gradlew build
```

常用技巧：

- 首次构建 Loom 需要下载并映射 Minecraft，耗时较长；之后会复用 `~/.gradle/caches/fabric-loom`。
- `gradlew genSources` 生成反编译源码，配合 IDE 查看 1.21.11 的 Yarn 名称；IDE 里也可以直接看 Loom 挂载的源码。
- 构建/运行目录必须在 **纯 ASCII 路径** 下（避免中文、空格或过深目录）。
- `gradlew publishToMavenLocal` 会把 Dango 发布到本地 Maven，供独立插件工程依赖（见 [Plugin-API.md](Plugin-API.md)）。
- 如果 Gradle 发行包下载慢，可把 `gradle/wrapper/gradle-wrapper.properties` 的 `distributionUrl` 换成国内镜像；注意保留原始官方地址的注释，避免提交时误改。

## 2. 分支与提交

| 分支 | 内容 |
| --- | --- |
| `main` | 对外 `README.md`、内部 `docs/`、通用配置（`.gitignore` 等）。不放某一游戏版本的源码；**只放经过审核的干净内容** |
| `1.21.11` | Minecraft 1.21.11 的完整实现（**主线分支**，功能分支测试、审核后合并到这里） |
| `feat/<功能>`、`fix/<问题>`、`test/<主题>`、`docs/<主题>` | 从 `1.21.11` 切出的临时分支，一次一件事 |
| 以后的新版本分支（如 `26.x`） | 从 `main` 拉出后按 [Version-Upgrade.md](Version-Upgrade.md) 适配 |

- 每个新功能模块从 `1.21.11` 切 `feat/<功能>` 分支开发，测试通过并审核后再 `git merge --no-ff` 合并回 `1.21.11` 并删除分支；完整流程与审核清单见 [Workflow.md](Workflow.md)。
- 根目录 `README.md` 只用于对外展示（功能、构建、使用）；开发设计、流程、参考文档放在 `docs/`，入口是 [index.md](index.md)。
- 提交信息采用 Conventional Commits 风格，中文描述可以：`feat(module): 新增自动进食`、`fix(gui): 修复设置面板滑块越界`、`docs: 补充插件开发文档`、`chore: 更新 Yarn 映射到 build.6`。
- 一次提交只做一件事；功能模块按「模块 + 语言 + 测试 + 文档」在同一个功能分支提交。
- 提交前必须跑 `gradlew test build`（先过单测再打包）；涉及游戏内表现的功能另按 [Testing.md](Testing.md) 跑 `runClient` 人工验证。

## 3. 代码约定

- 包名 `dev.dango.*`，模块 id 小写短横线（`auto-eat`），Java 类名大驼峰（`AutoEatModule`）。
- 面向玩家的文本一律走 `Lang`（默认中英双语键），不要在代码里写死中文字符串；调试日志可以用英文。
- 模块的 `tick()` 开头必须判空：`mc.player == null || mc.world == null` 直接返回。
- 模块不要在构造函数里做副作用（读写世界、发消息、改玩家状态），放到 `onActivate()` 或 `tick()`。
- 事件监听放在 `onActivate()` 里用 `listen(...)`，模块关闭时内核会自动取消；常驻监听才用 `AddonContext.subscribe`。
- Mixin 只转发不写业务，方法名 `dango$xxx`，`@Inject` 优先 `HEAD`/`TAIL`；同一注入点被多个功能需要时，把结果做成事件派发。
- 访问私有成员优先用 access widener（`src/main/resources/dango.accesswidener`），比 Accessor Mixin 更轻。
- 不要在模块里缓存 `MinecraftClient` 以外的全局静态引用，客户端重连/换世界时 `mc.player`、`mc.world` 都会变。

## 4. 新增一个模块（以 AutoEat 为例）

1. 在 `src/main/java/dev/dango/module/modules/` 新建模块类，继承 `Module`：

```java
package dev.dango.module.modules;

import dev.dango.module.Category;
import dev.dango.module.Module;
import dev.dango.setting.BoolSetting;
import dev.dango.setting.EnumSetting;
import dev.dango.setting.IntSetting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public final class AutoEatModule extends Module {
    public enum Priority { FOOD_LEVEL, LOWEST_VALUE }

    private final EnumSetting<Priority> priority = settings().add(new EnumSetting<>("priority", Priority.FOOD_LEVEL));
    private final IntSetting hungerThreshold = settings().add(new IntSetting("hunger-threshold", 14, 1, 19, 1));
    private final BoolSetting preferOffhand = settings().add(new BoolSetting("prefer-offhand", false));

    public AutoEatModule() {
        super(Category.PLAYER, "auto-eat");
    }

    @Override
    public void tick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (mc.currentScreen != null) return; // 打开界面时不操作
        if (mc.player.getHungerManager().getFoodLevel() > hungerThreshold.get()) return;

        Hand hand = findFoodHand();
        if (hand == null) return;

        // 切换到食物并按住使用键；具体如何“不使用”由你自己决定（例如仅在受伤/需要回血时吃）
        mc.player.setCurrentHand(hand);
        mc.options.useKey.setPressed(true);
    }

    private Hand findFoodHand() {
        // 示例：优先检查副手，再检查快捷栏；用 FoodComponent 判断是否可食用
        // 遍历 mc.player.getInventory() 与 EquipmentSlot.OFFHAND，这里省略细节
        return Hand.MAIN_HAND; // TODO 真正实现时返回找到的手
    }
}
```

2. 在 `CoreAddon.init` 里注册：`ctx.registerModule(new AutoEatModule());`
3. 在两个语言文件里补键：

```json
"dango.module.auto-eat.name": "自动进食",
"dango.module.auto-eat.desc": "低饱食度时自动吃东西。",
"dango.setting.auto-eat.priority.name": "选择策略",
"dango.setting.auto-eat.priority.desc": "按饱食度阈值还是食物价值决定先吃哪个。",
"dango.setting.auto-eat.priority.value.food_level": "按饱食度",
"dango.setting.auto-eat.priority.value.lowest_value": "按最低价值",
"dango.setting.auto-eat.hunger-threshold.name": "饱食度阈值",
"dango.setting.auto-eat.hunger-threshold.desc": "饱食度低于该值时开始进食。",
"dango.setting.auto-eat.prefer-offhand.name": "优先副手",
"dango.setting.auto-eat.prefer-offhand.desc": "优先使用副手的食物。"
```

4. `gradlew build`，进游戏按右 Shift 打开 ClickGUI → 玩家 分类 → 自动进食，或 `.toggle auto-eat`。

> 上面示例只演示骨架：真正的 AutoEat 还要处理「吃完自动松开使用键」「不打断已有动作」「不把食物丢出去（打开容器界面时按键状态）」「服务端反作弊节奏」等细节；建议先做出最小可用版本，再对照参考项目（Meteor 的 `AutoEat`、Yachiyo 的自动进食）补齐。

### 模块需要的常见能力对照

| 需求 | 现成做法 | 备注 |
| --- | --- | --- |
| 读取背包/快捷栏物品 | `mc.player.getInventory()`、`getMainHandStack()` | 1.21.11 的 `PlayerInventory` Yarn 名称可能在版本间有调整，以 `genSources` 为准 |
| 读取食物属性 | `stack.get(DataComponentTypes.FOOD)` | 1.20.5+ 使用数据组件 |
| 当前饱食度 | `mc.player.getHungerManager().getFoodLevel()` | — |
| 右键使用物品 | `mc.interactionManager.interactItem(mc.player, hand)` 或 `mc.options.useKey.setPressed` | 需要同时处理松开 |
| 读方块/实体 | `mc.world.getBlockState(pos)`、`mc.world.getEntities()` | 世界事件建议先加世界渲染/发包事件 |
| 网络包发送 | `mc.player.networkHandler.sendPacket(...)` / `mc.getNetworkHandler()` | 篡改/监听发包需新增 Mixin，见下节 |
| 发客户端消息 | `Chat.info("...")`、`Chat.infoKey("key", args)` | 不要直接 `mc.player.sendMessage` |

## 5. 新增命令

1. 在 `command/commands/` 新建类继承 `Command`，实现 `run(CommandContext ctx)`；
2. 在 `CoreAddon.init` 里 `ctx.registerCommand(new XxxCommand())`；
3. 语言文件补 `dango.command.<id>.desc`、`dango.command.<id>.usage` 及回复用到的键；
4. `CommandManager.dispatch` 会处理未知命令与异常，不需要自己 try/catch。

## 6. 新增 HUD 元素

1. 在 `hud/elements/` 继承 `HudElement`，构造里给唯一 id；
2. 在 `render(ctx, tr)` 中先算文本/尺寸并调用 `setSize(w, h)`，再按 `x()`、`y()` 绘制（参考 `CoordinatesElement`）；
3. 在 `CoreAddon` 注册，语言文件补 `dango.hud.<id>.name`；
4. 位置、开关自动进入配置，不需要自己存盘。

## 7. 新增设置类型

继承 `Setting<T>`，实现 `toJson()` / `fromJson()` / `sanitize()`，GUI 里在 `ClickGuiScreen.renderSettings` 添加对应分支（或先归入默认的只读展示分支）。推荐顺带实现 `displayValue()`。

## 8. 新增事件 / Mixin

以「网络包事件」为例（后续做 Packet 类模块必用）：

1. 在 `event/events/` 新建 `PacketEvent`（方向、包对象、可取消）；
2. 新建 `ClientConnectionMixin` 注入 `ChannelHandlerContext` 的收发方法（参考 Meteor 的 `ClientConnectionMixin`），转发到 `DangoClient.EVENTS.post(...)`；
3. 在 `dango.mixins.json` 的 `client` 数组注册；
4. 同步更新 [Architecture.md](Architecture.md) 的 Mixin 一览表。

排查 Mixin 是否生效：启动日志里搜 `dango.mixins.json`，或设置 JVM 参数 `-Dmixin.debug.export=true`（`build.gradle` 的 `loom { runs { client { vmArg ... } } }`）导出改写后的字节码。

## 9. 可选依赖与联动（Baritone / Litematica / Xaero / Meteor）

Dango 本身不依赖这些模组。需要联动时：

- `build.gradle` 用 `modCompileOnly` 引依赖，且**不要** `include`（不要打进 Dango 的 jar），例如：

```groovy
repositories {
    maven { url = 'https://maven.meteordev.org/releases' }
    maven { url = 'https://api.modrinth.com/maven' }
}
dependencies {
    modCompileOnly "meteordevelopment:meteor-client:0.5.8-SNAPSHOT"      // 只编译期可见
    modCompileOnly files("libs/baritone-meteor-1.21.11.jar")            // 本地 jar 放 libs/
}
```

- 运行期先判断 `FabricLoader.getInstance().isModLoaded("baritone")`（或对应 mod id / 入口点），不满足就跳过联动逻辑并给出提示；
- 第三方 API 变动频繁时，参考 `SlimefunHelper` 的 `stubs` 源码集做法：把需要的第三方类签名写成空壳放在 `src/stubs/java`，`compileOnly sourceSets.stubs.output`，运行期用反射调用，彻底解耦编译期依赖；
- 联动代码集中放在 `dev.dango.compat.<模组名>` 包，不要把第三方类型泄漏到内核 API 与模块的公开签名里；
- 参考现成用法：`yachiyo` 的 `libs/baritone-meteor-1.21.11.jar`（本地 jar + compileOnly）、`SlimefunHelper` 的 `stubs` 与 `modCompileOnly meteordevelopment:meteor-client`。

## 10. 常见问题

| 现象 | 原因与处理 |
| --- | --- |
| `Dependency requires at least JVM runtime version 25` | 用了过新的 Loom。1.21.11 分支固定 `loom_version=1.15.5` 并用 JDK 21 运行 Gradle |
| `Unsupported class file major version` / Mixin `ClassNotFoundException: java.lang.System` | 用更高版本 JDK 编译了面向旧版的字节码。确认 `JAVA_HOME` 指向 JDK 21，`options.release = 21` |
| Gradle 下载发行包很慢 | 换 `distributionUrl` 为镜像，或使用已经缓存好的其他 Gradle 版本 |
| 测试 worker 无法启动 | 项目路径含非 ASCII 字符，移到纯英文路径 |
| Mixin 注入点 `method not found` | 目标方法签名变了。用 `gradlew genSources` 查当前 Yarn 名与完整描述符；`@Inject` 能写完整签名更稳 |
| 改了语言文件不生效 | 语言文件打在 jar 资源里，`runClient` 下需要重新构建资源（`gradlew processResources` 或直接重启 `runClient`）；运行期切换语言用 `.lang` |
| 配置没有生成 | 首次启动不会自动写盘，直到有改动（切换模块、改设置、动 HUD）或正常退出客户端时 `CLIENT_STOPPING` 保存 |
