<template>
  <div class="approval-list-container">
    <el-card>
      <template #header>
        <h3>预约审批</h3>
      </template>

      <el-table :data="reservationList" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userName" label="预约人" width="120" />
        <el-table-column prop="labName" label="实验室" width="150" />
        <el-table-column prop="labNumber" label="实验室编号" width="120" />
        <el-table-column label="预约时间" width="250">
          <template #default="{ row }">
            {{ formatTimeRange(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="预约用途" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link size="small" @click="handleApprove(row, 1)">
              通过
            </el-button>
            <el-button type="danger" link size="small" @click="handleApprove(row, 2)">
              拒绝
            </el-button>
            <el-button type="info" link size="small" @click="handleViewDetail(row.id)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialogVisible"
      :title="approvalAction === 1 ? '审批通过' : '审批拒绝'"
      width="500px"
      @close="handleApprovalDialogClose"
    >
      <el-form
        :model="approvalForm"
        :rules="approvalRules"
        ref="approvalFormRef"
        label-width="100px"
      >
        <el-form-item label="预约人">
          <el-input :value="currentReservation?.userName" disabled />
        </el-form-item>
        <el-form-item label="实验室">
          <el-input :value="currentReservation?.labName" disabled />
        </el-form-item>
        <el-form-item label="预约时间">
          <el-input :value="formatTimeRange(currentReservation!)" disabled />
        </el-form-item>
        <el-form-item label="审批备注" prop="remark">
          <el-input
            v-model="approvalForm.remark"
            type="textarea"
            :rows="4"
            :placeholder="approvalAction === 1 ? '请输入审批备注（可选）' : '请输入拒绝原因'"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="approvalLoading" @click="handleApprovalSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from '@/utils/date'
import { reservationApi } from '@/api/reservation'
import type { ReservationDetailDTO, ApproveData } from '@/types/reservation'

const router = useRouter()

const loading = ref(false)
const reservationList = ref<ReservationDetailDTO[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const approvalDialogVisible = ref(false)
const approvalLoading = ref(false)
const approvalAction = ref<1 | 2>(1)
const currentReservation = ref<ReservationDetailDTO | null>(null)
const approvalFormRef = ref<FormInstance>()

const approvalForm = reactive<ApproveData>({
  status: 1,
  remark: ''
})

const approvalRules = reactive<FormRules>({
  remark: [
    {
      validator: (rule, value, callback) => {
        if (approvalAction.value === 2 && !value) {
          callback(new Error('拒绝时必须填写原因'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 加载待审核预约列表
const loadPendingReservations = async () => {
  loading.value = true
  try {
    const res = await reservationApi.getPending(pagination.page - 1, pagination.size)
    if (res.data) {
      reservationList.value = res.data.content
      pagination.total = res.data.totalElements
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取待审核预约列表失败')
  } finally {
    loading.value = false
  }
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

// 审批操作
const handleApprove = (reservation: ReservationDetailDTO, status: 1 | 2) => {
  currentReservation.value = reservation
  approvalAction.value = status
  approvalForm.status = status
  approvalForm.remark = ''
  approvalDialogVisible.value = true
}

// 提交审批
const handleApprovalSubmit = async () => {
  if (!approvalFormRef.value || !currentReservation.value) return

  await approvalFormRef.value.validate(async (valid) => {
    if (valid) {
      approvalLoading.value = true
      try {
        const approveData: ApproveData = {
          status: approvalForm.status,
          remark: approvalForm.remark || undefined
        }
        await reservationApi.approve(currentReservation.value!.id, approveData)
        ElMessage.success('审批成功')
        approvalDialogVisible.value = false
        loadPendingReservations()
      } catch (error: any) {
        ElMessage.error(error.message || '审批失败')
      } finally {
        approvalLoading.value = false
      }
    }
  })
}

// 关闭审批对话框
const handleApprovalDialogClose = () => {
  approvalForm.remark = ''
  currentReservation.value = null
  approvalFormRef.value?.clearValidate()
}

// 查看详情
const handleViewDetail = (id: number) => {
  router.push(`/reservations/${id}`)
}

// 分页大小改变
const handleSizeChange = () => {
  loadPendingReservations()
}

// 页码改变
const handlePageChange = () => {
  loadPendingReservations()
}

onMounted(() => {
  loadPendingReservations()
})
</script>

<style lang="scss" scoped>
.approval-list-container {
  padding: 20px;

  h3 {
    margin: 0;
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>

