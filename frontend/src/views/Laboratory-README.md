# 实验室相关组件说明

## 已创建的组件

### 1. LaboratoryList.vue - 实验室列表页面

**功能特性**:
- ✅ 卡片视图和表格视图切换
- ✅ 搜索功能（按实验室名称、位置）
- ✅ 筛选功能（按状态）
- ✅ 点击卡片/行查看详情
- ✅ 管理员显示编辑和删除按钮
- ✅ 分页功能
- ✅ 响应式布局

**路由**: `/laboratories`

**权限**: 需要登录

**使用方式**:
```vue
<router-link to="/laboratories">实验室列表</router-link>
```

---

### 2. LaboratoryDetail.vue - 实验室详情页面

**功能特性**:
- ✅ Tab分页显示（基本信息、预约时间表、使用统计）
- ✅ 显示实验室基本信息（使用Descriptions组件）
- ✅ 显示实验室设备列表（表格展示）
- ✅ 显示实验室预约时间表（日历视图）
- ✅ 显示实验室使用统计图表（ECharts）
- ✅ 管理员可编辑

**路由**: `/laboratories/:id`

**权限**: 需要登录

**使用方式**:
```vue
<router-link :to="`/laboratories/${labId}`">查看详情</router-link>
```

---

### 3. LaboratoryEdit.vue - 实验室编辑页面

**功能特性**:
- ✅ 表单编辑所有字段
- ✅ 设备管理子组件（动态添加/删除设备）
- ✅ 时间设置组件（TimePicker）
- ✅ 支持创建和编辑两种模式
- ✅ 表单验证

**路由**: 
- 创建：`/laboratories/new`
- 编辑：`/laboratories/:id/edit`

**权限**: 需要ADMIN角色

**使用方式**:
```vue
<router-link to="/laboratories/new">添加实验室</router-link>
<router-link :to="`/laboratories/${labId}/edit`">编辑</router-link>
```

---

### 4. LaboratoryCalendar.vue - 实验室预约日历组件

**功能特性**:
- ✅ 使用Element Plus Calendar组件
- ✅ 显示已预约时间段（标签形式）
- ✅ 点击时间段可查看预约详情
- ✅ 时间表视图（Timeline组件）
- ✅ 状态标签显示（待审核、已通过、已拒绝、已取消）

**使用方式**:
```vue
<LaboratoryCalendar
  :lab-id="labId"
  :date="selectedDate"
  @event-click="handleEventClick"
/>
```

---

## TypeScript类型定义

### types/laboratory.ts

定义了以下类型：
- `Laboratory` - 实验室信息
- `LaboratoryDetailDTO` - 实验室详情DTO
- `LaboratoryCreateData` - 实验室创建数据
- `LaboratoryUpdateData` - 实验室更新数据
- `LaboratoryQueryParams` - 实验室查询参数
- `AvailableLaboratoryParams` - 可用实验室查询参数
- `LaboratoryScheduleDTO` - 实验室预约时间表
- `LaboratoryStatisticsDTO` - 实验室使用统计
- `EquipmentInfo` - 设备信息
- `CalendarEvent` - 日历事件

---

## API接口

### api/laboratory.ts

提供了完整的实验室相关API：
- `create()` - 添加实验室
- `update()` - 修改实验室信息
- `delete()` - 删除实验室
- `getById()` - 获取实验室详情
- `getList()` - 分页查询实验室列表
- `getAvailable()` - 查询可用实验室
- `getSchedule()` - 获取实验室预约时间表
- `getStatistics()` - 实验室使用统计

---

## 路由配置

所有组件已添加到路由配置中：

```typescript
{
  path: '/laboratories',
  name: 'LaboratoryList',
  component: () => import('@/views/LaboratoryList.vue'),
  meta: { title: '实验室列表' }
},
{
  path: '/laboratories/new',
  name: 'LaboratoryNew',
  component: () => import('@/views/LaboratoryEdit.vue'),
  meta: { title: '添加实验室', requiresRole: 'ADMIN' }
},
{
  path: '/laboratories/:id',
  name: 'LaboratoryDetail',
  component: () => import('@/views/LaboratoryDetail.vue'),
  meta: { title: '实验室详情' }
},
{
  path: '/laboratories/:id/edit',
  name: 'LaboratoryEdit',
  component: () => import('@/views/LaboratoryEdit.vue'),
  meta: { title: '编辑实验室', requiresRole: 'ADMIN' }
}
```

---

## 组件依赖

### 使用的Element Plus组件
- `el-card` - 卡片容器
- `el-table` - 表格
- `el-form` - 表单
- `el-input` - 输入框
- `el-button` - 按钮
- `el-tag` - 标签
- `el-pagination` - 分页
- `el-calendar` - 日历
- `el-timeline` - 时间线
- `el-descriptions` - 描述列表
- `el-tabs` - 标签页
- `el-date-picker` - 日期选择器
- `el-time-picker` - 时间选择器
- `el-select` - 选择器
- `el-input-number` - 数字输入框

### 使用的自定义组件
- `Chart` - ECharts图表组件
- `LaboratoryCalendar` - 实验室预约日历组件

---

## 使用注意事项

1. **权限控制**: 
   - 编辑和删除功能需要ADMIN角色
   - 使用`useUserStore`获取用户信息判断权限

2. **数据格式**:
   - 设备信息使用JSON格式存储
   - 时间格式使用ISO 8601格式

3. **响应式设计**:
   - 卡片视图支持响应式布局（xs/sm/md/lg）
   - 表格视图支持固定列

4. **错误处理**:
   - 所有API调用都包含错误处理
   - 使用ElMessage显示错误信息

5. **用户体验**:
   - 所有操作都有loading状态
   - 成功/失败都有提示信息
   - 删除操作有确认对话框

---

## 样式说明

所有组件都使用了：
- Element Plus组件库
- SCSS样式
- 响应式设计
- 统一的UI风格
- 卡片悬停效果
- 过渡动画

