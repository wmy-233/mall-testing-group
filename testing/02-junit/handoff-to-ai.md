# 给杨思彤（AI 辅助测试）的交接清单

> 只使用统一靶子 `PmsBrandServiceImpl` + `/brand/*`，不包含订单测试。
> 可直接把本文件的数据填入 `testing/03-ai/README.md` 的「人工 vs AI 对比表」人工列。

## 1. 人工侧六项指标

| 维度 | 人工（闵娟，JUnit 5 手写） |
|---|---|
| 用例数量 | **14**（`PmsBrandServiceImplManualTest`，全部通过） |
| 覆盖率 | `PmsBrandServiceImpl` **行 100%（42/42）、分支 100%（12/12）、指令 100%（191/191）**；`mall-admin` 全模块 2.37% / 2.79% / 2.62%，因为只测了这一个目标类 |
| 是否发现 NPE | **是**。`createBrand`、`updateBrand` 在 `name=null && firstLetter` 为空时触发 `String.substring(0,1)` NPE；先复现 2 个红用例，再加 `StrUtil.isNotEmpty(name)` 保护变绿 |
| 可读性 | **4.3 / 5**。14 个 `@DisplayName`、统一 Given/When/Then 结构、AssertJ 断言语义清晰；扣分为 11 个 `ArgumentCaptor` 样板较重复 |
| 维护成本 | **18.4 行/用例**（258 行 / 14 个），11 次 `verify`、16 次 `when`、2 个 `@Mock`；纯 Mockito，无 Spring 容器、无数据库/Redis，执行稳定。评级 **4/5**（5 = 最低） |
| 生成/编写耗时 | **编写约 3–5 分钟**（按文件时间戳估算）；**执行 3.870 秒**（14 个用例，约 0.276 秒/用例），端到端含红→绿调试约 10 分钟量级 |
| 需人工修正量 | 人工编写本身无需二次修正；NPE 修复是生产代码改动，不是测试返工 |

## 2. 方法 / 输入清单（供 AI 对齐）

| 方法 | 输入 / 场景 | 关键断言 |
|---|---|---|
| `listAllBrand` | 正常列表、空列表 | 返回集合内容与顺序 |
| `createBrand` | 首字母为空 + 正常 name；已有首字母；**name=null** | `insertSelective` 入参的 `firstLetter`、`name` |
| `updateBrand` | 正常更新；**name=null** | `productMapper.updateByExampleSelective` 的 `brandName`，`brandMapper.updateByPrimaryKeySelective` 的 id |
| `deleteBrand(Long)` | 单个 id | `deleteByPrimaryKey(id)` |
| `deleteBrand(List)` | 批量 id、空集合 | `deleteByExample` 入参 |
| `listBrand` | keyword 空/非空、showStatus 空/非空、分页 | `PmsBrandExample` criteria 与 `PageHelper` 调用 |
| `getBrand` | 存在 id | `selectByPrimaryKey(id)` |
| `updateShowStatus` / `updateFactoryStatus` | ids + 状态值 | 批量更新例外的 showStatus / factoryStatus |

## 3. 可直接对比的证据

- 测试类：`mall-admin/src/test/java/com/macro/mall/service/impl/PmsBrandServiceImplManualTest.java`
- 红：`testing/02-junit/npe-red.log`
- 绿：`testing/02-junit/npe-green.log`
- 覆盖率：`testing/02-junit/jacoco/index.html`、`testing/02-junit/jacoco.csv`
- 截图：`testing/screenshots/03-junit-NPE-red.png`、`testing/screenshots/04-junit-NPE-green.png`

## 4. 给 AI 生成结果的注意事项

1. Diffblue 生成的类请放 `com.macro.mall.service.impl.ai` 包，避免与人工测试类同名。
2. 静态方法 `PageHelper.startPage` 需要在 AI 用例里同样处理，否则容易污染后续测试。
3. 对比时请按同一靶子类统计覆盖率，不要拿全模块覆盖率比较。
4. 「是否发现 NPE」请按是否真实跑出 `NullPointerException` 计，不要只按静态扫描结果计。
