# 配置文件说明

## 1. application.yml - 主配置文件

### 多环境配置
- **dev** - 开发环境（默认）
- **test** - 测试环境
- **prod** - 生产环境

### 配置项说明

#### 数据库配置
- `spring.datasource.*` - MySQL数据库连接配置
- `spring.jpa.*` - JPA/Hibernate配置
  - `ddl-auto`: dev=update, test=validate, prod=none

#### Redis配置
- `spring.data.redis.*` - Redis连接配置
- 连接池配置在 `spring.data.redis.lettuce.pool.*`

#### JWT配置
- `jwt.secret` - JWT密钥（生产环境建议使用环境变量）
- `jwt.expiration` - Token过期时间（毫秒）
- `jwt.header` - Token请求头名称
- `jwt.prefix` - Token前缀

#### 邮件配置
- `spring.mail.*` - SMTP邮件服务器配置

#### 文件上传配置
- `spring.servlet.multipart.*` - 文件上传限制
- `app.file.upload-path` - 文件上传路径
- `app.file.max-size` - 最大文件大小

#### Quartz定时任务配置
- `spring.quartz.*` - Quartz调度器配置
- dev/test使用内存存储，prod使用JDBC存储

#### Swagger配置
- `springdoc.*` - API文档配置
- 生产环境默认关闭Swagger UI

### 环境变量支持
生产环境支持通过环境变量覆盖配置：
- `DB_USERNAME`, `DB_PASSWORD` - 数据库用户名密码
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` - Redis配置
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` - 邮件配置
- `JWT_SECRET`, `JWT_EXPIRATION` - JWT配置
- `SERVER_PORT` - 服务器端口
- `FILE_UPLOAD_PATH` - 文件上传路径

## 2. WebConfig.java - Web配置

### 功能
- **跨域配置** - 支持CORS跨域请求
- **静态资源映射** - 文件上传路径、Swagger UI、静态资源
- **拦截器配置** - 可添加自定义拦截器
- **消息转换器** - JSON序列化配置（支持Java 8时间类型）

### 关键方法
- `addCorsMappings()` - 配置CORS
- `addResourceHandlers()` - 静态资源映射
- `addInterceptors()` - 拦截器配置
- `configureMessageConverters()` - 消息转换器配置
- `corsConfigurationSource()` - CORS配置源（供SecurityConfig使用）

## 3. SwaggerConfig.java - API文档配置

### 功能
- 配置Swagger UI
- 添加JWT认证支持
- 配置API文档信息（标题、版本、描述、联系信息、许可证）
- 配置服务器地址（开发/生产环境）

### JWT支持
- 在Swagger UI中可以输入JWT Token进行认证
- Token格式：`Bearer {token}`

## 4. RedisConfig.java - Redis配置

### 功能
- **连接池配置** - 通过application.yml配置连接池参数
- **序列化配置** - Key使用String序列化，Value使用JSON序列化
- **缓存配置** - 配置Redis缓存管理器
  - 默认过期时间：1小时
  - 不缓存null值
  - 支持事务

### 关键Bean
- `redisConnectionFactory()` - Redis连接工厂
- `redisTemplate()` - Redis操作模板
- `cacheManager()` - 缓存管理器

## 5. TaskConfig.java - 定时任务配置

### 功能
- **异步任务执行器** - 用于@Async注解的异步方法
  - 核心线程数：5
  - 最大线程数：20
  - 队列容量：200
- **定时任务调度器** - 用于@Scheduled注解的定时任务
  - 线程池大小：从配置读取（默认10）
- **Quartz执行器** - 用于Quartz定时任务
  - 核心线程数：配置值的一半
  - 最大线程数：配置值

### 关键Bean
- `taskExecutor` - 异步任务执行器
- `taskScheduler` - 定时任务调度器
- `quartzExecutor` - Quartz执行器

## 配置使用示例

### 切换环境
```bash
# 开发环境（默认）
java -jar app.jar

# 测试环境
java -jar app.jar --spring.profiles.active=test

# 生产环境
java -jar app.jar --spring.profiles.active=prod
```

### 生产环境配置
```bash
# 使用环境变量
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password
export JWT_SECRET=your-secret-key-minimum-256-bits
export REDIS_PASSWORD=redis_password

java -jar app.jar --spring.profiles.active=prod
```

### 在代码中使用配置
```java
@Value("${app.file.upload-path}")
private String uploadPath;

@Value("${jwt.secret}")
private String jwtSecret;
```

## 注意事项

1. **生产环境安全**
   - 必须修改JWT密钥
   - 使用环境变量存储敏感信息
   - 关闭Swagger UI
   - 使用HTTPS

2. **数据库配置**
   - 生产环境使用`ddl-auto: none`
   - 使用连接池优化性能
   - 配置连接超时和空闲超时

3. **Redis配置**
   - 生产环境建议使用密码
   - 配置合适的连接池大小
   - 监控Redis性能

4. **文件上传**
   - 配置合适的文件大小限制
   - 定期清理上传文件
   - 使用对象存储（如OSS）存储大文件

5. **定时任务**
   - 根据实际需求调整线程池大小
   - 监控任务执行情况
   - 生产环境使用JDBC存储任务状态

