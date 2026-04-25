/**
 * 导出相关类型定义
 */

/**
 * 导出格式
 */
export type ExportFormat = 'excel' | 'pdf'

/**
 * 导出进度回调
 */
export interface ExportProgress {
  loaded: number
  total: number
  percentage: number
}

/**
 * 导出配置
 */
export interface ExportConfig {
  filename?: string
  sheetName?: string
  format?: ExportFormat
  onProgress?: (progress: ExportProgress) => void
  chunkSize?: number // 分页导出每页数据量
}

/**
 * 表头配置
 */
export interface ColumnConfig {
  key: string
  title: string
  width?: number
  align?: 'left' | 'center' | 'right'
  formatter?: (value: any, row: any) => string
  children?: ColumnConfig[] // 支持复杂表头
}

/**
 * Excel导出选项
 */
export interface ExcelExportOptions extends ExportConfig {
  columns: ColumnConfig[]
  data: any[]
  mergeCells?: Array<{
    s: { r: number; c: number }
    e: { r: number; c: number }
  }>
  styles?: Record<string, any>
}

/**
 * PDF导出选项
 */
export interface PDFExportOptions extends ExportConfig {
  columns: ColumnConfig[]
  data: any[]
  title?: string
  orientation?: 'portrait' | 'landscape'
  pageSize?: 'a4' | 'letter' | 'legal'
  margin?: {
    top?: number
    right?: number
    bottom?: number
    left?: number
  }
}

/**
 * 模板下载选项
 */
export interface TemplateDownloadOptions {
  url: string
  filename?: string
  onProgress?: (progress: ExportProgress) => void
}

/**
 * 断点续传配置
 */
export interface ResumeConfig {
  chunkSize: number
  onChunkComplete?: (chunkIndex: number, totalChunks: number) => void
  onError?: (error: Error, chunkIndex: number) => void
}

