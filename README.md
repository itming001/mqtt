# IoT Platform (MQTT)

## 模块
- api-gateway: 统一路由与入口
- auth/auth-api + auth/auth-core: MQTT 鉴权与签名校验
- acl/acl-api + acl/acl-core: Topic 权限控制
- bridge/bridge-api + bridge/bridge-core: Kafka <-> MQTT 桥接
- device-access/device-access-api + device-access/device-access-core: MQTT Webhook/桥接、协议解析、消息标准化、推 Kafka、更新 Redis 最新状态
- device-core/device-core-api + device-core/device-core-core: 设备管理、产品模型、绑定、设备状态、指令管理
- telemetry/telemetry-api + telemetry/telemetry-core: 属性/位置/轨迹处理、时序入库、最新状态更新
- alarm/alarm-api + alarm/alarm-core: 规则、告警生成、通知
- command/command-api + command/command-core: 指令创建/发送、回执处理、超时重试
- open-api/open-api-api + open-api/open-api-core: 对外开放 API（管理后台）
- app-api/app-api-api + app-api/app-api-core: App 侧 API
- common: 公共工具

## 关键流程
### 流程一：设备上报
1. 设备采集数据（电量/位置/车锁/温度）
2. MQTT 发布到 `iot/ebike/{deviceId}/up/property`
3. Broker 接收 -> Rule Engine 转发 Kafka
4. `device-access-service` 消费 Kafka
5. 校验 deviceId/sign/msgId
6. 统一 DTO
7. Redis 更新最新状态
8. 重要字段落 MySQL shadow
9. 轨迹写 ES/时序库
10. 判断是否触发告警
11. 推送业务系统

### 流程二：云端下发指令
1. 业务端触发（如“远程锁车”）
2. `command-service` 创建指令记录
3. 校验设备在线状态
4. 发布 MQTT 指令 topic
5. 设备执行 -> 回执（commandId + result）
6. 云端更新指令状态
7. 更新车辆状态
8. 返回 App 最终结果

## 安全性
- 设备身份：deviceId + secret + 动态签名
- 防重放：timestamp + nonce
- MQTT TLS
- Topic 权限：只允许发布/订阅自身
- 签名校验：过期/重复/签名校验失败拒绝
- 风控：黑名单、限频、隔离区

## 稳定性
- Broker 集群化（EMQX）
- 接入层轻量化（不做重业务）
- 消息去重（msgId / deviceId + timestamp + type）
- 幂等处理（指令回执/状态/告警）
- 限流与熔断
- 重试队列 + 死信队列 + 补偿

## 本地运行
- Java 17
- Maven 3.8+
- Nacos (注册中心)

示例启动：
```bash
mvn -pl device-access/device-access-core -am spring-boot:run
```

端口：
- device-access-core: 8081
- device-core-core: 8082
- telemetry-core: 8083
- alarm-core: 8084
- command-core: 8085
- open-api-core: 8086
- app-api-core: 8087
- api-gateway: 8080
- auth-core: 8091
- acl-core: 8092
- bridge-core: 8093

## 语音指令（open-api-core）
接口：`POST /open-api/voice/command`
请求体：
```
{
  "deviceId": "dev001",
  "text": "打开车灯",
  "timeoutMs": 10000
}
```
说明：
- 若提供 `audioBase64`，会走 ASR
- NLU 默认规则识别；启用大模型需配置 `llm.enabled=true` 与 `llm.endpoint`
- 阿里云 ASR 需配置 `asr.aliyun.access-key-id` / `asr.aliyun.access-key-secret` / `asr.aliyun.app-key`

## 注册中心与网关
- Nacos: `localhost:8848`
- Gateway 路由：
  - `/open-api/**` -> `open-api-core`
  - `/app/**` -> `app-api-core`
  - `/webhook/**` -> `device-access-core`

## EMQX 接入说明（方案 A）
### EMQX 配置示例
以下为 EMQX 5.x 的典型配置片段（用于 HTTP 认证与 ACL）：
```yaml
authentication:
  - enable: true
    method: password
    backend: http
    url: http://auth-core:8091/api/v5/authentication
    body:
      - clientid: ${clientid}
      - username: ${username}
      - password: ${password}
      - timestamp: ${timestamp}
      - nonce: ${nonce}
    headers:
      content-type: application/json

authorization:
  sources:
    - type: http
      enable: true
      url: http://acl-core:8092/api/v5/authorization
      method: post
      headers:
        content-type: application/json
      body:
        - username: ${username}
        - topic: ${topic}
        - action: ${action}
```

### 认证接口
```
POST http://auth-core:8091/api/v5/authentication
Body (JSON):
{
  \"clientid\": \"dev001\",
  \"username\": \"dev001\",
  \"password\": \"<sign>\",
  \"timestamp\": \"<epochSec>\",
  \"nonce\": \"<uuid>\"
}
```
返回：
```
{ \"result\": \"allow\" } | { \"result\": \"deny\" }
```

### ACL 接口
```
POST http://acl-core:8092/api/v5/authorization
Body (JSON):
{
  \"username\": \"dev001\",
  \"topic\": \"iot/ebike/dev001/up/property\",
  \"action\": \"publish\"
}
```
返回：
```
{ \"result\": \"allow\" } | { \"result\": \"deny\" }
```

### Rule Engine -> Kafka
配置 EMQX 规则：匹配 `iot/ebike/+/up/#`，动作转发到 Kafka `iot.uplink`。\n
下行使用 `bridge-core` 消费 Kafka `iot.downlink`，payload 形式：\n
```
topic|{json}
```

## 设备上报签名校验
设备上报需携带 Header：
- `X-Device-Id`
- `X-Timestamp` (秒级时间戳)
- `X-Nonce`
- `X-Sign` (HMAC-SHA256)

签名明文格式：
```\n+{deviceId}\\n{timestamp}\\n{nonce}\\n{body}\n+```

签名 secret 在 `device-access-service` 的 `security.signing.device-secrets` 中配置。
