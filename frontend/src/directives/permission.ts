/**
 * 权限指令
 * v-permission: 根据权限控制元素显示隐藏
 * v-role: 根据角色控制元素显示隐藏
 */

import type { App, DirectiveBinding } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { hasPermission, hasRole } from '@/utils/permission'
import type { Role, Permission } from '@/utils/permission'

/**
 * 权限指令处理函数
 */
function handlePermission(el: HTMLElement, binding: DirectiveBinding) {
  const { value } = binding
  const authStore = useAuthStore()

  if (!value) {
    return
  }

  let hasAccess = false

  if (typeof value === 'string') {
    // 单个权限
    hasAccess = hasPermission(authStore.userRole, value as Permission)
  } else if (Array.isArray(value)) {
    // 权限数组（需要全部满足）
    hasAccess = value.every(perm => hasPermission(authStore.userRole, perm as Permission))
  } else if (typeof value === 'object' && value.permission) {
    // 对象形式：{ permission: 'xxx', mode: 'and' | 'or' }
    const { permission, mode = 'and' } = value
    if (Array.isArray(permission)) {
      if (mode === 'and') {
        hasAccess = permission.every(perm => hasPermission(authStore.userRole, perm as Permission))
      } else {
        hasAccess = permission.some(perm => hasPermission(authStore.userRole, perm as Permission))
      }
    } else {
      hasAccess = hasPermission(authStore.userRole, permission as Permission)
    }
  }

  if (!hasAccess) {
    el.style.display = 'none'
    // 或者移除元素
    // el.parentNode?.removeChild(el)
  } else {
    el.style.display = ''
  }
}

/**
 * 角色指令处理函数
 */
function handleRole(el: HTMLElement, binding: DirectiveBinding) {
  const { value } = binding
  const authStore = useAuthStore()

  if (!value) {
    return
  }

  let hasAccess = false

  if (typeof value === 'string') {
    // 单个角色
    hasAccess = hasRole(authStore.userRole, value as Role)
  } else if (Array.isArray(value)) {
    // 角色数组（需要任一满足）
    hasAccess = hasRole(authStore.userRole, value as Role[])
  } else if (typeof value === 'object' && value.role) {
    // 对象形式：{ role: 'xxx', mode: 'and' | 'or' }
    const { role, mode = 'or' } = value
    if (Array.isArray(role)) {
      if (mode === 'and') {
        hasAccess = role.every(r => hasRole(authStore.userRole, r as Role))
      } else {
        hasAccess = hasRole(authStore.userRole, role as Role[])
      }
    } else {
      hasAccess = hasRole(authStore.userRole, role as Role)
    }
  }

  if (!hasAccess) {
    el.style.display = 'none'
    // 或者移除元素
    // el.parentNode?.removeChild(el)
  } else {
    el.style.display = ''
  }
}

/**
 * 权限指令
 */
const permission = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    handlePermission(el, binding)
  },
  updated(el: HTMLElement, binding: DirectiveBinding) {
    handlePermission(el, binding)
  }
}

/**
 * 角色指令
 */
const role = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    handleRole(el, binding)
  },
  updated(el: HTMLElement, binding: DirectiveBinding) {
    handleRole(el, binding)
  }
}

/**
 * 注册指令
 */
export function setupPermissionDirectives(app: App) {
  app.directive('permission', permission)
  app.directive('role', role)
}

export default {
  permission,
  role
}

