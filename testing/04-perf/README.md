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
2. 关联 token：LR12 兼容写法 `web_reg_save_param("token", "LB=\"token\":\"", "RB=\"", ...)`
3. 后续请求头加 `Authorization: Bearer {token}`
4. 事务：`login`、`brand_list`
5. 检查点：`web_reg_find` 校验 `"token"` 与 `"code":200`
6. 保险设置：`web_set_max_html_param_len`、`Accept-Encoding: identity`
7. 完整脚本见 [`scripts/BrandLoadTest.c`](scripts/BrandLoadTest.c)

## 场景配置
- 并发：**10 / 50**（100 未执行：Community 版 50 VU 授权上限 + 单机瓶颈）
- 10 并发：每 3 秒启动 1 VU；50 并发：每 2 秒启动 1 VU
- 稳态 5 分钟，思考时间 2 秒，等场景自然 `Stopped`
- 以只读接口为主，避免污染数据

## 结果
- 数据与结论见 [`RESULTS.md`](RESULTS.md)，截图见 `../screenshots/20-*.png` ~ `31-*.png`

## 图表
- Average Transaction Response Time
- **Transactions per Second（TPS）**（不要用 `Throughput` 图，那是字节/秒）
- Hits per Second
- Error Rate（错误率 = Total Errors ÷ Total Hits）
