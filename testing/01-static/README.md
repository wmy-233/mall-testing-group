# 01 静态代码质量（闵娟）

负责工具：**Checkstyle**、**SpotBugs**（FindBugs 的官方继任者，支持 Java 17）

## 放什么
- Checkstyle 配置说明与 HTML 报告
- SpotBugs 配置说明、`spotbugs-exclude.xml`、HTML 报告
- 典型违规 / 缺陷的截图与说明
- 遇到的坑与解决办法

## 建议步骤
1. 在 `mall-admin/pom.xml` 配置 `maven-checkstyle-plugin` + `checkstyle.xml`，排除 `mall-mbg` 生成代码。
2. 配置 `spotbugs-maven-plugin`（`spotbugs >= 4.8.3`）+ `spotbugs-exclude.xml`。
3. 运行：
   ```bash
   mvn -pl mall-admin checkstyle:check
   mvn -pl mall-admin spotbugs:spotbugs
   ```
4. 挑 2~3 个典型问题在 PPT 讲解。

## 讲点
- 为什么用 SpotBugs 而不是 FindBugs（FindBugs 2015 年停更、不支持 Java 17）。
- 配置过程、扫描范围、排除生成代码的原因。
- 报错/警告截图、修复前后对比。
