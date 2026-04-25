<template>
  <div class="equipment-detail-container" v-loading="loading">
    <el-card v-if="equipment">
      <template #header>
        <div class="card-header">
          <h3>设备详情</h3>
          <div>
            <el-button @click="goBack">返回</el-button>
            <el-button
              v-if="isAdmin"
              type="primary"
              @click="handleEdit"
            >
              编辑
            </el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="设备名称">
              {{ equipment.equipmentName }}
            </el-descriptions-item>
            <el-descriptions-item label="设备编号">
              {{ equipment.equipmentNumber }}
            </el-descriptions-item>
            <el-descriptions-item label="设备型号">
              {{ equipment.equipmentModel || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="所属实验室">
              {{ equipment.labName }}
            </el-descriptions-item>
            <el-descriptions-item label="总数量">
              {{ equipment.quantity }}
            </el-descriptions-item>
            <el-descriptions-item label="可用数量">
              <el-tag :type="equipment.availableQuantity > 0 ? 'success' : 'danger'">
                {{ equipment.availableQuantity }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTagType(equipment.status)">
                {{ getStatusText(equipment.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="购买日期">
              {{ equipment.purchaseDate || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="保修期限">
              {{ equipment.warrantyPeriod ? `${equipment.warrantyPeriod}个月` : '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">
              {{ equipment.description || '无' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>

        <el-tab-pane label="借用记录" name="borrow">
          <el-table :data="borrowRecords" border stripe v-loading="borrowLoading">
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="userName" label="借用人" width="120" />
            <el-table-column prop="borrowTime" label="借用时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.borrowTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="expectedReturnTime" label="预计归还" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.expectedReturnTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="actualReturnTime" label="实际归还" width="180">
              <template #default="{ row }">
                {{ row.actualReturnTime ? formatDateTime(row.actualReturnTime) : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getBorrowStatusTagType(row.status)">
                  {{ getBorrowStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="borrowPurpose" label="借用用途" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="使用统计" name="statistics">
          <div class="statistics-content">
            <el-form :inline="true" :model="statisticsForm" style="margin-bottom: 20px">
              <el-form-item label="开始日期">
                <el-date-picker
                  v-model="statisticsForm.startDate"
                  type="date"
                  placeholder="选择开始日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item label="结束日期">
                <el-date-picker
                  v-model="statisticsForm.endDate"
                  type="date"
                  placeholder="选择结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadStatistics">查询</el-button>
              </el-form-item>
            </el-form>

            <div v-if="statisticsData" class="chart-container">
              <v-chart :option="chartOption" style="height: 400px" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import dayjs from '@/utils/date'
import { equipmentApi } from '@/api/equipment'
import { useUserStore } from '@/stores'
import type { EquipmentDetailDTO, EquipmentBorrowRecordDTO, EquipmentStatisticsDTO } from '@/types/equipment'

use([
  CanvasRenderer,
  BarChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const borrowLoading = ref(false)
const equipmentId = computed(() => Number(route.params.id))
const equipment = ref<EquipmentDetailDTO | null>(null)
const borrowRecords = ref<EquipmentBorrowRecordDTO[]>([])
const statisticsData = ref<EquipmentStatisticsDTO | null>(null)
const activeTab = ref('info')

const isAdmin = computed(() => {
  return userStore.userInfo?.roleCode === 'ADMIN'
})

const statisticsForm = reactive({
  startDate: dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  endDate: dayjs().format('YYYY-MM-DD')
})

// 加载设备详情
const loadEquipmentDetail = async () => {
  loading.value = true
  try {
    const res = await equipmentApi.getById(equipmentId.value)
    if (res.data) {
      equipment.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取设备详情失败')
  } finally {
    loading.value = false
  }
}

// 加载借用记录
const loadBorrowRecords = async () => {
  borrowLoading.value = true
  try {
    const res = await equipmentApi.getBorrowRecords({
      equipmentId: equipmentId.value
    })
    if (res.data) {
      borrowRecords.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取借用记录失败')
  } finally {
    borrowLoading.value = false
  }
}

// 加载统计
const loadStatistics = async () => {
  if (!statisticsForm.startDate || !statisticsForm.endDate) {
    ElMessage.warning('请选择日期范围')
    return
  }

  try {
    const res = await equipmentApi.getStatistics(
      statisticsForm.startDate,
      statisticsForm.endDate
    )
    if (res.data) {
      const data = res.data.find(s => s.equipmentId === equipmentId.value)
      statisticsData.value = data || null
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取统计数据失败')
  }
}

// 图表配置
const chartOption = computed(() => {
  if (!statisticsData.value) {
    return {
      title: {
        text: '设备使用统计',
        left: 'center'
      },
      tooltip: {},
      xAxis: {
        type: 'category',
        data: []
      },
      yAxis: {
        type: 'value'
      },
      series: []
    }
  }

  return {
    title: {
      text: '设备使用统计',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['借用次数', '维修次数'],
      top: 30
    },
    xAxis: {
      type: 'category',
      data: ['统计']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '借用次数',
        type: 'bar',
        data: [statisticsData.value.borrowCount],
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '维修次数',
        type: 'bar',
        data: [statisticsData.value.repairCount],
        itemStyle: { color: '#E6A23C' }
      }
    ]
  }
})

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

// 获取状态标签类型
const getStatusTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'danger',
    1: 'success',
    2: 'warning'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const textMap: Record<number, string> = {
    0: '故障',
    1: '正常',
    2: '维修中'
  }
  return textMap[status] || '未知'
}

// 获取借用状态标签类型
const getBorrowStatusTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取借用状态文本
const getBorrowStatusText = (status: number) => {
  const textMap: Record<number, string> = {
    0: '借用中',
    1: '已归还',
    2: '逾期'
  }
  return textMap[status] || '未知'
}

// 编辑设备
const handleEdit = () => {
  router.push(`/equipments/${equipmentId.value}/edit`)
}

// 返回
const goBack = () => {
  router.back()
}

// 监听标签切换
watch(activeTab, (newTab) => {
  if (newTab === 'borrow' && borrowRecords.value.length === 0) {
    loadBorrowRecords()
  } else if (newTab === 'statistics' && !statisticsData.value) {
    loadStatistics()
  }
})

onMounted(() => {
  loadEquipmentDetail()
})
</script>

<style lang="scss" scoped>
.equipment-detail-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .statistics-content {
    .chart-container {
      margin-top: 20px;
    }
  }
}
</style>

