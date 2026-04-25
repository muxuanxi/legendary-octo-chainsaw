/**
 * 权限状态管理
 * 管理路由权限、按钮权限、权限初始化
 */

import { defineStore } from 'pinia'
import type { RouteRecordRaw } from 'vue-router'
import { filterRoutes, canAccessRoute, hasPermission, hasRole } from '@/utils/permission'
import type { Role } from '@/utils/permission'

interface PermissionState {
  routes: RouteRecordRaw[]
  dynamicRoutes: RouteRecordRaw[]
  permissions: string[]
  roles: string[]
}

export const usePermissionStore = defineStore('permission', {
  state: (): PermissionState => ({
    routes: [],
    dynamicRoutes: [],
    permissions: [],
    roles: []
  }),

  getters: {
    /**
     * 所有路由（静态 + 动态）
     */
    allRoutes: (state): RouteRecordRaw[] => {
      return [...state.routes, ...state.dynamicRoutes]
    }
  },

  actions: {
    /**
     * 设置路由
     */
    setRoutes(routes: RouteRecordRaw[]) {
      this.routes = routes
    },

    /**
     * 设置动态路由
     */
    setDynamicRoutes(routes: RouteRecordRaw[]) {
      this.dynamicRoutes = routes
    },

    /**
     * 设置权限
     */
    setPermissions(permissions: string[]) {
      this.permissions = permissions
    },

    /**
     * 设置角色
     */
    setRoles(roles: string[]) {
      this.roles = roles
    },

    /**
     * 初始化权限
     * @param userRole 用户角色
     * @param allRoutes 所有路由
     */
    initPermissions(userRole: Role | string | undefined, allRoutes: RouteRecordRaw[]) {
      // 过滤路由
      const accessibleRoutes = filterRoutes(allRoutes, userRole)
      this.setRoutes(accessibleRoutes)

      // 设置权限和角色
      if (userRole) {
        this.setRoles([userRole as string])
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
        this.setPermissions(rolePermissions[userRole] || [])
      } else {
        this.setRoles([])
        this.setPermissions([])
      }
    },

    /**
     * 检查是否有权限
     */
    checkPermission(permission: string): boolean {
      return this.permissions.includes(permission)
    },

    /**
     * 检查是否有角色
     */
    checkRole(role: Role | string | string[]): boolean {
      if (this.roles.length === 0) {
        return false
      }
      if (Array.isArray(role)) {
        return role.some(r => this.roles.includes(r))
      }
      return this.roles.includes(role)
    },

    /**
     * 检查路由是否可访问
     */
    checkRouteAccess(route: RouteRecordRaw, userRole: Role | string | undefined): boolean {
      return canAccessRoute(route, userRole)
    },

    /**
     * 重置权限
     */
    reset() {
      this.routes = []
      this.dynamicRoutes = []
      this.permissions = []
      this.roles = []
    }
  }
})

