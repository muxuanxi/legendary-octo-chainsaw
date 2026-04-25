<template>
  <div class="laboratory-detail-container" v-loading="loading">
    <el-card v-if="laboratory">
      <template #header>
        <div class="card-header">
          <h3>{{ laboratory.labName }}</h3>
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

      <el-tabs v-model="activeTab" type="card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="实验室名称">
              {{ laboratory.labName }}
            </el-descriptions-item>
            <el-descriptions-item label="实验室编号">
              {{ laboratory.labNumber }}
            </el-descriptions-item>
            <el-descriptions-item label="容量">
              {{ laboratory.capacity }}人
            </el-descriptions-item>
            <el-descriptions-item label="位置">
              {{ laboratory.location || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="开放时间">
              {{ laboratory.availableTime || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="laboratory.status === 1 ? 'success' : 'danger'">
                {{ laboratory.status === 1 ? '开放' : '关闭' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="管理员">
              {{ laboratory.adminName || '未设置' }}
            </el-descriptions-item>
            <el-descriptions-item label="描述" :span="2">
              {{ laboratory.description || '暂无描述' }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 设备信息 -->
          <div class="equipment-section" v-if="equipmentList.length > 0">
            <h4>设备列表</h4>
            <el-table :data="equipmentList" border>
              <el-table-column type="index" label="序号" width="60" align="center" />
              <el-table-column prop="name" label="设备名称" />
              <el-table-column prop="model" label="型号" />
              <el-table-column prop="quantity" label="数量" width="100" align="center" />
              <el-table-column prop="available" label="可用数量" width="100" align="center" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getEquipmentStatusType(row.status)">
                    {{ getEquipmentStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 预约时间表 -->
        <el-tab-pane label="预约时间表" name="schedule">
          <div class="schedule-header">
            <el-date-picker
              v-model="selectedDate"
              type="date"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadSchedule"
            />
          </div>
          <LaboratoryCalendar
            :lab-id="labId"
            :date="selectedDate"
            @event-click="handleEventClick"
          />
        </el-tab-pane>

        <!-- 使用统计 -->
        <el-tab-pane label="使用统计" name="statistics" v-if="isAdmin">
          <div class="statistics-header">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              @change="loadStatistics"
            />
          </div>
          <div class="statistics-chart" v-if="statisticsData.length > 0">
            <Chart :option="chartOption" height="400px" />
          </div>
          <el-empty v-else description="暂无统计数据" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from '@/utils/date'
import { laboratoryApi } from '@/api/laboratory'
import { useUserStore } from '@/stores'
import LaboratoryCalendar from '@/components/LaboratoryCalendar.vue'
import Chart from '@/components/Chart.vue'
import type { LaboratoryDetailDTO, EquipmentInfo, LaboratoryStatisticsDTO } from '@/types/laboratory'
import type { EChartsOption } from 'echarts'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('info')
const labId = computed(() => Number(route.params.id))
const laboratory = ref<LaboratoryDetailDTO | null>(null)
const equipmentList = ref<EquipmentInfo[]>([])
const selectedDate = ref(dayjs().format('YYYY-MM-DD'))
const dateRange = ref<[string, string]>([
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
])
const statisticsData = ref<LaboratoryStatisticsDTO[]>([])

const isAdmin = computed(() => {
  return userStore.userInfo?.roleCode === 'ADMIN'
})

// 加载实验室详情
const loadLaboratoryDetail = async () => {
  loading.value = true
  try {
    const res = await laboratoryApi.getById(labId.value)
    if (res.data) {
      laboratory.value = res.data
      // 解析设备信息
      if (res.data.equipmentInfo) {
        try {
          equipmentList.value = JSON.parse(res.data.equipmentInfo)
        } catch (e) {
          equipmentList.value = []
        }
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室详情失败')
  } finally {
    loading.value = false
  }
}

// 加载预约时间表
const loadSchedule = () => {
  // 由LaboratoryCalendar组件内部处理
}

// 加载统计数据
const loadStatistics = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) return

  try {
    const res = await laboratoryApi.getStatistics(dateRange.value[0], dateRange.value[1])
    if (res.data) {
      statisticsData.value = res.data.filter(item => item.labId === labId.value)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取统计数据失败')
  }
}

// 图表配置
const chartOption = computed<EChartsOption>(() => {
  if (statisticsData.value.length === 0) {
    return {}
  }

  const data = statisticsData.value[0]
  return {
    title: {
      text: '使用统计',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: ['总预约次数', '总使用时长(小时)', '使用率(%)']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '统计值',
        type: 'bar',
        data: [data.totalReservations, data.totalHours, data.usageRate.toFixed(2)],
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
})

// 获取设备状态类型
const getEquipmentStatusType = (status?: number) => {
  const typeMap: Record<number, string> = {
    0: 'danger',
    1: 'success',
    2: 'warning'
  }
  return typeMap[status || 1] || 'success'
}

// 获取设备状态文本
const getEquipmentStatusText = (status?: number) => {
  const textMap: Record<number, string> = {
    0: '故障',
    1: '正常',
    2: '维修中'
  }
  return textMap[status || 1] || '正常'
}

// 事件点击
const handleEventClick = (event: any) => {
  ElMessage.info(`预约人：${event.userName}，用途：${event.purpose || '无'}`)
}

// 编辑
const handleEdit = () => {
  router.push(`/laboratories/${labId.value}/edit`)
}

// 返回
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadLaboratoryDetail()
  if (isAdmin.value) {
    loadStatistics()
  }
})
</script>

<style lang="scss" scoped>
.laboratory-detail-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .equipment-section {
    margin-top: 30px;

    h4 {
      margin-bottom: 15px;
      font-size: 16px;
      font-weight: 600;
    }
  }

  .schedule-header,
  .statistics-header {
    margin-bottom: 20px;
    display: flex;
    justify-content: flex-end;
  }

  .statistics-chart {
    height: 400px;
  }
}
</style>

