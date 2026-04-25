<template>
  <div class="laboratory-calendar-container">
    <el-calendar v-model="currentDate">
      <template #date-cell="{ data }">
        <div class="calendar-cell">
          <div class="date-number">{{ getDateNumber(data.day) }}</div>
          <div class="events-list">
            <el-tag
              v-for="(event, index) in getEventsForDate(data.day)"
              :key="index"
              :type="getEventTagType(event.status)"
              size="small"
              class="event-tag"
              @click.stop="handleEventClick(event)"
            >
              {{ formatEventTime(event) }}
            </el-tag>
          </div>
        </div>
      </template>
    </el-calendar>

    <!-- 时间表视图 -->
    <div class="schedule-list" v-if="scheduleList.length > 0">
      <h4>预约时间表</h4>
      <el-timeline>
        <el-timeline-item
          v-for="(schedule, index) in scheduleList"
          :key="index"
          :timestamp="formatScheduleTime(schedule)"
          placement="top"
        >
          <el-card>
            <p><strong>预约人：</strong>{{ schedule.userName }}</p>
            <p v-if="schedule.purpose"><strong>用途：</strong>{{ schedule.purpose }}</p>
            <el-tag :type="getStatusTagType(schedule.status)" size="small">
              {{ getStatusText(schedule.status) }}
            </el-tag>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>
    <el-empty v-else description="该日期暂无预约" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from '@/utils/date'
import { laboratoryApi } from '@/api/laboratory'
import type { LaboratoryScheduleDTO } from '@/types/laboratory'

interface Props {
  labId: number
  date: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
  eventClick: [event: LaboratoryScheduleDTO]
}>()

const currentDate = ref(new Date())
const scheduleList = ref<LaboratoryScheduleDTO[]>([])

// 加载预约时间表
const loadSchedule = async () => {
  try {
    const res = await laboratoryApi.getSchedule(props.labId, props.date)
    if (res.data) {
      scheduleList.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取预约时间表失败')
  }
}

// 获取日期数字
const getDateNumber = (dateStr: string) => {
  return dayjs(dateStr).date()
}

// 获取指定日期的事件
const getEventsForDate = (dateStr: string) => {
  const date = dayjs(dateStr).format('YYYY-MM-DD')
  return scheduleList.value.filter(event => {
    const eventDate = dayjs(event.startTime).format('YYYY-MM-DD')
    return eventDate === date
  })
}

// 格式化事件时间
const formatEventTime = (event: LaboratoryScheduleDTO) => {
  const start = dayjs(event.startTime).format('HH:mm')
  const end = dayjs(event.endTime).format('HH:mm')
  return `${start}-${end}`
}

// 格式化时间表时间
const formatScheduleTime = (schedule: LaboratoryScheduleDTO) => {
  const start = dayjs(schedule.startTime).format('HH:mm')
  const end = dayjs(schedule.endTime).format('HH:mm')
  return `${start} - ${end}`
}

// 获取事件标签类型
const getEventTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'danger',
    3: 'warning'
  }
  return typeMap[status] || 'info'
}

// 获取状态标签类型
const getStatusTagType = (status: number) => {
  return getEventTagType(status)
}

// 获取状态文本
const getStatusText = (status: number) => {
  const textMap: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝',
    3: '已取消'
  }
  return textMap[status] || '未知'
}

// 事件点击
const handleEventClick = (event: LaboratoryScheduleDTO) => {
  emit('eventClick', event)
}

// 监听日期变化
watch(
  () => props.date,
  () => {
    if (props.date) {
      currentDate.value = new Date(props.date)
      loadSchedule()
    }
  },
  { immediate: true }
)

onMounted(() => {
  if (props.date) {
    currentDate.value = new Date(props.date)
    loadSchedule()
  }
})
</script>

<style lang="scss" scoped>
.laboratory-calendar-container {
  .calendar-cell {
    height: 100%;
    padding: 5px;

    .date-number {
      font-weight: bold;
      margin-bottom: 5px;
    }

    .events-list {
      display: flex;
      flex-direction: column;
      gap: 3px;

      .event-tag {
        cursor: pointer;
        width: 100%;
        text-align: center;
        font-size: 11px;
      }
    }
  }

  .schedule-list {
    margin-top: 30px;

    h4 {
      margin-bottom: 20px;
      font-size: 16px;
      font-weight: 600;
    }
  }
}
</style>

