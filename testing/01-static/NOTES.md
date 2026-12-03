# 静态代码质量说明（闵娟）

## 1. 工具与配置

| 工具 | 版本 | 配置文件 | 作用 |
|---|---|---|---|
| Checkstyle | 10.21.4（插件 3.6.0） | `checkstyle.xml`、`suppressions.xml` | 编码规范、import、控制流、语法细节 |
| SpotBugs | 4.8.6.6 | `spotbugs-exclude.xml` | 字节码缺陷扫描，重点看空指针风险 |
| JaCoCo | 0.8.12 | `mall-admin/pom.xml` | 单测覆盖率（见 `02-junit`） |

所有插件配置都写在 `mall-admin/pom.xml`，根 `pom.xml` 未改。配置路径使用 `${maven.multiModuleProjectDirectory}/testing/01-static/...`。

### 为什么用 SpotBugs 而不是 FindBugs

FindBugs 2015 年已停更，不支持 Java 17；SpotBugs 是其官方继任者，支持 Java 8～17/21 且持续维护，能识别 `NP_NULL_ON_SOME_PATH_*` 等空指针风险。

### 为什么排除生成代码

`mall-mbg` 下的 `model` / `mapper` 由 MyBatis Generator 生成，命名/格式不受人工控制；把它们纳入扫描会产生大量无意义噪声。Spring CGLIB 代理类、Builder 类和 DTO 的可变引用暴露也通过 `spotbugs-exclude.xml` 排除。

## 2. 运行命令

```powershell
mvn -pl mall-admin -am install -DskipTests
mvn -pl mall-admin checkstyle:check
mvn -pl mall-admin checkstyle:checkstyle
mvn -pl mall-admin spotbugs:spotbugs
mvn -pl mall-admin spotbugs:check
```

> `checkstyle:check` 与 `spotbugs:check` 在发现违规/缺陷时会返回非零退出码，这是预期行为，日志已归档。

## 3. 修复前 → 修复后

| 检查项 | 修复前 | 修复后 |
|---|---:|---:|
| Checkstyle 违规 | **119** | 0 |
| SpotBugs 缺陷（Medium） | **3** | 0 |

修复前 Checkstyle 违规构成：

| 规则 | 数量 |
|---|---:|
| `FileTabCharacter` | 69 |
| `AvoidStarImport` | 40 |
| `NeedBraces` | 8 |
| `UnusedImports` | 1 |
| `NewlineAtEndOfFile` | 1 |
| **合计** | **119** |

修复后验证输出：

```text
You have 0 Checkstyle violations.
BugInstance size is 0
No errors/warnings found
BUILD SUCCESS
```

修复前 SpotBugs 的 3 个缺陷：

| 类 | 缺陷类型 | 问题 |
|---|---|---|
| `PmsProductResult` | `EQ_DOESNT_OVERRIDE_EQUALS` | 继承 `PmsProductParam` 的 Lombok `equals`，新增字段 `cateParentId` 未参与比较 |
| `OssServiceImpl` | `ICAST_INTEGER_MULTIPLY_CAST_TO_LONG` | `int * 1024 * 1024` 先按 int 计算，可能溢出后再赋给 long |
| `UmsAdminServiceImpl` | `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` | `RequestContextHolder.getRequestAttributes()` 可能为 null，随后直接调用 `getRequest()` |

> 本轮组仓库静态扫描只覆盖 `mall-admin`。本地完整扫描还发现 `mall-common` 的 `WebLogAspect`、`RequestUtil` 两个 NPE 风险，已在同批源码修复中一并处理（见 `../02-junit/NOTES.md` 的说明）。

## 4. 修复内容

| 问题 | 修复 |
|---|---|
| `FileTabCharacter` / `AvoidStarImport` / `NeedBraces` / `UnusedImports` / `NewlineAtEndOfFile` | 统一缩进为空格、展开 `*` import、补 `{}`、删除未使用 import、文件末尾补换行 |
| `EQ_DOESNT_OVERRIDE_EQUALS` | 增加 `@EqualsAndHashCode(callSuper = true)` |
| `ICAST_INTEGER_MULTIPLY_CAST_TO_LONG` | 改为 `ALIYUN_OSS_MAX_SIZE * 1024L * 1024L`，有效期计算改为 `* 1000L` |
| `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` | 增加 `attributes == null` 判断，无请求上下文时跳过日志记录 |
| `RequestUtil` 的 `InetAddress` NPE | 增加 `inetAddress != null` 判断，异常时保留原始 IP |

## 5. 归档文件

- `before/`：源码质量修复前的 Checkstyle / SpotBugs 日志与报告
- `after/`：源码质量修复后的 Checkstyle / SpotBugs 日志与报告
- `checkstyle.xml`、`suppressions.xml`、`spotbugs-exclude.xml`：配置文件
- `../screenshots/01-checkstyle-violation.png`、`../screenshots/02-spotbugs-null.png`：典型问题截图
