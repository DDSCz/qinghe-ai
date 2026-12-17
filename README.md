# 青禾运动馆智能服务系统

基于 Spring Boot 的运动馆后端，提供预约订单查询、订单归属校验和 DeepSeek 文本对话。订单从 MySQL 读取。聊天与查单是两个独立入口，聊天接口目前不能查询订单。

当前仅供本地练习，使用虚构数据，后端固定以 `U1` 的身份查单。尚未实现真实登录、RAG、Agent 或工具调用。

## 运行环境

- JDK 21、Maven 3.9.x、MySQL（本地验证版本 9.3.0）。在项目根目录执行 `mvn -v`，确认 Maven 使用 Java 21。
- Spring Boot 4.2.0、Spring AI 2.1.0、MyBatis Spring Boot Starter 4.0.0、Lombok。具体依赖见 [pom.xml](pom.xml)。
- JUnit、Mockito 和 MockMvc 用于测试。只想验证订单业务逻辑时，可直接执行下方的订单单测命令，无需配置数据库或模型。

## 本地启动

### 1. 准备 MySQL

启动 MySQL，确认目标实例和端口。两个脚本都显式使用 `qinghe_ai`，在客户端选择其他数据库不会改变脚本里的库名。

首次在空环境准备样例时，在 DataGrip 或 MySQL 客户端中依次执行 [sql/schema.sql](sql/schema.sql) 和 [sql/data.sql](sql/data.sql)。前者建库建表，后者插入三条订单。

已有表时先查询，避免重复插入导致主键冲突（1062）。

```sql
SELECT order_id, user_id, sport_project, order_time, order_status
FROM qinghe_ai.orders
WHERE order_id IN ('A01', 'A02', 'B01', 'A99')
ORDER BY order_id;
```

全量测试要求 A01、A02 属于 U1，B01 属于 U2，A99 不存在。只有 C01 的隔离库不能替代这套数据。

### 2. 配置环境变量

在 IDEA 的 Run → Edit Configurations → QingheAiApplication → Environment variables 中设置以下变量。命令行启动时，在运行 Maven 的终端环境中设置。配置项见 [application.properties](src/main/resources/application.properties)。

| 变量 | 用途 |
|---|---|
| `DB_URL` | MySQL JDBC 连接地址，见下方本机示例 |
| `DB_USER` | 可读取订单表的 MySQL 用户 |
| `DB_PASSWORD` | 该用户的数据库密码 |
| `DEEPSEEK_API_KEY` | 真实聊天需要有效密钥。仅做无模型调用的测试时可用 `test-only` |

本机 MySQL 已启用 TLS，验证通过的开发库连接地址如下。

```text
jdbc:mysql://localhost:3306/qinghe_ai?sslMode=REQUIRED&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8
```

IDEA 的应用、JUnit 和终端各自使用所在进程的环境。跑全量测试时也要在对应的 JUnit 配置或 Maven 终端设置上述变量。更改运行配置后重启对应进程。不要把真实凭据写入源码、共享运行配置或 HTTP 请求文件。

### 3. 启动并检查服务

在 IDEA 中运行 `com.qinghe.qingheai.QingheAiApplication`，或在项目根目录执行以下命令。

```shell
mvn spring-boot:run
```

默认端口为 8088。以启动日志的实际端口为准，如有覆盖，同步调整请求地址。以下示例使用 Windows PowerShell。

```powershell
curl.exe -i http://localhost:8088/health
curl.exe -i http://localhost:8088/orders/A01
curl.exe -i http://localhost:8088/orders/B01
curl.exe -i http://localhost:8088/orders/A99
```

`/health` 仅验证应用能响应。启动后还要查一次 A01，单独验证数据源。

## 接口和预期结果

| 方法与路径 | 预期状态 | 响应要点 |
|---|---:|---|
| GET /health | 200 | `status` 为 `UP`，服务名为 `qinghe-ai` |
| GET /orders/A01 | 200 | U1 的羽毛球订单 |
| GET /orders/A02 | 200 | U1 的乒乓球订单 |
| GET /orders/B01 | 403 | `{"message":"Access denied"}`，不返回订单字段 |
| GET /orders/A99 | 404 | `{"message":"Order not found"}` |
| POST /chat | 200 | 成功时返回 `reply` 字段，非流式 |

### 查询预约

`GET /orders/A01` 的样例响应

```json
{
  "orderId": "A01",
  "userId": "U1",
  "sportProject": "羽毛球",
  "orderTime": "2027-03-08T14:00:00",
  "orderStatus": "已预约"
}
```

OrderMapper 按订单号查询，OrderService 先判断是否存在，再核对归属。GlobalExceptionHandler 将业务异常映射为对应的 HTTP 状态。当前 403 和 404 的区别可能暴露订单是否存在，上线前需要评审，并接入可信的用户身份。

### 文本对话

使用 IDEA HTTP Client 打开 [qinghe-chat.http](qinghe-chat.http) 发送请求。真实调用会向 DeepSeek 发送消息并可能产生费用，请使用非敏感的测试文本。

```http
POST http://localhost:8088/chat
Content-Type: application/json

{
  "message": "请只回复：青禾运动馆连接成功"
}
```

响应示例为 `{"reply":"青禾运动馆连接成功"}`。模型输出可能变化。

## 自动化测试

在包含 `pom.xml` 的目录执行。无需先启动 8088 端口的应用。

```shell
# 仅测试 Service，使用 Mockito 隔离 MySQL
mvn "-Dtest=OrderServiceTest,OrderServicePracticeTest" test

# 全量回归，需要开发库样例及测试环境变量
mvn test

# Maven 依赖和插件已缓存时可离线运行
mvn -o test
```

| 测试类 | 数量 | 验证范围 |
|---|---:|---|
| OrderServiceTest | 4 | 本人订单、越权、订单不存在 |
| OrderServicePracticeTest | 1 | D04 越权异常与查询次数，仅使用模拟数据 |
| OrderMapperTest | 2 | 真实 MySQL 的字段映射和空结果 |
| OrderControllerTest | 3 | MockMvc 与真实开发库，检查 200、403、404 和拒绝响应字段 |
| QingheAiApplicationTests | 1 | Spring 上下文加载 |

本地验证记录（2026-12-17）覆盖已有样例库、JDK 21 和 Maven 缓存环境。使用上方 JDBC 地址执行 `mvn -o test`，11 项全部通过。IDEA 启动后已验证健康检查和一次真实聊天。全量测试不调用真实模型。空库从零初始化和命令行启动方式仍待独立复现。

## 常见问题

- **健康检查正常，查单返回 500**　先看应用日志中最底层的数据库错误。若出现 `Public Key Retrieval is not allowed`，核对当前进程的 DB_URL 和 MySQL 的 TLS 配置。本机已用上方 TLS 地址通过真库测试。
- **测试提示 URL 必须以 jdbc 开头**　检查执行测试的 JUnit 或终端进程能否读取 DB_URL。
- **聊天请求连接被拒绝**　对照 Tomcat 启动端口与 HTTP 文件中的端口。能连上应用但模型鉴权失败时，再检查应用进程的密钥配置。
