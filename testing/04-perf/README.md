# 04 性能测试（伍梦圆）

负责工具：**LoadRunner**（Web HTTP/HTML 协议）

## 放什么
- 环境说明（JDK 17 + MySQL + Redis + mall-admin 启动）
- VuGen 脚本（`scripts/` 下）
- 场景配置（并发数、ramp-up、持续时间）
- Analysis 图表：响应时间、TPS、Hits per Second、错误率
- 结论与瓶颈分析

## 前置
- 导入 `document/sql/mall.sql`，起 MySQL 与 Redis
- 启动 `mall-admin`（JDK 17）
- 建测试管理员账号，`POST /admin/login` 拿 token

## 脚本要点（`/brand` 需要 JWT）
1. `POST /admin/login` 登录
2. 关联 token：`web_reg_save_param_json` 取 `$.data.token`
3. 后续请求头加 `Authorization: Bearer {Token}`
4. 事务：`/brand/list`、`/brand/{id}`
5. 检查点：`web_reg_find`
6. 参数化：`keyword`、`pageNum`

## 场景建议
- 并发：10 / 50 / 100
- ramp-up + 持续 5 分钟
- 以只读接口为主，避免污染数据

## 图表
- Average Transaction Response Time
- Throughput (TPS)
- Hits per Second
- Error Rate
