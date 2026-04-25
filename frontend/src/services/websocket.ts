/**
 * WebSocket服务（兼容旧版本）
 * 为了向后兼容，保留此文件，实际使用新的WebSocketService.ts
 * 
 * @deprecated 请使用 @/services/WebSocketService 替代
 */

import { websocketService as newService } from './WebSocketService'
import type { WebSocketStatus } from '@/types/websocket'
import type { NotificationDTO } from '@/types/notification'

// 兼容旧版本的接口
export type { WebSocketStatus }

export interface WebSocketCallbacks {
  onMessage?: (notification: NotificationDTO) => void
  onStatusChange?: (status: WebSocketStatus) => void
  onError?: (error: Event) => void
}

// 兼容旧版本的连接方法
class LegacyWebSocketService {
  connect(url: string, callbacks: WebSocketCallbacks = {}) {
    newService.connect({
      url,
      reconnect: {
        enabled: true,
        maxAttempts: 5,
        interval: 3000,
        backoff: 'exponential',
        maxInterval: 30000
      },
      heartbeat: {
        enabled: true,
        interval: 30000,
        timeout: 10000
      }
    }, {
      onNotification: callbacks.onMessage,
      onStatusChange: callbacks.onStatusChange,
      onError: callbacks.onError ? (error: Event | Error) => {
        if (error instanceof Event) {
          callbacks.onError!(error)
        }
      } : undefined
    })
  }

  disconnect() {
    newService.disconnect()
  }

  send(message: any) {
    newService.send(message)
  }

  getStatus(): WebSocketStatus {
    return newService.getStatus()
  }
}

// 导出兼容实例
export const websocketService = new LegacyWebSocketService()

// 同时导出新的服务
export { websocketService as newWebSocketService } from './WebSocketService'
// 从types导入并导出WebSocketMessageType
export { WebSocketMessageType } from '@/types/websocket'

