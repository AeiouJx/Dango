# 开发流程：分支 → 测试 → 审核 → 合并

> 对外展示只由根目录 `README.md` 负责；本文件与 `docs/` 其余内容是内部开发资料。提交信息格式、推送与 Release 见 `git-project-workflow` 技能（提交规范摘要见 [Development.md](Development.md)）。

## 1. 分支模型

`main` 与 `1.21.11` 是**主线分支**，任何时候都必须保持可构建、内容干净、无隐私信息；具体开发一律从 `1.21.11` 新开分支进行，不直接往主线提交未验证的代码或改动。

| 分支 | 用途 |
| --- | --- |
| `main` | 对外 README、内部 `docs/`、通用配置文件（`.gitignore` 等）；不放某一游戏版本的源码 |
| `1.21.11` | Minecraft 1.21.11 的完整实现（**主线分支**，功能分支测试、审核后合并到这里） |
| `feat/<功能>` | 新功能模块，从 `1.21.11` 切出 |
| `fix/<问题>` | 缺陷修复，从 `1.21.11` 切出 |
| `test/<主题>` | 测试集补充，从 `1.21.11` 切出 |
| `chore/<主题>` | 构建、清理、工具链等维护，从 `1.21.11` 切出 |
| `docs/<主题>` | 文档整理；文档最终要落到 `main`，并 `cherry-pick` 同步到 `1.21.11` |
| 以后的新版本分支（如 `26.x`） | 从 `main` 拉出，按 [Version-Upgrade.md](Version-Upgrade.md) 适配 |

- 分支名小写、短横线连接；一个分支只做一件事。
- 不直接往 `1.21.11` 推未验证的改动；不重写已共享分支的历史。
- 日常开发流程：`git switch 1.21.11 && git switch -c feat/<功能>` → 开发/测试 → 提交 → 审核 → `git merge --no-ff` 回 `1.21.11` → 删除功能分支。

## 2. 新功能模块标准流程

以新增模块 `auto-eat` 为例：

1. **切分支**（从最新 `1.21.11` 切出）：

   ```bash
   git switch 1.21.11
   git switch -c feat/auto-eat
   ```

2. **写代码**：按 [Development.md](Development.md) 新增模块类、设置、注册到 `CoreAddon`；需要新 Mixin 时用 `javap-target.sh` 先核对目标签名并登记到 `dango.mixins.json`。

3. **补文案**：`zh_cn.json` 与 `en_us.json` 同时加键，键规则见 [i18n.md](I18n.md)。

4. **补测试**：可脱离游戏运行的核心逻辑（状态判断、阈值计算、数据解析等）抽成纯方法并写 JUnit 测试（见 [Testing.md](Testing.md)）。`./gradlew test` 由 `BundledResourcesTest` 同时校验两份语言键一致、标题贴图资源可读。

5. **本地自测**：

   ```bash
   export JAVA_HOME="<JDK21_HOME>"    # 指向 JDK 21 安装目录
   ./gradlew test build --console=plain
   ```

   再后台跑 `./gradlew runClient`，看 `run/logs/latest.log`：出现 `Dango ready — ...`，无 `Addon '...' failed`、`Module '...' threw`、`InvalidInjectionException`；并在游戏里实际验证新功能（步骤记录到合并说明/PR 描述）。

6. **提交**：在功能分支按 [Development.md](Development.md) 的提交规范提交，一个提交一个主题，例如 `feat: 新增自动进食模块`。

7. **审核**（合并前自查或让其他人复核，清单见第 4 节）；有问题在功能分支继续提交直到通过。

8. **合并到 `1.21.11`**：保留分支合并记录，合并后删除功能分支：

   ```bash
   git switch 1.21.11
   git merge --no-ff feat/auto-eat -m "merge: 合并自动进食分支 feat/auto-eat 到 1.21.11"
   git branch -d feat/auto-eat
   ```

9. 合并后在 `1.21.11` 上再跑一次 `./gradlew test build` 确认合并结果可用；然后视情况更新 `docs/wiki/Roadmap.md`（文档改动走 `main` + cherry-pick，见下）。

> 修复类（`fix/...`）、测试类（`test/...`）分支流程相同，只是 type 与分支前缀对应为 `fix/`、`test/`。

## 3. 文档与代码的分支分工

- 功能代码、语言文件、插件文档等随功能分支合并进 `1.21.11`。
- 跨版本通用的文档（本文件、README、`docs/` 架构与规划类）在 `main` 上提交，随后同步到 `1.21.11`：

  ```bash
  git switch main
  # 修改并提交 README、docs 等
  git switch 1.21.11
  git cherry-pick <main 上的提交 sha>
  ```

- 新开 Minecraft 版本分支时从 `main` 切出，再合入上一个版本分支的代码（或按 [Version-Upgrade.md](Version-Upgrade.md) 移植）。

## 4. 审核清单（合并前逐项确认）

- [ ] 分支从 `1.21.11` 切出，只做一件事，提交信息符合 `<type>(<scope>): <中文简述>`
- [ ] 模块 / HUD / 命令 id 全小写且全局唯一；已注册到 `CoreAddon`（或插件入口）
- [ ] 面向玩家的文本全部走 `Lang` / `Chat`，`zh_cn` 与 `en_us` 键同时补齐且非空
- [ ] `./gradlew test build --console=plain` 通过（所有 JUnit 测试 PASSED）
- [ ] 已跑 `runClient`：日志无 `Addon '...' failed` / `Module '...' threw` / `InvalidInjectionException`，并人工确认新功能表现
- [ ] 新增或修改 Mixin：目标签名已用 `javap-target.sh` 核对，已登记到 `dango.mixins.json`
- [ ] 新增纯逻辑有对应单元测试；没有测试的 UI/游戏交互在合并说明里写明手动验证步骤
- [ ] 配置读写走 `ConfigManager`，没有在模块里自行读写文件；`tick()` 开头判空
- [ ] 涉及资源文件时确认随 jar 打包（`src/main/resources/...`）且资源测试通过
- [ ] 文档 / `docs/wiki/Roadmap.md` 如有变化已同步
- [ ] **隐私检查通过**：改动中没有本机绝对路径、用户名、邮箱、账号/密码/令牌/会话文件、私有服务器地址或坐标、截图 EXIF/状态栏等个人信息

此外 `.github/pull_request_template.md` 提供了同样的勾选模板，通过 PR 合并时自动带出。

## 5. 主线清洁与隐私红线

`main` 与 `1.21.11` 会对外公开，合并前必须逐项确认**不要出现**：

| 类别 | 禁止内容 | 正确做法 |
| --- | --- | --- |
| 本机环境 | `C:\Users\...`、`C:\Dev\...`、`/c/...`、`C:\Program Files\...` 等绝对路径，机器名、"本机已缓存/本机已有"等环境描述 | 用 `<JDK21_HOME>`、`<仓库目录>` 等占位符；只写通用环境要求 |
| 账号凭据 | 游戏账号、正版/离线登录信息、`session`/`launcher_accounts.json`、`authlib` 令牌、邮箱、密码、API key | 这些文件只留在启动器目录或 `run/`（已被 `.gitignore` 忽略），永不入库；文档中只写"账号体系"等概念 |
| 游戏内隐私 | 真实坐标、基地/藏宝位置、私服地址、聊天记录、玩家名单、截图中的服务器 UI | 截图先裁剪/打码并去掉 EXIF 与状态栏；示例数据用虚构值 |
| 开发环境 | `run/` 日志、崩溃报告、本地配置 `config/dango/config.json`、IDE 目录、参考项目的本地路径 | 全部由 `.gitignore` 忽略；参考文档只写项目名与公开版本信息 |

- 提交前 `git diff --cached` 自查，并确认 `git status --ignored` 中的 `run/`、`build/`、`.gradle/` 没有被 `git add -f` 带入。
- 个人本机信息（JDK 路径、参考项目本地位置、临时待办等）只写入已被忽略的 `docs/DEV_LOCAL.md`（模板 `docs/DEV_LOCAL.template.md`），不要写进受跟踪的 `docs/*.md`；项目级说明（命令、结构、流程等）仍直接提交到 `docs/`。
- 如果误提交了隐私内容：先在分支修正，合并前用 `git filter-repo`/重写历史清除对应 blob 并 `git gc --prune=now`；已经推送过的仓库则立即轮换相关凭据。
- 文档与测试里的示例（坐标、物品名、玩家名）一律使用虚构值。

## 6. 发布

版本号（`gradle.properties` 的 `mod_version`）、CHANGELOG、annotated tag `v<version>`、`gh release create` 与推送流程按 `git-project-workflow` 技能执行；发布内容从对外 `README.md` 与 CHANGELOG 生成，不引用内部 `docs/` 细节。
