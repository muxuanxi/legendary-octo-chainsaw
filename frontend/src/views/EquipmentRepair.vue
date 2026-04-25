<template>
  <div class="equipment-repair-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>设备维修管理</h3>
          <el-button type="primary" @click="handleAddRepair">
            <el-icon><Plus /></el-icon>
            添加维修记录
          </el-button>
        </div>
      </template>

      <!-- 搜索 -->
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="设备名称">
            <el-input
              v-model="searchForm.equipmentName"
              placeholder="请输入设备名称"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="维修状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 150px"
            >
              <el-option label="维修中" :value="0" />
              <el-option label="已完成" :value="1" />
              <el-option label="已取消" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 维修记录表格 -->
      <el-table :data="repairRecords" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="equipmentName" label="设备名称" width="150" />
        <el-table-column prop="equipmentNumber" label="设备编号" width="150" />
        <el-table-column prop="repairPerson" label="维修人" width="120" />
        <el-table-column prop="repairTime" label="维修时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.repairTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="repairCost" label="维修费用" width="120" align="right">
          <template #default="{ row }">
            ¥{{ row.repairCost || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="repairDescription" label="维修描述" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              size="small"
              @click="handleComplete(row)"
            >
              完成
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="danger"
              link
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && repairRecords.length === 0" description="暂无维修记录" />
    </el-card>

    <!-- 添加维修记录对话框 -->
    <el-dialog v-model="repairDialogVisible" title="添加维修记录" width="600px" @close="handleRepairDialogClose">
      <el-form
        :model="repairForm"
        :rules="repairRules"
        ref="repairFormRef"
        label-width="120px"
      >
        <el-form-item label="设备" prop="equipmentId">
          <el-select
            v-model="repairForm.equipmentId"
            placeholder="请选择设备"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="equipment in equipmentList"
              :key="equipment.id"
              :label="`${equipment.equipmentName} (${equipment.equipmentNumber})`"
              :value="equipment.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维修描述" prop="repairDescription">
          <el-input
            v-model="repairForm.repairDescription"
            type="textarea"
            :rows="4"
            placeholder="请输入维修描述"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="维修费用" prop="repairCost">
          <el-input-number
            v-model="repairForm.repairCost"
            :min="0"
            :precision="2"
            style="width: 100%"
            placeholder="请输入维修费用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="repairLoading" @click="handleRepairSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from '@/utils/date'
import { equipmentApi } from '@/api/equipment'
import type { EquipmentDetailDTO, EquipmentRepairData } from '@/types/equipment'

const loading = ref(false)
const repairRecords = ref<any[]>([]) // 这里需要定义RepairRecordDTO类型
const equipmentList = ref<EquipmentDetailDTO[]>([])
const repairDialogVisible = ref(false)
const repairLoading = ref(false)
const repairFormRef = ref<FormInstance>()

const searchForm = reactive({
  equipmentName: '',
  status: undefined as number | undefined
})

const repairForm = reactive<EquipmentRepairData>({
  equipmentId: undefined,
  repairDescription: '',
  repairCost: 0
})

const repairRules = reactive<FormRules>({
  equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }],
  repairDescription: [{ required: true, message: '请输入维修描述', trigger: 'blur' }]
})

// 加载维修记录（这里需要后端提供接口，暂时使用借用记录接口的结构）
const loadRepairRecords = async () => {
  loading.value = true
  try {
    // TODO: 需要后端提供维修记录查询接口
    // const res = await equipmentApi.getRepairRecords(searchForm)
    // if (res.data) {
    //   repairRecords.value = res.data
    // }
    ElMessage.warning('维修记录查询接口待实现')
  } catch (error: any) {
    ElMessage.error(error.message || '获取维修记录失败')
  } finally {
    loading.value = false
  }
}

// 加载设备列表
const loadEquipmentList = async () => {
  try {
    const res = await equipmentApi.getList()
    if (res.data) {
      equipmentList.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取设备列表失败')
  }
}

// 搜索
const handleSearch = () => {
  loadRepairRecords()
}

// 重置
const handleReset = () => {
  searchForm.equipmentName = ''
  searchForm.status = undefined
  loadRepairRecords()
}

// 添加维修记录
const handleAddRepair = () => {
  repairDialogVisible.value = true
}

// 提交维修记录
const handleRepairSubmit = async () => {
  if (!repairFormRef.value) return

  await repairFormRef.value.validate(async (valid) => {
    if (valid) {
      repairLoading.value = true
      try {
        await equipmentApi.createRepair(repairForm)
        ElMessage.success('维修记录添加成功')
        repairDialogVisible.value = false
        loadRepairRecords()
      } catch (error: any) {
        ElMessage.error(error.message || '添加维修记录失败')
      } finally {
        repairLoading.value = false
      }
    }
  })
}

// 关闭对话框
const handleRepairDialogClose = () => {
  repairForm.equipmentId = undefined
  repairForm.repairDescription = ''
  repairForm.repairCost = 0
  repairFormRef.value?.clearValidate()
}

// 完成维修
const handleComplete = async (record: any) => {
  try {
    await ElMessageBox.confirm('确定要标记为已完成吗？', '提示', {
      type: 'warning'
    })
    // TODO: 需要后端提供完成维修接口
    ElMessage.warning('完成维修接口待实现')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

// 取消维修
const handleCancel = async (record: any) => {
  try {
    await ElMessageBox.confirm('确定要取消维修吗？', '提示', {
      type: 'warning'
    })
    // TODO: 需要后端提供取消维修接口
    ElMessage.warning('取消维修接口待实现')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

// 获取状态标签类型
const getStatusTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'info'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const textMap: Record<number, string> = {
    0: '维修中',
    1: '已完成',
    2: '已取消'
  }
  return textMap[status] || '未知'
}

onMounted(() => {
  loadRepairRecords()
  loadEquipmentList()
})
</script>

<style lang="scss" scoped>
.equipment-repair-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }
  }

  .search-bar {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }
}
</style>

