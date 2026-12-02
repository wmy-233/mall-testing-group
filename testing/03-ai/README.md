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

## 对比维度
| 维度 | 人工（闵娟） | AI（Diffblue） |
|---|---|---|
| 用例数量 | | |
| 行/分支覆盖率 | | |
| 是否发现 NPE 缺陷 | | |
| 可读性 | | |
| 维护成本 | | |
| 生成耗时 | | |
| 需人工修正量 | | |

## 结论方向
- AI 适合快速打底、补覆盖率。
- 人工适合业务边界、精准断言、发现真实缺陷。
