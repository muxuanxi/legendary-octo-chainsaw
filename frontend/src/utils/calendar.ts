/**
 * 日历工具函数
 */

import type { CalendarEvent, TimeSlotStatus, ReservationStatus, ConflictCheckResult, ReservationRule } from '@/types/calendar'
import dayjs from '@/utils/date'

/**
 * 获取预约状态对应的颜色
 */
export function getStatusColor(status: ReservationStatus | TimeSlotStatus): {
  backgroundColor: string
  borderColor: string
  textColor: string
} {
  switch (status) {
    case ReservationStatus.APPROVED:
    case TimeSlotStatus.RESERVED:
      return {
        backgroundColor: '#f56c6c',
        borderColor: '#f56c6c',
        textColor: '#ffffff'
      }
    case ReservationStatus.PENDING:
    case TimeSlotStatus.PENDING:
      return {
        backgroundColor: '#e6a23c',
        borderColor: '#e6a23c',
        textColor: '#ffffff'
      }
    case TimeSlotStatus.FREE:
      return {
        backgroundColor: '#67c23a',
        borderColor: '#67c23a',
        textColor: '#ffffff'
      }
    case TimeSlotStatus.UNAVAILABLE:
      return {
        backgroundColor: '#c0c4cc',
        borderColor: '#c0c4cc',
        textColor: '#ffffff'
      }
    case ReservationStatus.REJECTED:
    case ReservationStatus.CANCELLED:
      return {
        backgroundColor: '#909399',
        borderColor: '#909399',
        textColor: '#ffffff'
      }
    default:
      return {
        backgroundColor: '#409eff',
        borderColor: '#409eff',
        textColor: '#ffffff'
      }
  }
}

/**
 * 检测时间冲突
 */
export function checkTimeConflict(
  start: Date,
  end: Date,
  events: CalendarEvent[],
  excludeEventId?: string | number
): ConflictCheckResult {
  const conflicts: CalendarEvent[] = []
  
  for (const event of events) {
    // 排除指定事件
    if (excludeEventId && event.id === excludeEventId) {
      continue
    }
    
    // 检查时间重叠
    const eventStart = dayjs(event.start).toDate()
    const eventEnd = dayjs(event.end).toDate()
    
    // 时间冲突判断：新时间段与已有事件有重叠
    if (
      (start < eventEnd && end > eventStart) &&
      (event.status === ReservationStatus.APPROVED || event.status === TimeSlotStatus.RESERVED)
    ) {
      conflicts.push(event)
    }
  }
  
  return {
    hasConflict: conflicts.length > 0,
    conflicts,
    message: conflicts.length > 0
      ? `与 ${conflicts.length} 个已预约时间段冲突`
      : undefined
  }
}

/**
 * 验证预约规则
 */
export function validateReservationRule(
  start: Date,
  end: Date,
  rule: ReservationRule
): { valid: boolean; message?: string } {
  const now = new Date()
  const duration = dayjs(end).diff(dayjs(start), 'minute')
  
  // 检查最少预约时长
  if (rule.minDuration && duration < rule.minDuration) {
    return {
      valid: false,
      message: `预约时长不能少于 ${rule.minDuration} 分钟`
    }
  }
  
  // 检查最大预约时长
  if (rule.maxDuration && duration > rule.maxDuration) {
    return {
      valid: false,
      message: `预约时长不能超过 ${rule.maxDuration} 分钟`
    }
  }
  
  // 检查最少提前预约时间
  if (rule.minAdvanceBooking) {
    const advanceTime = dayjs(start).diff(dayjs(now), 'minute')
    if (advanceTime < rule.minAdvanceBooking) {
      return {
        valid: false,
        message: `至少需要提前 ${rule.minAdvanceBooking} 分钟预约`
      }
    }
  }
  
  // 检查最多提前预约时间
  if (rule.maxAdvanceBooking) {
    const advanceTime = dayjs(start).diff(dayjs(now), 'minute')
    if (advanceTime > rule.maxAdvanceBooking) {
      return {
        valid: false,
        message: `最多只能提前 ${rule.maxAdvanceBooking} 分钟预约`
      }
    }
  }
  
  // 检查允许预约的星期
  if (rule.allowedDays && rule.allowedDays.length > 0) {
    const dayOfWeek = dayjs(start).day()
    if (!rule.allowedDays.includes(dayOfWeek)) {
      return {
        valid: false,
        message: '该日期不允许预约'
      }
    }
  }
  
  // 检查允许预约的时间段
  if (rule.allowedHours) {
    const startHour = dayjs(start).hour()
    const endHour = dayjs(end).hour()
    
    if (startHour < rule.allowedHours.start || endHour > rule.allowedHours.end) {
      return {
        valid: false,
        message: `只能在 ${rule.allowedHours.start}:00 - ${rule.allowedHours.end}:00 之间预约`
      }
    }
  }
  
  return { valid: true }
}

/**
 * 格式化时间段显示
 */
export function formatTimeSlot(start: Date, end: Date): string {
  return `${dayjs(start).format('HH:mm')} - ${dayjs(end).format('HH:mm')}`
}

/**
 * 将预约数据转换为日历事件
 */
export function convertToCalendarEvent(
  reservation: any,
  status: ReservationStatus | TimeSlotStatus
): CalendarEvent {
  const colors = getStatusColor(status)
  
  return {
    id: reservation.id || reservation.startTime,
    title: reservation.title || reservation.userName || reservation.labName || '预约',
    start: reservation.startTime || reservation.start,
    end: reservation.endTime || reservation.end,
    status,
    labId: reservation.labId,
    labName: reservation.labName,
    userId: reservation.userId,
    userName: reservation.userName,
    purpose: reservation.purpose,
    backgroundColor: colors.backgroundColor,
    borderColor: colors.borderColor,
    textColor: colors.textColor,
    extendedProps: {
      ...reservation
    }
  }
}

/**
 * 生成时间段（用于显示空闲时间段）
 */
export function generateTimeSlots(
  start: Date,
  end: Date,
  intervalMinutes: number = 30
): Array<{ start: Date; end: Date }> {
  const slots: Array<{ start: Date; end: Date }> = []
  let current = dayjs(start)
  const endTime = dayjs(end)
  
  while (current.isBefore(endTime)) {
    const slotEnd = current.add(intervalMinutes, 'minute')
    if (slotEnd.isAfter(endTime)) {
      break
    }
    
    slots.push({
      start: current.toDate(),
      end: slotEnd.toDate()
    })
    
    current = slotEnd
  }
  
  return slots
}

/**
 * 检查时间段是否可用
 */
export function isTimeSlotAvailable(
  slot: { start: Date; end: Date },
  events: CalendarEvent[]
): boolean {
  const conflict = checkTimeConflict(slot.start, slot.end, events)
  return !conflict.hasConflict
}

