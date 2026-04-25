import { defineStore } from 'pinia'

// 导出认证和权限相关的 stores
export { useAuthStore } from './auth'
export { usePermissionStore } from './permission'

export const useAppStore = defineStore('app', {
  state: () => ({
    collapsed: false,
    theme: 'light'
  }),
  actions: {
    toggleCollapsed() {
      this.collapsed = !this.collapsed
    },
    setTheme(theme: 'light' | 'dark') {
      this.theme = theme
    }
  }
})

// 为了向后兼容，保留useUserStore，但推荐使用useAuthStore
// 注意：useUserStore和useAuthStore是独立的，不会自动同步
// 建议统一使用useAuthStore
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null as any
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    setToken(token: string) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setUserInfo(userInfo: any) {
      this.userInfo = userInfo
      if (userInfo) {
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
      } else {
        localStorage.removeItem('userInfo')
      }
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    unreadCount: 0,
    notifications: [] as any[]
  }),
  actions: {
    setUnreadCount(count: number) {
      this.unreadCount = count
    },
    incrementUnreadCount() {
      this.unreadCount++
    },
    decrementUnreadCount() {
      if (this.unreadCount > 0) {
        this.unreadCount--
      }
    },
    addNotification(notification: any) {
      this.notifications.unshift(notification)
      if (!notification.isRead) {
        this.incrementUnreadCount()
      }
    },
    markAsRead(id: number) {
      const notification = this.notifications.find(n => n.id === id)
      if (notification && !notification.isRead) {
        notification.isRead = true
        this.decrementUnreadCount()
      }
    },
    markAllAsRead() {
      this.notifications.forEach(n => {
        if (!n.isRead) {
          n.isRead = true
        }
      })
      this.unreadCount = 0
    },
    removeNotification(id: number) {
      const index = this.notifications.findIndex(n => n.id === id)
      if (index > -1) {
        const notification = this.notifications[index]
        if (!notification.isRead) {
          this.decrementUnreadCount()
        }
        this.notifications.splice(index, 1)
      }
    }
  }
})

