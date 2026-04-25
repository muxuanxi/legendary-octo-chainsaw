<template>
  <div class="notification-bell-container">
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
      <el-button
        :icon="Bell"
        circle
        @click="toggleDropdown"
        :class="{ 'has-notification': unreadCount > 0 }"
      />
    </el-badge>

    <el-popover
      v-model:visible="dropdownVisible"
      placement="bottom-end"
      :width="400"
      trigger="click"
      popper-class="notification-popover"
    >
      <template #reference>
        <div></div>
      </template>

      <div class="notification-dropdown">
        <div class="dropdown-header">
          <h4>通知</h4>
          <div class="header-actions">
            <el-button type="text" size="small" @click="handleMarkAllAsRead">
              全部已读
            </el-button>
            <el-button type="text" size="small" @click="goToNotificationCenter">
              查看全部
            </el-button>
          </div>
        </div>

        <div class="dropdown-content" v-loading="loading">
          <el-empty
            v-if="!loading && recentNotifications.length === 0"
            description="暂无通知"
            :image-size="80"
          />

          <div
            v-for="notification in recentNotifications"
            :key="notification.id"
            class="notification-item"
            :class="{ 'unread': !notification.isRead }"
            @click="handleNotificationClick(notification)"
          >
            <div class="notification-icon">
              <el-icon :size="20" :color="getTypeColor(notification.type)">
                <component :is="getTypeIcon(notification.type)" />
              </el-icon>
            </div>
            <div class="notification-info">
              <div class="notification-title">{{ notification.title }}</div>
              <div class="notification-content">{{ notification.content }}</div>
              <div class="notification-time">{{ formatTime(notification.sendTime) }}</div>
            </div>
            <div v-if="!notification.isRead" class="notification-dot"></div>
          </div>
        </div>

        <div class="dropdown-footer">
          <el-button type="text" @click="goToNotificationCenter" style="width: 100%">
            查看全部通知
          </el-button>
        </div>
      </div>
    </el-popover>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, Message, Clock, Warning, InfoFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { notificationApi } from '@/api/notification'
import { websocketService } from '@/services/websocket'
import { useNotificationStore } from '@/stores'
import { useUserStore } from '@/stores'
import type { NotificationDTO } from '@/types/notification'
import dayjs from '@/utils/date'

const router = useRouter()
const notificationStore = useNotificationStore()
const userStore = useUserStore()

const dropdownVisible = ref(false)
const loading = ref(false)
const recentNotifications = ref<NotificationDTO[]>([])

// 未读数量
const unreadCount = computed(() => notificationStore.unreadCount)

// 切换下拉框
const toggleDropdown = () => {
  dropdownVisible.value = !dropdownVisible.value
  if (dropdownVisible.value) {
    loadRecentNotifications()
  }
}

// 加载最近通知
const loadRecentNotifications = async () => {
  // 只有在登录状态下才加载
  if (!userStore.userInfo?.id) {
    return
  }
  
  loading.value = true
  try {
    const res = await notificationApi.getNotifications({
      page: 1,
      size: 10
    })
    const data = res.data.data
    recentNotifications.value = data.content || []
  } catch (error: any) {
    // 静默处理错误，避免未登录时显示错误
    if (error.response?.status !== 401 && error.response?.status !== 403) {
      console.error('加载通知失败:', error)
    }
  } finally {
    loading.value = false
  }
}

// 加载未读数量
const loadUnreadCount = async () => {
  // 只有在登录状态下才加载
  if (!userStore.userInfo?.id) {
    return
  }
  
  try {
    const res = await notificationApi.getUnreadCount()
    notificationStore.setUnreadCount(res.data.data)
  } catch (error: any) {
    // 静默处理错误，避免未登录时显示错误
    if (error.response?.status !== 401 && error.response?.status !== 403) {
      console.error('加载未读数量失败:', error)
    }
  }
}

// 标记所有为已读
const handleMarkAllAsRead = async () => {
  if (!userStore.userInfo?.id) {
    return
  }
  
  try {
    await notificationApi.markAllAsRead()
    notificationStore.markAllAsRead()
    
    // 更新列表中的状态
    recentNotifications.value.forEach(n => {
      n.isRead = true
    })
    
    ElMessage.success('已全部标记为已读')
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 点击通知
const handleNotificationClick = async (notification: NotificationDTO) => {
  if (!userStore.userInfo?.id) {
    return
  }
  
  // 如果未读，标记为已读
  if (!notification.isRead) {
    try {
      await notificationApi.markAsRead(notification.id)
      notification.isRead = true
      notificationStore.markAsRead(notification.id)
    } catch (error: any) {
      console.error('标记已读失败:', error)
    }
  }
  
  // 关闭下拉框
  dropdownVisible.value = false
  
  // 跳转到通知中心
  router.push('/notifications')
  
  // 如果有关联ID，可以跳转到相关页面
  if (notification.relatedId) {
    if (notification.type === 1) {
      // 预约提醒
      router.push(`/reservations/${notification.relatedId}`)
    } else if (notification.type === 3) {
      // 归还提醒
      router.push('/equipments/return')
    }
  }
}

// 跳转到通知中心
const goToNotificationCenter = () => {
  dropdownVisible.value = false
  router.push('/notifications')
}

// 格式化时间
const formatTime = (time: string) => {
  const now = dayjs()
  const notificationTime = dayjs(time)
  const diff = now.diff(notificationTime, 'minute')
  
  if (diff < 1) {
    return '刚刚'
  } else if (diff < 60) {
    return `${diff}分钟前`
  } else if (diff < 1440) {
    return `${Math.floor(diff / 60)}小时前`
  } else if (diff < 10080) {
    return `${Math.floor(diff / 1440)}天前`
  } else {
    return notificationTime.format('YYYY-MM-DD')
  }
}

// 获取类型图标
const getTypeIcon = (type: number) => {
  const icons: Record<number, any> = {
    0: InfoFilled,
    1: Clock,
    2: Message,
    3: Warning
  }
  return icons[type] || InfoFilled
}

// 获取类型颜色
const getTypeColor = (type: number) => {
  const colors: Record<number, string> = {
    0: '#909399',
    1: '#67c23a',
    2: '#e6a23c',
    3: '#f56c6c'
  }
  return colors[type] || '#909399'
}

// WebSocket消息处理
const handleWebSocketMessage = (notification: NotificationDTO) => {
  // 添加到列表顶部
  recentNotifications.value.unshift(notification)
  if (recentNotifications.value.length > 10) {
    recentNotifications.value.pop()
  }
  
  // 更新未读数量
  if (!notification.isRead) {
    notificationStore.incrementUnreadCount()
  }
  
  // 显示提示（如果下拉框未打开）
  if (!dropdownVisible.value) {
    ElMessage.info({
      message: notification.title,
      duration: 3000,
      showClose: true
    })
  }
}

// 初始化WebSocket
const initWebSocket = () => {
  if (!userStore.userInfo?.id) {
    return
  }

  try {
    // WebSocket URL - 开发环境使用代理，生产环境使用实际地址
    const isDev = import.meta.env.DEV
    const wsUrl = isDev 
      ? `ws://${window.location.host}/ws/notifications`
      : `ws://${import.meta.env.VITE_WS_HOST || window.location.host.replace(/:\d+$/, ':8080')}/ws/notifications`
    websocketService.connect(wsUrl, {
      onMessage: handleWebSocketMessage,
      onStatusChange: (status) => {
        console.log('WebSocket status:', status)
      },
      onError: (error) => {
        // 静默处理WebSocket错误，避免未登录时显示错误
        console.error('WebSocket error:', error)
      }
    })
  } catch (error) {
    // 静默处理连接错误
    console.error('WebSocket connection failed:', error)
  }
}

// 监听未读数量变化，自动刷新
watch(unreadCount, () => {
  if (dropdownVisible.value) {
    loadRecentNotifications()
  }
})

onMounted(() => {
  // 只有在登录状态下才初始化和加载
  if (userStore.userInfo?.id) {
    loadUnreadCount()
    initWebSocket()
    
    // 定期刷新未读数量
    const interval = setInterval(() => {
      if (userStore.userInfo?.id) {
        loadUnreadCount()
      }
    }, 30000) // 每30秒刷新一次
    
    onUnmounted(() => {
      clearInterval(interval)
    })
  }
})

onUnmounted(() => {
  websocketService.disconnect()
})
</script>

<style scoped lang="scss">
.notification-bell-container {
  position: relative;

  .el-button {
    &.has-notification {
      animation: pulse 2s infinite;
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

:deep(.notification-popover) {
  padding: 0;
}

.notification-dropdown {
  .dropdown-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border-bottom: 1px solid #ebeef5;

    h4 {
      margin: 0;
      font-size: 16px;
      font-weight: 500;
    }

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .dropdown-content {
    max-height: 400px;
    overflow-y: auto;

    .notification-item {
      display: flex;
      align-items: flex-start;
      padding: 12px 15px;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;
      transition: background-color 0.3s;
      position: relative;

      &:hover {
        background-color: #f5f7fa;
      }

      &.unread {
        background-color: #ecf5ff;
      }

      .notification-icon {
        margin-right: 12px;
        margin-top: 2px;
      }

      .notification-info {
        flex: 1;
        min-width: 0;

        .notification-title {
          font-size: 14px;
          font-weight: 500;
          color: #303133;
          margin-bottom: 4px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .notification-content {
          font-size: 12px;
          color: #606266;
          margin-bottom: 4px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }

        .notification-time {
          font-size: 11px;
          color: #909399;
        }
      }

      .notification-dot {
        position: absolute;
        top: 15px;
        right: 15px;
        width: 8px;
        height: 8px;
        background-color: #f56c6c;
        border-radius: 50%;
      }
    }
  }

  .dropdown-footer {
    padding: 10px;
    border-top: 1px solid #ebeef5;
    text-align: center;
  }
}
</style>

