<template>
  <div class="equipment-edit-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>{{ isEdit ? '编辑设备' : '登记设备' }}</h3>
          <el-button @click="goBack">返回</el-button>
        </div>
      </template>

      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="120px"
        style="max-width: 800px"
      >
        <el-form-item label="所属实验室" prop="labId">
          <el-select
            v-model="form.labId"
            placeholder="请选择实验室"
            filterable
            style="width: 100%"
            :disabled="isEdit"
          >
            <el-option
              v-for="lab in laboratoryList"
              :key="lab.id"
              :label="lab.labName"
              :value="lab.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="设备名称" prop="equipmentName">
          <el-input
            v-model="form.equipmentName"
            placeholder="请输入设备名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="设备编号" prop="equipmentNumber">
          <el-input
            v-model="form.equipmentNumber"
            placeholder="请输入设备编号"
            maxlength="50"
            show-word-limit
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="设备型号">
          <el-input
            v-model="form.equipmentModel"
            placeholder="请输入设备型号"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number
            v-model="form.quantity"
            :min="1"
            style="width: 100%"
            placeholder="请输入数量"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="故障" :value="0" />
            <el-option label="正常" :value="1" />
            <el-option label="维修中" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="购买日期">
          <el-date-picker
            v-model="form.purchaseDate"
            type="date"
            placeholder="选择购买日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="保修期限（月）">
          <el-input-number
            v-model="form.warrantyPeriod"
            :min="0"
            style="width: 100%"
            placeholder="请输入保修期限（月）"
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入描述"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '保存' : '提交' }}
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
import type { FormInstance, FormRules } from 'element-plus'
import { equipmentApi } from '@/api/equipment'
import { laboratoryApi } from '@/api/laboratory'
import type { EquipmentCreateData, EquipmentUpdateData, EquipmentDetailDTO } from '@/types/equipment'
import type { LaboratoryDetailDTO } from '@/types/laboratory'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => {
  return route.name === 'EquipmentEdit'
})

const equipmentId = computed(() => {
  return isEdit.value ? Number(route.params.id) : null
})

const loading = ref(false)
const laboratoryList = ref<LaboratoryDetailDTO[]>([])
const formRef = ref<FormInstance>()

const form = reactive<EquipmentCreateData & EquipmentUpdateData & { labId?: number; status?: number }>({
  labId: undefined,
  equipmentName: '',
  equipmentModel: '',
  equipmentNumber: '',
  quantity: 1,
  purchaseDate: undefined,
  warrantyPeriod: undefined,
  description: '',
  status: 1
})

const rules = reactive<FormRules>({
  labId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  equipmentName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  equipmentNumber: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
})

// 加载实验室列表
const loadLaboratoryList = async () => {
  try {
    const res = await laboratoryApi.getList({ page: 0, size: 100, status: 1 })
    if (res.data) {
      laboratoryList.value = res.data.content
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取实验室列表失败')
  }
}

// 加载设备详情
const loadEquipmentDetail = async () => {
  if (!equipmentId.value) return

  loading.value = true
  try {
    const res = await equipmentApi.getById(equipmentId.value)
    if (res.data) {
      form.labId = res.data.labId
      form.equipmentName = res.data.equipmentName
      form.equipmentModel = res.data.equipmentModel || ''
      form.equipmentNumber = res.data.equipmentNumber
      form.quantity = res.data.quantity
      form.status = res.data.status
      form.purchaseDate = res.data.purchaseDate
      form.warrantyPeriod = res.data.warrantyPeriod
      form.description = res.data.description || ''
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取设备详情失败')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value && equipmentId.value) {
          const updateData: EquipmentUpdateData = {
            equipmentName: form.equipmentName,
            equipmentModel: form.equipmentModel,
            quantity: form.quantity,
            status: form.status,
            purchaseDate: form.purchaseDate,
            warrantyPeriod: form.warrantyPeriod,
            description: form.description
          }
          await equipmentApi.update(equipmentId.value, updateData)
          ElMessage.success('设备信息修改成功')
        } else {
          const createData: EquipmentCreateData = {
            labId: form.labId!,
            equipmentName: form.equipmentName,
            equipmentModel: form.equipmentModel,
            equipmentNumber: form.equipmentNumber,
            quantity: form.quantity!,
            purchaseDate: form.purchaseDate,
            warrantyPeriod: form.warrantyPeriod,
            description: form.description
          }
          await equipmentApi.create(createData)
          ElMessage.success('设备登记成功')
        }
        router.push('/equipments')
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
  loadLaboratoryList()
  if (isEdit.value) {
    loadEquipmentDetail()
  }
})
</script>

<style lang="scss" scoped>
.equipment-edit-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }
}
</style>

