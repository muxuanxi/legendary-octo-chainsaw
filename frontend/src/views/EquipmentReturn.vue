<template>
  <div class="equipment-return-container">
    <el-card>
      <template #header>
        <h3>设备归还</h3>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="借用中" name="0" />
        <el-tab-pane label="已归还" name="1" />
        <el-tab-pane label="逾期" name="2" />
      </el-tabs>

      <el-table :data="borrowRecords" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="equipmentName" label="设备名称" width="150" />
        <el-table-column prop="equipmentNumber" label="设备编号" width="150" />
        <el-table-column prop="borrowTime" label="借用时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturnTime" label="预计归还" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.expectedReturnTime) }}
            <el-tag
              v-if="row.status === 0 && isOverdue(row.expectedReturnTime)"
              type="danger"
              size="small"
              style="margin-left: 10px"
            >
              已逾期
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="actualReturnTime" label="实际归还" width="180">
          <template #default="{ row }">
            {{ row.actualReturnTime ? formatDateTime(row.actualReturnTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="borrowPurpose" label="借用用途" show-overflow-tooltip />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="primary"
              link
              size="small"
              @click="handleReturn(row)"
            >
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && borrowRecords.length === 0" description="暂无借用记录" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from '@/utils/date'
import { equipmentApi } from '@/api/equipment'
import { useUserStore } from '@/stores'
import type { EquipmentBorrowRecordDTO } from '@/types/equipment'

const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('0')
const borrowRecords = ref<EquipmentBorrowRecordDTO[]>([])

// 加载借用记录
const loadBorrowRecords = async () => {
  loading.value = true
  try {
    const status = activeTab.value === 'all' ? undefined : Number(activeTab.value)
    const userId = userStore.userInfo?.id
    const res = await equipmentApi.getBorrowRecords({ 
      userId,
      status 
    })
    if (res.data) {
      borrowRecords.value = res.data
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取借用记录失败')
  } finally {
    loading.value = false
  }
}

// 标签切换
const handleTabChange = () => {
  loadBorrowRecords()
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm:ss')
}

// 判断是否逾期
const isOverdue = (expectedReturnTime: string) => {
  return dayjs().isAfter(dayjs(expectedReturnTime))
}

// 获取状态标签类型
const getStatusTagType = (status: number) => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const textMap: Record<number, string> = {
    0: '借用中',
    1: '已归还',
    2: '逾期'
  }
  return textMap[status] || '未知'
}

// 归还设备
const handleReturn = async (record: EquipmentBorrowRecordDTO) => {
  try {
    await ElMessageBox.confirm(
      `确定要归还设备 "${record.equipmentName}" 吗？`,
      '提示',
      {
        type: 'warning'
      }
    )
    await equipmentApi.return(record.id)
    ElMessage.success('设备归还成功')
    loadBorrowRecords()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '设备归还失败')
    }
  }
}

onMounted(() => {
  loadBorrowRecords()
})
</script>

<style lang="scss" scoped>
.equipment-return-container {
  padding: 20px;
}
</style>

