# OpenMio

- 来源：OpenMio（公开开源项目）
- 游戏版本：Minecraft `1.21.1`（Yarn `1.21.1+build.3`、Loader `0.16.12`、Fabric API `0.102.0+1.21.1`）
- 规模：约 1347 个 Java 文件、200+ 模块
- 构建：Gradle 8.8（Loom `1.7.4`）、Java 21（README 特别说明 Gradle 8.8 不支持 Java 23+，Java 26 下 Mixin 会因 ASM 读不了 class 70 报 `ClassNotFoundException: java.lang.System`）
- 来源：从混淆 jar 反混淆、tiny-remapper 重映射到 Yarn、Vineflower/CFR 反编译后修补得到的重建工程

## 定位

Mio Client（1.21.1）的重建版本，带有一个原始混淆加载器 `libs/mio-loader.jar` 作为运行时依赖，用于保留原客户端的加密字符串、`nick.Hash/Ints` 工具与 `nick.Loader` 启动流程。

## 结构速览

```
src/main/java/
├── me/mioclient/      重建的模块与核心（internal、module 200+、mixin、clickgui、deobf 兼容层）
├── nick/              原加载器的桥接（Loader、Settings、SettingNames 等，配合加密字符串）
├── baritone/、com/jagrosh/、dev/tr7zw/、me/jellysquid/、net/caffeinemc/ …  为反编译通过而保留的第三方源码
libs/mio-loader.jar    原始混淆加载器（compileOnly + 运行时放 run/mods）
```

README 自述：模块注册 200 个、36 个命令、ClickGUI 基本可用；部分模块依赖 `nick.Settings` 的反射初始化，需要用 `Unsafe` 填充；设置项名称来自明文字符串克隆 `MioSettingNames`。

## 值得借鉴

- 几乎没有可直接复用的工程实践，仅作为**功能清单**（200+ 模块的分类与命名）与"反编译重建工程是什么样"的反面案例。
- README 里关于 Java 版本与 Mixin/ASM 兼容性的提示有参考价值：**工具链的 JDK 版本必须与依赖链匹配**，过高版本会导致 Mixin 运行期失败（Dango 固定 JDK 21 + Loom 1.15.5 的部分原因）。

## 不建议照搬

- **把加密加载器作为运行时依赖**：`mio-loader.jar` 提供加密字符串与反射初始化，源码可读性差、无法脱离原 jar 演进、加载顺序脆弱。Dango 的全部模块/设置/命令都由自己的源码直接注册，不依赖任何外部加载器。
- **多份第三方源码混进主源码树**：`baritone/`、`net/caffeinemc/`、`dev/tr7zw/` 等为了对齐反编译结果而保留，严重干扰检索与升级。Dango 若要兼容这些库，走 `stubs` 或 `modCompileOnly`。
- **`Unsafe` 绕过构造流程**：Dango 的模块构造函数只做设置注册，不需要反射填充字段。
- **老旧的 Loom 1.7.4 / Gradle 8.8**：与 1.21.11 的 Loom 1.15.5 / Gradle 9.x 已经差了两代，没有参考价值。

## 对 Dango 的启示

- 坚持"源码即真相"：模块状态、设置、配置全部由 Dango 自己管理，配置是明文 JSON；
- 第三方依赖隔离（stubs / compileOnly），不要把别人的源码复制进主源码树；
- 依赖工具链版本要与 JDK 匹配（写入 `docs/wiki/Development.md` 的常见问题）。
