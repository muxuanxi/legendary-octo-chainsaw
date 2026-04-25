# 数据库ER关系图说明

## 实体关系图

```
┌─────────────┐
│  lab_role   │
│  (角色表)    │
└──────┬──────┘
       │ 1
       │
       │ N
┌──────▼──────┐
│  lab_user   │
│  (用户表)    │
└───┬────┬────┘
    │ 1  │ 1
    │    │
    │ N  │ N
    │    │
┌───▼────▼────┐      ┌──────────────┐
│ reservation │      │  laboratory  │
│ (预约记录表) │      │  (实验室表)   │
└─────────────┘      └──────┬───────┘
                             │ 1
                             │
                             │ N
                      ┌──────▼───────┐
                      │  equipment   │
                      │  (设备表)    │
                      └───┬──────┬───┘
                          │ 1    │ 1
                          │      │
                          │ N    │ N
                    ┌─────▼──┐  ┌▼──────────────┐
                    │equipment│  │equipment_borrow│
                    │_repair  │  │ (设备借用表)   │
                    │(维修表) │  └───────────────┘
                    └────────┘

┌─────────────┐      ┌──────────────┐
│ system_log  │      │ notification  │
│ (系统日志表) │      │ (消息通知表)  │
└─────────────┘      └──────────────┘
```

## 表关系说明

### 核心关系

1. **lab_role (1) ──< (N) lab_user**
   - 一个角色可以有多个用户
   - 一个用户只能有一个角色
   - 外键：`lab_user.role_id` → `lab_role.id`

2. **lab_user (1) ──< (N) reservation**
   - 一个用户可以有多条预约记录
   - 一条预约记录属于一个用户
   - 外键：`reservation.user_id` → `lab_user.id`

3. **laboratory (1) ──< (N) reservation**
   - 一个实验室可以有多条预约记录
   - 一条预约记录属于一个实验室
   - 外键：`reservation.lab_id` → `laboratory.id`

4. **lab_user (1) ──< (N) laboratory**
   - 一个用户可以管理多个实验室（管理员）
   - 一个实验室有一个管理员
   - 外键：`laboratory.admin_id` → `lab_user.id` (可为NULL)

5. **laboratory (1) ──< (N) equipment**
   - 一个实验室可以有多台设备
   - 一台设备属于一个实验室
   - 外键：`equipment.lab_id` → `laboratory.id`

6. **equipment (1) ──< (N) equipment_borrow**
   - 一台设备可以有多条借用记录
   - 一条借用记录属于一台设备
   - 外键：`equipment_borrow.equipment_id` → `equipment.id`

7. **lab_user (1) ──< (N) equipment_borrow**
   - 一个用户可以有多条借用记录
   - 一条借用记录属于一个用户
   - 外键：`equipment_borrow.user_id` → `lab_user.id`

8. **equipment (1) ──< (N) equipment_repair**
   - 一台设备可以有多条维修记录
   - 一条维修记录属于一台设备
   - 外键：`equipment_repair.equipment_id` → `equipment.id`

9. **lab_user (1) ──< (N) reservation (审批关系)**
   - 一个用户可以审批多条预约记录
   - 一条预约记录有一个审批人（可为NULL）
   - 外键：`reservation.approver_id` → `lab_user.id` (可为NULL)

10. **lab_user (1) ──< (N) system_log**
    - 一个用户可以有多条操作日志
    - 一条日志属于一个用户（可为NULL，系统操作）
    - 外键：`system_log.user_id` → `lab_user.id` (可为NULL)

11. **lab_user (1) ──< (N) notification**
    - 一个用户可以有多条消息通知
    - 一条通知属于一个用户
    - 外键：`notification.user_id` → `lab_user.id`

## 业务逻辑关系

### 预约流程

1. 用户（学生/教师）创建预约 → `reservation` 表
2. 管理员/教师审批 → 更新 `reservation.status` 和 `approver_id`
3. 预约通过后，用户使用实验室

### 设备借用流程

1. 用户申请借用设备 → `equipment_borrow` 表
2. 更新 `equipment.available_quantity`（减少可用数量）
3. 用户归还设备 → 更新 `equipment_borrow.status` 和 `actual_return_time`
4. 更新 `equipment.available_quantity`（增加可用数量）

### 设备维修流程

1. 设备故障 → 更新 `equipment.status = 2`（维修中）
2. 创建维修记录 → `equipment_repair` 表
3. 维修完成 → 更新 `equipment_repair.status = 1` 和 `complete_time`
4. 更新 `equipment.status = 1`（正常）

### 消息通知流程

1. 系统事件触发 → 创建 `notification` 记录
2. 用户查看消息 → 更新 `notification.is_read = 1`
3. 用户删除消息 → 软删除 `notification.deleted = 1`

## 数据完整性约束

### 检查约束

1. **reservation表**: `end_time > start_time`（结束时间必须晚于开始时间）
2. **equipment_borrow表**: `expected_return_time > borrow_time`（预计归还时间必须晚于借用时间）

### 唯一约束

1. `lab_user.username` - 用户名唯一
2. `lab_user.user_number` - 学号/工号唯一
3. `lab_role.role_code` - 角色编码唯一
4. `laboratory.lab_number` - 实验室编号唯一
5. `equipment.equipment_number` - 设备编号唯一

### 外键约束

所有外键关系都设置了适当的删除策略：
- **RESTRICT**: 有子记录时不能删除父记录（用户、实验室、设备）
- **CASCADE**: 删除父记录时删除子记录（通知）
- **SET NULL**: 删除父记录时子记录外键设为NULL（管理员、审批人）

## 索引策略

### 主键索引
- 所有表都有自增主键，作为聚簇索引

### 唯一索引
- 用户名、学号、实验室编号、设备编号等业务唯一字段

### 普通索引
- 外键字段（提高JOIN性能）
- 状态字段（常用查询条件）
- 时间字段（时间范围查询）

### 复合索引
- `reservation(start_time, end_time)` - 时间范围查询
- `notification(user_id, is_read)` - 查询用户未读消息

## 性能优化建议

1. **分区策略**: `system_log` 表可以按时间分区
2. **归档策略**: 定期归档历史日志和通知
3. **缓存策略**: 角色、实验室等基础数据可以缓存
4. **读写分离**: 日志表可以只写不读，查询走从库

