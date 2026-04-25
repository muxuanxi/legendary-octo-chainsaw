/**
 * WebSocket服务
 * 支持实时消息推送、预约状态变更通知、系统公告推送、在线用户统计、断线重连、心跳检测
 */

import { ElMessage } from 'element-plus'
import type {
  WebSocketStatus,
  WebSocketMessage,
  WebSocketMessageType,
  WebSocketCallbacks,
  WebSocketConfig,
  QueuedMessage,
  ReservationStatusMessage,
  SystemNoticeMessage,
  OnlineUsersMessage
} from '@/types/websocket'
import type { NotificationDTO } from '@/types/notification'

/**
 * WebSocket服务类
 */
export class WebSocketService {
  private ws: WebSocket | null = null
  private config: WebSocketConfig | null = null
  private callbacks: WebSocketCallbacks = {}
  private status: WebSocketStatus = 'disconnected'
  
  // 重连相关
  private reconnectTimer: number | null = null
  private reconnectAttempts = 0
  private reconnectConfig = {
    enabled: true,
    maxAttempts: 5,
    interval: 3000,
    backoff: 'exponential' as 'linear' | 'exponential',
    maxInterval: 30000
  }
  
  // 心跳相关
  private heartbeatTimer: number | null = null
  private heartbeatTimeoutTimer: number | null = null
  private heartbeatConfig = {
    enabled: true,
    interval: 30000, // 30秒
    timeout: 10000 // 10秒超时
  }
  
  // 消息队列
  private messageQueue: QueuedMessage[] = []
  private queueConfig = {
    enabled: true,
    maxSize: 100
  }
  
  // 在线用户统计
  private onlineUsers: OnlineUsersMessage | null = null
  
  /**
   * 连接WebSocket
   */
  connect(config: WebSocketConfig, callbacks: WebSocketCallbacks = {}): void {
    this.config = config
    this.callbacks = callbacks
    
    // 应用配置
    if (config.reconnect) {
      this.reconnectConfig = { ...this.reconnectConfig, ...config.reconnect }
    }
    if (config.heartbeat) {
      this.heartbeatConfig = { ...this.heartbeatConfig, ...config.heartbeat }
    }
    if (config.messageQueue) {
      this.queueConfig = { ...this.queueConfig, ...config.messageQueue }
    }
    
    // 如果已连接，先断开
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket already connected')
      return
    }
    
    this.doConnect()
  }
  
  /**
   * 执行连接
   */
  private doConnect(): void {
    if (!this.config) {
      throw new Error('WebSocket config is required')
    }
    
    this.setStatus('connecting')
    
    try {
      this.ws = new WebSocket(this.config.url, this.config.protocols)
      this.setupEventHandlers()
    } catch (error) {
      console.error('WebSocket connection error:', error)
      this.setStatus('error')
      this.handleError(error as Error)
      this.scheduleReconnect()
    }
  }
  
  /**
   * 设置事件处理器
   */
  private setupEventHandlers(): void {
    if (!this.ws) return
    
    this.ws.onopen = () => {
      console.log('WebSocket connected')
      this.setStatus('connected')
      this.reconnectAttempts = 0
      
      // 启动心跳
      if (this.heartbeatConfig.enabled) {
        this.startHeartbeat()
      }
      
      // 处理消息队列
      this.processMessageQueue()
      
      // 触发连接回调
      if (this.callbacks.onConnect) {
        this.callbacks.onConnect()
      }
    }
    
    this.ws.onmessage = (event) => {
      this.handleMessage(event)
    }
    
    this.ws.onerror = (error) => {
      console.error('WebSocket error:', error)
      this.setStatus('error')
      this.handleError(error)
    }
    
    this.ws.onclose = (event) => {
      console.log('WebSocket disconnected', event.code, event.reason)
      this.setStatus('disconnected')
      this.stopHeartbeat()
      
      // 触发断开回调
      if (this.callbacks.onDisconnect) {
        this.callbacks.onDisconnect()
      }
      
      // 尝试重连
      if (this.reconnectConfig.enabled && !event.wasClean) {
        this.scheduleReconnect()
      }
    }
  }
  
  /**
   * 处理接收到的消息
   */
  private handleMessage(event: MessageEvent): void {
    try {
      const message: WebSocketMessage = JSON.parse(event.data)
      
      // 处理心跳响应
      if (message.type === WebSocketMessageType.PONG) {
        this.handlePong()
        return
      }
      
      // 重置心跳超时
      if (this.heartbeatConfig.enabled) {
        this.resetHeartbeatTimeout()
      }
      
      // 根据消息类型分发处理
      this.dispatchMessage(message)
      
      // 触发通用消息回调
      if (this.callbacks.onMessage) {
        this.callbacks.onMessage(message)
      }
    } catch (error) {
      console.error('Failed to parse WebSocket message:', error)
    }
  }
  
  /**
   * 分发消息到对应的处理器
   */
  private dispatchMessage(message: WebSocketMessage): void {
    switch (message.type) {
      case WebSocketMessageType.NOTIFICATION:
        this.handleNotification(message.data as NotificationDTO)
        break
        
      case WebSocketMessageType.RESERVATION_STATUS:
        this.handleReservationStatusChange(message.data as ReservationStatusMessage)
        break
        
      case WebSocketMessageType.RESERVATION_REMINDER:
        this.handleReservationReminder(message.data as NotificationDTO)
        break
        
      case WebSocketMessageType.APPROVAL_NOTIFICATION:
        this.handleApprovalNotification(message.data as NotificationDTO)
        break
        
      case WebSocketMessageType.EQUIPMENT_RETURN_REMINDER:
        this.handleEquipmentReturnReminder(message.data as NotificationDTO)
        break
        
      case WebSocketMessageType.SYSTEM_NOTICE:
        this.handleSystemNotice(message.data as SystemNoticeMessage)
        break
        
      case WebSocketMessageType.ONLINE_USERS:
        this.handleOnlineUsersUpdate(message.data as OnlineUsersMessage)
        break
        
      case WebSocketMessageType.ERROR:
        this.handleErrorMessage(message.data as { message: string })
        break
        
      case WebSocketMessageType.UNAUTHORIZED:
        this.handleUnauthorized()
        break
        
      default:
        console.warn('Unknown message type:', message.type)
    }
  }
  
  /**
   * 处理通知消息
   */
  private handleNotification(notification: NotificationDTO): void {
    if (this.callbacks.onNotification) {
      this.callbacks.onNotification(notification)
    }
  }
  
  /**
   * 处理预约状态变更
   */
  private handleReservationStatusChange(data: ReservationStatusMessage): void {
    if (this.callbacks.onReservationStatusChange) {
      this.callbacks.onReservationStatusChange(data)
    }
    
    // 显示提示消息
    const statusText = data.statusText || this.getStatusText(data.status)
    ElMessage.info(`预约状态已更新：${statusText}`)
  }
  
  /**
   * 处理预约提醒
   */
  private handleReservationReminder(notification: NotificationDTO): void {
    this.handleNotification(notification)
    ElMessage.warning(notification.title || '预约提醒')
  }
  
  /**
   * 处理审批通知
   */
  private handleApprovalNotification(notification: NotificationDTO): void {
    this.handleNotification(notification)
    ElMessage.info(notification.title || '您有新的审批通知')
  }
  
  /**
   * 处理设备归还提醒
   */
  private handleEquipmentReturnReminder(notification: NotificationDTO): void {
    this.handleNotification(notification)
    ElMessage.warning(notification.title || '设备归还提醒')
  }
  
  /**
   * 处理系统公告
   */
  private handleSystemNotice(notice: SystemNoticeMessage): void {
    if (this.callbacks.onSystemNotice) {
      this.callbacks.onSystemNotice(notice)
    }
    
    // 根据级别显示不同的消息
    switch (notice.level) {
      case 'error':
        ElMessage.error(notice.title)
        break
      case 'warning':
        ElMessage.warning(notice.title)
        break
      case 'success':
        ElMessage.success(notice.title)
        break
      default:
        ElMessage.info(notice.title)
    }
  }
  
  /**
   * 处理在线用户统计更新
   */
  private handleOnlineUsersUpdate(stats: OnlineUsersMessage): void {
    this.onlineUsers = stats
    // 可以在这里更新UI显示在线用户数
    console.log('Online users updated:', stats)
  }
  
  /**
   * 处理错误消息
   */
  private handleErrorMessage(data: { message: string }): void {
    ElMessage.error(data.message || 'WebSocket错误')
  }
  
  /**
   * 处理未授权
   */
  private handleUnauthorized(): void {
    ElMessage.error('WebSocket连接未授权，请重新登录')
    this.disconnect()
    // 可以在这里触发登出逻辑
  }
  
  /**
   * 发送消息
   */
  send(message: WebSocketMessage): boolean {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      try {
        this.ws.send(JSON.stringify(message))
        return true
      } catch (error) {
        console.error('Failed to send message:', error)
        // 如果队列启用，加入队列
        if (this.queueConfig.enabled) {
          this.enqueueMessage(message)
        }
        return false
      }
    } else {
      // 如果未连接且队列启用，加入队列
      if (this.queueConfig.enabled) {
        this.enqueueMessage(message)
      } else {
        console.warn('WebSocket is not connected')
      }
      return false
    }
  }
  
  /**
   * 将消息加入队列
   */
  private enqueueMessage(message: WebSocketMessage): void {
    if (this.messageQueue.length >= (this.queueConfig.maxSize || 100)) {
      // 队列已满，移除最旧的消息
      this.messageQueue.shift()
    }
    
    this.messageQueue.push({
      message,
      timestamp: Date.now(),
      retries: 0,
      maxRetries: 3
    })
  }
  
  /**
   * 处理消息队列
   */
  private processMessageQueue(): void {
    if (this.messageQueue.length === 0) return
    
    const queue = [...this.messageQueue]
    this.messageQueue = []
    
    queue.forEach(item => {
      if (this.send(item.message)) {
        // 发送成功，从队列移除
      } else {
        // 发送失败，重新加入队列（如果未超过重试次数）
        if (item.retries < item.maxRetries) {
          item.retries++
          this.messageQueue.push(item)
        }
      }
    })
  }
  
  /**
   * 断开连接
   */
  disconnect(): void {
    this.stopHeartbeat()
    this.clearReconnectTimer()
    this.reconnectConfig.enabled = false
    
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
    
    this.setStatus('disconnected')
    this.messageQueue = []
  }
  
  /**
   * 设置状态
   */
  private setStatus(status: WebSocketStatus): void {
    if (this.status !== status) {
      this.status = status
      if (this.callbacks.onStatusChange) {
        this.callbacks.onStatusChange(status)
      }
    }
  }
  
  /**
   * 获取当前状态
   */
  getStatus(): WebSocketStatus {
    return this.status
  }
  
  /**
   * 获取在线用户统计
   */
  getOnlineUsers(): OnlineUsersMessage | null {
    return this.onlineUsers
  }
  
  /**
   * 安排重连
   */
  private scheduleReconnect(): void {
    if (!this.reconnectConfig.enabled) {
      return
    }
    
    if (this.reconnectAttempts >= this.reconnectConfig.maxAttempts) {
      console.error('Max reconnect attempts reached')
      ElMessage.error('WebSocket连接失败，请刷新页面重试')
      this.setStatus('error')
      return
    }
    
    this.reconnectAttempts++
    this.setStatus('reconnecting')
    
    // 计算重连间隔（支持指数退避）
    let interval = this.reconnectConfig.interval
    if (this.reconnectConfig.backoff === 'exponential') {
      interval = Math.min(
        this.reconnectConfig.interval * Math.pow(2, this.reconnectAttempts - 1),
        this.reconnectConfig.maxInterval || 30000
      )
    }
    
    console.log(`Attempting to reconnect (${this.reconnectAttempts}/${this.reconnectConfig.maxAttempts}) in ${interval}ms...`)
    
    if (this.callbacks.onReconnect) {
      this.callbacks.onReconnect(this.reconnectAttempts)
    }
    
    this.reconnectTimer = window.setTimeout(() => {
      if (this.config) {
        this.doConnect()
      }
    }, interval)
  }
  
  /**
   * 清除重连定时器
   */
  private clearReconnectTimer(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }
  
  /**
   * 开始心跳
   */
  private startHeartbeat(): void {
    this.stopHeartbeat()
    
    this.heartbeatTimer = window.setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.send({
          type: WebSocketMessageType.PING,
          data: { timestamp: Date.now() }
        })
        
        // 设置心跳超时
        this.resetHeartbeatTimeout()
      }
    }, this.heartbeatConfig.interval)
  }
  
  /**
   * 重置心跳超时
   */
  private resetHeartbeatTimeout(): void {
    if (this.heartbeatTimeoutTimer) {
      clearTimeout(this.heartbeatTimeoutTimer)
    }
    
    if (this.heartbeatConfig.timeout) {
      this.heartbeatTimeoutTimer = window.setTimeout(() => {
        console.warn('Heartbeat timeout, reconnecting...')
        if (this.ws) {
          this.ws.close()
        }
      }, this.heartbeatConfig.timeout)
    }
  }
  
  /**
   * 处理心跳响应
   */
  private handlePong(): void {
    // 心跳响应已收到，清除超时定时器
    if (this.heartbeatTimeoutTimer) {
      clearTimeout(this.heartbeatTimeoutTimer)
      this.heartbeatTimeoutTimer = null
    }
  }
  
  /**
   * 停止心跳
   */
  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
    
    if (this.heartbeatTimeoutTimer) {
      clearTimeout(this.heartbeatTimeoutTimer)
      this.heartbeatTimeoutTimer = null
    }
  }
  
  /**
   * 处理错误
   */
  private handleError(error: Event | Error): void {
    if (this.callbacks.onError) {
      this.callbacks.onError(error)
    }
  }
  
  /**
   * 获取状态文本
   */
  private getStatusText(status: number): string {
    const statusMap: Record<number, string> = {
      0: '待审核',
      1: '已通过',
      2: '已拒绝',
      3: '已取消'
    }
    return statusMap[status] || '未知'
  }
  
  /**
   * 订阅消息类型
   */
  subscribe(messageType: WebSocketMessageType | string, callback: (data: any) => void): void {
    // 可以扩展为支持多个订阅者
    // 这里简化处理，通过callbacks实现
    if (messageType === WebSocketMessageType.NOTIFICATION) {
      this.callbacks.onNotification = callback
    } else if (messageType === WebSocketMessageType.RESERVATION_STATUS) {
      this.callbacks.onReservationStatusChange = callback
    } else if (messageType === WebSocketMessageType.SYSTEM_NOTICE) {
      this.callbacks.onSystemNotice = callback
    } else if (messageType === WebSocketMessageType.ONLINE_USERS) {
      this.callbacks.onOnlineUsersUpdate = callback
    }
  }
}

// 导出单例实例
export const websocketService = new WebSocketService()

// 导出消息类型枚举
export { WebSocketMessageType }

