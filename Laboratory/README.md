# 实验室预约系统

基于Spring Boot 3.x的实验室预约管理系统

## 技术栈

- **Spring Boot 3.2.0** - 核心框架
- **Spring Web** - RESTful API
- **Spring Data JPA** - 数据持久化
- **Spring Security** - 安全认证和授权
- **MySQL** - 数据库
- **Redis** - 缓存和会话管理
- **JWT** - Token认证
- **Swagger/OpenAPI 3.0** - API文档
- **Apache POI** - Excel报表导出
- **Quartz** - 定时任务
- **Logback** - 日志记录
- **Spring Mail** - 邮件通知
- **Validation** - 参数校验

## 项目结构

```
com.lab.reservation
├── controller      # 控制器层
├── service         # 业务层
├── repository      # 数据访问层
├── entity          # 实体类
├── dto             # 数据传输对象
├── config          # 配置类
├── security        # 安全配置
├── utils           # 工具类
├── exception       # 异常处理
├── aop             # 切面编程
└── scheduler       # 定时任务
```

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

## 配置说明

### 数据库配置

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lab_reservation
    username: your_username
    password: your_password
```

### Redis配置

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### JWT配置

```yaml
jwt:
  secret: your-secret-key-change-this-in-production
  expiration: 86400000  # 24小时
```

### 邮件配置

```yaml
spring:
  mail:
    host: smtp.qq.com
    username: your-email@qq.com
    password: your-email-password
```

## 运行项目

1. 克隆项目到本地
2. 创建MySQL数据库：`lab_reservation`
3. 启动Redis服务
4. 修改配置文件中的数据库和Redis连接信息
5. 运行主类：`ReservationApplication`

```bash
mvn spring-boot:run
```

## API文档

启动项目后，访问以下地址查看API文档：

- Swagger UI: http://localhost:8080/api/swagger-ui.html
- API Docs: http://localhost:8080/api/api-docs

## 日志

日志文件保存在 `logs/` 目录下：
- `reservation.log` - 所有日志
- `reservation-error.log` - 错误日志

## 开发规范

1. Controller层负责接收请求和返回响应
2. Service层负责业务逻辑处理
3. Repository层负责数据访问
4. Entity层定义数据库实体
5. DTO层用于数据传输
6. 使用统一异常处理机制
7. 使用AOP进行日志记录
8. 使用JWT进行身份认证

## 许可证

Apache 2.0

