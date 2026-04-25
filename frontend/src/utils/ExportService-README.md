# ExportService 使用说明

## 功能特性

1. **Excel导出**
   - 支持复杂表头（多级表头）
   - 支持数据格式化
   - 支持大数据量分页导出
   - 支持自定义样式

2. **PDF导出**
   - 支持复杂表头
   - 支持数据格式化
   - 支持大数据量分页导出
   - 支持自定义页面设置（方向、大小、边距）

3. **模板下载**
   - 支持进度显示
   - 支持断点续传
   - 自动处理文件名

4. **进度显示**
   - 实时显示导出进度
   - 支持回调函数

## 安装依赖

```bash
npm install xlsx jspdf jspdf-autotable
```

## 使用方法

### 基础Excel导出

```typescript
import { exportService } from '@/utils/ExportService'
import type { ExcelExportOptions } from '@/types/export'

const options: ExcelExportOptions = {
  columns: [
    { key: 'id', title: 'ID', width: 10 },
    { key: 'name', title: '姓名', width: 20 },
    { key: 'email', title: '邮箱', width: 30 }
  ],
  data: [
    { id: 1, name: '张三', email: 'zhangsan@example.com' },
    { id: 2, name: '李四', email: 'lisi@example.com' }
  ],
  filename: '用户列表.xlsx',
  sheetName: '用户'
}

await exportService.exportExcel(options)
```

### 复杂表头Excel导出

```typescript
const options: ExcelExportOptions = {
  columns: [
    {
      key: 'basic',
      title: '基本信息',
      children: [
        { key: 'id', title: 'ID' },
        { key: 'name', title: '姓名' }
      ]
    },
    {
      key: 'contact',
      title: '联系方式',
      children: [
        { key: 'email', title: '邮箱' },
        { key: 'phone', title: '电话' }
      ]
    }
  ],
  data: [
    { id: 1, name: '张三', email: 'zhangsan@example.com', phone: '13800138000' }
  ],
  filename: '复杂表头.xlsx'
}

await exportService.exportExcel(options)
```

### 数据格式化

```typescript
const options: ExcelExportOptions = {
  columns: [
    {
      key: 'id',
      title: 'ID'
    },
    {
      key: 'createTime',
      title: '创建时间',
      formatter: (value) => {
        return dayjs(value).format('YYYY-MM-DD HH:mm:ss')
      }
    },
    {
      key: 'status',
      title: '状态',
      formatter: (value) => {
        const statusMap: Record<number, string> = {
          0: '待审核',
          1: '已通过',
          2: '已拒绝'
        }
        return statusMap[value] || '未知'
      }
    },
    {
      key: 'amount',
      title: '金额',
      formatter: (value) => {
        return `¥${value.toFixed(2)}`
      }
    }
  ],
  data: [
    {
      id: 1,
      createTime: '2024-01-15T10:00:00',
      status: 1,
      amount: 100.5
    }
  ],
  filename: '格式化数据.xlsx'
}

await exportService.exportExcel(options)
```

### 大数据量分页导出

```typescript
const options: ExcelExportOptions = {
  columns: [
    { key: 'id', title: 'ID' },
    { key: 'name', title: '姓名' }
  ],
  data: largeDataArray, // 假设有10万条数据
  filename: '大数据量.xlsx',
  chunkSize: 10000, // 每页1万条
  onProgress: (progress) => {
    console.log(`导出进度: ${progress.percentage}%`)
    // 更新UI进度条
  }
}

await exportService.exportExcel(options)
```

### PDF导出

```typescript
import type { PDFExportOptions } from '@/types/export'

const options: PDFExportOptions = {
  columns: [
    { key: 'id', title: 'ID' },
    { key: 'name', title: '姓名' },
    { key: 'email', title: '邮箱' }
  ],
  data: [
    { id: 1, name: '张三', email: 'zhangsan@example.com' }
  ],
  filename: '用户列表.pdf',
  title: '用户列表',
  orientation: 'portrait', // 或 'landscape'
  pageSize: 'a4', // 或 'letter', 'legal'
  margin: {
    top: 20,
    right: 15,
    bottom: 20,
    left: 15
  }
}

await exportService.exportPDF(options)
```

### 模板下载（带进度）

```typescript
import type { TemplateDownloadOptions } from '@/types/export'

const options: TemplateDownloadOptions = {
  url: '/api/templates/user-template.xlsx',
  filename: '用户导入模板.xlsx',
  onProgress: (progress) => {
    console.log(`下载进度: ${progress.percentage}%`)
    // 更新UI进度条
  }
}

await exportService.downloadTemplate(options)
```

### 断点续传下载

```typescript
await exportService.downloadWithResume(
  '/api/files/large-file.xlsx',
  '大文件.xlsx',
  {
    chunkSize: 1024 * 1024, // 1MB per chunk
    onChunkComplete: (chunkIndex, totalChunks) => {
      console.log(`已完成 ${chunkIndex}/${totalChunks} 个分片`)
    },
    onError: (error, chunkIndex) => {
      console.error(`分片 ${chunkIndex} 下载失败:`, error)
      // 可以实现重试逻辑
    }
  }
)
```

## 在Vue组件中使用

```vue
<template>
  <div>
    <el-button @click="handleExportExcel" :loading="exporting">
      导出Excel
    </el-button>
    <el-button @click="handleExportPDF" :loading="exporting">
      导出PDF
    </el-button>
    
    <el-progress
      v-if="exportProgress > 0"
      :percentage="exportProgress"
      :status="exportProgress === 100 ? 'success' : undefined"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { exportService } from '@/utils/ExportService'
import type { ExcelExportOptions } from '@/types/export'
import { reservationApi } from '@/api/reservation'

const exporting = ref(false)
const exportProgress = ref(0)

async function handleExportExcel() {
  exporting.value = true
  exportProgress.value = 0
  
  try {
    // 获取数据
    const response = await reservationApi.getList()
    const data = response.data
    
    const options: ExcelExportOptions = {
      columns: [
        { key: 'id', title: 'ID', width: 10 },
        { key: 'labName', title: '实验室', width: 20 },
        { key: 'startTime', title: '开始时间', width: 20 },
        { key: 'endTime', title: '结束时间', width: 20 },
        {
          key: 'status',
          title: '状态',
          formatter: (value) => {
            const statusMap: Record<number, string> = {
              0: '待审核',
              1: '已通过',
              2: '已拒绝'
            }
            return statusMap[value] || '未知'
          }
        }
      ],
      data: data.list,
      filename: `预约列表_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`,
      onProgress: (progress) => {
        exportProgress.value = progress.percentage
      }
    }
    
    await exportService.exportExcel(options)
  } catch (error) {
    console.error('导出失败:', error)
  } finally {
    exporting.value = false
    setTimeout(() => {
      exportProgress.value = 0
    }, 2000)
  }
}

async function handleExportPDF() {
  // 类似Excel导出
}
</script>
```

## API参考

### ExportService.exportExcel(options)

导出Excel文件。

**参数：**
- `options: ExcelExportOptions`
  - `columns: ColumnConfig[]` - 列配置
  - `data: any[]` - 数据数组
  - `filename?: string` - 文件名（默认：`export_YYYYMMDD_HHmmss.xlsx`）
  - `sheetName?: string` - 工作表名称（默认：`Sheet1`）
  - `onProgress?: (progress: ExportProgress) => void` - 进度回调
  - `chunkSize?: number` - 分页大小（默认：10000）
  - `mergeCells?: Array<{s: {r, c}, e: {r, c}}>` - 自定义合并单元格
  - `styles?: Record<string, any>` - 自定义样式

### ExportService.exportPDF(options)

导出PDF文件。

**参数：**
- `options: PDFExportOptions`
  - `columns: ColumnConfig[]` - 列配置
  - `data: any[]` - 数据数组
  - `filename?: string` - 文件名（默认：`export_YYYYMMDD_HHmmss.pdf`）
  - `title?: string` - PDF标题
  - `orientation?: 'portrait' | 'landscape'` - 页面方向（默认：`portrait`）
  - `pageSize?: 'a4' | 'letter' | 'legal'` - 页面大小（默认：`a4`）
  - `margin?: {top?, right?, bottom?, left?}` - 边距（默认：20, 15, 20, 15）
  - `onProgress?: (progress: ExportProgress) => void` - 进度回调
  - `chunkSize?: number` - 分页大小（默认：50）

### ExportService.downloadTemplate(options)

下载模板文件。

**参数：**
- `options: TemplateDownloadOptions`
  - `url: string` - 文件URL
  - `filename?: string` - 文件名（默认从URL提取）
  - `onProgress?: (progress: ExportProgress) => void` - 进度回调

### ExportService.downloadWithResume(url, filename, config)

断点续传下载文件。

**参数：**
- `url: string` - 文件URL
- `filename: string` - 文件名
- `config: ResumeConfig`
  - `chunkSize: number` - 分片大小
  - `onChunkComplete?: (chunkIndex, totalChunks) => void` - 分片完成回调
  - `onError?: (error, chunkIndex) => void` - 错误回调

## 类型定义

### ColumnConfig

```typescript
interface ColumnConfig {
  key: string                    // 数据字段key（支持嵌套，如 'user.name'）
  title: string                  // 列标题
  width?: number                 // 列宽（Excel）
  align?: 'left' | 'center' | 'right'  // 对齐方式
  formatter?: (value: any, row: any) => string  // 格式化函数
  children?: ColumnConfig[]      // 子列（用于复杂表头）
}
```

### ExportProgress

```typescript
interface ExportProgress {
  loaded: number      // 已处理数量
  total: number       // 总数量
  percentage: number  // 百分比
}
```

## 注意事项

1. **大数据量处理**
   - Excel建议每页不超过10万条
   - PDF建议每页不超过50条（避免页面过大）
   - 使用分页导出时注意内存占用

2. **复杂表头**
   - 支持多级嵌套
   - 自动合并单元格
   - 确保表头结构正确

3. **数据格式化**
   - 格式化函数接收 `(value, row)` 参数
   - 返回字符串类型
   - 可以访问整行数据进行复杂格式化

4. **进度显示**
   - 大数据量导出时建议显示进度
   - 使用 `onProgress` 回调更新UI

5. **错误处理**
   - 所有方法都会抛出错误
   - 建议使用 try-catch 处理
   - 断点续传支持错误回调

6. **浏览器兼容性**
   - 需要支持 Blob 和 URL.createObjectURL
   - 现代浏览器都支持

## 完整示例

```typescript
import { exportService } from '@/utils/ExportService'
import dayjs from '@/utils/date'

// 导出预约统计报表
async function exportReservationReport() {
  try {
    // 获取数据
    const response = await statisticsApi.getReservationStatistics({
      startDate: '2024-01-01',
      endDate: '2024-01-31'
    })
    
    const options: ExcelExportOptions = {
      columns: [
        {
          key: 'date',
          title: '日期',
          width: 15,
          formatter: (value) => dayjs(value).format('YYYY-MM-DD')
        },
        {
          key: 'count',
          title: '预约数量',
          width: 15,
          align: 'center'
        },
        {
          key: 'duration',
          title: '总时长（小时）',
          width: 20,
          formatter: (value) => value.toFixed(2)
        }
      ],
      data: response.data,
      filename: `预约统计_${dayjs().format('YYYYMMDD')}.xlsx`,
      sheetName: '预约统计',
      onProgress: (progress) => {
        console.log(`导出进度: ${progress.percentage}%`)
      }
    }
    
    await exportService.exportExcel(options)
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}
```

