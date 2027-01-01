# 参考项目索引

本目录记录开发 Dango 时参考的客户端、客户端插件（附加模组）与依赖/联动项目。每个项目一篇分析，重点写**能直接借鉴什么、哪些不要照搬、对 Dango 的具体影响**。

> 这里只记录公开的项目名称、版本与结论，**不记录本机绝对路径、账号信息或参考仓库的私有内容**。

## 已登记

### 客户端参考

| 项目 | 版本/分支 | 定位 | 文档 |
| --- | --- | --- | --- |
| Meteor Client | 1.21.11（另有 master 等分支） | 最成熟的 Fabric 实用客户端，架构与插件模式的标杆 | [meteor-client.md](meteor-client.md) |
| YachiyoC | 1.21.11 | 同为 1.21.11 的活跃客户端，UI/渲染/混入写法最贴近当前版本 | [yachiyo.md](yachiyo.md) |
| SlimefunHelper | 1.21.11 | 面向粘液科技与无规则生存的客户端模组，兼容层/桩类写法值得学习 | [slimefunhelper.md](slimefunhelper.md) |
| OpenHachimi | 1.21.1 | Hachimi V2 的反编译重建（176 模块），作为功能清单与 Mixin/AW 写法参考 | [openhachimi.md](openhachimi.md) |
| OpenMio | 1.21.1 | Mio 客户端的反编译重建（200+ 模块），主要作为功能清单参考 | [openmio.md](openmio.md) |

### 客户端插件 / 依赖 / 联动项目

| 项目 | 说明 |
| --- | --- |
| RustClientCore、RustElytraClient | 1.21.11 的小型自研客户端/鞘翅客户端，可看精简客户端写法 |
| LPCTools | 面向 MC 26.3 的客户端模组，可提前了解新版本工具链（Loom 1.18+ / JDK 25） |
| StashMoverPlugin | 物资搬运/整理类客户端工具，1.21.4 分支 |
| Baritone（meteor 版） | `baritone-meteor-1.21.11.jar` 形态的寻路联动依赖 |
| ViaFabricPlus | 跨版本协议兼容，2b2t 常有旧版本客户端需求 |
| Litematica / MaLiLib、Xaero 系列 | 投影打印、路径点联动 |
| Meteor 附加模组 | meteor-rejects、trouser-streak、villager-roller、litematica-printer、catppuccin-addon 等，插件形态与生态参考，解包可看入口点写法 |

更详细的分组说明与登记模板见 [ecosystem.md](ecosystem.md)。

## 如何新增一个参考项目

1. 在本目录新建 `<项目名>.md`，按下面模板填写（不要在文件里写本机绝对路径、账号、密码、会话文件或私有服务器信息）；
2. 在 `ecosystem.md` 的登记表里加一行（项目名、版本/工具链、类型、用途）；
3. 如果它属于「客户端插件」或「依赖/联动项目」，写明它和 Dango 的关系（移植来源 / 联动对象 / 插件模板）。

### 分析模板

```markdown
# <项目名>

- 来源：<公开仓库地址或项目名；不写本机路径>
- 游戏版本 / 分支：...
- 规模：N 个 Java 文件，N 个模块
- 构建：Gradle x / Loom y / JDK z

## 定位
## 结构速览
## 值得借鉴
## 不建议照搬
## 对 Dango 的启示
```
