# WebSocketService 使用说明

## 功能特性

1. **实时消息推送**
   - 支持多种消息类型
   - 自动消息分发
   - 消息队列机制

2. **预约状态变更通知**
   - 实时接收预约状态更新
   - 自动显示状态变更提示

3. **系统公告推送**
   - 支持不同级别的公告
   - 自动显示公告消息

4. **在线用户统计**
   - 实时更新在线用户数
   - 按角色统计（学生、教师、管理员）

5. **断线重连机制**
   - 自动重连
   - 指数退避策略
   - 可配置重连参数

6. **心跳检测**
   - 自动心跳保活
   - 心跳超时检测
   - 连接状态监控

## 消息类型

- `PING/PONG` - 心跳消息
- `NOTIFICATION` - 通用通知
- `RESERVATION_STATUS` - 预约状态变更
- `RESERVATION_REMINDER` - 预约提醒
- `APPROVAL_NOTIFICATION` - 审批通知
- `EQUIPMENT_RETURN_REMINDER` - 设备归还提醒
- `SYSTEM_NOTICE` - 系统公告
- `ONLINE_USERS` - 在线用户统计
- `ERROR` - 错误消息
- `UNAUTHORIZED` - 未授权

## 使用方法

### 基础连接

```typescript
import { websocketService, WebSocketMessageType } from '@/services/WebSocketService'
import type { WebSocketConfig, WebSocketCallbacks } from '@/types/websocket'

const config: WebSocketConfig = {
  url: 'ws://localhost:8080/ws/notifications',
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
  },
  messageQueue: {
    enabled: true,
    maxSize: 100
  }
}

const callbacks: WebSocketCallbacks = {
  onConnect: () => {
    console.log('WebSocket connected')
  },
  onDisconnect: () => {
    console.log('WebSocket disconnected')
  },
  onStatusChange: (status) => {
    console.log('Status changed:', status)
  },
  onNotification: (notification) => {
    console.log('New notification:', notification)
  },
  onReservationStatusChange: (message) => {
    console.log('Reservation status changed:', message)
  },
  onSystemNotice: (notice) => {
    console.log('System notice:', notice)
  },
  onOnlineUsersUpdate: (stats) => {
    console.log('Online users:', stats)
  },
  onError: (error) => {
    console.error('WebSocket error:', error)
  }
}

websocketService.connect(config, callbacks)
```

### 在Vue组件中使用

```vue
<template>
  <div>
    <div>连接状态: {{ status }}</div>
    <div v-if="onlineUsers">
      在线用户: {{ onlineUsers.total }}
      (学生: {{ onlineUsers.students }}, 
       教师: {{ onlineUsers.teachers }}, 
       管理员: {{ onlineUsers.admins }})
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { websocketService } from '@/services/WebSocketService'
import type { WebSocketConfig, WebSocketCallbacks, OnlineUsersMessage } from '@/types/websocket'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const status = ref(websocketService.getStatus())
const onlineUsers = ref<OnlineUsersMessage | null>(null)

const config: WebSocketConfig = {
  url: import.meta.env.VITE_WS_URL || `ws://${window.location.host}/ws/notifications`,
  reconnect: {
    enabled: true,
    maxAttempts: 5,
    interval: 3000,
    backoff: 'exponential'
  },
  heartbeat: {
    enabled: true,
    interval: 30000
  }
}

const callbacks: WebSocketCallbacks = {
  onStatusChange: (newStatus) => {
    status.value = newStatus
  },
  onNotification: (notification) => {
    // 处理通知
    console.log('Notification:', notification)
  },
  onReservationStatusChange: (message) => {
    // 处理预约状态变更
    console.log('Reservation status:', message)
  },
  onSystemNotice: (notice) => {
    // 处理系统公告
    console.log('System notice:', notice)
  },
  onOnlineUsersUpdate: (stats) => {
    onlineUsers.value = stats
  }
}

onMounted(() => {
  websocketService.connect(config, callbacks)
})

onUnmounted(() => {
  websocketService.disconnect()
})
</script>
```

### 发送消息

```typescript
import { websocketService, WebSocketMessageType } from '@/services/WebSocketService'

// 发送自定义消息
websocketService.send({
  type: 'custom_message',
  data: { content: 'Hello' },
  timestamp: Date.now()
})
```

### 订阅特定消息类型

```typescript
// 订阅预约状态变更
websocketService.subscribe(WebSocketMessageType.RESERVATION_STATUS, (data) => {
  console.log('Reservation status:', data)
})

// 订阅系统公告
websocketService.subscribe(WebSocketMessageType.SYSTEM_NOTICE, (notice) => {
  console.log('System notice:', notice)
})
```

### 获取在线用户统计

```typescript
const stats = websocketService.getOnlineUsers()
if (stats) {
  console.log('Total users:', stats.total)
  console.log('Students:', stats.students)
  console.log('Teachers:', stats.teachers)
  console.log('Admins:', stats.admins)
}
```

## 配置选项

### WebSocketConfig

```typescript
interface WebSocketConfig {
  url: string                    // WebSocket URL（必填）
  protocols?: string | string[]  // 子协议
  reconnect?: {                  // 重连配置
    enabled: boolean             // 是否启用重连（默认：true）
    maxAttempts: number          // 最大重连次数（默认：5）
    interval: number             // 重连间隔（默认：3000ms）
    backoff?: 'linear' | 'exponential'  // 退避策略（默认：exponential）
    maxInterval?: number         // 最大重连间隔（默认：30000ms）
  }
  heartbeat?: {                  // 心跳配置
    enabled: boolean             // 是否启用心跳（默认：true）
    interval: number             // 心跳间隔（默认：30000ms）
    timeout?: number             // 心跳超时（默认：10000ms）
  }
  messageQueue?: {               // 消息队列配置
    enabled: boolean             // 是否启用队列（默认：true）
    maxSize?: number             // 队列最大大小（默认：100）
  }
}
```

### WebSocketCallbacks

```typescript
interface WebSocketCallbacks {
  onMessage?: (message: WebSocketMessage) => void
  onNotification?: (notification: NotificationDTO) => void
  onReservationStatusChange?: (message: ReservationStatusMessage) => void
  onSystemNotice?: (notice: SystemNoticeMessage) => void
  onOnlineUsersUpdate?: (stats: OnlineUsersMessage) => void
  onStatusChange?: (status: WebSocketStatus) => void
  onConnect?: () => void
  onDisconnect?: () => void
  onReconnect?: (attempt: number) => void
  onError?: (error: Event | Error) => void
}
```

## 重连策略

### 线性退避
```typescript
reconnect: {
  backoff: 'linear',
  interval: 3000
}
// 重连间隔：3s, 3s, 3s, 3s, 3s
```

### 指数退避（默认）
```typescript
reconnect: {
  backoff: 'exponential',
  interval: 3000,
  maxInterval: 30000
}
// 重连间隔：3s, 6s, 12s, 24s, 30s（受maxInterval限制）
```

## 心跳机制

心跳用于保持连接活跃，检测连接是否正常：

1. 客户端每30秒发送一次 `PING` 消息
2. 服务器响应 `PONG` 消息
3. 如果10秒内未收到 `PONG`，认为连接断开，触发重连

## 消息队列

当连接断开时，消息会被加入队列：

1. 队列最大容量：100条消息
2. 连接恢复后自动发送队列中的消息
3. 队列满时自动移除最旧的消息

## 完整示例

```typescript
import { websocketService, WebSocketMessageType } from '@/services/WebSocketService'
import { useNotificationStore } from '@/stores'
import { useAuthStore } from '@/stores/auth'

// 在应用初始化时连接WebSocket
export function initWebSocket() {
  const authStore = useAuthStore()
  const notificationStore = useNotificationStore()
  
  if (!authStore.isLoggedIn) {
    return
  }
  
  const wsUrl = import.meta.env.VITE_WS_URL || 
    `ws://${window.location.host.replace(/^https?/, 'ws')}/ws/notifications`
  
  websocketService.connect({
    url: wsUrl,
    reconnect: {
      enabled: true,
      maxAttempts: 10,
      interval: 3000,
      backoff: 'exponential',
      maxInterval: 60000
    },
    heartbeat: {
      enabled: true,
      interval: 30000,
      timeout: 10000
    },
    messageQueue: {
      enabled: true,
      maxSize: 100
    }
  }, {
    onConnect: () => {
      console.log('WebSocket connected')
    },
    onNotification: (notification) => {
      notificationStore.addNotification(notification)
      notificationStore.incrementUnreadCount()
    },
    onReservationStatusChange: (message) => {
      // 更新预约状态
      console.log('Reservation status changed:', message)
    },
    onSystemNotice: (notice) => {
      // 显示系统公告
      ElMessage.info(notice.title)
    },
    onOnlineUsersUpdate: (stats) => {
      // 更新在线用户数
      console.log('Online users:', stats)
    },
    onStatusChange: (status) => {
      console.log('WebSocket status:', status)
    },
    onError: (error) => {
      console.error('WebSocket error:', error)
    }
  })
}

// 在用户登出时断开连接
export function disconnectWebSocket() {
  websocketService.disconnect()
}
```

## 注意事项

1. **连接时机**
   - 建议在用户登录后连接
   - 用户登出时断开连接

2. **URL配置**
   - 开发环境可以使用代理
   - 生产环境需要配置正确的WebSocket URL

3. **错误处理**
   - 实现 `onError` 回调处理错误
   - 监控连接状态，必要时提示用户

4. **性能优化**
   - 合理设置心跳间隔
   - 控制消息队列大小
   - 避免频繁重连

5. **安全性**
   - WebSocket连接需要认证
   - 服务器应验证Token
   - 处理未授权情况

6. **浏览器兼容性**
   - 现代浏览器都支持WebSocket
   - 需要HTTPS环境（生产环境）

## 与后端集成

后端需要实现以下WebSocket端点：

1. `/ws/notifications` - 通知推送端点
2. 支持 `PING/PONG` 心跳
3. 发送格式化的JSON消息
4. 支持Token认证

消息格式示例：
```json
{
  "type": "notification",
  "data": {
    "id": 1,
    "title": "预约提醒",
    "content": "您的预约即将开始",
    "type": 1,
    "isRead": false,
    "sendTime": "2024-01-15T10:00:00"
  },
  "timestamp": 1705312800000
}
```

