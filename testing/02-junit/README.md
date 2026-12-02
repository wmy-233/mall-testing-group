# 02 JUnit 5 单元测试（闵娟）

## 放什么
- JUnit 测试报告（HTML / 控制台截图）
- 覆盖率报告（可选，JaCoCo）
- NPE 缺陷复现（红）与修复后（绿）的截图
- 踩坑记录

## 测试代码位置
`mall-admin/src/test/java/com/macro/mall/service/impl/PmsBrandServiceImplManualTest.java`

## 覆盖范围（PmsBrandServiceImpl 8 个方法）
- `listAllBrand`
- `createBrand`：`firstLetter` 为空自动截首字母；`name=null` 触发 NPE
- `updateBrand`：跨表更新 `pms_product.brand_name`（用 `verify` 验证）
- `deleteBrand(Long)` / `deleteBrand(List)`
- `listBrand`：keyword / showStatus 分支，`PageHelper.startPage` 静态调用
- `getBrand`
- `updateShowStatus` / `updateFactoryStatus`

## 运行
```bash
mvn -pl mall-admin -am test -DskipTests=false
```

## 要点
- `@ExtendWith(MockitoExtension.class)` + `@Mock` + `@InjectMocks`
- `PageHelper.startPage` 用 `mockStatic` 或在测试后 `PageHelper.clearPage()`
- 建议演示"红 → 绿"：先写用例复现 NPE，再修复 `PmsBrandServiceImpl` 的空判断
