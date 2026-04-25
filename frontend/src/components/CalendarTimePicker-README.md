# CalendarTimePicker 组件使用说明

## 功能特性

1. **多视图支持**
   - 月视图（dayGridMonth）
   - 周视图（timeGridWeek）
   - 日视图（timeGridDay）

2. **预约状态显示**
   - 空闲（绿色）
   - 已预约（红色）
   - 审核中（橙色）
   - 不可用（灰色）

3. **交互功能**
   - 点击空闲时间段选中预约
   - 拖拽选择时间段
   - 拖拽调整已有预约时间
   - 调整预约时长

4. **键盘快捷键**
   - `Ctrl/Cmd + ←` - 上一时间段
   - `Ctrl/Cmd + →` - 下一时间段
   - `Ctrl/Cmd + ↑` - 回到今天
   - `ESC` - 关闭抽屉

5. **时间冲突检测**
   - 自动检测时间段冲突
   - 显示冲突信息
   - 阻止冲突预约

6. **预约规则验证**
   - 最少预约时长
   - 最大预约时长
   - 最少提前预约时间
   - 最多提前预约时间
   - 允许预约的星期
   - 允许预约的时间段

7. **响应式设计**
   - 适配不同屏幕尺寸
   - 移动端友好

## 使用方法

### 基础用法

```vue
<template>
  <CalendarTimePicker
    :lab-id="labId"
    :events="events"
    :reservation-rule="reservationRule"
    @select="handleSelect"
    @submit="handleSubmit"
    @refresh="handleRefresh"
    @event-click="handleEventClick"
  />
</template>

<script setup lang="ts">
import { ref } from 'vue'
import CalendarTimePicker from '@/components/CalendarTimePicker.vue'
import type { CalendarEvent, SelectedTimeSlot, ReservationRule } from '@/types/calendar'
import { ReservationStatus } from '@/types/calendar'

const labId = ref(1)

const events = ref<CalendarEvent[]>([
  {
    id: 1,
    title: '已预约',
    start: '2024-01-15T09:00:00',
    end: '2024-01-15T11:00:00',
    status: ReservationStatus.APPROVED,
    labId: 1,
    labName: '实验室A'
  }
])

const reservationRule: ReservationRule = {
  minDuration: 30,        // 最少30分钟
  maxDuration: 480,       // 最多8小时
  minAdvanceBooking: 0,   // 可以立即预约
  maxAdvanceBooking: 43200, // 最多提前30天
  allowedDays: [1, 2, 3, 4, 5], // 周一到周五
  allowedHours: { start: 8, end: 22 } // 8点到22点
}

function handleSelect(slot: SelectedTimeSlot) {
  console.log('选中时间段:', slot)
}

function handleSubmit(data: { start: Date; end: Date; purpose?: string }) {
  console.log('提交预约:', data)
  // 调用API创建预约
}

function handleRefresh() {
  console.log('刷新日历')
  // 重新加载预约数据
}

function handleEventClick(event: CalendarEvent) {
  console.log('点击事件:', event)
}
</script>
```

### 从API加载数据

```vue
<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { reservationApi } from '@/api/reservation'
import { convertToCalendarEvent } from '@/utils/calendar'
import { ReservationStatus } from '@/types/calendar'

const labId = ref(1)
const events = ref<CalendarEvent[]>([])

async function loadReservations() {
  try {
    const response = await reservationApi.getCalendarData(labId.value)
    events.value = response.data.map((item: any) => 
      convertToCalendarEvent(item, ReservationStatus.APPROVED)
    )
  } catch (error) {
    console.error('加载预约数据失败:', error)
  }
}

function handleRefresh() {
  loadReservations()
}

onMounted(() => {
  loadReservations()
})
</script>
```

## Props

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| labId | number | - | 实验室ID（必填） |
| events | CalendarEvent[] | [] | 日历事件列表 |
| reservationRule | ReservationRule | 见下方 | 预约规则 |
| height | string \| number | 'auto' | 日历高度 |

### ReservationRule 默认值

```typescript
{
  minDuration: 30,           // 最少预约时长（分钟）
  maxDuration: 480,          // 最大预约时长（分钟）
  minAdvanceBooking: 0,      // 最少提前预约时间（分钟）
  maxAdvanceBooking: 43200,  // 最多提前预约时间（分钟，30天）
  allowedDays: [0, 1, 2, 3, 4, 5, 6], // 允许预约的星期（0-6，0为周日）
  allowedHours: { start: 8, end: 22 }  // 允许预约的时间段（小时）
}
```

## Events

| 事件名 | 参数 | 说明 |
|--------|------|------|
| select | slot: SelectedTimeSlot | 选中时间段时触发 |
| submit | data: { start: Date; end: Date; purpose?: string } | 提交预约时触发 |
| refresh | - | 刷新按钮点击时触发 |
| eventClick | event: CalendarEvent | 点击事件时触发 |

## 类型定义

### CalendarEvent

```typescript
interface CalendarEvent {
  id: string | number
  title: string
  start: Date | string
  end: Date | string
  status: ReservationStatus | TimeSlotStatus
  labId?: number
  labName?: string
  userId?: number
  userName?: string
  purpose?: string
  backgroundColor?: string
  borderColor?: string
  textColor?: string
  extendedProps?: Record<string, any>
}
```

### SelectedTimeSlot

```typescript
interface SelectedTimeSlot {
  start: Date
  end: Date
  labId: number
}
```

### ReservationRule

```typescript
interface ReservationRule {
  minDuration?: number  // 最少预约时长（分钟）
  maxDuration?: number  // 最大预约时长（分钟）
  minAdvanceBooking?: number  // 最少提前预约时间（分钟）
  maxAdvanceBooking?: number  // 最多提前预约时间（分钟）
  allowedDays?: number[]  // 允许预约的星期（0-6，0为周日）
  allowedHours?: { start: number; end: number }  // 允许预约的时间段（小时）
}
```

## 样式定制

组件使用CSS变量，可以通过覆盖变量来自定义样式：

```scss
.calendar-time-picker {
  // 自定义工具栏样式
  .calendar-toolbar {
    background: #f5f7fa;
  }
  
  // 自定义事件颜色
  :deep(.fc-event.status-reserved) {
    background-color: #f56c6c;
  }
}
```

## 注意事项

1. **依赖安装**
   ```bash
   npm install @fullcalendar/vue3 @fullcalendar/core @fullcalendar/daygrid @fullcalendar/timegrid @fullcalendar/interaction
   ```

2. **时区处理**
   - 组件使用本地时区
   - 确保API返回的时间格式正确

3. **性能优化**
   - 大量事件时建议使用虚拟滚动
   - 可以按需加载事件数据

4. **移动端适配**
   - 在小屏幕上建议使用日视图
   - 可以禁用拖拽功能

5. **冲突检测**
   - 只检测已通过（APPROVED）的预约
   - 待审核（PENDING）的预约不参与冲突检测

## 完整示例

```vue
<template>
  <div class="reservation-page">
    <el-card>
      <template #header>
        <h3>实验室预约</h3>
      </template>
      
      <CalendarTimePicker
        :lab-id="labId"
        :events="events"
        :reservation-rule="reservationRule"
        height="600px"
        @select="handleSelect"
        @submit="handleSubmit"
        @refresh="handleRefresh"
        @event-click="handleEventClick"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import CalendarTimePicker from '@/components/CalendarTimePicker.vue'
import { reservationApi } from '@/api/reservation'
import type { CalendarEvent, SelectedTimeSlot } from '@/types/calendar'
import { ReservationStatus } from '@/types/calendar'
import { convertToCalendarEvent } from '@/utils/calendar'

const labId = ref(1)
const events = ref<CalendarEvent[]>([])

const reservationRule = {
  minDuration: 30,
  maxDuration: 480,
  minAdvanceBooking: 0,
  maxAdvanceBooking: 43200,
  allowedDays: [1, 2, 3, 4, 5],
  allowedHours: { start: 8, end: 22 }
}

async function loadReservations() {
  try {
    const response = await reservationApi.getCalendarData(labId.value)
    events.value = response.data.map((item: any) => 
      convertToCalendarEvent(item, ReservationStatus.APPROVED)
    )
  } catch (error) {
    console.error('加载预约数据失败:', error)
  }
}

function handleSelect(slot: SelectedTimeSlot) {
  console.log('选中时间段:', slot)
}

async function handleSubmit(data: { start: Date; end: Date; purpose?: string }) {
  try {
    await reservationApi.create({
      labId: labId.value,
      startTime: data.start.toISOString(),
      endTime: data.end.toISOString(),
      purpose: data.purpose
    })
    ElMessage.success('预约成功')
    await loadReservations()
  } catch (error) {
    console.error('预约失败:', error)
    ElMessage.error('预约失败')
  }
}

function handleRefresh() {
  loadReservations()
}

function handleEventClick(event: CalendarEvent) {
  console.log('点击事件:', event)
}

onMounted(() => {
  loadReservations()
})
</script>
```

