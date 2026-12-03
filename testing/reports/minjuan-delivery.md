# 闵娟交付说明（静态质量 + JUnit 5）

> 分支：`feat/minjuan-static-junit`  
> 靶子：`com.macro.mall.service.impl.PmsBrandServiceImpl`（统一品牌业务层）  
> 交付时间：2026-12-03

## 1. 交付清单

| 交付物 | 位置 | 状态 |
|---|---|---|
| Checkstyle 配置 | `testing/01-static/checkstyle.xml`、`suppressions.xml` | 完成 |
| SpotBugs 配置 | `testing/01-static/spotbugs-exclude.xml` | 完成 |
| 插件配置 | `mall-admin/pom.xml`（JaCoCo / Checkstyle / SpotBugs） | 完成，根 pom 未改 |
| 手写单测 | `mall-admin/src/test/java/com/macro/mall/service/impl/PmsBrandServiceImplManualTest.java` | 完成，14 个用例 |
| NPE 红 → 绿 | `testing/02-junit/npe-red.log`、`npe-green.log` | 完成 |
| 静态扫描前后报告 | `testing/01-static/before/`、`after/` | 完成 |
| 覆盖率报告 | `testing/02-junit/jacoco/`、`jacoco.csv` | 完成 |
| JUnit 报告 | `testing/02-junit/junit-report.txt`、`surefire-reports/` | 完成 |
| 截图 | `testing/screenshots/01~04-*.png` | 完成 |
| 给杨思彤的交接 | `testing/02-junit/handoff-to-ai.md` | 完成 |

## 2. 六项指标（仅品牌服务）

| 指标 | 结果 |
|---|---|
| 用例数 | **14 个**（全部通过）；32 个 `assertThat`、11 次 `verify`、16 次 `when` |
| 覆盖率 | `PmsBrandServiceImpl` **行 100%（42/42）、分支 100%（12/12）、指令 100%（191/191）**；`mall-admin` 全模块 2.37% / 2.79% / 2.62%（只测一个目标类） |
| 是否发现 NPE | **是**。`name=null && firstLetter` 为空时 `substring(0,1)` 抛 NPE；2 个红用例复现，加空值保护后转绿 |
| 可读性 | **4.3 / 5**。14 个 `@DisplayName`，统一 Given/When/Then；扣分为 Captor 样板 |
| 维护成本 | **258 行 / 14 用例 = 18.4 行/用例**；2 个 `@Mock`，纯 Mockito，无 Spring/DB/Redis；评级 **4/5**（5 = 最低） |
| 耗时 | 编写约 **3–5 分钟**；执行 **3.870 秒**（约 0.276 秒/用例） |

## 3. 静态扫描结果

| 检查项 | 修复前 | 修复后 |
|---|---:|---:|
| Checkstyle 违规 | 119 | 0 |
| SpotBugs 缺陷（Medium） | 3 | 0 |

- Checkstyle 修复前主要是：`FileTabCharacter` 69、`AvoidStarImport` 40、`NeedBraces` 8、`UnusedImports` 1、`NewlineAtEndOfFile` 1。
- SpotBugs 修复前 3 个：`PmsProductResult` 的 `EQ_DOESNT_OVERRIDE_EQUALS`、`OssServiceImpl` 的 `ICAST_INTEGER_MULTIPLY_CAST_TO_LONG`、`UmsAdminServiceImpl` 的 `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE`。
- 详细说明见 `testing/01-static/NOTES.md`。

## 4. 复现命令

```powershell
$env:JAVA_HOME='C:\Users\29542\.jdks\ms-17.0.17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"

mvn -B -ntp -pl mall-admin -am test "-DskipTests=false"
mvn -B -ntp -pl mall-admin checkstyle:check
mvn -B -ntp -pl mall-admin checkstyle:checkstyle
mvn -B -ntp -pl mall-admin spotbugs:spotbugs
mvn -B -ntp -pl mall-admin spotbugs:check
```

## 5. 结论

- 手写用例对 `PmsBrandServiceImpl` 达到行/分支/指令 100% 覆盖。
- 通过先红后绿真实复现并修复了 `name=null` 的 NPE，而不是只做静态演示。
- 同批源码修复使 `mall-admin` 的 Checkstyle 违规清零、SpotBugs 缺陷清零。
- 订单测试类未提交：组内统一靶子只有品牌服务。
