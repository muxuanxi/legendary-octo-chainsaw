<template>
  <div class="reservation-calendar-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>预约日历</h3>
          <div class="header-actions">
            <el-select v-model="selectedLabId" placeholder="选择实验室" clearable style="width: 200px">
              <el-option
                v-for="lab in laboratoryList"
                :key="lab.id"
                :label="lab.labName"
                :value="lab.id"
              />
            </el-select>
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              format="YYYY-MM"
              value-format="YYYY-MM"
              @change="loadCalendarData"
            />
          </div>
        </div>
      </template>

      <div class="calendar-wrapper" v-loading="loading">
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
                  {{ formatEventTitle(event) }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-calendar>
      </div>

      <!-- 图例 -->
      <div class="legend">
        <el-tag type="info" size="small">待审核</el-tag>
        <el-tag type="success" size="small">已通过</el-tag>
        <el-tag type="danger" size="small">已拒绝</el-tag>
        <el-tag type="warning" size="small">已取消</el-tag>
      </div>
    </el-card>

    <!-- 预约详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border v-if="selectedEvent">
        <el-descriptions-item label="实验室">
          {{ selectedEvent.labName }}
        </el-descriptions-item>
        <el-descriptions-item label="预约人">
          {{ selectedEvent.userName }}
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">
          {{ formatDateTime(selectedEvent.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间">
          {{ formatDateTime(selectedEvent.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getEventTagType(selectedEvent.status)">
            {{ getStatusText(selectedEvent.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用途" v-if="selectedEvent.purpose">
          {{ selectedEvent.purpose }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from '@/utils/date'
import { laboratoryApi } from '@/api/laboratory'
import { reservationApi } from '@/api/reservation'
import type { LaboratoryDetailDTO } from '@/types/laboratory'
import type { ReservationCalendarDTO } from '@/types/reservation'

const loading = ref(false)
const selectedLabId = ref<number | null>(null)
const selectedMonth = ref(dayjs().format('YYYY-MM'))
const currentDate = ref(new Date())
const laboratoryList = ref<LaboratoryDetailDTO[]>([])
const calendarData = ref<ReservationCalendarDTO[]>([])
const detailDialogVisible = ref(false)
const selectedEvent = ref<ReservationCalendarDTO | null>(null)

// 加载实验室列表
const loadLaboratoryList = async () => {
  try {
    const res = await laboratoryApi.getList({ page: 0, size: 100, status: 1 })
    if (res.data) {
      laboratoryList.value = res.data.content
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室列表失败')
  }
}

// 加载日历数据
const loadCalendarData = async () => {
  if (!selectedLabId.value || !selectedMonth.value) {
    calendarData.value = []
    return
  }

  loading.value = true
  try {
    const res = await reservationApi.getCalendar(selectedLabId.value, selectedMonth.value)
    if (res.data) {
      calendarData.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取日历数据失败')
  } finally {
    loading.value = false
  }
}

// 获取日期数字
const getDateNumber = (dateStr: string) => {
  return dayjs(dateStr).date()
}

// 获取指定日期的事件
const getEventsForDate = (dateStr: string) => {
  const date = dayjs(dateStr).format('YYYY-MM-DD')
  return calendarData.value.filter(event => {
    const eventDate = dayjs(event.startTime).format('YYYY-MM-DD')
    return eventDate === date
  })
}

// 格式化事件标题
const formatEventTitle = (event: ReservationCalendarDTO) => {
  const start = dayjs(event.startTime).format('HH:mm')
  const end = dayjs(event.endTime).format('HH:mm')
  return `${start}-${end} ${event.userName}`
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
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
const handleEventClick = (event: ReservationCalendarDTO) => {
  selectedEvent.value = event
  detailDialogVisible.value = true
}

// 监听实验室和月份变化
watch([selectedLabId, selectedMonth], () => {
  if (selectedLabId.value && selectedMonth.value) {
    loadCalendarData()
    currentDate.value = new Date(selectedMonth.value + '-01')
  }
})

onMounted(() => {
  loadLaboratoryList()
  if (selectedLabId.value && selectedMonth.value) {
    loadCalendarData()
  }
})
</script>

<style lang="scss" scoped>
.reservation-calendar-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }

    .header-actions {
      display: flex;
      gap: 15px;
    }
  }

  .calendar-wrapper {
    margin-top: 20px;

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
  }

  .legend {
    margin-top: 20px;
    display: flex;
    gap: 15px;
    justify-content: center;
  }
}
</style>

