<template>
  <div class="reservation-create-container">
    <el-card>
      <template #header>
        <h3>创建预约</h3>
      </template>

      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="选择实验室" />
        <el-step title="选择时间" />
        <el-step title="选择设备" />
        <el-step title="填写信息" />
      </el-steps>

      <div class="step-content">
        <!-- 步骤1：选择实验室 -->
        <div v-if="currentStep === 0" class="step-panel">
          <h4>选择实验室</h4>
          <el-input
            v-model="labSearchKeyword"
            placeholder="搜索实验室名称或位置"
            clearable
            @input="searchLaboratories"
            style="margin-bottom: 20px"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-radio-group v-model="selectedLabId" @change="handleLabSelect">
            <el-row :gutter="20">
              <el-col
                v-for="lab in availableLabs"
                :key="lab.id"
                :xs="24"
                :sm="12"
                :md="8"
                style="margin-bottom: 15px"
              >
                <el-radio :label="lab.id" border class="lab-radio">
                  <div class="lab-radio-content">
                    <h5>{{ lab.labName }}</h5>
                    <p>编号：{{ lab.labNumber }}</p>
                    <p>容量：{{ lab.capacity }}人</p>
                    <p v-if="lab.location">位置：{{ lab.location }}</p>
                    <p v-if="lab.availableTime">开放时间：{{ lab.availableTime }}</p>
                  </div>
                </el-radio>
              </el-col>
            </el-row>
          </el-radio-group>
          <el-empty v-if="availableLabs.length === 0" description="暂无可用实验室" />
        </div>

        <!-- 步骤2：选择时间 -->
        <div v-if="currentStep === 1" class="step-panel">
          <h4>选择时间</h4>
          <el-form :model="timeForm" :rules="timeRules" ref="timeFormRef" label-width="120px">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="timeForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                :disabled-date="disabledDate"
                :disabled-hours="disabledHours"
                :disabled-minutes="disabledMinutes"
                style="width: 100%"
                @change="checkTimeConflict"
              />
            </el-form-item>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="timeForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                :disabled-date="disabledDate"
                :disabled-hours="disabledHours"
                :disabled-minutes="disabledMinutes"
                :min-time="timeForm.startTime"
                style="width: 100%"
                @change="checkTimeConflict"
              />
            </el-form-item>
            <el-form-item>
              <el-alert
                v-if="conflictWarning"
                title="时间冲突"
                type="warning"
                :closable="false"
                show-icon
              >
                该时间段已被预约，请选择其他时间
              </el-alert>
              <el-alert
                v-else-if="timeForm.startTime && timeForm.endTime && !conflictWarning"
                title="时间可用"
                type="success"
                :closable="false"
                show-icon
              >
                该时间段可以预约
              </el-alert>
            </el-form-item>
          </el-form>
        </div>

        <!-- 步骤3：选择设备 -->
        <div v-if="currentStep === 2" class="step-panel">
          <h4>选择设备（可选）</h4>
          <el-checkbox-group v-model="selectedEquipmentIds">
            <el-row :gutter="20">
              <el-col
                v-for="equipment in equipmentList"
                :key="equipment.id"
                :xs="24"
                :sm="12"
                :md="8"
                style="margin-bottom: 15px"
              >
                <el-checkbox :label="equipment.id" border>
                  <div class="equipment-checkbox-content">
                    <p><strong>{{ equipment.name }}</strong></p>
                    <p v-if="equipment.model">型号：{{ equipment.model }}</p>
                    <p>可用数量：{{ equipment.available || equipment.quantity }}</p>
                  </div>
                </el-checkbox>
              </el-col>
            </el-row>
          </el-checkbox-group>
          <el-empty v-if="equipmentList.length === 0" description="该实验室暂无设备" />
        </div>

        <!-- 步骤4：填写信息 -->
        <div v-if="currentStep === 3" class="step-panel">
          <h4>填写预约信息</h4>
          <el-form :model="reservationForm" :rules="reservationRules" ref="reservationFormRef" label-width="120px">
            <el-form-item label="实验室">
              <el-input :value="selectedLabName" disabled />
            </el-form-item>
            <el-form-item label="预约时间">
              <el-input :value="formatTimeRange" disabled />
            </el-form-item>
            <el-form-item label="预约用途" prop="purpose">
              <el-input
                v-model="reservationForm.purpose"
                type="textarea"
                :rows="4"
                placeholder="请输入预约用途"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="step-actions">
        <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
        <el-button
          v-if="currentStep < 3"
          type="primary"
          @click="nextStep"
          :disabled="!canNextStep"
        >
          下一步
        </el-button>
        <el-button
          v-if="currentStep === 3"
          type="primary"
          :loading="loading"
          @click="handleSubmit"
        >
          提交预约
        </el-button>
        <el-button @click="goBack">取消</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from '@/utils/date'
import { laboratoryApi } from '@/api/laboratory'
import { reservationApi } from '@/api/reservation'
import type { LaboratoryDetailDTO, EquipmentInfo } from '@/types/laboratory'
import type { ReservationCreateData, ReservationUpdateData } from '@/types/reservation'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => {
  return route.name === 'ReservationEdit'
})

const reservationId = computed(() => {
  return isEdit.value ? Number(route.params.id) : null
})

const currentStep = ref(0)
const loading = ref(false)
const labSearchKeyword = ref('')
const selectedLabId = ref<number | null>(null)
const availableLabs = ref<LaboratoryDetailDTO[]>([])
const equipmentList = ref<EquipmentInfo[]>([])
const selectedEquipmentIds = ref<number[]>([])
const conflictWarning = ref(false)
const checkingConflict = ref(false)

const timeFormRef = ref<FormInstance>()
const reservationFormRef = ref<FormInstance>()

const timeForm = reactive({
  startTime: '',
  endTime: ''
})

const reservationForm = reactive({
  purpose: ''
})

const timeRules = reactive<FormRules>({
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
})

const reservationRules = reactive<FormRules>({
  purpose: [{ required: true, message: '请输入预约用途', trigger: 'blur' }]
})

const selectedLabName = computed(() => {
  const lab = availableLabs.value.find(l => l.id === selectedLabId.value)
  return lab ? lab.labName : ''
})

const formatTimeRange = computed(() => {
  if (timeForm.startTime && timeForm.endTime) {
    const start = dayjs(timeForm.startTime).format('YYYY-MM-DD HH:mm')
    const end = dayjs(timeForm.endTime).format('YYYY-MM-DD HH:mm')
    return `${start} - ${end}`
  }
  return ''
})

const canNextStep = computed(() => {
  switch (currentStep.value) {
    case 0:
      return selectedLabId.value !== null
    case 1:
      return timeForm.startTime && timeForm.endTime && !conflictWarning.value
    case 2:
      return true // 设备选择是可选的
    case 3:
      return true
    default:
      return false
  }
})

// 禁用过去的日期
const disabledDate = (time: Date) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 禁用小时（根据实验室开放时间）
const disabledHours = () => {
  if (!selectedLabId.value) return []
  const lab = availableLabs.value.find(l => l.id === selectedLabId.value)
  if (!lab || !lab.openTime || !lab.closeTime) return []

  const openHour = parseInt(lab.openTime.split(':')[0])
  const closeHour = parseInt(lab.closeTime.split(':')[0])
  const hours: number[] = []

  for (let i = 0; i < 24; i++) {
    if (i < openHour || i >= closeHour) {
      hours.push(i)
    }
  }
  return hours
}

// 禁用分钟
const disabledMinutes = (hour: number) => {
  return []
}

// 搜索实验室
const searchLaboratories = async () => {
  try {
    const res = await laboratoryApi.getList({
      page: 0,
      size: 100,
      labName: labSearchKeyword.value || undefined,
      status: 1
    })
    if (res.data) {
      availableLabs.value = res.data.content
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室列表失败')
  }
}

// 选择实验室
const handleLabSelect = async () => {
  if (!selectedLabId.value) return

  // 加载设备列表
  try {
    const res = await laboratoryApi.getById(selectedLabId.value)
    if (res.data && res.data.equipmentInfo) {
      try {
        equipmentList.value = JSON.parse(res.data.equipmentInfo)
      } catch (e) {
        equipmentList.value = []
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室详情失败')
  }
}

// 检查时间冲突
const checkTimeConflict = async () => {
  if (!selectedLabId.value || !timeForm.startTime || !timeForm.endTime) {
    conflictWarning.value = false
    return
  }

  if (dayjs(timeForm.startTime).isAfter(dayjs(timeForm.endTime))) {
    conflictWarning.value = true
    return
  }

  checkingConflict.value = true
  try {
    const res = await reservationApi.checkConflict({
      labId: selectedLabId.value,
      startTime: timeForm.startTime,
      endTime: timeForm.endTime
    })
    conflictWarning.value = res.data || false
  } catch (error: any) {
    conflictWarning.value = false
  } finally {
    checkingConflict.value = false
  }
}

// 上一步
const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

// 下一步
const nextStep = async () => {
  if (currentStep.value === 1) {
    // 验证时间表单
    if (!timeFormRef.value) return
    await timeFormRef.value.validate((valid) => {
      if (valid && !conflictWarning.value) {
        currentStep.value++
      }
    })
  } else if (currentStep.value === 3) {
    // 验证预约表单
    if (!reservationFormRef.value) return
    await reservationFormRef.value.validate((valid) => {
      if (valid) {
        currentStep.value++
      }
    })
  } else {
    currentStep.value++
  }
}

// 提交预约
const handleSubmit = async () => {
  if (!reservationFormRef.value) return

  await reservationFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value && reservationId.value) {
          // 修改预约
          const updateData: ReservationUpdateData = {
            startTime: timeForm.startTime,
            endTime: timeForm.endTime,
            purpose: reservationForm.purpose
          }
          await reservationApi.update(reservationId.value, updateData)
          ElMessage.success('修改成功，需要重新审核')
        } else {
          // 创建预约
          const createData: ReservationCreateData = {
            labId: selectedLabId.value!,
            startTime: timeForm.startTime,
            endTime: timeForm.endTime,
            purpose: reservationForm.purpose,
            equipmentIds: selectedEquipmentIds.value.length > 0 ? selectedEquipmentIds.value : undefined
          }
          await reservationApi.create(createData)
          ElMessage.success('预约创建成功，等待审核')
        }
        router.push('/reservations')
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败')
      } finally {
        loading.value = false
      }
    }
  })
}

// 返回
const goBack = () => {
  router.back()
}

// 加载预约详情（编辑模式）
const loadReservationDetail = async () => {
  if (!reservationId.value) return

  loading.value = true
  try {
    const res = await reservationApi.getById(reservationId.value)
    if (res.data) {
      selectedLabId.value = res.data.labId
      timeForm.startTime = res.data.startTime
      timeForm.endTime = res.data.endTime
      reservationForm.purpose = res.data.purpose || ''
      
      // 加载实验室信息
      await handleLabSelect()
      currentStep.value = 3 // 直接跳到填写信息步骤
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取预约详情失败')
  } finally {
    loading.value = false
  }
}

// 初始化
onMounted(() => {
  if (isEdit.value) {
    loadReservationDetail()
  } else {
    searchLaboratories()
  }
})
</script>

<style lang="scss" scoped>
.reservation-create-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;

  .step-content {
    margin: 40px 0;
    min-height: 400px;

    .step-panel {
      h4 {
        margin-bottom: 20px;
        font-size: 18px;
        font-weight: 600;
      }

      .lab-radio {
        width: 100%;
        height: auto;
        margin: 0;

        .lab-radio-content {
          padding: 10px;
          text-align: left;

          h5 {
            margin: 0 0 10px 0;
            font-size: 16px;
          }

          p {
            margin: 5px 0;
            font-size: 14px;
            color: #606266;
          }
        }
      }

      .equipment-checkbox-content {
        padding: 10px;
        text-align: left;

        p {
          margin: 5px 0;
          font-size: 14px;
        }
      }
    }
  }

  .step-actions {
    display: flex;
    justify-content: center;
    gap: 20px;
    margin-top: 40px;
  }
}
</style>

