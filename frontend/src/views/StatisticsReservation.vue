<template>
  <div class="statistics-reservation-container" v-loading="loading">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约统计</span>
          <div class="header-actions">
            <el-radio-group v-model="timeType" @change="handleTimeTypeChange">
              <el-radio-button label="daily">按日</el-radio-button>
              <el-radio-button label="monthly">按月</el-radio-button>
              <el-radio-button label="semester">按学期</el-radio-button>
            </el-radio-group>
            <el-date-picker
              v-if="timeType === 'daily'"
              v-model="selectedDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadData"
              style="margin-left: 10px"
            />
            <el-date-picker
              v-if="timeType === 'monthly'"
              v-model="selectedYearMonth"
              type="month"
              placeholder="选择年月"
              format="YYYY-MM"
              value-format="YYYY-MM"
              @change="loadData"
              style="margin-left: 10px"
            />
            <el-input
              v-if="timeType === 'semester'"
              v-model="selectedSemester"
              placeholder="输入学期，如：2023-2024-1"
              style="width: 200px; margin-left: 10px"
              @change="loadData"
            />
          </div>
        </div>
      </template>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>预约趋势</span>
            </template>
            <Chart :option="trendOption" height="350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>实验室预约对比</span>
            </template>
            <Chart :option="laboratoryComparisonOption" height="350px" />
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>预约用途分布</span>
            </template>
            <Chart :option="purposeDistributionOption" height="350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>数据表格</span>
            </template>
            <el-table :data="tableData" style="width: 100%" height="350">
              <el-table-column
                v-if="timeType === 'daily'"
                prop="timeSlot"
                label="时间段"
                width="150"
              />
              <el-table-column
                v-if="timeType === 'monthly'"
                prop="date"
                label="日期"
                width="150"
              />
              <el-table-column
                v-if="timeType === 'semester'"
                prop="labName"
                label="实验室"
                width="200"
              />
              <el-table-column prop="count" label="预约数量" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import type { EChartsOption } from 'echarts'
import Chart from '@/components/Chart.vue'
import { statisticsApi } from '@/api/statistics'
import type {
  DailyReservationStatisticsDTO,
  MonthlyReservationStatisticsDTO,
  SemesterReservationStatisticsDTO
} from '@/types/statistics'
import dayjs from '@/utils/date'

const loading = ref(false)
const timeType = ref<'daily' | 'monthly' | 'semester'>('daily')
const selectedDate = ref(dayjs().format('YYYY-MM-DD'))
const selectedYearMonth = ref(dayjs().format('YYYY-MM'))
const selectedSemester = ref('2023-2024-1')
const tableData = ref<any[]>([])

// 预约趋势折线图
const trendOption = ref<EChartsOption>({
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
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ]
        }
      }
    }
  ]
})

// 实验室预约对比柱状图
const laboratoryComparisonOption = ref<EChartsOption>({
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
    type: 'category',
    data: [],
    axisLabel: {
      rotate: 45
    }
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '预约次数',
      type: 'bar',
      data: [],
      itemStyle: {
        color: '#67c23a'
      }
    }
  ]
})

// 预约用途分布饼图
const purposeDistributionOption = ref<EChartsOption>({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '预约用途',
      type: 'pie',
      radius: '60%',
      data: [
        { value: 0, name: '实验教学' },
        { value: 0, name: '科研项目' },
        { value: 0, name: '竞赛培训' },
        { value: 0, name: '其他' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    if (timeType.value === 'daily') {
      if (!selectedDate.value) {
        ElMessage.warning('请选择日期')
        return
      }
      const res = await statisticsApi.getDailyReservationStatistics({
        date: selectedDate.value
      })
      const data = res.data.data
      tableData.value = data

      // 更新趋势图
      trendOption.value = {
        ...trendOption.value,
        xAxis: { type: 'category', data: data.map(item => item.timeSlot) },
        series: [
          {
            ...trendOption.value.series![0],
            data: data.map(item => item.count)
          }
        ]
      }
    } else if (timeType.value === 'monthly') {
      if (!selectedYearMonth.value) {
        ElMessage.warning('请选择年月')
        return
      }
      const res = await statisticsApi.getMonthlyReservationStatistics({
        yearMonth: selectedYearMonth.value
      })
      const data = res.data.data
      tableData.value = data

      // 更新趋势图
      trendOption.value = {
        ...trendOption.value,
        xAxis: { type: 'category', data: data.map(item => item.date) },
        series: [
          {
            ...trendOption.value.series![0],
            data: data.map(item => item.count)
          }
        ]
      }
    } else if (timeType.value === 'semester') {
      if (!selectedSemester.value) {
        ElMessage.warning('请输入学期')
        return
      }
      const res = await statisticsApi.getSemesterReservationStatistics({
        semester: selectedSemester.value
      })
      const data = res.data.data
      tableData.value = data

      // 更新实验室对比图
      laboratoryComparisonOption.value = {
        ...laboratoryComparisonOption.value,
        xAxis: {
          type: 'category',
          data: data.map(item => item.labName),
          axisLabel: { rotate: 45 }
        },
        series: [
          {
            ...laboratoryComparisonOption.value.series![0],
            data: data.map(item => item.reservationCount)
          }
        ]
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载统计数据失败')
  } finally {
    loading.value = false
  }
}

const handleTimeTypeChange = () => {
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.statistics-reservation-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      align-items: center;
    }
  }

  .charts-row {
    margin-top: 20px;
  }
}
</style>

