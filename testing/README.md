# mall-testing-group · 测试协作指南

> 演示项目：`macrozheng/mall`（重点：`mall-admin` 后台管理模块）
> 统一测试靶子：**商品品牌管理**
> - 业务层：`com.macro.mall.service.impl.PmsBrandServiceImpl`（8 个方法）
> - 接口层：`com.macro.mall.controller.PmsBrandController`（`/brand/*`，9 个接口）

---

## 1. 分支归属

| 分支 | 负责人 | 主要内容 |
|---|---|---|
| `main` | 伍梦圆（组长） | 稳定集成分支，合并后的成果都在这里 |
| `feat/minjuan-static-junit` | 闵娟 | Checkstyle、SpotBugs、JUnit 5 手写单测 |
| `feat/sitong-ai-diffblue` | 杨思彤 | Diffblue Cover 安装、AI 生成单测、人工 vs AI 对比 |
| `feat/mengyuan-loadrunner` | 伍梦圆 | 环境准备、LoadRunner 压测、图表、PPT |

---

## 2. 目录结构与归属

```
testing/
├── README.md          # 本文件
├── 01-static/         # 闵娟：Checkstyle、SpotBugs 报告与截图
├── 02-junit/          # 闵娟：JUnit 测试报告、覆盖率、截图
├── 03-ai/             # 杨思彤：Diffblue 生成结果、人工 vs AI 对比
├── 04-perf/           # 伍梦圆：LoadRunner 脚本、场景、Analysis 图表
│   └── scripts/       # VuGen 脚本
├── screenshots/       # 三人共用（按编号命名）
├── reports/           # 三人共用的最终报告
└── ppt/               # 伍梦圆：PPT 与演示录屏
```

**文件归属（不要跨目录改别人的文件）：**

| 路径 | 归属 |
|---|---|
| `mall-admin/pom.xml`（插件配置） | 闵娟（唯一修改 pom 的人） |
| `mall-admin/src/test/java/.../PmsBrandServiceImplManualTest.java` | 闵娟 |
| `mall-admin/src/test/java/.../ai/`（Diffblue 输出） | 杨思彤 |
| `testing/01-static`、`testing/02-junit` | 闵娟 |
| `testing/03-ai` | 杨思彤 |
| `testing/04-perf`、`testing/ppt`、`testing/screenshots` | 伍梦圆 |
| `README.md`、`.gitignore`、环境脚本 | 伍梦圆 |

---

## 3. 环境要求

- **JDK 17**（三人统一，不要用其他版本）
- **Maven 3.9+**
- **MySQL 8 + Redis**（启动 `mall-admin`、做接口/压测时需要；纯 Mockito 单测不需要）
- 数据库脚本：`document/sql/mall.sql`

---

## 4. 工作流（本项目不需要审批，自己合并自己的 PR）

1. 先同步最新 `main`
2. 切到自己的分支开发
3. `git add` / `git commit` / `git push`
4. 在 GitHub 上开 PR：`自己的分支 → main`
5. **自己点 Merge**（本项目设置的是"需要 PR，但不需要他人批准"）

> 建议：不要直接 push `main`，都走 PR，方便在分享会上展示协作记录。
> 如果 `main` 还没开保护，几个人也请自觉"只推自己分支 + PR"。

### 各人初始化命令（只跑自己那一段）

```bash
# 公共：第一次先克隆（只需一次）
git clone https://github.com/wmy-233/mall-testing-group.git
cd mall-testing-group
```

```bash
# 闵娟
git checkout main
git pull origin main
git checkout feat/minjuan-static-junit

# 杨思彤
git checkout main
git pull origin main
git checkout feat/sitong-ai-diffblue

# 伍梦圆
git checkout main
git pull origin main
git checkout feat/mengyuan-loadrunner
```

---

## 5. 统一运行命令

```bash
# 编译（跳过测试）
mvn -pl mall-admin -am -DskipTests package

# 跑单元测试（注意：根 pom 有 skipTests=true，必须显式覆盖）
mvn -pl mall-admin -am test -DskipTests=false

# Checkstyle
mvn -pl mall-admin checkstyle:check

# SpotBugs
mvn -pl mall-admin spotbugs:spotbugs
```

> 说明：`-am` 表示同时构建依赖模块（mall-common、mall-mbg 等），否则 `mall-admin` 编译不过。

---

## 6. 统一约定

- 测试代码统一放在 `mall-admin/src/test/java/com/macro/mall/service/impl/`
- 闵娟手写测试类命名：`PmsBrandServiceImplManualTest`
- Diffblue 生成的测试放到 `com.macro.mall.service.impl.ai` 包下，**避免与手写测试同名覆盖**
- `mall-admin/pom.xml` 的插件配置只由闵娟修改，其他人不要动
- 截图命名示例：`01-checkstyle-violation.png`、`02-spotbugs-null.png`、`03-junit-NPE.png`
- 提交信息前缀：`feat(...)` / `docs(...)` / `chore(...)` / `test(...)`

**已知测试点（可用于展示"测试发现缺陷"）：**
- `PmsBrandServiceImpl.createBrand` / `updateBrand` 中，当 `name` 为 null 且 `firstLetter` 为空时，`substring(0, 1)` 会抛 `NullPointerException`。
- `updateBrand` 会跨表同步更新 `pms_product.brand_name`，可用 Mockito `verify` 验证。
- `listBrand` 内部调用静态方法 `PageHelper.startPage(...)`，单测需 `mockStatic` 或测试后 `PageHelper.clearPage()`。
- 仓库里旧的 `mall-admin/src/test/com/macro/mall/PmsDaoTests.java` 位置不符合 Maven 规范，**不会被执行**，不用管它。

---

## 7. 交付物清单

| 负责人 | 交付物 |
|---|---|
| 闵娟 | Checkstyle 配置与报告、SpotBugs 配置与报告、JUnit 手写单测、覆盖率（可选）、对应截图与踩坑说明 |
| 杨思彤 | Diffblue 安装配置录屏/截图、AI 生成测试、人工 vs AI 对比表与结论 |
| 伍梦圆 | 环境说明、LoadRunner 脚本、场景配置、Analysis 图表、PPT、演示录屏、仓库与 PR 记录 |
