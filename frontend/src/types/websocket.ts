/**
 * WebSocket相关类型定义
 */

/**
 * WebSocket连接状态
 */
export type WebSocketStatus = 'connecting' | 'connected' | 'disconnected' | 'error' | 'reconnecting'

/**
 * WebSocket消息类型
 */
export enum WebSocketMessageType {
  // 系统消息
  PING = 'ping',
  PONG = 'pong',
  SYSTEM_NOTICE = 'system_notice',        // 系统公告
  ONLINE_USERS = 'online_users',           // 在线用户统计
  
  // 通知消息
  NOTIFICATION = 'notification',          // 通用通知
  RESERVATION_STATUS = 'reservation_status', // 预约状态变更
  RESERVATION_REMINDER = 'reservation_reminder', // 预约提醒
  APPROVAL_NOTIFICATION = 'approval_notification', // 审批通知
  EQUIPMENT_RETURN_REMINDER = 'equipment_return_reminder', // 设备归还提醒
  
  // 错误消息
  ERROR = 'error',
  UNAUTHORIZED = 'unauthorized'
}

/**
 * WebSocket消息基础结构
 */
export interface WebSocketMessage<T = any> {
  type: WebSocketMessageType | string
  data?: T
  timestamp?: number
  messageId?: string
}

/**
 * 预约状态变更消息
 */
export interface ReservationStatusMessage {
  reservationId: number
  status: number // 0-待审核，1-已通过，2-已拒绝，3-已取消
  statusText: string
  approverName?: string
  approveTime?: string
  remark?: string
}

/**
 * 系统公告消息
 */
export interface SystemNoticeMessage {
  id: number
  title: string
  content: string
  level: 'info' | 'warning' | 'error' | 'success'
  publishTime: string
}

/**
 * 在线用户统计消息
 */
export interface OnlineUsersMessage {
  total: number
  students: number
  teachers: number
  admins: number
  updateTime: string
}

/**
 * 心跳消息
 */
export interface HeartbeatMessage {
  timestamp: number
}

/**
 * WebSocket回调函数
 */
export interface WebSocketCallbacks {
  // 通用消息回调
  onMessage?: (message: WebSocketMessage) => void
  
  // 特定类型消息回调
  onNotification?: (notification: any) => void
  onReservationStatusChange?: (message: ReservationStatusMessage) => void
  onSystemNotice?: (notice: SystemNoticeMessage) => void
  onOnlineUsersUpdate?: (stats: OnlineUsersMessage) => void
  
  // 连接状态回调
  onStatusChange?: (status: WebSocketStatus) => void
  onConnect?: () => void
  onDisconnect?: () => void
  onReconnect?: (attempt: number) => void
  
  // 错误回调
  onError?: (error: Event | Error) => void
}

/**
 * WebSocket配置
 */
export interface WebSocketConfig {
  url: string
  protocols?: string | string[]
  reconnect?: {
    enabled: boolean
    maxAttempts: number
    interval: number
    backoff?: 'linear' | 'exponential'
    maxInterval?: number
  }
  heartbeat?: {
    enabled: boolean
    interval: number
    timeout?: number
  }
  messageQueue?: {
    enabled: boolean
    maxSize?: number
  }
}

/**
 * 消息队列项
 */
export interface QueuedMessage {
  message: WebSocketMessage
  timestamp: number
  retries: number
  maxRetries: number
}

