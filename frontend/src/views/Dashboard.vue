<template>
  <div class="dashboard-container" v-loading="loading">
    <!-- 统计数据卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.todayReservations || 0 }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.pendingReservations || 0 }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.activeBorrows || 0 }}</div>
              <div class="stat-label">设备借用</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6" :xl="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ (dashboardData.laboratoryUsageRate || 0).toFixed(1) }}%</div>
              <div class="stat-label">使用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <el-card>
          <template #header>
            <span>预约趋势</span>
          </template>
          <Chart :option="reservationTrendOption" height="300px" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
        <el-card>
          <template #header>
            <span>实验室使用率</span>
          </template>
          <Chart :option="laboratoryUsageOption" height="300px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 设备借用排名 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>设备借用排名</span>
          </template>
          <Chart :option="equipmentBorrowOption" height="300px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日预约列表 -->
    <el-card class="reservation-list-card">
      <template #header>
        <span>今日预约</span>
      </template>
      <el-table :data="todayReservations" style="width: 100%">
        <el-table-column prop="labName" label="实验室" width="150" />
        <el-table-column prop="userName" label="预约人" width="120" />
        <el-table-column label="时间" width="200">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }} - {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Clock, Box, TrendCharts } from '@element-plus/icons-vue'
import type { EChartsOption } from 'echarts'
import Chart from '@/components/Chart.vue'
import { statisticsApi } from '@/api/statistics'
import { reservationApi } from '@/api/reservation'
import type { DashboardStatisticsDTO } from '@/types/statistics'
import type { ReservationDetailDTO } from '@/types/reservation'
import dayjs from '@/utils/date'

const loading = ref(false)
const dashboardData = ref<DashboardStatisticsDTO>({
  todayReservations: 0,
  pendingReservations: 0,
  activeBorrows: 0,
  laboratoryUsageRate: 0,
  totalLaboratories: 0,
  totalEquipments: 0,
  totalUsers: 0
})
const todayReservations = ref<ReservationDetailDTO[]>([])

// 预约趋势图
const reservationTrendOption = ref<EChartsOption>({
  tooltip: {
    trigger: 'axis'
  },
  xAxis: {
    type: 'category',
    data: []
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '预约数',
      type: 'line',
      smooth: true,
      data: [],
      itemStyle: {
        color: '#409eff'
      }
    }
  ]
})

// 实验室使用率环形图
const laboratoryUsageOption = ref<EChartsOption>({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c}% ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '使用率',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 20,
          fontWeight: 'bold'
        }
      },
      data: []
    }
  ]
})

// 设备借用排名条形图
const equipmentBorrowOption = ref<EChartsOption>({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'value'
  },
  yAxis: {
    type: 'category',
    data: []
  },
  series: [
    {
      name: '借用次数',
      type: 'bar',
      data: [],
      itemStyle: {
        color: '#67c23a'
      }
    }
  ]
})

// 加载仪表板数据
const loadDashboardData = async () => {
  loading.value = true
  try {
    const res = await statisticsApi.getDashboardStatistics()
    dashboardData.value = res.data.data

    // 加载最近7天的预约趋势
    const dates = []
    const counts = []
    for (let i = 6; i >= 0; i--) {
      const date = dayjs().subtract(i, 'day').format('YYYY-MM-DD')
      dates.push(date)
      // 这里简化处理，实际应该调用API获取每日数据
      counts.push(Math.floor(Math.random() * 20))
    }
    reservationTrendOption.value = {
      ...reservationTrendOption.value,
      xAxis: { type: 'category', data: dates },
      series: [{ ...reservationTrendOption.value.series![0], data: counts }]
    }

    // 加载实验室使用率（示例数据）
    laboratoryUsageOption.value = {
      ...laboratoryUsageOption.value,
      series: [
        {
          ...laboratoryUsageOption.value.series![0],
          data: [
            { value: dashboardData.value.laboratoryUsageRate, name: '已使用' },
            { value: 100 - dashboardData.value.laboratoryUsageRate, name: '空闲' }
          ]
        }
      ]
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载仪表板数据失败')
  } finally {
    loading.value = false
  }
}

// 加载今日预约列表
const loadTodayReservations = async () => {
  try {
    const today = dayjs().format('YYYY-MM-DD')
    const res = await reservationApi.getReservationList({
      startDate: today,
      endDate: today,
      page: 1,
      size: 10
    })
    todayReservations.value = res.data.data.records || []
  } catch (error: any) {
    ElMessage.error(error.message || '加载今日预约失败')
  }
}

// 加载设备借用排名（示例数据）
const loadEquipmentBorrowRanking = async () => {
  try {
    const endDate = dayjs().format('YYYY-MM-DD')
    const startDate = dayjs().subtract(30, 'day').format('YYYY-MM-DD')
    const res = await statisticsApi.getEquipmentUsageStatistics({
      startDate,
      endDate
    })
    const data = res.data.data.slice(0, 10).sort((a, b) => b.borrowCount - a.borrowCount)
    equipmentBorrowOption.value = {
      ...equipmentBorrowOption.value,
      yAxis: {
        type: 'category',
        data: data.map(item => item.equipmentName)
      },
      series: [
        {
          ...equipmentBorrowOption.value.series![0],
          data: data.map(item => item.borrowCount)
        }
      ]
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载设备借用排名失败')
  }
}

const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const formatTime = (dateTime: string) => {
  return dayjs(dateTime).format('HH:mm')
}

const getStatusType = (status: number) => {
  const types: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status: number) => {
  const texts: Record<number, string> = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝',
    3: '已取消'
  }
  return texts[status] || '未知'
}

onMounted(() => {
  loadDashboardData()
  loadTodayReservations()
  loadEquipmentBorrowRanking()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 20px;

  .stats-cards {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        padding: 10px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
          font-size: 24px;
          margin-right: 15px;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
            margin-bottom: 5px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
  }

  .charts-row {
    margin-bottom: 20px;
  }

  .reservation-list-card {
    margin-top: 20px;
  }
}
</style>

