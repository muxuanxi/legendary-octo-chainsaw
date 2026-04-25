<template>
  <div class="equipment-borrow-container">
    <el-card>
      <template #header>
        <h3>设备借用</h3>
      </template>

      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="选择设备" />
        <el-step title="选择时间" />
        <el-step title="填写信息" />
      </el-steps>

      <div class="step-content">
        <!-- 步骤1：选择设备 -->
        <div v-if="currentStep === 0" class="step-panel">
          <h4>选择设备</h4>
          <el-input
            v-model="equipmentSearchKeyword"
            placeholder="搜索设备名称或编号"
            clearable
            @input="searchEquipment"
            style="margin-bottom: 20px"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-radio-group v-model="selectedEquipmentId" @change="handleEquipmentSelect">
            <el-row :gutter="20">
              <el-col
                v-for="equipment in availableEquipmentList"
                :key="equipment.id"
                :xs="24"
                :sm="12"
                :md="8"
                style="margin-bottom: 15px"
              >
                <el-radio :label="equipment.id" border class="equipment-radio">
                  <div class="equipment-radio-content">
                    <h5>{{ equipment.equipmentName }}</h5>
                    <p>编号：{{ equipment.equipmentNumber }}</p>
                    <p v-if="equipment.equipmentModel">型号：{{ equipment.equipmentModel }}</p>
                    <p>可用数量：{{ equipment.availableQuantity }} / {{ equipment.quantity }}</p>
                    <p>所属实验室：{{ equipment.labName }}</p>
                  </div>
                </el-radio>
              </el-col>
            </el-row>
          </el-radio-group>
          <el-empty v-if="availableEquipmentList.length === 0" description="暂无可用设备" />
        </div>

        <!-- 步骤2：选择时间 -->
        <div v-if="currentStep === 1" class="step-panel">
          <h4>选择借用时间</h4>
          <el-form :model="timeForm" :rules="timeRules" ref="timeFormRef" label-width="120px">
            <el-form-item label="借用时间" prop="borrowTime">
              <el-date-picker
                v-model="timeForm.borrowTime"
                type="datetime"
                placeholder="选择借用时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                :disabled-date="disabledDate"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="预计归还时间" prop="expectedReturnTime">
              <el-date-picker
                v-model="timeForm.expectedReturnTime"
                type="datetime"
                placeholder="选择预计归还时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
                :disabled-date="disabledDate"
                :min-time="timeForm.borrowTime"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item>
              <el-alert
                v-if="timeForm.borrowTime && timeForm.expectedReturnTime && 
                      dayjs(timeForm.borrowTime).isAfter(dayjs(timeForm.expectedReturnTime))"
                title="时间错误"
                type="error"
                :closable="false"
                show-icon
              >
                预计归还时间必须晚于借用时间
              </el-alert>
            </el-form-item>
          </el-form>
        </div>

        <!-- 步骤3：填写信息 -->
        <div v-if="currentStep === 2" class="step-panel">
          <h4>填写借用信息</h4>
          <el-form :model="borrowForm" :rules="borrowRules" ref="borrowFormRef" label-width="120px">
            <el-form-item label="设备">
              <el-input :value="selectedEquipmentName" disabled />
            </el-form-item>
            <el-form-item label="借用时间">
              <el-input :value="formatTimeRange" disabled />
            </el-form-item>
            <el-form-item label="借用用途" prop="borrowPurpose">
              <el-input
                v-model="borrowForm.borrowPurpose"
                type="textarea"
                :rows="4"
                placeholder="请输入借用用途"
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
          v-if="currentStep < 2"
          type="primary"
          @click="nextStep"
          :disabled="!canNextStep"
        >
          下一步
        </el-button>
        <el-button
          v-if="currentStep === 2"
          type="primary"
          :loading="loading"
          @click="handleSubmit"
        >
          提交申请
        </el-button>
        <el-button @click="goBack">取消</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from '@/utils/date'
import { equipmentApi } from '@/api/equipment'
import type { EquipmentDetailDTO, EquipmentBorrowData } from '@/types/equipment'

const router = useRouter()

const currentStep = ref(0)
const loading = ref(false)
const equipmentSearchKeyword = ref('')
const selectedEquipmentId = ref<number | null>(null)
const availableEquipmentList = ref<EquipmentDetailDTO[]>([])

const timeFormRef = ref<FormInstance>()
const borrowFormRef = ref<FormInstance>()

const timeForm = reactive({
  borrowTime: '',
  expectedReturnTime: ''
})

const borrowForm = reactive({
  borrowPurpose: ''
})

const timeRules = reactive<FormRules>({
  borrowTime: [{ required: true, message: '请选择借用时间', trigger: 'change' }],
  expectedReturnTime: [{ required: true, message: '请选择预计归还时间', trigger: 'change' }]
})

const borrowRules = reactive<FormRules>({
  borrowPurpose: [{ required: true, message: '请输入借用用途', trigger: 'blur' }]
})

const selectedEquipmentName = computed(() => {
  const equipment = availableEquipmentList.value.find(e => e.id === selectedEquipmentId.value)
  return equipment ? equipment.equipmentName : ''
})

const formatTimeRange = computed(() => {
  if (timeForm.borrowTime && timeForm.expectedReturnTime) {
    const start = dayjs(timeForm.borrowTime).format('YYYY-MM-DD HH:mm')
    const end = dayjs(timeForm.expectedReturnTime).format('YYYY-MM-DD HH:mm')
    return `${start} - ${end}`
  }
  return ''
})

const canNextStep = computed(() => {
  switch (currentStep.value) {
    case 0:
      return selectedEquipmentId.value !== null
    case 1:
      return timeForm.borrowTime && timeForm.expectedReturnTime &&
             dayjs(timeForm.borrowTime).isBefore(dayjs(timeForm.expectedReturnTime))
    case 2:
      return true
    default:
      return false
  }
})

// 禁用过去的日期
const disabledDate = (time: Date) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 搜索设备
const searchEquipment = async () => {
  try {
    const res = await equipmentApi.getList({
      equipmentName: equipmentSearchKeyword.value || undefined,
      status: 1 // 只显示正常状态的设备
    })
    if (res.data) {
      // 过滤出有可用数量的设备
      availableEquipmentList.value = res.data.filter(e => e.availableQuantity > 0)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取设备列表失败')
  }
}

// 选择设备
const handleEquipmentSelect = () => {
  // 可以在这里加载设备详情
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
      if (valid && dayjs(timeForm.borrowTime).isBefore(dayjs(timeForm.expectedReturnTime))) {
        currentStep.value++
      }
    })
  } else {
    currentStep.value++
  }
}

// 提交借用申请
const handleSubmit = async () => {
  if (!borrowFormRef.value) return

  await borrowFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const borrowData: EquipmentBorrowData = {
          equipmentId: selectedEquipmentId.value!,
          borrowTime: timeForm.borrowTime,
          expectedReturnTime: timeForm.expectedReturnTime,
          borrowPurpose: borrowForm.borrowPurpose
        }
        await equipmentApi.borrow(borrowData)
        ElMessage.success('设备借用成功')
        router.push('/equipments/return')
      } catch (error: any) {
        ElMessage.error(error.message || '设备借用失败')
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

// 初始化
onMounted(() => {
  searchEquipment()
})
</script>

<style lang="scss" scoped>
.equipment-borrow-container {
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

      .equipment-radio {
        width: 100%;
        height: auto;
        margin: 0;

        .equipment-radio-content {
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

