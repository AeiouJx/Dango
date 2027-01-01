# 测试

测试分两层：**JVM 单元测试**（自动执行，进仓库）与 **开发客户端人工验证**（`runClient`，按清单执行并记录结果）。二者都在合并到 `1.21.11` 之前完成，见 [workflow.md](workflow.md)。

## 1. 单元测试（JUnit 5）

位置：`src/test/java/dev/dango/...`（与主代码同包结构）。配置在 `build.gradle`：

- 依赖 `org.junit.jupiter:junit-jupiter:5.11.4` 与 `org.junit.platform:junit-platform-launcher:1.11.4`
- `test { useJUnitPlatform() }`，`testLogging` 输出 PASSED / SKIPPED / FAILED
- `gradlew build` 会先跑 `test`；只跑测试用 `gradlew test`

```bash
export JAVA_HOME="<JDK21_HOME>"    # 指向 JDK 21 安装目录
./gradlew test --console=plain
```

HTML 报告：`build/reports/tests/test/index.html`；失败详情：`build/test-results/test/TEST-*.xml`。

### 当前覆盖

| 测试类 | 覆盖内容 |
| --- | --- |
| `event.EventBusTest` | 订阅后派发、`post` 原样返回事件、监听父类事件（`DangoEvent`）、`Subscription.cancel()` 生效且可重复取消、`hasListeners`、`clear()`、同类型多个监听按序执行 |
| `event.EventsTest` | `TickEvent.pre()/post()` 的 `pre` 标志；`SendMessageEvent` 默认未取消、`cancel()` 后已取消 |
| `setting.SettingsTest` | Bool 开关与 `null` 回落；Int/Double 范围钳制、步长吸附 `setQuantized`、`null`/NaN 回落、`displayValue` 格式、JSON 读写与非法值处理；Enum `cycle()` 回绕、按名解析忽略大小写、未知值不改变当前值；String `null` 回落；`Settings` 重复 id 抛异常、仅真实变化才通知保存、`resetAll`；设置/模块翻译键格式 |
| `resource.BundledResourcesTest` | `zh_cn.json` 与 `en_us.json` 键集合完全一致、值非空 |
| `render.TitleBackdropTest` | 启动界面背景的「健康游戏忠告」标题与四句正文在 `zh_cn` / `en_us` 下均已翻译且非空 |

> 需要 Minecraft 客户端本体（`MinecraftClient`、`DrawContext`、渲染管线等）的行为不放进 JVM 单测，改用第 2 节的 `runClient` 人工验证；但能把纯逻辑抽出来的尽量抽出来测。

## 2. 给新模块补测试

1. **抽出纯逻辑**：把"要不要触发 / 阈值判断 / 候选物品或槽位选择 / 参数计算"等写成不依赖 `MinecraftClient` 的静态方法或小类（入参用基本类型或简单记录），`tick()` 只负责读取游戏状态后调用它。
2. 在 `src/test/java/dev/dango/...` 对应包下新建 `XxxTest`，只测这些纯逻辑 + 设置默认值/边界/JSON 往返。
3. 不启动游戏、不访问网络、不依赖本地文件与当前时间；每个测试自己构造对象，互不共享状态。
4. 运行 `./gradlew test` 全绿后再提交；测试与功能代码在同一个功能分支里。

示例骨架：

```java
class AutoEatLogicTest {
    @Test
    void doesNotEatWhenHungerAboveThreshold() {
        assertFalse(AutoEatLogic.shouldEat(18, 14, false));
    }

    @Test
    void eatsWhenHungerBelowThreshold() {
        assertTrue(AutoEatLogic.shouldEat(10, 14, false));
    }
}
```

## 3. 开发客户端人工验证清单（runClient）

```bash
export JAVA_HOME="<JDK21_HOME>"    # 指向 JDK 21 安装目录
./gradlew runClient --console=plain    # 长任务，后台运行
```

约 40–60 秒后读 `run/logs/latest.log`，逐项确认：

- [ ] 出现 `Dango ready — N addons, M modules, K commands, L HUD elements`，数量与本次改动相符
- [ ] 无 `Addon '...' failed to initialize`、`Module '...' threw in tick(), disabling it`
- [ ] 无 `InvalidInjectionException`、`Mixin apply failed`、`Exception in thread "main"`
- [ ] 新增日志/资源加载正常：例如启动界面应显示纯黑底 + 居中的「健康游戏忠告」文字，且标题、版本号与按钮仍正常绘制在上层
- [ ] 游戏内实际验证：`右 Shift` 打开 ClickGUI 检查模块开关/设置/热键；`.help` / `.modules` / `.lang` 命令输出；`.hud` 编辑器拖拽与开关；新模块按要求触发且关闭后无残留副作用
- [ ] 验证完结束进程：`jps -l` 找到客户端进程后 `taskkill //PID <pid> //F`

> `runClient` 是长任务不会自行退出，且退出码 0 不代表运行正常——一律以日志与 `run/crash-reports/` 为准。

## 4. 合并前要留的证据

合并说明（或 PR 描述）里记录：`./gradlew test build` 的结果（测试数 / 是否全绿）、`runClient` 日志中的关键行、人工验证步骤与结果。模板见 `.github/pull_request_template.md`。
