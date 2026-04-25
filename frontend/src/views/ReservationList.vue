<template>
  <div class="reservation-list-container">
    <el-card>
      <template #header>
        <h3>我的预约</h3>
      </template>

      <!-- 状态选项卡 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="已通过" name="1" />
        <el-tab-pane label="已拒绝" name="2" />
        <el-tab-pane label="已取消" name="3" />
      </el-tabs>

      <!-- 预约列表 -->
      <div class="reservation-list" v-loading="loading">
        <el-card
          v-for="reservation in reservationList"
          :key="reservation.id"
          class="reservation-card"
          shadow="hover"
        >
          <template #header>
            <div class="card-header">
              <div>
                <h4>{{ reservation.labName }}</h4>
                <el-tag :type="getStatusTagType(reservation.status)" size="small">
                  {{ getStatusText(reservation.status) }}
                </el-tag>
              </div>
              <div class="card-actions">
                <el-button
                  v-if="canCancel(reservation)"
                  type="danger"
                  link
                  size="small"
                  @click="handleCancel(reservation)"
                >
                  取消
                </el-button>
                <el-button
                  v-if="canEdit(reservation)"
                  type="primary"
                  link
                  size="small"
                  @click="handleEdit(reservation)"
                >
                  修改
                </el-button>
                <el-button type="info" link size="small" @click="handleViewDetail(reservation.id)">
                  详情
                </el-button>
              </div>
            </div>
          </template>
          <div class="card-content">
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="实验室编号">
                {{ reservation.labNumber }}
              </el-descriptions-item>
              <el-descriptions-item label="预约时间">
                {{ formatTimeRange(reservation) }}
              </el-descriptions-item>
              <el-descriptions-item label="预约用途" :span="2">
                {{ reservation.purpose || '无' }}
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                {{ formatDateTime(reservation.createTime) }}
              </el-descriptions-item>
              <el-descriptions-item label="审批时间" v-if="reservation.approveTime">
                {{ formatDateTime(reservation.approveTime) }}
              </el-descriptions-item>
              <el-descriptions-item label="审批人" v-if="reservation.approverName">
                {{ reservation.approverName }}
              </el-descriptions-item>
              <el-descriptions-item label="审批备注" v-if="reservation.approveRemark" :span="2">
                {{ reservation.approveRemark }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
        <el-empty v-if="!loading && reservationList.length === 0" description="暂无预约记录" />
      </div>
    </el-card>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from '@/utils/date'
import { reservationApi } from '@/api/reservation'
import type { ReservationDetailDTO } from '@/types/reservation'

const router = useRouter()

const loading = ref(false)
const activeTab = ref('all')
const reservationList = ref<ReservationDetailDTO[]>([])

// 加载预约列表
const loadReservations = async () => {
  loading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : Number(activeTab.value)
    const res = await reservationApi.getMyReservations({ status })
    if (res.data) {
      reservationList.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取预约列表失败')
  } finally {
    loading.value = false
  }
}

// 标签切换
const handleTabChange = () => {
  loadReservations()
}

// 格式化时间范围
const formatTimeRange = (reservation: ReservationDetailDTO) => {
  const start = dayjs(reservation.startTime).format('YYYY-MM-DD HH:mm')
  const end = dayjs(reservation.endTime).format('YYYY-MM-DD HH:mm')
  return `${start} - ${end}`
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

// 获取状态标签类型
const getStatusTagType = (status: number) => {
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

// 是否可以取消
const canCancel = (reservation: ReservationDetailDTO) => {
  return reservation.status !== 3 && dayjs(reservation.startTime).isAfter(dayjs())
}

// 是否可以编辑
const canEdit = (reservation: ReservationDetailDTO) => {
  return reservation.status === 0 && dayjs(reservation.startTime).isAfter(dayjs())
}

// 取消预约
const handleCancel = async (reservation: ReservationDetailDTO) => {
  try {
    await ElMessageBox.confirm(`确定要取消预约 "${reservation.labName}" 吗？`, '提示', {
      type: 'warning'
    })
    await reservationApi.cancel(reservation.id)
    ElMessage.success('取消成功')
    loadReservations()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  }
}

// 编辑预约
const handleEdit = (reservation: ReservationDetailDTO) => {
  router.push(`/reservations/${reservation.id}/edit`)
}

// 查看详情
const handleViewDetail = (id: number) => {
  router.push(`/reservations/${id}`)
}

onMounted(() => {
  loadReservations()
})
</script>

<style lang="scss" scoped>
.reservation-list-container {
  padding: 20px;

  .reservation-list {
    margin-top: 20px;

    .reservation-card {
      margin-bottom: 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        h4 {
          margin: 0 10px 0 0;
          display: inline-block;
        }

        .card-actions {
          display: flex;
          gap: 10px;
        }
      }

      .card-content {
        margin-top: 15px;
      }
    }
  }
}
</style>

