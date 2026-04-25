/**
 * 权限控制工具
 * 提供权限验证、角色检查、动态路由权限过滤等功能
 */

import type { RouteRecordRaw } from 'vue-router'

/**
 * 角色类型
 */
export type Role = 'STUDENT' | 'TEACHER' | 'ADMIN'

/**
 * 权限类型
 */
export type Permission = 
  | 'view:laboratory'
  | 'create:reservation'
  | 'view:reservation'
  | 'borrow:equipment'
  | 'approve:reservation'
  | 'manage:laboratory'
  | 'manage:user'
  | 'manage:equipment'
  | 'view:statistics'
  | 'export:report'

/**
 * 角色权限映射
 */
const rolePermissions: Record<Role, Permission[]> = {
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

/**
 * 检查用户是否有指定权限
 * @param userRole 用户角色
 * @param permission 权限
 * @returns 是否有权限
 */
export function hasPermission(userRole: Role | string | undefined, permission: Permission): boolean {
  if (!userRole) {
    return false
  }

  const role = userRole as Role
  const permissions = rolePermissions[role] || []
  return permissions.includes(permission)
}

/**
 * 检查用户是否有指定角色
 * @param userRole 用户角色
 * @param requiredRoles 需要的角色（可以是单个角色或角色数组）
 * @returns 是否有角色
 */
export function hasRole(
  userRole: Role | string | undefined,
  requiredRoles: Role | Role[] | string | string[]
): boolean {
  if (!userRole) {
    return false
  }

  const roles = Array.isArray(requiredRoles) ? requiredRoles : [requiredRoles]
  return roles.includes(userRole as Role) || roles.includes(userRole)
}

/**
 * 检查用户是否有任一角色
 * @param userRole 用户角色
 * @param requiredRoles 需要的角色数组
 * @returns 是否有任一角色
 */
export function hasAnyRole(
  userRole: Role | string | undefined,
  requiredRoles: (Role | string)[]
): boolean {
  if (!userRole) {
    return false
  }

  return requiredRoles.includes(userRole as Role) || requiredRoles.includes(userRole)
}

/**
 * 获取用户的所有权限
 * @param userRole 用户角色
 * @returns 权限数组
 */
export function getPermissions(userRole: Role | string | undefined): Permission[] {
  if (!userRole) {
    return []
  }

  const role = userRole as Role
  return rolePermissions[role] || []
}

/**
 * 过滤路由（根据权限）
 * @param routes 路由数组
 * @param userRole 用户角色
 * @returns 过滤后的路由数组
 */
export function filterRoutes(
  routes: RouteRecordRaw[],
  userRole: Role | string | undefined
): RouteRecordRaw[] {
  if (!userRole) {
    return routes.filter(route => route.meta?.requiresAuth === false)
  }

  return routes.filter(route => {
    const meta = route.meta as any

    // 不需要认证的路由
    if (meta?.requiresAuth === false) {
      return true
    }

    // 需要角色权限的路由
    if (meta?.requiresRole) {
      return hasRole(userRole, meta.requiresRole)
    }

    // 需要权限的路由
    if (meta?.requiresPermission) {
      return hasPermission(userRole, meta.requiresPermission)
    }

    // 默认需要认证
    return true
  })
}

/**
 * 检查路由是否可访问
 * @param route 路由
 * @param userRole 用户角色
 * @returns 是否可访问
 */
export function canAccessRoute(
  route: RouteRecordRaw,
  userRole: Role | string | undefined
): boolean {
  const meta = route.meta as any

  // 不需要认证
  if (meta?.requiresAuth === false) {
    return true
  }

  // 需要登录但未登录
  if (!userRole) {
    return false
  }

  // 需要角色权限
  if (meta?.requiresRole) {
    return hasRole(userRole, meta.requiresRole)
  }

  // 需要权限
  if (meta?.requiresPermission) {
    return hasPermission(userRole, meta.requiresPermission)
  }

  // 默认需要认证
  return true
}

/**
 * 角色等级（用于比较）
 */
const roleLevel: Record<Role, number> = {
  STUDENT: 1,
  TEACHER: 2,
  ADMIN: 3
}

/**
 * 比较角色等级
 * @param role1 角色1
 * @param role2 角色2
 * @returns role1的等级是否大于等于role2
 */
export function compareRole(role1: Role | string, role2: Role | string): boolean {
  const level1 = roleLevel[role1 as Role] || 0
  const level2 = roleLevel[role2 as Role] || 0
  return level1 >= level2
}

