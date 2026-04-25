import type { Role, Permission } from '@/utils/permission'

/**
 * 扩展路由meta类型定义
 * 为路由配置提供类型安全支持
 * 
 * 注意：如果依赖已安装（npm install），这些临时声明将不再需要
 * TypeScript 会使用 vue-router 包中的实际类型定义
 */
declare module 'vue-router' {
  // 临时类型声明，解决依赖未安装时的类型检查问题
  export function createRouter(options: any): any
  export function createWebHistory(base?: string): any
  export type RouteRecordRaw = any
  export type NavigationGuardNext = any
  export type RouteLocationNormalized = any
  
  // 扩展 RouteMeta 接口
  interface RouteMeta {
    /** 页面标题 */
    title?: string
    /** 是否需要认证，默认为true */
    requiresAuth?: boolean
    /** 需要的角色权限，可以是单个角色或角色数组 */
    requiresRole?: Role | Role[] | string | string[]
    /** 需要的权限，可以是单个权限或权限数组 */
    requiresPermission?: Permission | Permission[]
    /** 图标 */
    icon?: string
    /** 是否隐藏 */
    hidden?: boolean
    /** 是否缓存 */
    keepAlive?: boolean
  }
}

