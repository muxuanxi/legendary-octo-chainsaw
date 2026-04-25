<template>
  <div class="statistics-laboratory-container" v-loading="loading">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实验室使用统计</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadData"
            />
            <el-button type="primary" @click="loadData" style="margin-left: 10px">
              查询
            </el-button>
          </div>
        </div>
      </template>

      <!-- 实验室使用率排行榜 -->
      <el-card class="ranking-card">
        <template #header>
          <span>实验室使用率排行榜</span>
        </template>
        <el-table :data="usageData" style="width: 100%">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="labName" label="实验室名称" width="200" />
          <el-table-column prop="labNumber" label="实验室编号" width="150" />
          <el-table-column prop="totalHours" label="使用时长（小时）" width="150">
            <template #default="{ row }">
              {{ row.totalHours || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="usageRate" label="使用率" width="200">
            <template #default="{ row }">
              <el-progress
                :percentage="row.usageRate || 0"
                :color="getProgressColor(row.usageRate || 0)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="usageRate" label="使用率数值" width="120">
            <template #default="{ row }">
              {{ (row.usageRate || 0).toFixed(2) }}%
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>使用时长统计</span>
            </template>
            <Chart :option="usageDurationOption" height="350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>使用率对比</span>
            </template>
            <Chart :option="usageRateOption" height="350px" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 空闲时间分析 -->
      <el-card class="analysis-card">
        <template #header>
          <span>空闲时间分析</span>
        </template>
        <el-table :data="usageData" style="width: 100%">
          <el-table-column prop="labName" label="实验室名称" width="200" />
          <el-table-column prop="labNumber" label="实验室编号" width="150" />
          <el-table-column label="空闲率" width="200">
            <template #default="{ row }">
              <el-progress
                :percentage="100 - (row.usageRate || 0)"
                :color="getProgressColor(100 - (row.usageRate || 0))"
              />
            </template>
          </el-table-column>
          <el-table-column label="空闲率数值" width="120">
            <template #default="{ row }">
              {{ (100 - (row.usageRate || 0)).toFixed(2) }}%
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { EChartsOption } from 'echarts'
import Chart from '@/components/Chart.vue'
import { statisticsApi } from '@/api/statistics'
import type { LaboratoryUsageStatisticsDTO } from '@/types/statistics'
import dayjs from '@/utils/date'

const loading = ref(false)
const dateRange = ref<[string, string]>([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])
const usageData = ref<LaboratoryUsageStatisticsDTO[]>([])

// 使用时长统计
const usageDurationOption = ref<EChartsOption>({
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
    type: 'value',
    name: '小时'
  },
  series: [
    {
      name: '使用时长',
      type: 'bar',
      data: [],
      itemStyle: {
        color: '#409eff'
      }
    }
  ]
})

// 使用率对比
const usageRateOption = ref<EChartsOption>({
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
    type: 'value',
    name: '使用率(%)',
    max: 100
  },
  series: [
    {
      name: '使用率',
      type: 'bar',
      data: [],
      itemStyle: {
        color: '#67c23a'
      }
    }
  ]
})

// 加载数据
const loadData = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) {
    ElMessage.warning('请选择日期范围')
    return
  }

  loading.value = true
  try {
    const res = await statisticsApi.getLaboratoryUsageStatistics({
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    })
    usageData.value = res.data.data.sort((a, b) => (b.usageRate || 0) - (a.usageRate || 0))

    // 更新使用时长统计图
    usageDurationOption.value = {
      ...usageDurationOption.value,
      xAxis: {
        type: 'category',
        data: usageData.value.map(item => item.labName),
        axisLabel: { rotate: 45 }
      },
      series: [
        {
          ...usageDurationOption.value.series![0],
          data: usageData.value.map(item => item.totalHours || 0)
        }
      ]
    }

    // 更新使用率对比图
    usageRateOption.value = {
      ...usageRateOption.value,
      xAxis: {
        type: 'category',
        data: usageData.value.map(item => item.labName),
        axisLabel: { rotate: 45 }
      },
      series: [
        {
          ...usageRateOption.value.series![0],
          data: usageData.value.map(item => item.usageRate || 0)
        }
      ]
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载统计数据失败')
  } finally {
    loading.value = false
  }
}

const getProgressColor = (percentage: number) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 50) return '#e6a23c'
  return '#f56c6c'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.statistics-laboratory-container {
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

  .ranking-card,
  .analysis-card {
    margin-top: 20px;
  }

  .charts-row {
    margin-top: 20px;
  }
}
</style>

