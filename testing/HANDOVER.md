# 交接说明（给闵娟、杨思彤、伍梦圆）

> 仓库：https://github.com/wmy-233/mall-testing-group
> 统一测试靶子：`PmsBrandServiceImpl`（业务层）+ `/brand/*`（接口层）

## 一、先看这份总文档

- **总协作指南**：[`testing/README.md`](README.md) —— 分支、目录、统一命令、约定，**所有人先读**。
- 下面的"个人交接清单"告诉你：用哪个分支、看哪份专题文档、先做什么、交什么。
- 专题文档：
  - 静态质量：[`01-static/README.md`](01-static/README.md)
  - JUnit 单测：[`02-junit/README.md`](02-junit/README.md)
  - AI 辅助：[`03-ai/README.md`](03-ai/README.md)
  - 性能压测：[`04-perf/README.md`](04-perf/README.md)

---

## 二、个人交接清单

### 闵娟 —— 分支 `feat/minjuan-static-junit`

**必读**：`README.md` → `01-static/README.md` → `02-junit/README.md`

**先做什么**
1. 在 `mall-admin/pom.xml` 配 `maven-checkstyle-plugin` + `checkstyle.xml`，排除 `mall-mbg`。
2. 配 `spotbugs-maven-plugin`（`spotbugs >= 4.8.3`）+ `spotbugs-exclude.xml`。
3. 新建 `mall-admin/src/test/java/com/macro/mall/service/impl/PmsBrandServiceImplManualTest.java`，覆盖 8 个方法（含 `name=null` 的 NPE 复现、`updateBrand` 跨表 `verify`）。
4. 跑命令并把截图/报告放进 `testing/screenshots/`、`testing/reports/`。

**关键命令**
```bash
mvn -pl mall-admin checkstyle:check
mvn -pl mall-admin spotbugs:spotbugs
mvn -pl mall-admin -am test -DskipTests=false
```

**交付物**：Checkstyle/SpotBugs 配置与报告、手写单测、覆盖率（可选）、配置和踩坑截图。

**注意**：`pom.xml` 只由你改；测试类命名 `PmsBrandServiceImplManualTest`；为什么用 SpotBugs 要讲清（FindBugs 已停更、不支持 Java 17）。

---

### 杨思彤 —— 分支 `feat/sitong-ai-diffblue`

**必读**：`README.md` → `03-ai/README.md`

**先做什么**
1. 安装 Diffblue Cover（IntelliJ 插件或 CLI），先拿 `PmsBrandServiceImpl` **试跑一个类**，确认支持 Java 17 / Spring Boot 3.5。
2. AI 生成的测试放到 `com.macro.mall.service.impl.ai` 包，**不要覆盖闵娟的手写测试**。
3. 等闵娟的手写用例出来后，按同一批方法做"人工 vs AI"对比（用例数、覆盖率、是否发现 NPE、可读性、维护成本、耗时）。
4. 填写 `03-ai/README.md` 里的对比表，写结论。

**交付物**：安装/生成过程截图或录屏、AI 测试、对比表与结论、踩坑记录（版本兼容、社区版额度、静态方法等）。

**注意**：先验证兼容性再全面铺开；遇到 `PageHelper` 静态方法导致的失败用例，记录下来作为对比素材。

---

### 伍梦圆 —— 分支 `feat/mengyuan-loadrunner`

**必读**：`README.md` → `04-perf/README.md`

**先做什么**
1. 起 MySQL + Redis，导入 `document/sql/mall.sql`，启动 `mall-admin`（JDK 17）；建测试管理员账号，`POST /admin/login` 拿 token。
2. LoadRunner 用 **Web HTTP/HTML** 协议：登录 → 关联 token → 请求头带 `Authorization: Bearer {Token}` → 压 `/brand/list`、`/brand/{id}`。
3. 配事务、检查点、参数化；场景 10/50/100 并发；Analysis 出响应时间/TPS/错误率图。
4. 汇总 PPT、录屏、审核并合并 PR。

**交付物**：环境说明、VuGen 脚本（`04-perf/scripts/`）、场景配置、Analysis 图表、PPT、演示录屏、PR 记录。

---

## 三、你（组长）交接前要做的 3 个动作

1. **加 collaborator**：`Settings → Collaborators and teams → Add people`，把闵娟、杨思彤加成 **Write**，让她们接受邀请。
2. **设 main 保护（不要求审批）**：`Settings → Branches → Add branch protection rule`
   - Branch name pattern：`main`
   - ✅ **Require a pull request before merging**
   - ❌ **不要勾 Require approvals**（勾了每次都要别人批准；不勾作者可自己 Merge）
3. **把群消息模板发出去**（见第四节）。

---

## 四、群消息模板（可直接复制）

```
仓库：https://github.com/wmy-233/mall-testing-group
先读两份：testing/README.md、testing/HANDOVER.md

分支分配：
- 闵娟：feat/minjuan-static-junit
- 杨思彤：feat/sitong-ai-diffblue
- 伍梦圆：feat/mengyuan-loadrunner
- main 只放合并成果，不要直接推

第一次开始：
git clone https://github.com/wmy-233/mall-testing-group.git
cd mall-testing-group
git checkout main && git pull
git checkout <你的分支>

日常工作：改代码 → commit → push 自己分支 → 开 PR（自己分支→main）→ 自己点 Merge。

约定：mall-admin/pom.xml 只闵娟改；测试放 mall-admin/src/test/java/...；截图放 testing/screenshots/。
```

---

## 五、时间线（建议）

| 阶段 | 谁 | 产出 |
|---|---|---|
| D1 | 伍梦圆 | 环境起好、加人、分支就绪、token 拿到 |
| D2–D3 | 三人并行 | 闵娟静态+JUnit；杨思彤试跑 Diffblue；伍梦圆写 LoadRunner 脚本 |
| D3 | 闵娟 → 杨思彤 | 手写测试 + 方法/输入清单（触发 AI 对比） |
| D4 | 伍梦圆 | 压测跑通、出图 |
| D5 | 伍梦圆 | 汇总 PPT、排练、录屏 |

---

## 六、常见问题（踩坑速查）

- **跑测试显示 0 个**：根 pom 有 `skipTests=true`，必须用 `-DskipTests=false`。
- **mall-admin 编译不过**：加 `-am` 一起构建依赖模块。
- **FindBugs 报 `Unsupported class file major version 61`**：Java 17 不支持，改用 SpotBugs（≥4.8.3）。
- **Diffblue 生成测试和手写同名**：放到 `...service.impl.ai` 包。
- **调 `/brand` 返回 401**：先 `POST /admin/login` 拿 token，再加 `Authorization: Bearer <token>`。
- **测试目录不对**：必须放 `mall-admin/src/test/java/...`，旧的 `src/test/com/...` 不会被执行。
