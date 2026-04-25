<template>
  <div class="laboratory-edit-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>{{ isEdit ? '编辑实验室' : '添加实验室' }}</h3>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-form
        :model="laboratoryForm"
        :rules="rules"
        ref="formRef"
        label-width="120px"
        style="max-width: 800px"
      >
        <el-form-item label="实验室名称" prop="labName">
          <el-input v-model="laboratoryForm.labName" placeholder="请输入实验室名称" />
        </el-form-item>
        <el-form-item label="实验室编号" prop="labNumber">
          <el-input
            v-model="laboratoryForm.labNumber"
            placeholder="请输入实验室编号"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number
            v-model="laboratoryForm.capacity"
            :min="1"
            :max="1000"
            placeholder="请输入容量"
          />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="laboratoryForm.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTime">
          <el-time-picker
            v-model="laboratoryForm.openTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="选择开放时间"
          />
        </el-form-item>
        <el-form-item label="关闭时间" prop="closeTime">
          <el-time-picker
            v-model="laboratoryForm.closeTime"
            format="HH:mm"
            value-format="HH:mm"
            placeholder="选择关闭时间"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-radio-group v-model="laboratoryForm.status">
            <el-radio :label="1">开放</el-radio>
            <el-radio :label="0">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="laboratoryForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入描述"
          />
        </el-form-item>

        <!-- 设备管理 -->
        <el-form-item label="设备信息">
          <div class="equipment-manager">
            <div class="equipment-list">
              <el-card
                v-for="(equipment, index) in equipmentList"
                :key="index"
                class="equipment-item"
                shadow="hover"
              >
                <template #header>
                  <div class="equipment-header">
                    <span>设备 {{ index + 1 }}</span>
                    <el-button
                      type="danger"
                      link
                      size="small"
                      @click="removeEquipment(index)"
                    >
                      删除
                    </el-button>
                  </div>
                </template>
                <el-form :model="equipment" label-width="100px">
                  <el-form-item label="设备名称">
                    <el-input v-model="equipment.name" placeholder="请输入设备名称" />
                  </el-form-item>
                  <el-form-item label="型号">
                    <el-input v-model="equipment.model" placeholder="请输入型号" />
                  </el-form-item>
                  <el-form-item label="数量">
                    <el-input-number
                      v-model="equipment.quantity"
                      :min="1"
                      :max="1000"
                      placeholder="请输入数量"
                    />
                  </el-form-item>
                  <el-form-item label="可用数量">
                    <el-input-number
                      v-model="equipment.available"
                      :min="0"
                      :max="equipment.quantity"
                      placeholder="请输入可用数量"
                    />
                  </el-form-item>
                  <el-form-item label="状态">
                    <el-select v-model="equipment.status" placeholder="请选择状态">
                      <el-option label="正常" :value="1" />
                      <el-option label="故障" :value="0" />
                      <el-option label="维修中" :value="2" />
                    </el-select>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
            <el-button type="primary" @click="addEquipment">
              <el-icon><Plus /></el-icon>
              添加设备
            </el-button>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '保存' : '创建' }}
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { laboratoryApi } from '@/api/laboratory'
import type {
  LaboratoryCreateData,
  LaboratoryUpdateData,
  EquipmentInfo
} from '@/types/laboratory'

const route = useRoute()
const router = useRouter()

const formRef = ref<FormInstance>()
const loading = ref(false)
const labId = computed(() => {
  const id = route.params.id
  return id === 'new' ? null : Number(id)
})
const isEdit = computed(() => labId.value !== null)

const laboratoryForm = reactive<LaboratoryCreateData & { status?: number }>({
  labName: '',
  labNumber: '',
  capacity: 0,
  location: '',
  openTime: '',
  closeTime: '',
  description: '',
  status: 1
})

const equipmentList = ref<EquipmentInfo[]>([])

const rules = reactive<FormRules>({
  labName: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  labNumber: [{ required: true, message: '请输入实验室编号', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }]
})

// 加载实验室详情
const loadLaboratoryDetail = async () => {
  if (!labId.value) return

  loading.value = true
  try {
    const res = await laboratoryApi.getById(labId.value)
    if (res.data) {
      Object.assign(laboratoryForm, {
        labName: res.data.labName,
        labNumber: res.data.labNumber,
        capacity: res.data.capacity,
        location: res.data.location || '',
        openTime: res.data.openTime || '',
        closeTime: res.data.closeTime || '',
        description: res.data.description || '',
        status: res.data.status
      })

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

// 添加设备
const addEquipment = () => {
  equipmentList.value.push({
    name: '',
    model: '',
    quantity: 1,
    available: 1,
    status: 1
  })
}

// 删除设备
const removeEquipment = (index: number) => {
  equipmentList.value.splice(index, 1)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 处理设备信息
        const equipmentInfo =
          equipmentList.value.length > 0 ? JSON.stringify(equipmentList.value) : null

        if (isEdit.value) {
          const updateData: LaboratoryUpdateData = {
            labName: laboratoryForm.labName,
            capacity: laboratoryForm.capacity,
            location: laboratoryForm.location,
            openTime: laboratoryForm.openTime,
            closeTime: laboratoryForm.closeTime,
            equipmentInfo: equipmentInfo || undefined,
            status: laboratoryForm.status,
            description: laboratoryForm.description
          }
          await laboratoryApi.update(labId.value!, updateData)
          ElMessage.success('修改成功')
        } else {
          const createData: LaboratoryCreateData = {
            labName: laboratoryForm.labName,
            labNumber: laboratoryForm.labNumber,
            capacity: laboratoryForm.capacity,
            location: laboratoryForm.location,
            openTime: laboratoryForm.openTime,
            closeTime: laboratoryForm.closeTime,
            equipmentInfo: equipmentInfo || undefined,
            description: laboratoryForm.description
          }
          const res = await laboratoryApi.create(createData)
          ElMessage.success('创建成功')
          router.push(`/laboratories/${res.data?.data.id}`)
          return
        }

        router.back()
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

onMounted(() => {
  if (isEdit.value) {
    loadLaboratoryDetail()
  }
})
</script>

<style lang="scss" scoped>
.laboratory-edit-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .equipment-manager {
    .equipment-list {
      margin-bottom: 20px;

      .equipment-item {
        margin-bottom: 15px;

        .equipment-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
        }
      }
    }
  }
}
</style>

