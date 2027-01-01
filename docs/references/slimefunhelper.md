# SlimefunHelper（粘液助手）

- 来源：SlimefunHelper（公开开源项目）
- 游戏版本：`1.21.11` 为最新开发分支（另有 `1.21.4`、`1.21.1`、旧版 `1.21.8`/`1.20.4` 分支）
- 规模：约 872 个主源码 Java 文件 + 123 个桩类（`src/stubs/java`）
- 构建：Gradle 9.6.1 wrapper、Loom `1.15-SNAPSHOT`、Loader `0.18.4`、Fabric API `0.141.3+1.21.11`、Yarn `1.21.11+build.1`；**映射使用了仓库内自制的 `mapping/yarn-1.21.11+build-special-v5.local-v2.jar`**；Java 源码带 Lombok
- 依赖特点：除 Fabric API 外，`modCompileOnly` 了 Baritone 与 Meteor (`meteordevelopment:meteor-client:0.5.8-SNAPSHOT`)，`compileOnly` 桩类源码集，并 `api` + `include` 了 pinyin、netty-handler-proxy、snakeyaml

## 定位

为粘液科技（Slimefun）服务器与普通生存/无政府生存提供便利的客户端模组：挖掘、聊天、对战、渲染、物品栏、移动、交互、粘液、物品模型、任务等模块，支持 JsMacros 脚本扩展，自带 ClickGui 与配置命令（`!!` 前缀、`.nbt` 配置文件）。

## 结构速览

```
me/matl114/                     主源码
└── hacks/modules/              模块按玩法域划分：ac、chat、combat、extra、interact、inv、mine、models、move、render、slimefun、survival、task
src/stubs/java/                 123 个第三方桩类：jsmacros、viafabricplus、xaero、litematica/malilib、baritone、meteor、bukkit …
src/main/resources/             两个 mixin 配置（slimefunhelper.mixins.json / .hooks.json）、access widener、语言 en_us.json、yml 配置
```

## 值得借鉴

1. **可选第三方模组的"桩类"方案**：把需要的 JsMacros、ViaFabricPlus、Xaero、Litematica、Baritone、Meteor 类型写成编译期空壳放在独立 `stubs` sourceSet，`compileOnly` 参与编译、**不**进运行时，真正的调用通过反射/桥接完成。这样即使玩家没装这些模组也能编译、能运行，且切换版本时只需要更新桩类签名。Dango 的 `docs/wiki/Development.md` 第 9 节已把这一方案列为联动首选之一。
2. **按玩法域而不是按"技术类型"组织模块**：`mine/chat/combat/inv/move/interact/slimefun/task` 等目录名直接对应玩家心智，便于大型项目分工；Dango 的 `Category` 是面向界面展示的，模块目录可以再按领域细分。
3. **命令与配置的玩家友好设计**：`!!openmenu`、`!!config save/load`、`.nbt` 配置的导入导出、Tab 补全；Dango 后续可以加 `.config save/load` 与点击聊天消息执行命令。
4. **双 Mixin 配置拆分**：核心钩子（`required=true`）与可选/低优先级钩子分文件管理，便于排错；Dango 现在只有 5 个 Mixin，等数量上去后可以按模块分文件（例如 `dango.mixins.render.json`）。
5. **语言文件集中管理**：`assets/slimefunhelper/lang/en_us.json` 按模块分组，模块显示名与配置项文案成体系；Dango 的键规则（`dango.module.*`、`dango.setting.*`）可以参照其组织方式批量生成。

## 不建议照搬

- **自制 Yarn 映射 jar**：SlimefunHelper 为了稳定映射把 `mapping/*.jar` 直接提交进仓库。Dango 应使用 Fabric 官方 Yarn（`1.21.11+build.6`），需要改映射时用 Loom 的 `mappings` 配置而不是提交本地 jar。
- **Lombok 与混合风格**：主源码混有大量反编译/补丁代码与 Lombok 注解，阅读与升级成本高；Dango 保持纯 Java、无注解处理器（除 Mixin 外）。
- **直接依赖 Meteor 编译期 API**：`modCompileOnly meteor-client` 会把 SlimefunHelper 与 Meteor 的版本绑死，Dango 的插件模式（只有需要和 Meteor 互操作的插件才依赖它）更解耦。
- **自带 `include` 多个工具库**：pinyin、snakeyaml、netty 代理等使 jar 膨胀，Dango 按需再加。

## 对 Dango 的启示

- `stubs` + 反射的兼容层模式写进 Dango 开发文档作为"可选依赖联动"的推荐做法；
- 模块分类法（玩家视角的领域划分）对规划 Dango 之后的功能模块（`roadmap.md`）很有参考价值；
- 其 `AGENTS.md` 里"写代码任务不主动编译/不主动扩范围"的工作流约定，与 Dango 自己"每个模块单独提交、跑 `build` 验证"的节奏取舍合理即可。
