## 改动说明

- 

## 检查清单

- [ ] 分支从 `1.21.11` 切出（`feat/` / `fix/` / `test/` / `docs/`），一个分支只做一件事
- [ ] `./gradlew test build --console=plain` 通过（JUnit 全部通过）
- [ ] 已启动 `runClient` 验证：`run/logs/latest.log` 出现 `Dango ready`，无 `Addon '...' failed` / `Module '...' threw` / `InvalidInjectionException`
- [ ] 新增或修改的 Mixin 已用 `javap-target.sh` 核对目标签名，并登记到 `dango.mixins.json`
- [ ] 面向玩家的文本已同时补齐 `zh_cn` 与 `en_us`（键一致，`BundledResourcesTest` 通过）
- [ ] 模块 / HUD / 命令 id 全小写且全局唯一，已注册到 `CoreAddon`（或插件入口）
- [ ] 可测的纯逻辑已补单元测试；无法自动测试的部分在下方写明手动验证步骤
- [ ] `docs/` / `docs/wiki/Roadmap.md` 如有变化已同步
- [ ] 隐私检查通过：没有本机绝对路径/用户名/邮箱/账号密码/会话文件/私有地址/坐标；个人环境信息只写在被忽略的 `docs/DEV_LOCAL.md`
- [ ] 提交信息符合 Conventional Commits（`<type>(<scope>): <中文简述>`）

## 验证记录

（粘贴 `./gradlew test build` 结果摘要、`runClient` 日志关键行、游戏内操作步骤与结果）
