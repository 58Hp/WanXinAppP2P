# WireMock 存管 Mock（用于隔离 transaction 服务的投标压测）

用 WireMock 模拟「存管代理服务（depository-agent-service）」的接口，让 transaction 服务压测**投标**时**不真正调用银行存管**，从而单独压 transaction 服务自身的性能。

## 原理

```
投标链路：transaction-service ──Feign──▶ depository-agent-service ──▶ wanxindepository（银行）

Mock 后 ：transaction-service ──Feign──▶ WireMock（8090，模拟存管代理）
```

transaction 服务调用存管的 Feign 客户端是 `depository-agent-service`，通过配置把它的地址指向 WireMock 即可。

## 使用步骤

### 1. 起 WireMock

```bash
cd WireMock
docker compose up -d
```

验证：`docker ps` 看到 `wiremock` 容器 Up，且 `http://127.0.0.1:8089/__admin/mappings` 能访问。

### 2. 开启 mock 开关

编辑 `wanxinp2p-transaction-service/src/main/resources/application.yml`，把下面这段的**注释取消**：

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          depository-agent-service:
            url: http://127.0.0.1:8089
```

### 3. 重启 transaction-service

重启后，transaction 服务调用存管的请求都会打到 WireMock。

### 4. 关闭 mock（恢复真实存管）

把上面那段配置**重新注释掉**，重启即可。默认是注释状态（走真实存管）。

## 已 mock 的接口

| 接口 | 方法/路径 | 返回 | 模拟延时 |
| --- | --- | --- | --- |
| 查余额 | `GET /depository-agent/l/balances/{userNo}` | `balance = 10000000`（1000 万） | 随机 30~150ms |
| 冻结资金（投标） | `POST /depository-agent/l/user-auto-pre-transaction` | `result = "00000"`（成功） | 随机 100~500ms |
| 创建标的 | `POST /depository-agent/l/createProject` | `result = "00000"` | 无 |
| 满标放款 | `POST /depository-agent/l/confirm-loan` | `result = "00000"` | 无 |
| 修改标的状态 | `POST /depository-agent/l/modify-project-status` | `result = "00000"` | 无 |

响应格式统一为 `RestResponse`：`{"code":0,"msg":"","result":...}`。

## 注意

- 余额 mock 成 **1000 万**，保证 `validateBalance`（余额校验）能通过；如果想测「余额不足」，把 `mappings/get-balance.json` 里的 `balance` 改小即可。
- 投标冻结 mock 成**永远成功**，所以压测时投标不会因为存管失败而报错；如果想测存管失败/超时，可以改 stub 的响应（WireMock 支持 `fixedDelayMilliseconds` 模拟慢响应）。
- **模拟银行延时**：查余额/冻结已加了随机延时（`delayDistribution`，uniform 分布），模拟真实银行响应时间。想调整延时范围，改 stub 里的 `lower`/`upper`；想去掉延时，删掉 `delayDistribution` 字段即可。
- 关闭 mock 后，投标会走真实存管（`wanxindepository`），需要真实起存管服务并给账号充值。
