# 本地开发文档（模板）

> 把本文件复制为 `docs/DEV_LOCAL.md` 后填写。`docs/DEV_LOCAL.md` 已被 `.gitignore` 忽略，**只保存在本机**；不要把本机路径、账号、密码、令牌、服务器地址或真实坐标写进任何受跟踪的文件。
>
> 复制命令：`cp docs/DEV_LOCAL.template.md docs/DEV_LOCAL.md`

## 1. 本机环境

| 项 | 值 |
| --- | --- |
| 仓库路径 | `<REPO_PATH>` |
| JDK 21 路径（`JAVA_HOME`） | `<JDK21_HOME>` |
| 可选 JDK 25 路径（升级新版本 Loom 用） | `<JDK25_HOME>` |
| 游戏实例目录 | `<MINECRAFT_DIR>` |

## 2. 本地常用命令

```bash
export JAVA_HOME="<JDK21_HOME>"
./gradlew test --console=plain
./gradlew build --console=plain
./gradlew runClient --console=plain
```

## 3. 本地参考项目位置（不写入受跟踪文档）

| 项目 | 本地路径 | 备注 |
| --- | --- | --- |
| Meteor Client | `<LOCAL_REF_PATH>` | |
| YachiyoC | `<LOCAL_REF_PATH>` | |
| SlimefunHelper | `<LOCAL_REF_PATH>` | |
| 其他 | `<LOCAL_REF_PATH>` | |

## 4. 本机联调记录

- 工作端口 / 测试服务器：`<本机测试环境，仅本地保存>`
- 备份与临时文件：`<BACKUP_PATH>`
- 待办与实验记录：

## 5. 红线提醒

- 本文件永远不要 `git add -f`，也不要粘贴到 Issue/PR/聊天截图。
- 提交与合并前按 `docs/wiki/Workflow.md` 的隐私红线逐项检查。
