/**
 * 统计相关类型定义
 */

/**
 * 仪表板统计数据
 */
export interface DashboardStatisticsDTO {
  todayReservations: number // 今日预约数
  pendingReservations: number // 待审核预约数
  activeBorrows: number // 当前设备借用数
  laboratoryUsageRate: number // 实验室使用率
  totalLaboratories: number // 实验室总数
  totalEquipments: number // 设备总数
  totalUsers: number // 用户总数
}

/**
 * 每日预约统计
 */
export interface DailyReservationStatisticsDTO {
  timeSlot: string // 时间段，如：08:00-10:00
  count: number // 预约数量
}

/**
 * 月度预约统计
 */
export interface MonthlyReservationStatisticsDTO {
  date: string // 日期，格式：yyyy-MM-dd
  count: number // 预约数量
}

/**
 * 学期预约统计
 */
export interface SemesterReservationStatisticsDTO {
  labId: number // 实验室ID
  labName: string // 实验室名称
  labNumber: string // 实验室编号
  reservationCount: number // 预约次数
}

/**
 * 实验室使用率统计
 */
export interface LaboratoryUsageStatisticsDTO {
  labId: number // 实验室ID
  labName: string // 实验室名称
  labNumber: string // 实验室编号
  totalHours: number // 总使用时长（小时）
  usageRate: number // 使用率（百分比）
}

/**
 * 设备使用统计
 */
export interface EquipmentUsageStatisticsDTO {
  equipmentId: number // 设备ID
  equipmentName: string // 设备名称
  equipmentNumber: string // 设备编号
  borrowCount: number // 借用次数
  totalHours: number // 总使用时长（小时）
}

/**
 * 用户活跃度统计
 */
export interface UserActivityStatisticsDTO {
  userId: number // 用户ID
  userName: string // 用户名
  userNumber: string // 用户编号
  reservationCount: number // 预约次数
  rank: number // 排名
}

/**
 * 导出请求数据
 */
export interface ExportRequestData {
  reportType: 'reservation' | 'laboratory' | 'equipment' | 'user' // 报表类型
  startDate: string // 开始日期，格式：yyyy-MM-dd
  endDate: string // 结束日期，格式：yyyy-MM-dd
  format: 'excel' | 'pdf' // 格式
}

/**
 * 统计查询参数
 */
export interface StatisticsQueryParams {
  date?: string // 日期，格式：yyyy-MM-dd
  yearMonth?: string // 年月，格式：yyyy-MM
  semester?: string // 学期，如：2023-2024-1
  startDate?: string // 开始日期，格式：yyyy-MM-dd
  endDate?: string // 结束日期，格式：yyyy-MM-dd
}

