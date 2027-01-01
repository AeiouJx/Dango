# 版本矩阵与升级移植

## 1. 当前版本矩阵（1.21.11 分支）

| 项 | 值 | 来源/备注 |
| --- | --- | --- |
| Minecraft | `1.21.11` | — |
| 映射 | Yarn `1.21.11+build.6` | Fabric Meta 当前稳定 build；`build.3` 也验证过可用 |
| Fabric Loader | `0.18.4` | `fabric.mod.json` 要求 `>=0.18.0`；Meta 上当时最新为 `0.20.1`，可按需升级 |
| Fabric API | `0.141.7+1.21.11` | 仅用到生命周期事件，实际只依赖 `fabric-api-base` 也能跑 |
| Loom | `1.15.5` | 与 Yachiyo 1.21.11 工程一致，可在 JDK 21 上运行 |
| Gradle | `9.9.4`（wrapper） | 由 wrapper 指定，首次使用自动下载 |
| Java | 21（`options.release = 21`） | 1.21.11 运行要求 Java 21 |
| Mixin 兼容级别 | `JAVA_21` | `dango.mixins.json` |

> 实测记录（2026-01-01）：**Loom 1.20.2 要求 Gradle 运行在 JVM 25 上**（报错 `Dependency requires at least JVM runtime version 25`）。因此 1.21.11 分支固定在 Loom 1.15.5 + JDK 21；如果愿意让 Gradle 使用 JDK 25，也可以升级 Loom（此时需要在 `gradle.properties` 里设置 `org.gradle.java.home` 指向 JDK 25，并确认编译目标仍是 21）。
>
> 版本号查询入口：<https://fabricmc.net/develop>（页面给出的 Minecraft / Yarn / Loader / Loom / Fabric API 组合，与 `meta.fabricmc.net` 的 JSON 接口一致）。

## 2. 新游戏版本分支流程（例如 26.x）

Ready 之后，当要为最新 Minecraft 版本开分支时：

```bash
# 在 Dango 仓库
git switch 1.21.11            # 以当前可用的分支为蓝本
git switch -c 26.x            # 新版本分支命名用 MC 版本号（如 26.4.1 可写 26.4.1 或 26.x 主线）
# 修改版本与适配代码，验证通过后提交
```

- 架构文档（`docs/wiki/Architecture.md`、`plugin-api.md` 等）若只涉及某个分支，可在该分支内更新；
- 跨版本通用的文档改进请另开提交到 `main`，再在版本分支合并；
- 插件要各自发布对应新版本的构建（`depends.dango` 与 `minecraft` 版本范围都要更新）。

## 3. 移植清单（按顺序）

1. **工具链**
   - 查 `fabricmc.net/develop` 获取该版本的 Yarn / Loader / Fabric API / 推荐 Loom。
   - 新版 Minecraft（如 26.x 系列）要求 **Java 25**：`build.gradle` 的 `options.release`、`sourceCompatibility/targetCompatibility`、`docs` 版本表同步改 25；`fabric.mod.json` 的 `java` 依赖改为 `>=25`；`dango.mixins.json` 改 `JAVA_25`。
   - 若新版本需要新版 Loom（1.18+），Gradle 本身要跑在 JDK 25 上：设置 `org.gradle.java.home`（或先 `export JAVA_HOME=<JDK25_HOME>` 再运行 wrapper），需另外安装 JDK 25。
2. **gradle.properties**：`minecraft_version`、`yarn_mappings`、`loader_version`、`fabric_version`、`loom_version`、`mod_version`（可加后缀或保持 0.x）。
3. **fabric.mod.json**：`depends.minecraft` 改为新版本范围（如 `~26.4` 或 `26.4.1`），Java 版本同步。
4. **编译并逐个修正 API 变化**：`gradlew build` 的报错就是清单。常见重灾区：
   - `mixin/` 的目标方法签名（`tick`、`InGameHud.render`、`ChatHud.addMessage`、`Keyboard.onKey`、`sendChatMessage`）；
   - 物品/背包/组件相关 API（`DataComponentTypes`、`PlayerInventory`、`FoodComponent`）；
   - 渲染管线与界面（`DrawContext`、`Screen` 输入回调 `Click`/`KeyInput`、`RenderPipelines`、`GuiRenderer`）；
   - 网络包类名与字段（`ClientPlayNetworkHandler` 的方法、`Packet` 体系）。
5. **界面回归**：`runClient` 进游戏后检查 ClickGUI 三栏布局、滑块拖拽、按键绑定、HUD 拖动与开关、`.help/.toggle/.modules/.lang/.hud` 全部命令、中英文切换。
6. **Mixin 回归**：确认日志中 `dango.mixins.json` 全部应用成功、无 `method not found`；可按需加 `-Dmixin.debug.export=true`。
7. **更新文档**：本文件版本矩阵、`README.md` 的 Minecraft 版本说明（只改版本号，保持对外展示简洁）、`architecture.md` 中受影响的 Mixin/事件名、插件的 `depends` 示例。
8. **提交**：`chore: 适配 Minecraft <版本>`，在提交说明中列出改动过的 API 与已知问题。

## 4. 从 1.21.11 到 26.x 的已知差异预判

以下为同类工程在同期的观察记录（供参考）：

- 最新游戏版本已采用 `26.x` 命名（Fabric Meta 上稳定版本示例 `26.4.1`），对应的 Yarn 映射、Loom、Java 要求与 1.21.x 不同代，不能只改版本号了事；
- `LPCTools`（`minecraft_version=26.3`）与 `RustClientCore` / `yachiyo`（1.21.11）可以分别作为两代 API 的对照样本；
- 26.x 的渲染与输入体系延续 1.21.6+ 的 `GuiRenderer` / `Click` / `KeyInput`，内核中已按这一代 API 编写，迁移成本主要在 Mixin 目标与物品/网络 API。

## 5. 版本号查询与映射查找

- Fabric 版本组合：<https://fabricmc.net/develop> 或 `https://meta.fabricmc.net/v2/versions/loader/<mc>`、`/v2/versions/yarn/<mc>`；
- 查看 1.21.11 的 Yarn 名称：`gradlew genSources` 后在 IDE 里搜索类/方法，或在 `.gradle/loom-cache` 与 `~/.gradle/caches/fabric-loom/1.21.11` 中找映射（`mappings.tiny`）；
- 也可以对照参考项目里同版本的源码写法（见 `docs/references/`）。
