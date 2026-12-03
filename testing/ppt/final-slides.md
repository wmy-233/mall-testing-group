# mall 测试实战：静态质量、单元测试、AI 辅助与性能压测

> 课程：软件测试技术选题分享
> 项目：`macrozheng/mall`（后台管理模块 `mall-admin`）
> 统一靶子：`com.macro.mall.service.impl.PmsBrandServiceImpl` + `/brand/*`
> 仓库：https://github.com/wmy-233/mall-testing-group

---

## 第 1 页 · 项目与分工

| 成员 | 分支 | 负责内容 |
|---|---|---|
| 闵娟 | `feat/minjuan-static-junit` | Checkstyle、SpotBugs、JUnit 5 手写单测 |
| 杨思彤 | `feat/sitong-ai-diffblue` | Diffblue Cover、AI 生成测试、人工 vs AI |
| 伍梦圆 | `feat/mengyuan-loadrunner` | 环境、LoadRunner 压测、PPT、合并 |

- 技术栈：JDK 17、Maven 3.9、Spring Boot 3.5、MySQL、Redis
- 协作方式：每人独立分支 → PR → 组长合并（main 已开保护）

> 讲稿：三个人测试的是同一个类，方便横向对比“不同测试手段能发现什么”。

---

## 第 2 页 · 测试策略总览

1. **静态质量**：Checkstyle（编码规范）+ SpotBugs（字节码缺陷）
2. **单元测试**：JUnit 5 + Mockito + AssertJ + JaCoCo
3. **AI 辅助**：Diffblue Cover 自动生成 JUnit 测试
4. **性能测试**：LoadRunner 10 / 50 并发压测

> 讲稿：从“不运行代码”到“运行代码”，再到“AI 生成”和“真实压测”，覆盖四类典型手段。

---

## 第 3 页 · 静态质量：Checkstyle + SpotBugs

| 检查项 | 修复前 | 修复后 |
|---|---:|---:|
| Checkstyle 违规 | **119** | **0** |
| SpotBugs 缺陷（Medium） | **3** | **0** |

修复前 Checkstyle 构成：`FileTabCharacter` 69、`AvoidStarImport` 40、`NeedBraces` 8、`UnusedImports` 1、`NewlineAtEndOfFile` 1。

> 为什么用 SpotBugs：FindBugs 2015 年停更、不支持 Java 17；SpotBugs 是其官方继任者。
> 证据：`testing/01-static/`、`testing/screenshots/01~02-*.png`

---

## 第 4 页 · SpotBugs 发现的 3 个真实问题

| 类 | 缺陷类型 | 问题 |
|---|---|---|
| `PmsProductResult` | `EQ_DOESNT_OVERRIDE_EQUALS` | 新增字段 `cateParentId` 未参与 `equals` |
| `OssServiceImpl` | `ICAST_INTEGER_MULTIPLY_CAST_TO_LONG` | `int * 1024 * 1024` 可能溢出后再赋给 long |
| `UmsAdminServiceImpl` | `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` | `RequestContextHolder` 返回值可能为 null |

修复：补 `@EqualsAndHashCode(callSuper = true)`、改为 `1024L * 1024L`、增加 null 判断。

---

## 第 5 页 · JUnit 5 手写单测（闵娟）

| 指标 | 结果 |
|---|---|
| 用例数 | **14 个，全部通过** |
| 断言 / verify / when | 32 / 11 / 16 |
| 目标类覆盖率 | 行 **100%**（42/42）、分支 **100%**（12/12）、指令 **100%**（191/191） |
| 执行耗时 | **3.87 秒** |
| 维护成本 | 258 行 / 14 用例 ≈ **18.4 行/用例**，纯 Mockito |

- 覆盖 `listAllBrand`、`createBrand`、`updateBrand`、`deleteBrand`、`listBrand`、`getBrand`、状态更新等
- `PageHelper.startPage` 静态调用后用 `PageHelper.clearPage()` 清理，避免 ThreadLocal 串扰

> 证据：`testing/02-junit/`、`testing/screenshots/03~04-*.png`

---

## 第 6 页 · 单测抓到的真实缺陷：NPE 红 → 绿

问题代码：`PmsBrandServiceImpl.createBrand` / `updateBrand`

```java
if (StrUtil.isEmpty(pmsBrand.getFirstLetter())) {
    pmsBrand.setFirstLetter(pmsBrand.getName().substring(0, 1)); // name=null 时 NPE
}
```

- **红**：`name=null` 时 `substring(0,1)` 抛 `NullPointerException`，2 个用例失败
- **绿**：增加 `StrUtil.isNotEmpty(pmsBrand.getName())` 判断后，14 个用例全部通过

> 讲稿：先跑红、再改生产代码、再跑绿，证明缺陷是真实存在且被测试捕获的，不是“假演示”。

---

## 第 7 页 · AI 辅助：Diffblue Cover（杨思彤）

| 指标 | 结果 |
|---|---|
| 工具 | Diffblue Cover 社区版 `2026.02.02-2025.2`，IntelliJ IDEA 2025.2.4 |
| 生成用例 | **19 个，全部通过** |
| 目标类覆盖率（修复后） | 行 **100%**、指令 **100%**、方法 **100%**、分支 **83.3%**（10/12） |
| 执行耗时 | 约 **4.9 秒** |
| 是否需要数据库 | 否（`@MockitoBean` 替换 mapper） |
| 额度 | 社区版 25 个方法，本次约用 11 |

> 证据：`testing/03-ai/03-ai-*.png`、`03-ai-test-run.log`

---

## 第 8 页 · 人工 vs AI：关键对比

| 维度 | 人工（闵娟） | AI（Diffblue） |
|---|---|---|
| 用例数 | **14**（全过） | **19**（全过） |
| 行 / 分支覆盖率 | 100% / **100%**（12/12） | 100% / **83.3%**（10/12） |
| 发现 NPE | **是**（红→绿） | **否**（`name` 恒为 `"Name"`） |
| 可读性 | 4.3/5，`@DisplayName` 完整 | 命名规范，但样板多、无业务语义 |
| 维护成本 | **18.4 行/用例**，纯 Mockito | 约 **32.8 行/用例**，Spring 容器测试 |
| 耗时 | 编写 3–5 分钟，执行 3.87s | 生成几十秒，执行 4.9s |

**结论：覆盖率 ≠ 缺陷发现能力。** AI 适合打底，人工负责业务边界。

---

## 第 9 页 · 性能测试：环境与场景（伍梦圆）

| 项 | 配置 |
|---|---|
| 工具 | LoadRunner 12.02 Community，Web HTTP/HTML |
| 应用 | `mall-admin`，JDK 17，`localhost:8080` |
| 依赖 | MySQL + Redis，本机同机 |
| 脚本 | `testing/04-perf/scripts/BrandLoadTest.c` |
| 事务 | `login` → `brand_list`，token 动态关联 |
| 场景 | 10 并发（每 3s 起 1 个）、50 并发（每 2s 起 1 个），稳态 5 分钟，think time 2s |
| 100 并发 | 未执行：Community 版 50 VU 授权上限 + 单机瓶颈 |

---

## 第 10 页 · 性能数据

| 指标 | 10 并发 | 50 并发 |
|---|---:|---:|
| 场景时长 | 5 分 47 秒 | 8 分 21 秒 |
| 总事务数 | 2,396 | 14,800 |
| Total Failed | 0 | 0 |
| Total Hits（HTTP 200） | 1,584 | 9,800 |
| 错误率 | **0%** | **0%** |
| `brand_list` 平均响应 | 见响应时间图 | **0.007 秒** |
| `login` 平均响应 | 见响应时间图 | **0.081 秒** |

> 讲稿：并发 ×5，事务数约 ×6.2，吞吐近似线性增长，说明本机范围内未观察到明显瓶颈。

---

## 第 11 页 · 性能结论与局限（必须讲）

**结论**
- 50 并发下事务失败 0、错误率 0%，`brand_list` 平均 7ms、`login` 平均 81ms。
- 吞吐随并发近似线性增长，**但不能据此宣称“系统吞吐极强”**。

**局限**
- 压测端、应用、数据库**同一台机器**，通过 `localhost` 访问，无真实网络延迟。
- 只压只读接口 `/brand/list`，未覆盖写链路。
- 仅 5 分钟稳态，未做长时间稳定性测试。
- LoadRunner Community 上限 50 VU，未验证 100 并发拐点。

> 证据：`testing/04-perf/RESULTS.md`、`testing/screenshots/20~31-*.png`

---

## 第 12 页 · 总结

1. **静态检查**能低成本发现规范与空指针风险（119 → 0，3 → 0）。
2. **手写单测**能精准复现并修复真实 NPE（红 → 绿，目标类 100% 覆盖）。
3. **AI 生成**速度快、覆盖高，但会漏业务边界（分支 83.3%，漏 `name=null`）。
4. **性能压测**验证了 10/50 并发下的基本可用性，但受单机与授权限制。

**最佳实践：静态检查 → 人工单测补边界 → AI 打底 → 性能验证。**

> Q&A · 证据索引：`testing/01-static`、`02-junit`、`03-ai`、`04-perf`、`screenshots`
