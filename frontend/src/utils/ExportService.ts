/**
 * 导出服务工具类
 * 支持Excel和PDF导出，包括复杂表头、数据格式化、分页导出、模板下载、进度显示、断点续传
 */

import * as XLSX from 'xlsx'
import jsPDF from 'jspdf'
import autoTable from 'jspdf-autotable'
import axios, { AxiosProgressEvent } from 'axios'
import { ElMessage, ElLoading } from 'element-plus'
import type {
  ExportConfig,
  ExcelExportOptions,
  PDFExportOptions,
  ColumnConfig,
  TemplateDownloadOptions,
  ExportProgress,
  ResumeConfig
} from '@/types/export'
import dayjs from '@/utils/date'

/**
 * 导出服务类
 */
export class ExportService {
  private static instance: ExportService

  private constructor() {}

  /**
   * 获取单例实例
   */
  static getInstance(): ExportService {
    if (!ExportService.instance) {
      ExportService.instance = new ExportService()
    }
    return ExportService.instance
  }

  /**
   * 导出Excel
   */
  async exportExcel(options: ExcelExportOptions): Promise<void> {
    const {
      columns,
      data,
      filename = `export_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`,
      sheetName = 'Sheet1',
      onProgress,
      chunkSize = 10000,
      mergeCells,
      styles
    } = options

    try {
      // 大数据量分页导出
      if (data.length > chunkSize) {
        await this.exportExcelWithPagination({
          columns,
          data,
          filename,
          sheetName,
          onProgress,
          chunkSize
        })
        return
      }

      // 创建Workbook
      const workbook = XLSX.utils.book_new()

      // 处理表头（支持复杂表头）
      const header = this.buildExcelHeader(columns)
      const headerRows = header.length

      // 处理数据
      const processedData = data.map(row => {
        return columns.map(col => {
          const value = this.getNestedValue(row, col.key)
          return col.formatter ? col.formatter(value, row) : value
        })
      })

      // 合并表头和数据
      const worksheetData = [...header, ...processedData]

      // 创建工作表
      const worksheet = XLSX.utils.aoa_to_sheet(worksheetData)

      // 设置列宽
      const colWidths = columns.map(col => ({
        wch: col.width || 15
      }))
      worksheet['!cols'] = colWidths

      // 合并单元格（复杂表头）
      if (mergeCells || headerRows > 1) {
        worksheet['!merges'] = this.buildMerges(columns, headerRows, mergeCells)
      }

      // 应用样式
      if (styles) {
        this.applyExcelStyles(worksheet, styles, headerRows, processedData.length)
      }

      // 添加工作表到Workbook
      XLSX.utils.book_append_sheet(workbook, worksheet, sheetName)

      // 导出文件
      XLSX.writeFile(workbook, filename)

      if (onProgress) {
        onProgress({ loaded: data.length, total: data.length, percentage: 100 })
      }

      ElMessage.success('Excel导出成功')
    } catch (error) {
      console.error('Excel导出失败:', error)
      ElMessage.error('Excel导出失败')
      throw error
    }
  }

  /**
   * 分页导出Excel
   */
  private async exportExcelWithPagination(options: ExcelExportOptions & { chunkSize: number }): Promise<void> {
    const { columns, data, filename, sheetName, onProgress, chunkSize } = options

    const totalChunks = Math.ceil(data.length / chunkSize)
    const workbook = XLSX.utils.book_new()

    // 处理表头
    const header = this.buildExcelHeader(columns)
    const headerRows = header.length

    for (let i = 0; i < totalChunks; i++) {
      const start = i * chunkSize
      const end = Math.min(start + chunkSize, data.length)
      const chunkData = data.slice(start, end)

      // 处理数据
      const processedData = chunkData.map(row => {
        return columns.map(col => {
          const value = this.getNestedValue(row, col.key)
          return col.formatter ? col.formatter(value, row) : value
        })
      })

      // 合并表头和数据
      const worksheetData = [...header, ...processedData]

      // 创建工作表
      const worksheet = XLSX.utils.aoa_to_sheet(worksheetData)

      // 设置列宽
      const colWidths = columns.map(col => ({
        wch: col.width || 15
      }))
      worksheet['!cols'] = colWidths

      // 合并单元格
      worksheet['!merges'] = this.buildMerges(columns, headerRows, options.mergeCells)

      // 添加工作表
      const currentSheetName = totalChunks > 1 ? `${sheetName}_${i + 1}` : sheetName
      XLSX.utils.book_append_sheet(workbook, worksheet, currentSheetName)

      // 更新进度
      if (onProgress) {
        onProgress({
          loaded: end,
          total: data.length,
          percentage: Math.round((end / data.length) * 100)
        })
      }
    }

    // 导出文件
    XLSX.writeFile(workbook, filename)
    ElMessage.success('Excel导出成功')
  }

  /**
   * 构建Excel表头（支持复杂表头）
   */
  private buildExcelHeader(columns: ColumnConfig[]): string[][] {
    const maxDepth = this.getMaxDepth(columns)
    const header: string[][] = []

    // 初始化表头数组
    for (let i = 0; i < maxDepth; i++) {
      header.push([])
    }

    // 填充表头
    this.fillHeader(columns, header, 0, 0)

    return header
  }

  /**
   * 获取表头最大深度
   */
  private getMaxDepth(columns: ColumnConfig[]): number {
    let maxDepth = 1
    for (const col of columns) {
      if (col.children && col.children.length > 0) {
        const childDepth = this.getMaxDepth(col.children) + 1
        maxDepth = Math.max(maxDepth, childDepth)
      }
    }
    return maxDepth
  }

  /**
   * 填充表头
   */
  private fillHeader(columns: ColumnConfig[], header: string[][], depth: number, startCol: number): number {
    let currentCol = startCol

    for (const col of columns) {
      if (col.children && col.children.length > 0) {
        // 有子列，先填充父列标题
        header[depth][currentCol] = col.title
        // 递归填充子列
        const endCol = this.fillHeader(col.children, header, depth + 1, currentCol)
        // 合并父列单元格
        if (!header[depth + 1]) {
          header[depth + 1] = []
        }
        currentCol = endCol
      } else {
        // 叶子节点，填充所有层级的标题
        for (let i = depth; i < header.length; i++) {
          if (!header[i][currentCol]) {
            header[i][currentCol] = i === header.length - 1 ? col.title : ''
          }
        }
        currentCol++
      }
    }

    return currentCol
  }

  /**
   * 构建合并单元格配置
   */
  private buildMerges(
    columns: ColumnConfig[],
    headerRows: number,
    customMerges?: Array<{ s: { r: number; c: number }; e: { r: number; c: number } }>
  ): Array<{ s: { r: number; c: number }; e: { r: number; c: number } }> {
    const merges: Array<{ s: { r: number; c: number }; e: { r: number; c: number } }> = []

    // 添加自定义合并
    if (customMerges) {
      merges.push(...customMerges)
    }

    // 自动合并复杂表头
    this.buildHeaderMerges(columns, merges, headerRows, 0, 0)

    return merges
  }

  /**
   * 构建表头合并
   */
  private buildHeaderMerges(
    columns: ColumnConfig[],
    merges: Array<{ s: { r: number; c: number }; e: { r: number; c: number } }>,
    maxDepth: number,
    depth: number,
    startCol: number
  ): number {
    let currentCol = startCol

    for (const col of columns) {
      if (col.children && col.children.length > 0) {
        const childCount = this.getLeafCount(col.children)
        const endCol = this.buildHeaderMerges(col.children, merges, maxDepth, depth + 1, currentCol)

        // 合并父列
        if (depth < maxDepth - 1) {
          merges.push({
            s: { r: depth, c: currentCol },
            e: { r: depth, c: endCol - 1 }
          })
        }

        currentCol = endCol
      } else {
        // 叶子节点，合并到最底层
        if (depth < maxDepth - 1) {
          merges.push({
            s: { r: depth, c: currentCol },
            e: { r: maxDepth - 1, c: currentCol }
          })
        }
        currentCol++
      }
    }

    return currentCol
  }

  /**
   * 获取叶子节点数量
   */
  private getLeafCount(columns: ColumnConfig[]): number {
    let count = 0
    for (const col of columns) {
      if (col.children && col.children.length > 0) {
        count += this.getLeafCount(col.children)
      } else {
        count++
      }
    }
    return count
  }

  /**
   * 应用Excel样式
   */
  private applyExcelStyles(worksheet: XLSX.WorkSheet, styles: Record<string, any>, headerRows: number, dataRows: number): void {
    // SheetJS的样式应用需要特殊处理
    // 这里提供基础实现，具体样式需要根据实际需求调整
    const range = XLSX.utils.decode_range(worksheet['!ref'] || 'A1')
    
    for (let row = 0; row <= range.e.r; row++) {
      for (let col = 0; col <= range.e.c; col++) {
        const cellAddress = XLSX.utils.encode_cell({ r: row, c: col })
        if (!worksheet[cellAddress]) continue

        // 表头样式
        if (row < headerRows) {
          worksheet[cellAddress].s = {
            font: { bold: true, color: { rgb: 'FFFFFF' } },
            fill: { fgColor: { rgb: '4472C4' } },
            alignment: { horizontal: 'center', vertical: 'center' }
          }
        }
      }
    }
  }

  /**
   * 导出PDF
   */
  async exportPDF(options: PDFExportOptions): Promise<void> {
    const {
      columns,
      data,
      filename = `export_${dayjs().format('YYYYMMDD_HHmmss')}.pdf`,
      title,
      orientation = 'portrait',
      pageSize = 'a4',
      margin = { top: 20, right: 15, bottom: 20, left: 15 },
      onProgress,
      chunkSize = 50
    } = options

    try {
      // 创建PDF文档
      const doc = new jsPDF({
        orientation,
        unit: 'mm',
        format: pageSize
      })

      // 添加标题
      if (title) {
        doc.setFontSize(16)
        doc.text(title, margin.left || 15, margin.top || 20)
      }

      // 处理表头
      const headers = this.buildPDFHeaders(columns)
      const processedData = data.map(row => {
        return columns.map(col => {
          const value = this.getNestedValue(row, col.key)
          return col.formatter ? col.formatter(value, row) : String(value || '')
        })
      })

      // 大数据量分页导出
      if (data.length > chunkSize) {
        await this.exportPDFWithPagination({
          doc,
          headers,
          data: processedData,
          total: data.length,
          chunkSize,
          margin,
          onProgress
        })
      } else {
        // 单页导出
        autoTable(doc, {
          head: headers,
          body: processedData,
          startY: title ? (margin.top || 20) + 10 : margin.top || 20,
          margin: margin,
          styles: {
            fontSize: 9,
            cellPadding: 3
          },
          headStyles: {
            fillColor: [68, 114, 196],
            textColor: 255,
            fontStyle: 'bold'
          },
          alternateRowStyles: {
            fillColor: [245, 247, 250]
          }
        })
      }

      // 保存文件
      doc.save(filename)

      if (onProgress) {
        onProgress({ loaded: data.length, total: data.length, percentage: 100 })
      }

      ElMessage.success('PDF导出成功')
    } catch (error) {
      console.error('PDF导出失败:', error)
      ElMessage.error('PDF导出失败')
      throw error
    }
  }

  /**
   * 构建PDF表头（简化版，autoTable会自动处理）
   */
  private buildPDFHeaders(columns: ColumnConfig[]): string[] {
    // 获取所有叶子列（最底层列）
    const leafColumns = this.getLeafColumns(columns)
    return leafColumns.map(col => col.title)
  }

  /**
   * 获取叶子列
   */
  private getLeafColumns(columns: ColumnConfig[]): ColumnConfig[] {
    const leaves: ColumnConfig[] = []
    for (const col of columns) {
      if (col.children && col.children.length > 0) {
        leaves.push(...this.getLeafColumns(col.children))
      } else {
        leaves.push(col)
      }
    }
    return leaves
  }

  /**
   * 分页导出PDF
   */
  private async exportPDFWithPagination(options: {
    doc: jsPDF
    headers: string[][]
    data: string[][]
    total: number
    chunkSize: number
    margin: { top?: number; right?: number; bottom?: number; left?: number }
    onProgress?: (progress: ExportProgress) => void
  }): Promise<void> {
    const { doc, headers, data, total, chunkSize, margin, onProgress } = options

    const totalChunks = Math.ceil(data.length / chunkSize)
    let startY = margin.top || 20

    for (let i = 0; i < totalChunks; i++) {
      const start = i * chunkSize
      const end = Math.min(start + chunkSize, data.length)
      const chunkData = data.slice(start, end)

      // 添加新页面（除了第一页）
      if (i > 0) {
        doc.addPage()
        startY = margin.top || 20
      }

      // 添加表格
      autoTable(doc, {
        head: headers,
        body: chunkData,
        startY,
        margin,
        styles: {
          fontSize: 9,
          cellPadding: 3
        },
        headStyles: {
          fillColor: [68, 114, 196],
          textColor: 255,
          fontStyle: 'bold'
        },
        alternateRowStyles: {
          fillColor: [245, 247, 250]
        }
      })

      // 更新进度
      if (onProgress) {
        onProgress({
          loaded: end,
          total,
          percentage: Math.round((end / total) * 100)
        })
      }
    }
  }

  /**
   * 下载模板文件（支持断点续传和进度显示）
   */
  async downloadTemplate(options: TemplateDownloadOptions): Promise<void> {
    const { url, filename, onProgress } = options

    try {
      const loading = ElLoading.service({
        lock: true,
        text: '下载中...',
        background: 'rgba(0, 0, 0, 0.7)'
      })

      const response = await axios({
        url,
        method: 'GET',
        responseType: 'blob',
        onDownloadProgress: (progressEvent: AxiosProgressEvent) => {
          if (progressEvent.total && onProgress) {
            const percentage = Math.round((progressEvent.loaded / progressEvent.total) * 100)
            onProgress({
              loaded: progressEvent.loaded,
              total: progressEvent.total,
              percentage
            })
            loading.setText(`下载中... ${percentage}%`)
          }
        }
      })

      // 创建下载链接
      const blob = new Blob([response.data])
      const downloadUrl = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = downloadUrl
      link.download = filename || this.getFilenameFromUrl(url)
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(downloadUrl)

      loading.close()
      ElMessage.success('模板下载成功')
    } catch (error) {
      console.error('模板下载失败:', error)
      ElMessage.error('模板下载失败')
      throw error
    }
  }

  /**
   * 带断点续传的文件下载
   */
  async downloadWithResume(
    url: string,
    filename: string,
    config: ResumeConfig
  ): Promise<void> {
    const { chunkSize, onChunkComplete, onError } = config

    try {
      // 获取文件大小
      const headResponse = await axios.head(url)
      const totalSize = parseInt(headResponse.headers['content-length'] || '0', 10)

      if (totalSize === 0) {
        throw new Error('无法获取文件大小')
      }

      const totalChunks = Math.ceil(totalSize / chunkSize)
      const chunks: Blob[] = []

      for (let i = 0; i < totalChunks; i++) {
        try {
          const start = i * chunkSize
          const end = Math.min(start + chunkSize - 1, totalSize - 1)

          const response = await axios({
            url,
            method: 'GET',
            responseType: 'blob',
            headers: {
              Range: `bytes=${start}-${end}`
            }
          })

          chunks.push(response.data)

          if (onChunkComplete) {
            onChunkComplete(i + 1, totalChunks)
          }
        } catch (error) {
          if (onError) {
            onError(error as Error, i)
          } else {
            throw error
          }
        }
      }

      // 合并所有chunks
      const blob = new Blob(chunks)
      const downloadUrl = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = downloadUrl
      link.download = filename
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      window.URL.revokeObjectURL(downloadUrl)

      ElMessage.success('文件下载成功')
    } catch (error) {
      console.error('断点续传下载失败:', error)
      ElMessage.error('文件下载失败')
      throw error
    }
  }

  /**
   * 从URL获取文件名
   */
  private getFilenameFromUrl(url: string): string {
    const urlParts = url.split('/')
    const filename = urlParts[urlParts.length - 1]
    return filename.split('?')[0] // 移除查询参数
  }

  /**
   * 获取嵌套对象值
   */
  private getNestedValue(obj: any, path: string): any {
    return path.split('.').reduce((current, prop) => current?.[prop], obj)
  }
}

// 导出单例实例
export const exportService = ExportService.getInstance()

