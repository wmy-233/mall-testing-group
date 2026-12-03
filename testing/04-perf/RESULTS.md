# 04 性能测试结果（伍梦圆）

## 1. 测试环境

| 项 | 值 |
|---|---|
| 应用 | `mall-admin`，JDK 17，`localhost:8080` |
| 依赖 | MySQL（本机 3307 端口，`mall` 库）+ Redis（本机 6379） |
| 压测工具 | LoadRunner 12.02 Community，Web HTTP/HTML 协议 |
| 脚本 | [`scripts/BrandLoadTest.c`](scripts/BrandLoadTest.c) |
| 被测接口 | `POST /admin/login` → `GET /brand/list?pageNum=1&pageSize=5` |
| 会话处理 | `web_reg_save_param` 关联 token，请求头 `Authorization: Bearer {token}` |
| 检查点 | 登录响应含 `"token"`；品牌列表响应含 `"code":200` |
| 思考时间 | `lr_think_time(2)` |

> 注意：压测端、应用、数据库在**同一台 Windows 11 单机**上，且通过 `localhost` 访问。

## 2. 场景配置

| 场景 | 并发 VU | ramp-up | 稳态 | 停止方式 |
|---|---|---|---|---|
| load10 | 10 | 每 3 秒启动 1 个 VU | 5 分钟 | 自然 `Stopped` |
| load50 | 50 | 每 2 秒启动 1 个 VU | 5 分钟 | 自然 `Stopped` |
| load100 | — | — | — | 未执行：Community 版授权上限 50 VU，且单机 100 VU 会先遇到本机瓶颈 |

## 3. 数据对比

| 指标 | 10 并发 | 50 并发 | 备注 |
|---|---|---|---|
| 总事务数（Total Transactions） | 2,396 | 14,800 | 含 `login` 与 `brand_list` 两个事务 |
| Total Failed | 0 | 0 | 事务级失败为 0，检查点均通过 |
| TPS（Transactions per Second） | 平均约 2.5 | 峰值约 12.5 | 来自 `Transactions per Second` 图；**不是** `Throughput` 图（后者是字节/秒） |
| `brand_list` 平均响应时间 | 见 `20-load10-response-time.png` | 0.007 秒 | 小结果集 `pageSize=5` |
| `login` 平均响应时间 | 见 `20-load10-response-time.png` | 0.081 秒 | 含 BCrypt 密码校验 |
| Total Errors / Total Hits | 待从 Summary 补填 | 待从 Summary 补填 | 错误率 = Total Errors ÷ Total Hits；`Failed=0` 不等于没有错误 |

## 4. 结论（表述克制版）

1. 并发从 10 增到 50（5 倍），总事务数从 2,396 增到 14,800（约 6.2 倍），TPS 峰值从约 2.5 增到约 12.5（约 5 倍）。在本次范围内吞吐随并发近似线性增长，**说明尚未观察到明显瓶颈**，但不能据此推出“吞吐能力极强”。
2. `brand_list` 的 7ms 是在 `localhost`、无网络延迟、`pageSize=5` 的小结果集下测得的，**不能与线上大厂的生产指标直接比较**。
3. `login` 的 81ms 包含 BCrypt 校验，属于合理范围。
4. 事务失败数为 0，说明关联 token 与检查点生效；错误率仍需从 Summary 中的 `Total Errors / Total Hits` 计算后在 PPT 中统一口径。

## 5. 局限说明（PPT 必须写）

- **单机同机**：压测端、应用、数据库在同一台机器，CPU/内存/网络互相争用，结果只代表功能级容量验证。
- **localhost**：无真实网络延迟、DNS、TLS 开销。
- **只读接口**：只压 `/brand/list`，未覆盖 create/update/delete 写链路，不能代表整个系统。
- **授权上限**：LoadRunner 12.02 Community 最多 50 VU，未做 100 并发拐点测试。
- **时长有限**：仅 5 分钟稳态，未做长时间稳定性/内存泄漏验证。

## 6. 截图索引

| 编号 | 文件 | 内容 |
|---|---|---|
| 20 | `20-load10-response-time.png` | 10 并发平均事务响应时间 |
| 21 | `21-load10-tps.png` | 10 并发 Transactions per Second |
| 22 | `22-load10-hits.png` | 10 并发 Hits per Second |
| 23 | `23-load10-errors.png` | 10 并发错误数 |
| 24 | `24-load10-scenario.png` | 10 并发场景配置 |
| 25 | `25-load10-summary.png` | 10 并发 Summary |
| 26 | `26-load50-response-time.png` | 50 并发平均事务响应时间 |
| 27 | `27-load50-tps.png` | 50 并发 Transactions per Second |
| 28 | `28-load50-hits.png` | 50 并发 Hits per Second |
| 29 | `29-load50-errors.png` | 50 并发错误数 |
| 30 | `30-load50-scenario.png` | 50 并发场景配置 |
| 31 | `31-load50-summary.png` | 50 并发 Summary |

## 7. 口径核对提醒

若 Summary 中场景总时长约为 300 秒，则平均 TPS 应约等于 `总事务数 ÷ 时长`（10 并发约 8、50 并发约 49），与图上的 2.5 / 12.5 不一致。请在 PPT 中确认 2.5 与 12.5 分别是**平均值**还是**某段瞬时值**，并把“总事务数、场景时长、TPS 取值口径”三者统一。
