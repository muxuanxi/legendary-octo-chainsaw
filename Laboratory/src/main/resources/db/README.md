# 数据库设计文档

## 数据库概述

- **数据库名**: lab_reservation
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci
- **存储引擎**: InnoDB

## 表结构说明

### 1. 角色表 (lab_role)

存储系统角色信息，包括管理员、教师、学生等角色。

**字段说明**:
- `permissions`: JSON格式存储权限列表
- `status`: 0-禁用，1-启用
- 使用软删除机制

**索引**:
- `idx_role_code`: 角色编码唯一索引
- `idx_status`: 状态索引
- `idx_deleted`: 软删除索引

### 2. 用户表 (lab_user)

存储用户基本信息，包括学生、教师、管理员。

**字段说明**:
- `password`: 使用BCrypt加密存储
- `user_number`: 学号/工号，唯一
- `role_id`: 外键关联角色表
- `status`: 0-禁用，1-启用

**索引**:
- `idx_username`: 用户名唯一索引
- `idx_user_number`: 学号/工号唯一索引
- `idx_email`: 邮箱索引
- `idx_phone`: 电话索引
- `idx_role_id`: 角色ID索引
- `idx_status`: 状态索引
- `idx_deleted`: 软删除索引
- `idx_create_time`: 创建时间索引

**外键约束**:
- `role_id` → `lab_role(id)`

### 3. 实验室表 (laboratory)

存储实验室基本信息。

**字段说明**:
- `equipment_info`: JSON格式存储设备信息摘要
- `admin_id`: 实验室管理员ID，可为空
- `status`: 0-关闭，1-开放

**索引**:
- `idx_lab_number`: 实验室编号唯一索引
- `idx_lab_name`: 实验室名称索引
- `idx_status`: 状态索引
- `idx_admin_id`: 管理员ID索引
- `idx_deleted`: 软删除索引

**外键约束**:
- `admin_id` → `lab_user(id)`

### 4. 设备表 (equipment)

存储设备详细信息。

**字段说明**:
- `quantity`: 总数量
- `available_quantity`: 可用数量（总数量 - 借用数量 - 维修数量）
- `status`: 0-故障，1-正常，2-维修中
- `warranty_period`: 保修期限（月）

**索引**:
- `idx_lab_id`: 实验室ID索引
- `idx_equipment_number`: 设备编号唯一索引
- `idx_equipment_name`: 设备名称索引
- `idx_status`: 状态索引
- `idx_deleted`: 软删除索引

**外键约束**:
- `lab_id` → `laboratory(id)`

### 5. 预约记录表 (reservation)

存储实验室预约记录。

**字段说明**:
- `status`: 0-待审核，1-已通过，2-已拒绝，3-已取消
- `approver_id`: 审批人ID，可为空
- 时间范围检查：`end_time > start_time`

**索引**:
- `idx_user_id`: 用户ID索引
- `idx_lab_id`: 实验室ID索引
- `idx_start_time`: 开始时间索引
- `idx_end_time`: 结束时间索引
- `idx_status`: 状态索引
- `idx_approver_id`: 审批人ID索引
- `idx_create_time`: 创建时间索引
- `idx_deleted`: 软删除索引
- `idx_time_range`: 时间范围复合索引（用于查询时间冲突）

**外键约束**:
- `user_id` → `lab_user(id)`
- `lab_id` → `laboratory(id)`
- `approver_id` → `lab_user(id)`

### 6. 设备借用表 (equipment_borrow)

存储设备借用记录。

**字段说明**:
- `status`: 0-借用中，1-已归还，2-逾期
- 时间检查：`expected_return_time > borrow_time`

**索引**:
- `idx_equipment_id`: 设备ID索引
- `idx_user_id`: 用户ID索引
- `idx_borrow_time`: 借用时间索引
- `idx_expected_return_time`: 预计归还时间索引
- `idx_status`: 状态索引
- `idx_deleted`: 软删除索引

**外键约束**:
- `equipment_id` → `equipment(id)`
- `user_id` → `lab_user(id)`

### 7. 设备维修记录表 (equipment_repair)

存储设备维修记录。

**字段说明**:
- `status`: 0-维修中，1-已完成，2-已取消
- `repair_cost`: 维修费用（DECIMAL类型，精确到分）

**索引**:
- `idx_equipment_id`: 设备ID索引
- `idx_repair_time`: 维修时间索引
- `idx_status`: 状态索引
- `idx_deleted`: 软删除索引

**外键约束**:
- `equipment_id` → `equipment(id)`

### 8. 系统日志表 (system_log)

存储系统操作日志。

**字段说明**:
- `request_params`: JSON格式存储请求参数
- `execution_time`: 执行时间（毫秒）
- 不使用软删除（日志需要永久保存）

**索引**:
- `idx_user_id`: 用户ID索引
- `idx_operation`: 操作类型索引
- `idx_operation_time`: 操作时间索引
- `idx_ip_address`: IP地址索引
- `idx_request_method`: 请求方法索引

**外键约束**:
- `user_id` → `lab_user(id)`

### 9. 消息通知表 (notification)

存储系统消息通知。

**字段说明**:
- `type`: 0-系统消息，1-预约提醒，2-审批通知，3-归还提醒
- `is_read`: 0-未读，1-已读
- `related_id`: 关联的业务ID（如预约ID）

**索引**:
- `idx_user_id`: 用户ID索引
- `idx_type`: 消息类型索引
- `idx_is_read`: 是否已读索引
- `idx_send_time`: 发送时间索引
- `idx_related_id`: 关联ID索引
- `idx_deleted`: 软删除索引
- `idx_user_read`: 用户和已读状态复合索引（用于查询未读消息）

**外键约束**:
- `user_id` → `lab_user(id)`

## 设计特点

### 1. 软删除机制

除系统日志表外，所有业务表都包含 `deleted` 字段：
- `0`: 未删除
- `1`: 已删除

查询时需要添加 `WHERE deleted = 0` 条件。

### 2. 乐观锁机制

所有业务表都包含 `version` 字段，用于实现乐观锁：
- 更新时检查版本号
- 版本号不匹配则更新失败
- 防止并发更新冲突

### 3. 索引设计

- **主键索引**: 所有表都有自增主键
- **唯一索引**: 用户名、学号、实验室编号、设备编号等
- **外键索引**: 所有外键字段都建立索引
- **查询索引**: 根据常用查询条件建立索引
- **复合索引**: 针对多条件查询建立复合索引

### 4. 外键约束

- 使用外键保证数据完整性
- 删除策略：
  - `ON DELETE RESTRICT`: 限制删除（有子记录时不能删除）
  - `ON DELETE CASCADE`: 级联删除（删除父记录时删除子记录）
  - `ON DELETE SET NULL`: 设置为空（删除父记录时子记录外键设为NULL）

### 5. 数据类型选择

- **BIGINT**: ID字段，支持大量数据
- **VARCHAR**: 字符串字段，根据实际长度设置
- **TEXT**: 长文本字段
- **DATETIME**: 日期时间字段
- **TIME**: 时间字段（开放时间、关闭时间）
- **DATE**: 日期字段（购买日期）
- **TINYINT**: 状态字段、布尔字段
- **INT**: 数量、版本号等
- **DECIMAL**: 金额字段（精确到分）
- **JSON**: 复杂数据结构（权限、设备信息、请求参数）

## 使用说明

### 1. 创建数据库

```bash
mysql -u root -p < schema.sql
```

### 2. 初始化数据

```bash
mysql -u root -p < init-data.sql
```

### 3. 在Spring Boot中配置

确保 `application.yml` 中的数据库连接配置正确：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lab_reservation?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

## 注意事项

1. **密码加密**: 用户密码必须使用BCrypt加密后存储
2. **时间冲突检查**: 预约时需要检查时间是否冲突
3. **设备数量管理**: 借用和归还时需要更新设备的可用数量
4. **日志清理**: 系统日志表会不断增长，需要定期清理旧数据
5. **索引维护**: 定期分析表，优化索引使用
6. **备份策略**: 建议定期备份数据库

