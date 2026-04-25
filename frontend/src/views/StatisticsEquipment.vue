<template>
  <div class="statistics-equipment-container" v-loading="loading">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备使用统计</span>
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

      <!-- 设备借用次数排名 -->
      <el-card class="ranking-card">
        <template #header>
          <span>设备借用次数排名</span>
        </template>
        <el-table :data="usageData" style="width: 100%">
          <el-table-column type="index" label="排名" width="80" />
          <el-table-column prop="equipmentName" label="设备名称" width="200" />
          <el-table-column prop="equipmentNumber" label="设备编号" width="150" />
          <el-table-column prop="borrowCount" label="借用次数" width="150">
            <template #default="{ row }">
              <el-tag type="success">{{ row.borrowCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="totalHours" label="使用时长（小时）" width="150">
            <template #default="{ row }">
              {{ row.totalHours || 0 }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>设备借用次数排名</span>
            </template>
            <Chart :option="borrowCountOption" height="350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
          <el-card>
            <template #header>
              <span>设备使用时长统计</span>
            </template>
            <Chart :option="usageDurationOption" height="350px" />
          </el-card>
        </el-col>
      </el-row>

      <!-- 设备使用率分析 -->
      <el-card class="analysis-card">
        <template #header>
          <span>设备使用率分析</span>
        </template>
        <el-table :data="usageData" style="width: 100%">
          <el-table-column prop="equipmentName" label="设备名称" width="200" />
          <el-table-column prop="equipmentNumber" label="设备编号" width="150" />
          <el-table-column prop="borrowCount" label="借用次数" width="150" />
          <el-table-column prop="totalHours" label="使用时长（小时）" width="150" />
          <el-table-column label="平均每次使用时长" width="180">
            <template #default="{ row }">
              {{
                row.borrowCount > 0
                  ? (row.totalHours / row.borrowCount).toFixed(2)
                  : 0
              }}
              小时
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 维修记录统计 -->
      <el-card class="repair-card">
        <template #header>
          <span>维修记录统计</span>
        </template>
        <el-alert
          title="维修记录统计功能需要从设备维修接口获取数据"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        />
        <el-table :data="repairData" style="width: 100%">
          <el-table-column prop="equipmentName" label="设备名称" width="200" />
          <el-table-column prop="repairCount" label="维修次数" width="150" />
          <el-table-column prop="totalCost" label="维修费用" width="150">
            <template #default="{ row }">
              ¥{{ row.totalCost || 0 }}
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
import type { EquipmentUsageStatisticsDTO } from '@/types/statistics'
import dayjs from '@/utils/date'

const loading = ref(false)
const dateRange = ref<[string, string]>([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])
const usageData = ref<EquipmentUsageStatisticsDTO[]>([])
const repairData = ref<any[]>([])

// 设备借用次数排名
const borrowCountOption = ref<EChartsOption>({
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
        color: '#409eff'
      }
    }
  ]
})

// 设备使用时长统计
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
    const res = await statisticsApi.getEquipmentUsageStatistics({
      startDate: dateRange.value[0],
      endDate: dateRange.value[1]
    })
    usageData.value = res.data.data.sort((a, b) => b.borrowCount - a.borrowCount)

    // 更新借用次数排名图（取前10名）
    const top10 = usageData.value.slice(0, 10)
    borrowCountOption.value = {
      ...borrowCountOption.value,
      yAxis: {
        type: 'category',
        data: top10.map(item => item.equipmentName)
      },
      series: [
        {
          ...borrowCountOption.value.series![0],
          data: top10.map(item => item.borrowCount)
        }
      ]
    }

    // 更新使用时长统计图（取前10名）
    usageDurationOption.value = {
      ...usageDurationOption.value,
      xAxis: {
        type: 'category',
        data: top10.map(item => item.equipmentName),
        axisLabel: { rotate: 45 }
      },
      series: [
        {
          ...usageDurationOption.value.series![0],
          data: top10.map(item => item.totalHours || 0)
        }
      ]
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载统计数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.statistics-equipment-container {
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
  .analysis-card,
  .repair-card {
    margin-top: 20px;
  }

  .charts-row {
    margin-top: 20px;
  }
}
</style>

