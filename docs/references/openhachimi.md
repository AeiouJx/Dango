# OpenHachimi

- 来源：OpenHachimi（公开开源项目）
- 游戏版本：Minecraft `1.21.1`（Yarn `1.21.1+build.3`、Loader `0.19.2`、Fabric API `0.116.17+1.21.1`）
- 规模：约 1066 个 Java 文件、176 个模块
- 构建：Gradle（Loom `1.16.3`）、Java 21（JDK 25 构建通过）、MixinExtras `0.4.1`（compileOnly + annotationProcessor）、access widener、JUnit 5 测试
- 来源：由 `Hachimi-V2-crack.jar` 反混淆 + 反编译重建（README 明确说明类名/字段名多为推断），并非原始仓库

## 定位

对 Hachimi V2 客户端（1.21.1）的源码重建，用于研究一个 176 模块客户端如何组织模块、Mixin 与资源，并在开发环境中验证全部模块能加载/切换。

## 结构速览

```
src/main/java/pw/hachimi/…     客户端核心、模块、Mixin
src/main/resources/
├── fabric.mod.json
├── hachimi.accesswidener      access widener（已使用）
├── mixins.hachimiclient.json
└── assets/…                   图标、语言、纹理资源
src/stubs/java/baritone/…      Baritone 桩类（compileOnly sourceSet 模式）
docs/logo.png、title.png       仓库内几乎只有图片
```

构建脚本里值得注意的细节：`options.release = 21`、`-Xmaxerrs 100000`（反编译代码大量报错时一次性看全）、`test` 使用 JUnit Platform、`stubs` sourceSet 通过 `compileOnly sourceSets.stubs.output` 接入。

## 值得借鉴

1. **Access Widener 的实操**：`hachimi.accesswidener` + `loom { accessWidenerPath = ... }`，是访问私有成员的首选方式，Dango 已按同样方式配置空文件备用。
2. **MixinExtras 接入方式**：`compileOnly` + `annotationProcessor io.github.llamalad7:mixinextras-common`（不打包进 jar；Fabric Loader 0.18 / 新版已内置 MixinExtras 运行时）。Dango 若需要 `@ModifyExpressionValue`、`@Local` 等高级注入，照这个写法加依赖即可。
3. **`stubs` sourceSet + `compileOnly`**：与 SlimefunHelper 同款的第三方桩类隔离方案，再次印证这是社区常用做法。
4. **大规模反编译工程的编译配置**：`-Xmaxerrs`、`JAVAC_ALL_ERRORS`、`printClasspath` 等辅助任务，用于批量修复反编译源码。

## 不建议照搬

- **反编译重建的代码风格**：类名、方法名、控制流都不保证与原版一致，很多地方是"能跑"级别，不适合作为架构范本；学习思路即可，不要复制代码。
- **176 个模块平铺**：缺少清晰的插件边界，所有功能都在一个 jar 里，与 Dango"内核 + 插件"的方向相反。
- **用 crack 版本作为来源**：版权与合规风险，Dango 只作研究参考，不引入其源码或资源。

## 对 Dango 的启示

- 已采纳：AW 配置方式、MixinExtras 依赖写法（写入 `development.md` 指引）、stubs 兼容层模式；
- 模块数量不是目标，按需实现并保持每个模块可独立开关、独立测试；从它那里只借"功能清单"（哪些功能在 1.21.1 社区客户端里常见），不复用实现。
