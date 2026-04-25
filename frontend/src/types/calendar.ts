/**
 * 日历相关类型定义
 */

/**
 * 预约状态
 */
export enum ReservationStatus {
  PENDING = 0,    // 待审核
  APPROVED = 1,    // 已通过
  REJECTED = 2,    // 已拒绝
  CANCELLED = 3    // 已取消
}

/**
 * 时间段状态
 */
export enum TimeSlotStatus {
  FREE = 'free',           // 空闲
  RESERVED = 'reserved',    // 已预约
  PENDING = 'pending',     // 审核中
  UNAVAILABLE = 'unavailable' // 不可用
}

/**
 * 日历事件
 */
export interface CalendarEvent {
  id: string | number
  title: string
  start: Date | string
  end: Date | string
  status: ReservationStatus | TimeSlotStatus
  labId?: number
  labName?: string
  userId?: number
  userName?: string
  purpose?: string
  backgroundColor?: string
  borderColor?: string
  textColor?: string
  extendedProps?: Record<string, any>
}

/**
 * 选中的时间段
 */
export interface SelectedTimeSlot {
  start: Date
  end: Date
  labId: number
}

/**
 * 预约规则
 */
export interface ReservationRule {
  minDuration?: number  // 最少预约时长（分钟）
  maxDuration?: number  // 最大预约时长（分钟）
  minAdvanceBooking?: number  // 最少提前预约时间（分钟）
  maxAdvanceBooking?: number  // 最多提前预约时间（分钟）
  allowedDays?: number[]  // 允许预约的星期（0-6，0为周日）
  allowedHours?: { start: number; end: number }  // 允许预约的时间段（小时）
}

/**
 * 时间冲突检测结果
 */
export interface ConflictCheckResult {
  hasConflict: boolean
  conflicts: CalendarEvent[]
  message?: string
}

/**
 * 日历视图类型
 */
export type CalendarView = 'dayGridMonth' | 'timeGridWeek' | 'timeGridDay'

