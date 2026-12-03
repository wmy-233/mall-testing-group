# JUnit 5 手写单元测试说明（闵娟）

## 1. 测试代码

- 类：`mall-admin/src/test/java/com/macro/mall/service/impl/PmsBrandServiceImplManualTest.java`
- 靶子：`com.macro.mall.service.impl.PmsBrandServiceImpl`（8 个方法）
- 技术栈：JUnit 5 + Mockito + AssertJ + JaCoCo
- 用例数：**14 个**，每个用例都有 `@DisplayName`
- 断言数：**32 个 `assertThat`**，另有 **11 次 `verify`**、**16 次 `when`**
- 测试文件：**258 行**，约 **18.4 行/用例**

### 覆盖方法清单

| 方法 | 覆盖点 |
|---|---|
| `listAllBrand` | 列表查询、空列表 |
| `createBrand` | 首字母自动截取、保留传入首字母、`name=null` 不抛 NPE |
| `updateBrand` | 同步更新商品表 `brand_name`（`verify` + `ArgumentCaptor`）、`name=null` 不抛 NPE |
| `deleteBrand(Long)` | 单条删除 |
| `deleteBrand(List)` | 批量删除、空集合 |
| `listBrand` | keyword 分支、showStatus 分支、`PageHelper` 静态调用清理 |
| `getBrand` | 按 ID 查询 |
| `updateShowStatus` / `updateFactoryStatus` | 批量状态更新 |

## 2. NPE 红 → 绿

### 红（修复前）

```text
Tests run: 14, Failures: 0, Errors: 2, Skipped: 0
java.lang.NullPointerException: Cannot invoke "String.substring(int, int)"
because the return value of "com.macro.mall.model.PmsBrand.getName()" is null
```

失败用例：

- `createBrandWithNullNameShouldNotThrowNpe`
- `updateBrandWithNullNameShouldNotThrowNpe`

完整日志：`npe-red.log`

### 绿（修复后）

在 `createBrand` 与 `updateBrand` 中把首字母补齐条件改为：

```java
if (StrUtil.isEmpty(pmsBrand.getFirstLetter()) && StrUtil.isNotEmpty(pmsBrand.getName())) {
    pmsBrand.setFirstLetter(pmsBrand.getName().substring(0, 1));
}
```

```text
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.508 s
BUILD SUCCESS
```

完整日志：`npe-green.log`（NPE 修复后）、`final-test.log`（静态质量修复后 `clean test` 最终回归，3.870 s）

## 3. 覆盖率

`jacoco.csv` / `jacoco/index.html` 为最终绿跑生成的报告。

| 范围 | 指令覆盖率 | 分支覆盖率 | 行覆盖率 |
|---|---:|---:|---:|
| `PmsBrandServiceImpl`（目标类） | 100%（191/191） | 100%（12/12） | 100%（42/42） |
| `mall-admin` 全模块 | 2.62% | 2.79% | 2.37% |

> 全模块覆盖率低是正常的：本次只按组规手写 `PmsBrandServiceImpl` 一个类，未覆盖其余 80+ 个类。

## 4. 运行命令

```powershell
$env:JAVA_HOME='C:\Users\29542\.jdks\ms-17.0.17'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -B -ntp -pl mall-admin -am test "-DskipTests=false"
```

注意：根 `pom.xml` 默认 `skipTests=true`，必须显式 `-DskipTests=false`。

## 5. 踩坑记录

1. 多模块命令加 `-Dtest=PmsBrandServiceImplManualTest` 会在 `mall-common` 报 `No tests matching pattern`，因为其它模块没有该测试类；改为完整 `-pl mall-admin -am test` 即可。
2. `PageHelper.startPage` 是静态调用，每个相关用例后执行 `PageHelper.clearPage()`，避免 ThreadLocal 串扰。
3. 用 `ArgumentCaptor` 断言传给 Mapper 的对象，而不是只断言返回值，能验证 `updateBrand` 确实同步更新了商品表品牌名。
4. NPE 用例必须先跑红再改生产代码；不要先改代码再补用例，否则演示不成立。

## 6. 归档文件

- `npe-red.log`：修复前失败日志
- `npe-green.log`：修复后通过日志
- `junit-report.txt`：surefire 文本报告
- `surefire-reports/`：surefire XML/文本报告
- `jacoco/index.html`：JaCoCo HTML 报告
- `jacoco.csv`：覆盖率汇总
- `final-test.log`：`clean test` 最终回归日志
- `final-package.log`：`package -Ddocker.skip=true` 打包验证日志
