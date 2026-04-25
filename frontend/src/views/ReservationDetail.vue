<template>
  <div class="reservation-detail-container" v-loading="loading">
    <el-card v-if="reservation">
      <template #header>
        <div class="card-header">
          <h3>预约详情</h3>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="预约人">
          {{ reservation.userName }}
        </el-descriptions-item>
        <el-descriptions-item label="实验室">
          {{ reservation.labName }}
        </el-descriptions-item>
        <el-descriptions-item label="实验室编号">
          {{ reservation.labNumber }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(reservation.status)">
            {{ getStatusText(reservation.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">
          {{ formatDateTime(reservation.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间">
          {{ formatDateTime(reservation.endTime) }}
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

      <div class="actions" v-if="canCancel || canEdit">
        <el-button v-if="canCancel" type="danger" @click="handleCancel">取消预约</el-button>
        <el-button v-if="canEdit" type="primary" @click="handleEdit">修改预约</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from '@/utils/date'
import { reservationApi } from '@/api/reservation'
import type { ReservationDetailDTO } from '@/types/reservation'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const reservationId = computed(() => Number(route.params.id))
const reservation = ref<ReservationDetailDTO | null>(null)

const canCancel = computed(() => {
  if (!reservation.value) return false
  return reservation.value.status !== 3 && dayjs(reservation.value.startTime).isAfter(dayjs())
})

const canEdit = computed(() => {
  if (!reservation.value) return false
  return reservation.value.status === 0 && dayjs(reservation.value.startTime).isAfter(dayjs())
})

// 加载预约详情
const loadReservationDetail = async () => {
  loading.value = true
  try {
    const res = await reservationApi.getById(reservationId.value)
    if (res.data) {
      reservation.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取预约详情失败')
  } finally {
    loading.value = false
  }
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

// 取消预约
const handleCancel = async () => {
  if (!reservation.value) return

  try {
    await ElMessageBox.confirm(`确定要取消预约 "${reservation.value.labName}" 吗？`, '提示', {
      type: 'warning'
    })
    await reservationApi.cancel(reservation.value.id)
    ElMessage.success('取消成功')
    loadReservationDetail()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  }
}

// 编辑预约
const handleEdit = () => {
  router.push(`/reservations/${reservationId.value}/edit`)
}

// 返回
const goBack = () => {
  router.back()
}

onMounted(() => {
  loadReservationDetail()
})
</script>

<style lang="scss" scoped>
.reservation-detail-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .actions {
    margin-top: 30px;
    display: flex;
    gap: 15px;
    justify-content: center;
  }
}
</style>

