<template>
  <div class="calendar-time-picker">
    <!-- 工具栏 -->
    <div class="calendar-toolbar">
      <div class="toolbar-left">
        <el-button-group>
          <el-button
            :type="currentView === 'dayGridMonth' ? 'primary' : 'default'"
            @click="changeView('dayGridMonth')"
          >
            月视图
          </el-button>
          <el-button
            :type="currentView === 'timeGridWeek' ? 'primary' : 'default'"
            @click="changeView('timeGridWeek')"
          >
            周视图
          </el-button>
          <el-button
            :type="currentView === 'timeGridDay' ? 'primary' : 'default'"
            @click="changeView('timeGridDay')"
          >
            日视图
          </el-button>
        </el-button-group>
        
        <el-button-group class="ml-2">
          <el-button @click="prevPeriod">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <el-button @click="today">今天</el-button>
          <el-button @click="nextPeriod">
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </el-button-group>
      </div>
      
      <div class="toolbar-right">
        <el-button @click="refreshCalendar">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-switch
          v-model="enableDrag"
          active-text="拖拽选择"
          class="ml-2"
        />
      </div>
    </div>
    
    <!-- 图例 -->
    <div class="calendar-legend">
      <div class="legend-item">
        <span class="legend-color free"></span>
        <span>空闲</span>
      </div>
      <div class="legend-item">
        <span class="legend-color reserved"></span>
        <span>已预约</span>
      </div>
      <div class="legend-item">
        <span class="legend-color pending"></span>
        <span>审核中</span>
      </div>
      <div class="legend-item">
        <span class="legend-color unavailable"></span>
        <span>不可用</span>
      </div>
    </div>
    
    <!-- FullCalendar -->
    <div class="calendar-container" ref="calendarContainer">
      <FullCalendar
        ref="fullCalendar"
        :options="calendarOptions"
      />
    </div>
    
    <!-- 选中时间段信息 -->
    <el-drawer
      v-model="showTimeSlotDrawer"
      title="预约时间段"
      :size="400"
      :before-close="handleDrawerClose"
    >
      <div v-if="selectedTimeSlot" class="time-slot-info">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="开始时间">
            {{ formatDateTime(selectedTimeSlot.start) }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ formatDateTime(selectedTimeSlot.end) }}
          </el-descriptions-item>
          <el-descriptions-item label="预约时长">
            {{ calculateDuration(selectedTimeSlot.start, selectedTimeSlot.end) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getConflictTagType()">
              {{ getConflictMessage() }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <el-form
          v-if="!conflictResult.hasConflict && ruleValidation.valid"
          :model="reservationForm"
          :rules="reservationRules"
          ref="reservationFormRef"
          class="mt-4"
        >
          <el-form-item label="预约用途" prop="purpose">
            <el-input
              v-model="reservationForm.purpose"
              type="textarea"
              :rows="3"
              placeholder="请输入预约用途"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              提交预约
            </el-button>
            <el-button @click="clearSelection">取消</el-button>
          </el-form-item>
        </el-form>
        
        <el-alert
          v-else
          :title="conflictResult.message || ruleValidation.message"
          type="error"
          :closable="false"
          class="mt-4"
        />
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight, Refresh } from '@element-plus/icons-vue'
import FullCalendar from '@fullcalendar/vue3'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import interactionPlugin from '@fullcalendar/interaction'
import zhCnLocale from '@fullcalendar/core/locales/zh-cn'
import type { CalendarOptions, EventInput, DateSelectArg, EventClickArg, EventDropArg } from '@fullcalendar/core'
// FullCalendar CSS会在main.ts中全局导入
import type { CalendarEvent, SelectedTimeSlot, ReservationRule, ConflictCheckResult } from '@/types/calendar'
import { ReservationStatus, TimeSlotStatus } from '@/types/calendar'
import { 
  getStatusColor, 
  checkTimeConflict, 
  validateReservationRule,
  formatTimeSlot,
  convertToCalendarEvent
} from '@/utils/calendar'
import dayjs, { formatDateTime } from '@/utils/date'

// Props
interface Props {
  labId: number
  events?: CalendarEvent[]
  reservationRule?: ReservationRule
  height?: string | number
}

const props = withDefaults(defineProps<Props>(), {
  events: () => [],
  reservationRule: () => ({
    minDuration: 30,
    maxDuration: 480,
    minAdvanceBooking: 0,
    maxAdvanceBooking: 43200, // 30天
    allowedDays: [0, 1, 2, 3, 4, 5, 6],
    allowedHours: { start: 8, end: 22 }
  }),
  height: 'auto'
})

// Emits
const emit = defineEmits<{
  select: [slot: SelectedTimeSlot]
  submit: [data: { start: Date; end: Date; purpose?: string }]
  refresh: []
  eventClick: [event: CalendarEvent]
}>()

// Refs
const fullCalendar = ref()
const calendarContainer = ref<HTMLElement>()
const reservationFormRef = ref()
const showTimeSlotDrawer = ref(false)
const selectedTimeSlot = ref<SelectedTimeSlot | null>(null)
const currentView = ref<CalendarOptions['initialView']>('timeGridWeek')
const enableDrag = ref(true)
const submitting = ref(false)

// 表单数据
const reservationForm = ref({
  purpose: ''
})

// 表单验证规则
const reservationRules = {
  purpose: [
    { required: true, message: '请输入预约用途', trigger: 'blur' },
    { min: 5, max: 200, message: '预约用途长度在 5 到 200 个字符', trigger: 'blur' }
  ]
}

// 冲突检测结果
const conflictResult = ref<ConflictCheckResult>({
  hasConflict: false,
  conflicts: []
})

// 规则验证结果
const ruleValidation = ref<{ valid: boolean; message?: string }>({
  valid: true
})

// 计算属性
const calendarEvents = computed<EventInput[]>(() => {
  return props.events.map(event => ({
    id: String(event.id),
    title: event.title,
    start: event.start,
    end: event.end,
    backgroundColor: event.backgroundColor,
    borderColor: event.borderColor,
    textColor: event.textColor,
    extendedProps: event.extendedProps || event,
    classNames: [`status-${event.status}`]
  }))
})

// FullCalendar配置
const calendarOptions = computed<CalendarOptions>(() => ({
  plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
  initialView: currentView.value,
  headerToolbar: false,
  height: props.height,
  locale: zhCnLocale,
  firstDay: 1, // 周一作为第一天
  slotMinTime: '08:00:00',
  slotMaxTime: '22:00:00',
  slotDuration: '00:30:00',
  slotLabelInterval: '01:00:00',
  allDaySlot: false,
  editable: enableDrag.value,
  selectable: true,
  selectMirror: true,
  dayMaxEvents: true,
  weekends: true,
  events: calendarEvents.value,
  select: handleDateSelect,
  eventClick: handleEventClick,
  eventDrop: handleEventDrop,
  eventResize: handleEventResize,
  selectConstraint: {
    start: new Date(),
    end: dayjs().add(30, 'day').toDate()
  },
  eventConstraint: {
    start: new Date(),
    end: dayjs().add(30, 'day').toDate()
  },
  eventDidMount: handleEventDidMount,
  eventClassNames: (arg) => {
    const status = arg.event.extendedProps?.status
    return [`status-${status}`]
  }
}))

// 方法
function changeView(view: CalendarOptions['initialView']) {
  if (view) {
    currentView.value = view
    const calendarApi = fullCalendar.value?.getApi()
    if (calendarApi) {
      calendarApi.changeView(view)
    }
  }
}

function prevPeriod() {
  const calendarApi = fullCalendar.value?.getApi()
  if (calendarApi) {
    calendarApi.prev()
  }
}

function nextPeriod() {
  const calendarApi = fullCalendar.value?.getApi()
  if (calendarApi) {
    calendarApi.next()
  }
}

function today() {
  const calendarApi = fullCalendar.value?.getApi()
  if (calendarApi) {
    calendarApi.today()
  }
}

function refreshCalendar() {
  emit('refresh')
  const calendarApi = fullCalendar.value?.getApi()
  if (calendarApi) {
    calendarApi.refetchEvents()
  }
  ElMessage.success('刷新成功')
}

// 处理日期选择
function handleDateSelect(selectInfo: DateSelectArg) {
  const start = selectInfo.start
  const end = selectInfo.end
  
  // 验证规则
  ruleValidation.value = validateReservationRule(start, end, props.reservationRule)
  
  if (!ruleValidation.value.valid) {
    ElMessage.warning(ruleValidation.value.message || '时间段不符合预约规则')
    selectInfo.view.calendar.unselect()
    return
  }
  
  // 检测冲突
  conflictResult.value = checkTimeConflict(start, end, props.events)
  
  if (conflictResult.value.hasConflict) {
    ElMessage.warning(conflictResult.value.message || '时间段冲突')
    selectInfo.view.calendar.unselect()
    return
  }
  
  // 保存选中的时间段
  selectedTimeSlot.value = {
    start,
    end,
    labId: props.labId
  }
  
  // 显示抽屉
  showTimeSlotDrawer.value = true
  
  // 触发选择事件
  emit('select', selectedTimeSlot.value)
  
  // 取消默认选择
  selectInfo.view.calendar.unselect()
}

// 处理事件点击
function handleEventClick(clickInfo: EventClickArg) {
  const event = clickInfo.event
  const extendedProps = event.extendedProps as any
  
  const calendarEvent: CalendarEvent = {
    id: event.id,
    title: event.title,
    start: event.start || new Date(),
    end: event.end || new Date(),
    status: extendedProps?.status || ReservationStatus.APPROVED,
    ...extendedProps
  }
  
  emit('eventClick', calendarEvent)
}

// 处理事件拖拽
function handleEventDrop(dropInfo: EventDropArg) {
  if (!enableDrag.value) {
    dropInfo.revert()
    return
  }
  
  const start = dropInfo.event.start || new Date()
  const end = dropInfo.event.end || new Date()
  
  // 验证规则
  ruleValidation.value = validateReservationRule(start, end, props.reservationRule)
  
  if (!ruleValidation.value.valid) {
    ElMessage.warning(ruleValidation.value.message || '时间段不符合预约规则')
    dropInfo.revert()
    return
  }
  
  // 检测冲突
  conflictResult.value = checkTimeConflict(start, end, props.events, dropInfo.event.id)
  
  if (conflictResult.value.hasConflict) {
    ElMessage.warning(conflictResult.value.message || '时间段冲突')
    dropInfo.revert()
    return
  }
  
  ElMessage.success('时间段已更新')
}

// 处理事件调整大小
function handleEventResize(resizeInfo: any) {
  if (!enableDrag.value) {
    resizeInfo.revert()
    return
  }
  
  const start = resizeInfo.event.start || new Date()
  const end = resizeInfo.event.end || new Date()
  
  // 验证规则
  ruleValidation.value = validateReservationRule(start, end, props.reservationRule)
  
  if (!ruleValidation.value.valid) {
    ElMessage.warning(ruleValidation.value.message || '时间段不符合预约规则')
    resizeInfo.revert()
    return
  }
  
  // 检测冲突
  conflictResult.value = checkTimeConflict(start, end, props.events, resizeInfo.event.id)
  
  if (conflictResult.value.hasConflict) {
    ElMessage.warning(conflictResult.value.message || '时间段冲突')
    resizeInfo.revert()
    return
  }
  
  ElMessage.success('时间段已更新')
}

// 处理事件挂载
function handleEventDidMount(arg: any) {
  const status = arg.event.extendedProps?.status
  const colors = getStatusColor(status)
  
  // 设置事件颜色
  arg.el.style.backgroundColor = colors.backgroundColor
  arg.el.style.borderColor = colors.borderColor
  arg.el.style.color = colors.textColor
}

// 计算时长
function calculateDuration(start: Date, end: Date): string {
  const minutes = dayjs(end).diff(dayjs(start), 'minute')
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  
  if (hours > 0) {
    return `${hours}小时${mins}分钟`
  }
  return `${mins}分钟`
}

// 获取冲突标签类型
function getConflictTagType(): string {
  if (conflictResult.value.hasConflict) {
    return 'danger'
  }
  if (!ruleValidation.value.valid) {
    return 'warning'
  }
  return 'success'
}

// 获取冲突消息
function getConflictMessage(): string {
  if (conflictResult.value.hasConflict) {
    return conflictResult.value.message || '时间段冲突'
  }
  if (!ruleValidation.value.valid) {
    return ruleValidation.value.message || '不符合预约规则'
  }
  return '可用'
}

// 提交预约
async function handleSubmit() {
  if (!reservationFormRef.value || !selectedTimeSlot.value) {
    return
  }
  
  await reservationFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      submitting.value = true
      try {
        emit('submit', {
          start: selectedTimeSlot.value.start,
          end: selectedTimeSlot.value.end,
          purpose: reservationForm.value.purpose
        })
        
        ElMessage.success('预约提交成功')
        clearSelection()
      } catch (error) {
        console.error('提交预约失败:', error)
        ElMessage.error('提交预约失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 清除选择
function clearSelection() {
  selectedTimeSlot.value = null
  showTimeSlotDrawer.value = false
  reservationForm.value.purpose = ''
  conflictResult.value = { hasConflict: false, conflicts: [] }
  ruleValidation.value = { valid: true }
}

// 处理抽屉关闭
function handleDrawerClose(done: () => void) {
  clearSelection()
  done()
}

// 键盘快捷键
function handleKeydown(event: KeyboardEvent) {
  // Ctrl/Cmd + 方向键切换视图
  if ((event.ctrlKey || event.metaKey) && event.key === 'ArrowLeft') {
    event.preventDefault()
    prevPeriod()
  } else if ((event.ctrlKey || event.metaKey) && event.key === 'ArrowRight') {
    event.preventDefault()
    nextPeriod()
  } else if ((event.ctrlKey || event.metaKey) && event.key === 'ArrowUp') {
    event.preventDefault()
    today()
  }
  
  // ESC关闭抽屉
  if (event.key === 'Escape' && showTimeSlotDrawer.value) {
    clearSelection()
  }
}

// 监听事件变化
watch(() => props.events, () => {
  nextTick(() => {
    const calendarApi = fullCalendar.value?.getApi()
    if (calendarApi) {
      calendarApi.refetchEvents()
    }
  })
}, { deep: true })

// 生命周期
onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<style lang="scss" scoped>
.calendar-time-picker {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  
  .calendar-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    background: var(--el-bg-color);
    border-bottom: 1px solid var(--el-border-color-lighter);
    
    .toolbar-left {
      display: flex;
      align-items: center;
    }
    
    .toolbar-right {
      display: flex;
      align-items: center;
    }
  }
  
  .calendar-legend {
    display: flex;
    gap: 24px;
    padding: 12px 16px;
    background: var(--el-bg-color-page);
    border-bottom: 1px solid var(--el-border-color-lighter);
    
    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      
      .legend-color {
        width: 16px;
        height: 16px;
        border-radius: 2px;
        
        &.free {
          background-color: #67c23a;
        }
        
        &.reserved {
          background-color: #f56c6c;
        }
        
        &.pending {
          background-color: #e6a23c;
        }
        
        &.unavailable {
          background-color: #c0c4cc;
        }
      }
    }
  }
  
  .calendar-container {
    flex: 1;
    padding: 16px;
    overflow: auto;
    
    :deep(.fc) {
      height: 100%;
      
      .fc-toolbar {
        margin-bottom: 1em;
      }
      
      .fc-event {
        cursor: pointer;
        border-radius: 4px;
        
        &.status-0,
        &.status-pending {
          background-color: #e6a23c;
          border-color: #e6a23c;
        }
        
        &.status-1,
        &.status-reserved {
          background-color: #f56c6c;
          border-color: #f56c6c;
        }
        
        &.status-free {
          background-color: #67c23a;
          border-color: #67c23a;
        }
        
        &.status-unavailable {
          background-color: #c0c4cc;
          border-color: #c0c4cc;
        }
      }
      
      .fc-timegrid-slot {
        cursor: pointer;
        
        &:hover {
          background-color: var(--el-fill-color-light);
        }
      }
      
      .fc-selectable {
        cursor: crosshair;
      }
    }
  }
  
  .time-slot-info {
    .mt-4 {
      margin-top: 16px;
    }
  }
}

.ml-2 {
  margin-left: 8px;
}
</style>

