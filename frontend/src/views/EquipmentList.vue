<template>
  <div class="equipment-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>设备列表</h3>
          <el-button v-if="isAdmin" type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            登记设备
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="实验室">
            <el-select
              v-model="searchForm.labId"
              placeholder="请选择实验室"
              clearable
              filterable
              style="width: 200px"
            >
              <el-option
                v-for="lab in laboratoryList"
                :key="lab.id"
                :label="lab.labName"
                :value="lab.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="设备名称">
            <el-input
              v-model="searchForm.equipmentName"
              placeholder="请输入设备名称"
              clearable
              @clear="handleSearch"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 150px"
            >
              <el-option label="正常" :value="1" />
              <el-option label="故障" :value="0" />
              <el-option label="维修中" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 设备表格 -->
      <el-table :data="equipmentList" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="equipmentName" label="设备名称" width="150" />
        <el-table-column prop="equipmentNumber" label="设备编号" width="150" />
        <el-table-column prop="equipmentModel" label="设备型号" width="120" />
        <el-table-column prop="labName" label="所属实验室" width="150" />
        <el-table-column label="数量" width="100" align="center">
          <template #default="{ row }">
            <span>{{ row.availableQuantity }} / {{ row.quantity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purchaseDate" label="购买日期" width="120" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row.id)">
              详情
            </el-button>
            <el-button
              v-if="isAdmin"
              type="warning"
              link
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="isAdmin"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { equipmentApi } from '@/api/equipment'
import { laboratoryApi } from '@/api/laboratory'
import { useUserStore } from '@/stores'
import type { EquipmentDetailDTO, EquipmentQueryParams } from '@/types/equipment'
import type { LaboratoryDetailDTO } from '@/types/laboratory'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const equipmentList = ref<EquipmentDetailDTO[]>([])
const laboratoryList = ref<LaboratoryDetailDTO[]>([])

const isAdmin = computed(() => {
  return userStore.userInfo?.roleCode === 'ADMIN'
})

const searchForm = reactive<EquipmentQueryParams>({
  labId: undefined,
  equipmentName: undefined,
  status: undefined
})

// 加载设备列表
const loadEquipmentList = async () => {
  loading.value = true
  try {
    const res = await equipmentApi.getList(searchForm)
    if (res.data) {
      equipmentList.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取设备列表失败')
  } finally {
    loading.value = false
  }
}

// 加载实验室列表
const loadLaboratoryList = async () => {
  try {
    const res = await laboratoryApi.getList({ page: 0, size: 100, status: 1 })
    if (res.data) {
      laboratoryList.value = res.data.content
    }
  } catch (error: any) {
    console.error('获取实验室列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  loadEquipmentList()
}

// 重置
const handleReset = () => {
  searchForm.labId = undefined
  searchForm.equipmentName = undefined
  searchForm.status = undefined
  loadEquipmentList()
}

// 添加设备
const handleAdd = () => {
  router.push('/equipments/new')
}

// 查看详情
const handleViewDetail = (id: number) => {
  router.push(`/equipments/${id}`)
}

// 编辑设备
const handleEdit = (equipment: EquipmentDetailDTO) => {
  router.push(`/equipments/${equipment.id}/edit`)
}

// 删除设备
const handleDelete = async (equipment: EquipmentDetailDTO) => {
  try {
    await ElMessageBox.confirm(`确定要删除设备 "${equipment.equipmentName}" 吗？`, '提示', {
      type: 'warning'
    })
    await equipmentApi.delete(equipment.id)
    ElMessage.success('删除成功')
    loadEquipmentList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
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

onMounted(() => {
  loadEquipmentList()
  loadLaboratoryList()
})
</script>

<style lang="scss" scoped>
.equipment-list-container {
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

