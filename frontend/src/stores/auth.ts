/**
 * 认证状态管理
 * 管理用户信息、token、登录状态、权限信息
 */

import { defineStore } from 'pinia'
import type { UserProfileDTO } from '@/types/user'
import type { Role } from '@/utils/permission'

interface AuthState {
  token: string
  userInfo: UserProfileDTO | null
  permissions: string[]
  roles: string[]
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('token') || '',
    userInfo: null,
    permissions: [],
    roles: []
  }),

  getters: {
    /**
     * 是否已登录
     */
    isLoggedIn: (state): boolean => {
      return !!state.token && !!state.userInfo
    },

    /**
     * 用户角色
     */
    userRole: (state): Role | string | undefined => {
      return state.userInfo?.roleCode
    },

    /**
     * 用户名
     */
    username: (state): string => {
      return state.userInfo?.username || ''
    },

    /**
     * 用户ID
     */
    userId: (state): number | undefined => {
      return state.userInfo?.id
    },

    /**
     * 是否有指定权限
     */
    hasPermission: (state) => {
      return (permission: string): boolean => {
        return state.permissions.includes(permission)
      }
    },

    /**
     * 是否有指定角色
     */
    hasRole: (state) => {
      return (role: Role | string | string[]): boolean => {
        if (!state.userInfo?.roleCode) {
          return false
        }
        const userRole = state.userInfo.roleCode
        if (Array.isArray(role)) {
          return role.includes(userRole)
        }
        return userRole === role
      }
    }
  },

  actions: {
    /**
     * 设置token
     */
    setToken(token: string) {
      this.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },

    /**
     * 设置用户信息
     */
    setUserInfo(userInfo: UserProfileDTO | null) {
      this.userInfo = userInfo
      if (userInfo) {
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        // 初始化权限和角色
        this.initPermissions()
      } else {
        localStorage.removeItem('userInfo')
        this.permissions = []
        this.roles = []
      }
    },

    /**
     * 初始化权限
     */
    initPermissions() {
      if (!this.userInfo?.roleCode) {
        this.permissions = []
        this.roles = []
        return
      }

      const roleCode = this.userInfo.roleCode
      this.roles = [roleCode]

      // 根据角色设置权限
      const rolePermissions: Record<string, string[]> = {
        STUDENT: [
          'view:laboratory',
          'create:reservation',
          'view:reservation',
          'borrow:equipment'
        ],
        TEACHER: [
          'view:laboratory',
          'create:reservation',
          'view:reservation',
          'borrow:equipment',
          'approve:reservation',
          'manage:laboratory'
        ],
        ADMIN: [
          'view:laboratory',
          'create:reservation',
          'view:reservation',
          'borrow:equipment',
          'approve:reservation',
          'manage:laboratory',
          'manage:user',
          'manage:equipment',
          'view:statistics',
          'export:report'
        ]
      }

      this.permissions = rolePermissions[roleCode] || []
    },

    /**
     * 登录
     */
    login(token: string, userInfo: UserProfileDTO) {
      this.setToken(token)
      this.setUserInfo(userInfo)
    },

    /**
     * 登出
     */
    logout() {
      this.token = ''
      this.userInfo = null
      this.permissions = []
      this.roles = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    /**
     * 从本地存储恢复状态
     */
    restoreFromStorage() {
      const token = localStorage.getItem('token')
      const userInfoStr = localStorage.getItem('userInfo')

      if (token) {
        this.token = token
      }

      if (userInfoStr) {
        try {
          const userInfo = JSON.parse(userInfoStr) as UserProfileDTO
          this.userInfo = userInfo
          this.initPermissions()
        } catch (error) {
          console.error('恢复用户信息失败:', error)
          this.logout()
        }
      }
    }
  }
})

