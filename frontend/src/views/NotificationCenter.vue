<template>
  <div class="notification-center-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>通知中心</h3>
          <div class="header-actions">
            <el-button
              v-if="selectedNotifications.length > 0"
              type="primary"
              @click="handleBatchMarkAsRead"
            >
              标记已读 ({{ selectedNotifications.length }})
            </el-button>
            <el-button
              v-if="selectedNotifications.length > 0"
              type="danger"
              @click="handleBatchDelete"
            >
              删除 ({{ selectedNotifications.length }})
            </el-button>
            <el-button type="text" @click="handleMarkAllAsRead">
              全部标记为已读
            </el-button>
          </div>
        </div>
      </template>

      <!-- 选项卡 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="未读" name="unread" />
        <el-tab-pane label="已读" name="read" />
      </el-tabs>

      <!-- 通知列表 -->
      <div class="notification-list" v-loading="loading">
        <el-empty v-if="!loading && notificationList.length === 0" description="暂无通知" />

        <div
          v-for="notification in notificationList"
          :key="notification.id"
          class="notification-item"
          :class="{ 'unread': !notification.isRead }"
        >
          <el-checkbox
            v-model="selectedNotifications"
            :label="notification.id"
            @change="handleSelectionChange"
          />
          <div class="notification-content" @click="handleItemClick(notification)">
            <div class="notification-header">
              <h4>{{ notification.title }}</h4>
              <div class="notification-meta">
                <el-tag :type="getTypeTagType(notification.type)" size="small">
                  {{ getTypeText(notification.type) }}
                </el-tag>
                <span class="time">{{ formatTime(notification.sendTime) }}</span>
              </div>
            </div>
            <div class="notification-body">
              <p>{{ notification.content }}</p>
            </div>
          </div>
          <div class="notification-actions">
            <el-button
              v-if="!notification.isRead"
              type="text"
              size="small"
              @click.stop="handleMarkAsRead(notification.id)"
            >
              标记已读
            </el-button>
            <el-button
              type="text"
              size="small"
              @click.stop="handleDelete(notification.id)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { notificationApi } from '@/api/notification'
import { websocketService } from '@/services/websocket'
import { useNotificationStore } from '@/stores'
import { useUserStore } from '@/stores'
import type { NotificationDTO } from '@/types/notification'
import { NotificationTypeText } from '@/types/notification'
import dayjs from '@/utils/date'

const notificationStore = useNotificationStore()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref<'all' | 'unread' | 'read'>('all')
const notificationList = ref<NotificationDTO[]>([])
const selectedNotifications = ref<number[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载通知列表
const loadNotifications = async () => {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value
    }

    if (activeTab.value === 'unread') {
      params.isRead = false
    } else if (activeTab.value === 'read') {
      params.isRead = true
    }

    const res = await notificationApi.getNotifications(params)
    const data = res.data.data
    notificationList.value = data.content || []
    total.value = data.totalElements || 0
  } catch (error: any) {
    ElMessage.error(error.message || '加载通知失败')
  } finally {
    loading.value = false
  }
}

// 加载未读数量
const loadUnreadCount = async () => {
  try {
    const res = await notificationApi.getUnreadCount()
    notificationStore.setUnreadCount(res.data.data)
  } catch (error: any) {
    console.error('加载未读数量失败:', error)
  }
}

// 选项卡切换
const handleTabChange = () => {
  currentPage.value = 1
  selectedNotifications.value = []
  loadNotifications()
}

// 标记为已读
const handleMarkAsRead = async (id: number) => {
  try {
    await notificationApi.markAsRead(id)
    notificationStore.markAsRead(id)
    
    // 更新列表中的状态
    const notification = notificationList.value.find(n => n.id === id)
    if (notification) {
      notification.isRead = true
    }
    
    ElMessage.success('已标记为已读')
    loadUnreadCount()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 标记所有为已读
const handleMarkAllAsRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有通知标记为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await notificationApi.markAllAsRead()
    notificationStore.markAllAsRead()
    
    // 更新列表中的状态
    notificationList.value.forEach(n => {
      n.isRead = true
    })
    
    ElMessage.success('已全部标记为已读')
    loadUnreadCount()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

// 批量标记为已读
const handleBatchMarkAsRead = async () => {
  if (selectedNotifications.value.length === 0) {
    ElMessage.warning('请选择要操作的通知')
    return
  }

  try {
    for (const id of selectedNotifications.value) {
      await notificationApi.markAsRead(id)
      notificationStore.markAsRead(id)
      
      const notification = notificationList.value.find(n => n.id === id)
      if (notification) {
        notification.isRead = true
      }
    }
    
    selectedNotifications.value = []
    ElMessage.success('已标记为已读')
    loadUnreadCount()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 删除通知
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await notificationApi.deleteNotification(id)
    notificationStore.removeNotification(id)
    
    // 从列表中移除
    const index = notificationList.value.findIndex(n => n.id === id)
    if (index > -1) {
      notificationList.value.splice(index, 1)
      total.value--
    }
    
    ElMessage.success('删除成功')
    loadUnreadCount()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedNotifications.value.length === 0) {
    ElMessage.warning('请选择要删除的通知')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedNotifications.value.length} 条通知吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await notificationApi.batchDeleteNotifications({
      ids: selectedNotifications.value
    })

    // 从列表中移除
    selectedNotifications.value.forEach(id => {
      notificationStore.removeNotification(id)
      const index = notificationList.value.findIndex(n => n.id === id)
      if (index > -1) {
        notificationList.value.splice(index, 1)
        total.value--
      }
    })

    selectedNotifications.value = []
    ElMessage.success('删除成功')
    loadUnreadCount()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 点击通知项
const handleItemClick = (notification: NotificationDTO) => {
  if (!notification.isRead) {
    handleMarkAsRead(notification.id)
  }
  
  // 如果有关联ID，可以跳转到相关页面
  if (notification.relatedId) {
    // 根据类型跳转
    if (notification.type === 1) {
      // 预约提醒，跳转到预约详情
      // router.push(`/reservations/${notification.relatedId}`)
    } else if (notification.type === 3) {
      // 归还提醒，跳转到设备归还页面
      // router.push('/equipments/return')
    }
  }
}

// 选择变化
const handleSelectionChange = () => {
  // 可以在这里添加选择变化的逻辑
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pageSize.value = size
  currentPage.value = 1
  loadNotifications()
}

// 页码变化
const handlePageChange = (page: number) => {
  currentPage.value = page
  loadNotifications()
}

// 格式化时间
const formatTime = (time: string) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

// 获取类型文本
const getTypeText = (type: number) => {
  return NotificationTypeText[type] || '未知'
}

// 获取类型标签类型
const getTypeTagType = (type: number) => {
  const types: Record<number, string> = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger'
  }
  return types[type] || 'info'
}

// WebSocket消息处理
const handleWebSocketMessage = (notification: NotificationDTO) => {
  // 如果是当前标签页，添加到列表顶部
  if (activeTab.value === 'all' || (activeTab.value === 'unread' && !notification.isRead)) {
    notificationList.value.unshift(notification)
    if (notificationList.value.length > pageSize.value) {
      notificationList.value.pop()
    }
    total.value++
  }
  
  // 更新未读数量
  if (!notification.isRead) {
    notificationStore.incrementUnreadCount()
  }
  
  // 显示提示
  ElMessage.info(`新通知：${notification.title}`)
}

// 初始化WebSocket
const initWebSocket = () => {
  if (!userStore.userInfo?.id) {
    return
  }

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
      console.error('WebSocket error:', error)
    }
  })
}

onMounted(() => {
  loadNotifications()
  loadUnreadCount()
  initWebSocket()
})

onUnmounted(() => {
  websocketService.disconnect()
})
</script>

<style scoped lang="scss">
.notification-center-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
    }

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .notification-list {
    margin-top: 20px;

    .notification-item {
      display: flex;
      align-items: flex-start;
      padding: 15px;
      border-bottom: 1px solid #ebeef5;
      transition: background-color 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      &.unread {
        background-color: #ecf5ff;
      }

      .notification-content {
        flex: 1;
        margin-left: 10px;
        cursor: pointer;

        .notification-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;

          h4 {
            margin: 0;
            font-size: 16px;
            font-weight: 500;
          }

          .notification-meta {
            display: flex;
            align-items: center;
            gap: 10px;

            .time {
              font-size: 12px;
              color: #909399;
            }
          }
        }

        .notification-body {
          p {
            margin: 0;
            color: #606266;
            font-size: 14px;
            line-height: 1.5;
          }
        }
      }

      .notification-actions {
        margin-left: 10px;
      }
    }
  }
}
</style>

