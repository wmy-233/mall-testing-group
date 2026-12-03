# 03 AI 辅助测试（杨思彤）

负责工具：**Diffblue Cover**（AI 自动生成 JUnit 单元测试）

## 放什么
- Diffblue 安装/配置截图或录屏
- 对 `PmsBrandServiceImpl` 的 AI 生成结果
- 生成的测试运行结果、覆盖率
- **人工 vs AI 对比表**与结论
- 踩坑记录（版本兼容、社区版额度、静态方法等）

## 测试代码位置
Diffblue 生成的测试放到 `com.macro.mall.service.impl.ai` 包，避免与闵娟的 `PmsBrandServiceImplManualTest` 同名。

- 本次文件：`mall-admin/src/test/java/com/macro/mall/service/impl/ai/PmsBrandServiceImplDiffblueTest.java`

## 本次实测记录

| 项目 | 值 |
|---|---|
| IDE | IntelliJ IDEA Ultimate 2025.2.4 |
| 插件 | Diffblue Cover 社区版 `2026.02.02-2025.2` |
| 运行环境 | JDK 17 + Maven 3.9.14 + Spring Boot 3.5.14 |
| 被测类 | `com.macro.mall.service.impl.PmsBrandServiceImpl`（9 个方法） |
| 生成结果 | **19 个测试用例，全部通过** |
| 执行耗时 | 约 4.9s（修复后代码；修复前约 2.4s） |
| 额度消耗 | Community Edition 25 个方法额度，本次约用 11 个 |
| 覆盖率（AI，修复后代码） | **行 100%（42/42）、指令 100%（191/191）、方法 100%（10/10）、分支 83.3%（10/12）**（JaCoCo） |

运行命令（根目录）：

```bash
mvn -pl mall-admin -am test -DskipTests=false -Dtest=PmsBrandServiceImplDiffblueTest -Dsurefire.failIfNoSpecifiedTests=false
```

## 截图与证据清单（均在 `testing/03-ai/`）

| 文件 | 内容 |
|---|---|
| `03-ai-install.png` | Diffblue Cover 激活页，选择免费社区版 |
| `03-ai-generate.png` | 整类生成结果：`19 Tests for review`（`0 Pending methods`） |
| `03-ai-crash.png` | 点 `Review now` 触发的 `IllegalAccessError` 崩溃 |
| `03-ai-coverage.png` | JaCoCo 覆盖率报告（修复后代码）：行/指令 100%，分支 10/12=83%（`createBrand`、`updateBrand` 各漏 1 条 `name` 为空的支） |
| `03-ai-test-run.log` | Maven 运行日志：`Tests run: 19, Failures: 0, Errors: 0` |

共享截图目录另有编号副本：`../screenshots/10-ai-install.png`（安装）、`11-ai-generate.png`（生成 19 个）、`12-ai-crash.png`（崩溃）、`13-ai-coverage.png`（覆盖率）。

覆盖率 HTML 原报告（随 `target` 生成，不入库）：
`mall-admin/target/site/jacoco/com.macro.mall.service.impl/PmsBrandServiceImpl.html`

## 对比维度

> 数据来源：人工列取自闵娟的 `testing/02-junit/handoff-to-ai.md`；覆盖率统一只统计 `PmsBrandServiceImpl` 单个目标类（不比较全模块），且均在**闵娟修复 NPE 之后的同一份代码**上测得。

| 维度 | 人工（闵娟） | AI（Diffblue） |
|---|---|---|
| 用例数量 | **14**（全部通过） | **19**（全部通过） |
| 行/分支覆盖率（同一修复后代码） | 行 **100%**（42/42）、分支 **100%**（12/12） | 行 **100%**（42/42）、分支 **83.3%**（10/12） |
| 是否发现 NPE 缺陷 | **是**（`createBrand`/`updateBrand`，`name=null` 触发 NPE，红→绿） | **否**：用例都把 `name` 设为 `"Name"`，未覆盖 `name=null` |
| 可读性 | **4.3/5**：`@DisplayName` 完整、Given/When/Then 统一；11 个 `ArgumentCaptor` 样板略重复 | 命名规范、注释完整，但样板代码多、无业务语义 |
| 维护成本 | 纯 Mockito、无 Spring 容器，**18.4 行/用例**，评级 4/5 | 约 **32.8 行/用例**（623/19），Spring 容器测试，业务改动后需重新生成 |
| 生成/编写耗时 | 编写约 **3–5 分钟**，执行 **3.87s** | 整类生成约 **几十秒**，执行 **4.9s** |
| 需人工修正量 | 无需返工（NPE 修复属生产代码改动） | 本次 19 个全绿，仅调包名/import 放入 `.ai` 包 |

## 关键发现（可直接写进结论）

- **修复前：AI 在原始代码上达到 100% 行/分支覆盖（8/8），仍没发现 NPE**：这是"覆盖率 ≠ 缺陷发现能力"最直接的证据。
- **修复后（同一份代码较量）：人工分支覆盖 12/12=100%，AI 只有 10/12=83%**——漏掉的 2 条正是 `name` 为空（NPE）的分支。
- Diffblue 生成的 `createBrand` / `updateBrand` 用例中，`pmsBrandParam.setName("Name")` 恒非空，因此**没有触发** `name.substring(0,1)` 的空指针。
- 它覆盖了 `firstLetter` 为空 / 非空的**分支**，但**漏掉了业务边界**（`name=null`）——即"覆盖率不等于缺陷发现能力"。
- 生成的测试是轻量 Spring 测试（`@ContextConfiguration(classes = {PmsBrandServiceImpl.class})` + `@MockitoBean`），**无需 MySQL/Redis 即可运行**。

## 踩坑记录

1. **`Review now` 崩溃（IllegalAccessError）**
   - 报错：`googlejavaformat ... cannot access com.sun.tools.javac.util ... because module jdk.compiler does not export ...`
   - 原因：Diffblue 内置的 `google-java-format` 需要访问 JDK 编译器内部包，新版 IntelliJ 运行时默认不导出。
   - 解决：在 `idea64.exe.vmoptions` 追加
     `--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED` 等若干 `--add-exports` / `--add-opens`，重启 IDE。
2. **重启 IDE 会丢失未保存的待审用例**：生成后要**立即 `Review now` 并 Accept**，否则待审缓存清空、需要重新生成。
3. **社区版额度 25 个方法**：`Usage: x / 25 methods tested` 是**方法数**不是用例数；**不要对整个项目跑**，只测目标类。
4. **社区版也能生成 Spring 测试**，本次未因缺数据库而失败。
5. **静态方法 `PageHelper.startPage`**：本次 `listBrand` 相关用例在 mock mapper 下正常通过，未出现失败（如后续版本报错，记入对比素材）。

## 结论方向
- AI 适合快速打底、补覆盖率。
- 人工适合业务边界、精准断言、发现真实缺陷。
