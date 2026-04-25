<template>
  <div class="report-export-container" v-loading="loading">
    <el-card>
      <template #header>
        <span>报表导出</span>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px"
      >
        <el-form-item label="报表类型" prop="reportType">
          <el-select v-model="formData.reportType" placeholder="请选择报表类型" style="width: 100%">
            <el-option label="预约统计" value="reservation" />
            <el-option label="实验室统计" value="laboratory" />
            <el-option label="设备统计" value="equipment" />
            <el-option label="用户统计" value="user" />
          </el-select>
        </el-form-item>

        <el-form-item label="时间范围" prop="dateRange">
          <el-date-picker
            v-model="formData.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="导出格式" prop="format">
          <el-radio-group v-model="formData.format">
            <el-radio label="excel">Excel</el-radio>
            <el-radio label="pdf">PDF</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleExport" :loading="exporting">
            导出报表
          </el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 导出历史记录 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>导出历史记录</span>
          <el-button type="text" @click="loadHistory">刷新</el-button>
        </div>
      </template>

      <el-table :data="historyList" style="width: 100%">
        <el-table-column prop="reportType" label="报表类型" width="120">
          <template #default="{ row }">
            <el-tag>{{ getReportTypeText(row.reportType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dateRange" label="时间范围" width="200">
          <template #default="{ row }">
            {{ row.startDate }} 至 {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column prop="format" label="格式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.format === 'excel' ? 'success' : 'danger'">
              {{ row.format.toUpperCase() }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="exportTime" label="导出时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="text" @click="downloadFile(row)">下载</el-button>
            <el-button type="text" @click="deleteHistory(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="historyList.length === 0" description="暂无导出记录" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { statisticsApi } from '@/api/statistics'
import type { ExportRequestData } from '@/types/statistics'
import dayjs from '@/utils/date'

const loading = ref(false)
const exporting = ref(false)
const formRef = ref<FormInstance>()
const formData = ref<ExportRequestData & { dateRange: [string, string] | null }>({
  reportType: 'reservation',
  startDate: '',
  endDate: '',
  format: 'excel',
  dateRange: [
    dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
    dayjs().format('YYYY-MM-DD')
  ]
})

const rules: FormRules = {
  reportType: [{ required: true, message: '请选择报表类型', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }],
  format: [{ required: true, message: '请选择导出格式', trigger: 'change' }]
}

const historyList = ref<any[]>([])

// 导出报表
const handleExport = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (!formData.value.dateRange || formData.value.dateRange.length !== 2) {
      ElMessage.warning('请选择时间范围')
      return
    }

    exporting.value = true
    try {
      const exportData: ExportRequestData = {
        reportType: formData.value.reportType,
        startDate: formData.value.dateRange[0],
        endDate: formData.value.dateRange[1],
        format: formData.value.format
      }

      const res = await statisticsApi.exportStatistics(exportData)
      
      // 创建下载链接
      const blob = new Blob([res.data], {
        type:
          exportData.format === 'excel'
            ? 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            : 'application/pdf'
      })
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = `${exportData.reportType}_${exportData.startDate}_${exportData.endDate}.${
        exportData.format === 'excel' ? 'xlsx' : 'pdf'
      }`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)

      ElMessage.success('导出成功')
      
      // 添加到历史记录
      historyList.value.unshift({
        ...exportData,
        exportTime: dayjs().format('YYYY-MM-DD HH:mm:ss')
      })
    } catch (error: any) {
      ElMessage.error(error.message || '导出失败')
    } finally {
      exporting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  formData.value = {
    reportType: 'reservation',
    startDate: '',
    endDate: '',
    format: 'excel',
    dateRange: [
      dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
      dayjs().format('YYYY-MM-DD')
    ]
  }
}

// 加载历史记录
const loadHistory = () => {
  // 这里应该从后端获取历史记录，暂时使用本地存储
  const history = localStorage.getItem('exportHistory')
  if (history) {
    try {
      historyList.value = JSON.parse(history)
    } catch (e) {
      historyList.value = []
    }
  }
}

// 下载文件
const downloadFile = (row: any) => {
  ElMessage.info('文件下载功能需要后端支持')
}

// 删除历史记录
const deleteHistory = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = historyList.value.findIndex(
      (item) =>
        item.reportType === row.reportType &&
        item.startDate === row.startDate &&
        item.endDate === row.endDate &&
        item.format === row.format
    )
    if (index > -1) {
      historyList.value.splice(index, 1)
      localStorage.setItem('exportHistory', JSON.stringify(historyList.value))
      ElMessage.success('删除成功')
    }
  } catch {
    // 用户取消
  }
}

const getReportTypeText = (type: string) => {
  const texts: Record<string, string> = {
    reservation: '预约统计',
    laboratory: '实验室统计',
    equipment: '设备统计',
    user: '用户统计'
  }
  return texts[type] || type
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped lang="scss">
.report-export-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>

