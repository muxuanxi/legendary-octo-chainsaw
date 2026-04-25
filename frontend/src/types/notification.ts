/**
 * 通知相关类型定义
 */

/**
 * 通知信息
 */
export interface NotificationDTO {
  id: number
  title: string
  content: string
  type: number // 0-系统消息，1-预约提醒，2-审批通知，3-归还提醒
  isRead: boolean
  sendTime: string // ISO格式时间字符串
  relatedId?: number // 关联ID，如预约ID、设备借用ID等
}

/**
 * 通知查询参数
 */
export interface NotificationQueryParams {
  type?: number // 通知类型
  isRead?: boolean // 是否已读
  page?: number // 页码
  size?: number // 每页大小
}

/**
 * 批量删除请求
 */
export interface BatchDeleteRequest {
  ids: number[]
}

/**
 * 通知类型枚举
 */
export enum NotificationType {
  SYSTEM = 0, // 系统消息
  RESERVATION = 1, // 预约提醒
  APPROVAL = 2, // 审批通知
  RETURN = 3 // 归还提醒
}

/**
 * 通知类型文本映射
 */
export const NotificationTypeText: Record<number, string> = {
  0: '系统消息',
  1: '预约提醒',
  2: '审批通知',
  3: '归还提醒'
}

