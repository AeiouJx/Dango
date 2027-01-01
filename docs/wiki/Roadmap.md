# 路线图

按"先能用、再做强、再拆插件"的顺序推进。每完成一项就在本文件勾掉（对外进度只在根 `README.md` 写已上线功能）。

## 阶段 1：框架（已完成，0.1.0）

- [x] Fabric 1.21.11 工程、Loom、Mixin 基础转发（tick / 键盘 / HUD / 聊天收发）
- [x] 事件总线、模块/分类/设置/配置/热键/命令
- [x] 多语言（zh_cn / en_us，运行期切换）
- [x] ClickGUI、HUD 编辑器、`Render2D` + `Theme`
- [x] 插件（Addon）SPI 与内置 `CoreAddon`
- [x] 起步模块：自动疾跑、自动重生；HUD：水印、已启用模块、坐标、延迟

## 阶段 2：补内核能力（做功能模块前的前置）

- [ ] 网络包事件：`PacketSendEvent` / `PacketReceiveEvent`（`ClientConnection` Mixin），限制/丢包/延迟类模块的基础
- [ ] 世界渲染事件：`WorldRenderEvent`（3D 矩形、线框、文字标签工具类）
- [ ] 键位输入工具：`Input` 状态快照（按下/松开、鼠标键），方便按键模拟
- [ ] 交互/物品使用封装：`InventoryUtils`、`ItemUseTask`（按住/松开右键、切手、恢复选中槽位），AutoEat/AutoTool 共用
- [ ] `RotationUtils`（静默旋转/发送朝向），战斗与交互模块共用
- [ ] 配置：配置档案（Profile）、HUD/模块按配置保存、导出/导入
- [ ] ClickGUI 增强：模块搜索、收藏、可拖动窗口、文本输入控件

## 阶段 3：第一批功能模块（通用）

| 模块 | 分类 | 依赖内核能力 | 参考项目 |
| --- | --- | --- | --- |
| AutoEat 自动进食 | Player | 物品使用封装、食物组件 | Meteor `AutoEat`、Yachiyo 自动进食 |
| AutoTool 自动选工具 | Player / World | 方块破坏进度、槽位切换 | Meteor `AutoTool` |
| AutoTotem 自动图腾 | Combat | 背包操作、副手切换 | Meteor `AutoTotem` |
| AutoArmor 自动穿甲 | Combat | 背包操作 | Meteor `AutoArmor` |
| AutoWalk 自动行走 | Movement | 按键状态 | Meteor `AutoWalk` |
| Fullbright 夜视 | Render | 亮度 Mixin 或伽马设置 | Meteor `Fullbright` |
| Nametags / ESP / Tracers | Render | 世界渲染事件 | Meteor、Yachiyo 名称标签 |
| StorageESP / 容器高亮 | Render | 世界渲染、方块实体 | Meteor `StorageEsp` |
| LogoutSpots / 玩家追踪 | Render / Misc | 发包事件、渲染 | Meteor、Yachiyo |
| AutoReconnect 自动重连 | Misc | 网络状态 | SlimefunHelper |
| Chat 增强：防刷屏/关键字高亮 | Misc | 聊天事件 | SlimefunHelper、Meteor |

## 阶段 4：2b2t / 无政府服特色

- [ ] NewChunks（新区块/旧区块判断，配合末地/下界通道找图）
- [ ] StashFinder（箱子/漏斗/实体密集区扫描与记录）
- [ ] 鞘翅辅助：自动起飞、烟花补给、无烟花滑翔（Elytra）
- [ ] Baritone 联动：寻路开关、路径点、自动返回（`compat/baritone`，可选依赖）
- [ ] 延迟/排队工具：AutoQueue、聊天队列、2b2t 排队提示
- [ ] 坐标与路径点管理（Waypoints），Xaero 路径点导入
- [ ] 打印/投影类：优先拆成独立插件（依赖 Litematica）

## 阶段 5：插件化与多版本

- [ ] 把地图画/投影打印/自动补给等大型功能拆成独立插件工程，验证插件 API 稳定性
- [ ] 发布插件模板仓库（`DangoAddonTemplate`，即 `docs/wiki/Plugin-API.md` 的示例）
- [ ] 新 Minecraft 版本分支（26.x）与 CI（`gradlew build` + 自动发布 jar）
- [ ] 插件索引页（本仓库 `docs/references/README.md` 或独立 wiki）

## 优先级建议

1. 先做「阶段 2 的网络包事件 + 物品使用封装」——自动进食、自动工具、自动图腾都靠它；
2. 第一批模块先做 **AutoEat、AutoTool、AutoTotem、AutoWalk** 四个高频刚需，每个都在独立分支开发（见 [Workflow.md](Workflow.md)）、单独跑测试与 `runClient` 验证后再合并；
3. 渲染类模块等世界渲染事件稳定后再批量做；
4. 任何功能只要开始依赖第三方模组（Baritone/Litematica/Xaero），就考虑放到插件里。
