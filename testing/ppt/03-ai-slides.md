# C 部分 PPT 内容：AI 辅助测试（Diffblue Cover）

> 负责人：杨思彤　分支：`feat/sitong-ai-diffblue`
> 说明：本文件是 PPT 分页草稿，最终由伍梦圆汇总进总 PPT；截图按 `03-ai-xxx.png` 命名放 `testing/03-ai/`。
> 统一靶子：`PmsBrandServiceImpl`（9 个方法）；AI 测试位置：`com.macro.mall.service.impl.ai`。

---

## 第 1 页 · 标题

**AI 辅助单元测试：Diffblue Cover 实战**

- 演示项目：mall 电商系统（后台管理模块）
- 测试对象：商品品牌管理 `PmsBrandServiceImpl`
- 对比对象：闵娟手写 JUnit 测试（人工） vs Diffblue 自动生成（AI）

> 讲稿：这一部分讲"AI 能不能替代人写单元测试"，用同一个类做公平对比。

---

## 第 2 页 · 工具是什么

**Diffblue Cover** —— 自动为 Java 代码生成 JUnit 单元测试的 AI 工具

- 形态：IntelliJ 插件 / CLI
- 能力：分析字节码 → 自动生成可运行的测试用例
- 本次版本：社区版 `2026.02.02-2025.2`（IntelliJ IDEA 2025.2.4）

> 讲稿：它不是"帮你补几行"，而是直接输出一整个测试类。

---

## 第 3 页 · 我们的做法

- 环境：JDK 17 + Maven 3.9.14 + Spring Boot 3.5.14
- 步骤：打开 `PmsBrandServiceImpl` → 右键 `Write Tests` → 审阅 → 保存
- 生成位置：`com.macro.mall.service.impl.ai`（避免与人工测试冲突）
- 不修改 `pom.xml`（按团队约定，pom 只由闵娟改）

> 插入截图：`03-ai-install.png`（安装/激活）、`03-ai-generate.png`（19 Tests for review）

---

## 第 4 页 · 实测结果

| 指标 | 结果 |
|---|---|
| 生成用例数 | **19 个** |
| 覆盖方法 | 9 个（整类） |
| 运行结果 | **19 passed / 0 failed / 0 error** |
| 执行耗时 | 约 4.9s（修复后代码） |
| 覆盖率 | **行 100% / 指令 100% / 方法 100%，分支 83.3%（10/12）**（JaCoCo，修复后代码） |
| 是否需数据库 | 否（`@MockitoBean` 替换 mapper） |
| 额度消耗 | 社区版 25 方法额度，本次约 11 |

> 证据：`03-ai-test-run.log`（19 全绿）、`03-ai-coverage.png`（覆盖率报告）

---

## 第 5 页 · 人工 vs AI 对比

| 维度 | 人工（闵娟） | AI（Diffblue） |
|---|---|---|
| 用例数量 | **14**（全过） | **19**（全过） |
| 行/分支覆盖率（同一修复后代码） | 行 **100%**（42/42）、分支 **100%**（12/12） | 行 **100%**（42/42）、分支 **83.3%**（10/12） |
| 发现 NPE 缺陷 | **是**（红→绿） | **否** |
| 可读性 | **4.3/5**，`@DisplayName` 完整 | 命名规范但样板多、无业务语义 |
| 维护成本 | 纯 Mockito，**18.4 行/用例** | Spring 容器测试，约 **32.8 行/用例** |
| 生成/编写耗时 | 编写 **3–5 分钟**，执行 **3.87s** | 生成 **几十秒**，执行 **4.9s** |
| 需人工修正量 | 无需返工 | 0（19 全绿），仅调包名/import |

> 讲稿：数据取自闵娟的 `handoff-to-ai.md`，覆盖率统一按 `PmsBrandServiceImpl` 单个类统计。

---

## 第 6 页 · 关键发现

**AI 覆盖了分支，但漏了业务边界**

- `createBrand` / `updateBrand` 里，`firstLetter` 为空时取 `name` 首字母
- 若 `name = null` → `name.substring(0,1)` 抛 **NullPointerException**
- Diffblue 生成的用例都把 `name` 设为 `"Name"` → **没触发 NPE**，所以全绿
- 人工测试专门测 `name=null` → **能抓到真缺陷**
- **修复前**：AI 已达 100% 覆盖仍漏测；**修复后（同一份代码）**：人工分支 12/12，AI 仅 10/12，漏的正是 `name` 为空的 2 条分支

> 一句话：**覆盖率 ≠ 缺陷发现能力。**

---

## 第 7 页 · 踩坑与解决

1. **点 `Review now` 崩溃**：`IllegalAccessError`（google-java-format 访问 `jdk.compiler` 内部包）
   - 解决：`idea64.exe.vmoptions` 加 `--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED` 等，重启
2. **重启 IDE 丢失未保存用例** → 生成后要立即 `Review now` + Accept
3. **社区版额度 25 个方法**：只看方法数不看用例数，别整项目跑
4. **静态方法** `PageHelper.startPage` 本次未导致失败（后续版本如报错记入素材）

> 插入截图：`03-ai-crash.png`（崩溃）；修复方式见上文 `--add-exports` 配置。

---

## 第 8 页 · 结论

- **AI 适合**：快速打底、补覆盖率、节省重复劳动
- **人工适合**：业务边界、精准断言、发现真实缺陷
- **最佳实践**：AI 生成打底 → 人工补边界 → 人工评审后合入

> 讲稿：所以 AI 是"加速器"，不是"替代者"。
