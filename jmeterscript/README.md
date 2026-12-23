# JMeter 压测脚本说明

本项目压测脚本，全部走**网关 53010**，统一入口。

## 前置条件

1. **服务都启动**：网关(53010)、UAA(53020)、account、consumer、transaction、content-search、depository-agent、wanxindepository 等，并注册到 Nacos(8848)。
2. **短信验证码开关关掉**：在 Nacos 配置里把 `sms.enable=false`（account-service 读取）。
   关掉后，登录接口的 `code`、`key` 传任意值都能通过，不用真实短信。
   - 位置：Nacos → 配置列表 → `application.properties`（account-service 的 `spring.config.import` 指向它），确认/新增 `sms.enable=false`。
3. **测试数据**：
   - 登录用的手机号：会**自动注册**，任意手机号都可登录；
   - **发标**需要 C 端用户有身份证号（`consumer.id_number`），否则报错——用一个信息完整的已注册用户手机号；
   - **投标**需要一个已存在的标的 id（先跑发标脚本拿到 id），且投资人账户有余额。

## 脚本清单

| 脚本 | 用途 | 前置 |
| --- | --- | --- |
| `01_login_debug.jmx` | 登录拿 token，调试看响应 | 无 |
| `02_search_project.jmx` | 查询标的（压 ES 检索） | 登录 |
| `03_create_project.jmx` | 发标 | 登录（C端完整用户） |
| `04_create_tender.jmx` | 投标 | 登录 + 已有标的 id |

每个脚本都自带「setUp 登录获取 token」，可独立运行。

## 使用方法

1. 用 JMeter 5.x 打开对应 `.jmx`。
2. 改关键参数（见下）。
3. 先小并发跑通（View Results Tree 看响应），再调大并发压测。
4. 正式压测时**关掉** `View Results Tree`，只看 Summary Report / Aggregate Report。

## 每个脚本要改的参数

- `01_login_debug.jmx`：手机号 `mobile`。
- `02_search_project.jmx`：手机号；并发数、循环次数。
- `03_create_project.jmx`：手机号（C端完整用户）；发标金额 `amount`、期限 `period`。
- `04_create_tender.jmx`：手机号；**标的 id `projectId`**（用户定义变量里，填发标返回的 id）；投标金额。

## Token 说明

- 登录响应格式：`{"code":0,"msg":"","result":{"access_token":"...","refresh_token":"...","expires_in":7200}}`
- 提取路径：`$.result.access_token`
- access_token 有效期 **2 小时**；refresh_token 3 天。

## 命令行压测（推荐，比 GUI 准）

```bash
jmeter -n -t 03_create_project.jmx -l result.jtl -e -o report/
```
