/**
 * 实验室相关类型定义
 */

/**
 * 实验室信息
 */
export interface Laboratory {
  id: number
  labName: string
  labNumber: string
  capacity: number
  location?: string
  openTime?: string
  closeTime?: string
  equipmentInfo?: string
  status: number
  adminName?: string
  adminId?: number
  description?: string
  availableTime?: string
}

/**
 * 实验室详情DTO
 */
export interface LaboratoryDetailDTO {
  id: number
  labName: string
  labNumber: string
  capacity: number
  location?: string
  openTime?: string
  closeTime?: string
  equipmentInfo?: string
  status: number
  adminName?: string
  adminId?: number
  description?: string
  availableTime?: string
}

/**
 * 实验室创建数据
 */
export interface LaboratoryCreateData {
  labName: string
  labNumber: string
  capacity: number
  location?: string
  openTime?: string
  closeTime?: string
  equipmentInfo?: string
  description?: string
}

/**
 * 实验室更新数据
 */
export interface LaboratoryUpdateData {
  labName?: string
  capacity?: number
  location?: string
  openTime?: string
  closeTime?: string
  equipmentInfo?: string
  status?: number
  description?: string
}

/**
 * 实验室查询参数
 */
export interface LaboratoryQueryParams {
  page?: number
  size?: number
  labName?: string
  location?: string
  status?: number
}

/**
 * 可用实验室查询参数
 */
export interface AvailableLaboratoryParams {
  startTime: string
  endTime: string
  capacity?: number
}

/**
 * 实验室预约时间表
 */
export interface LaboratoryScheduleDTO {
  startTime: string
  endTime: string
  status: number
  userName: string
  purpose?: string
}

/**
 * 实验室使用统计
 */
export interface LaboratoryStatisticsDTO {
  labId: number
  labName: string
  labNumber: string
  totalReservations: number
  totalHours: number
  usageRate: number
}

/**
 * 设备信息
 */
export interface EquipmentInfo {
  id?: number
  name: string
  model?: string
  quantity: number
  available?: number
  status?: number
}

/**
 * 日历事件
 */
export interface CalendarEvent {
  id?: number
  title: string
  start: string
  end: string
  status: number
  userName?: string
  purpose?: string
  color?: string
}

