import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw, NavigationGuardNext, RouteLocationNormalized } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { canAccessRoute, hasRole, hasPermission } from '@/utils/permission'
import type { Role, Permission } from '@/utils/permission'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: {
      title: '首页',
      requiresAuth: false
    }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: {
      title: '注册',
      requiresAuth: false
    }
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: {
      title: '个人中心'
    }
  },
  {
    path: '/users',
    name: 'UserManage',
    component: () => import('@/views/UserManage.vue'),
    meta: {
      title: '用户管理',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/laboratories',
    name: 'LaboratoryList',
    component: () => import('@/views/LaboratoryList.vue'),
    meta: {
      title: '实验室列表'
    }
  },
  {
    path: '/laboratories/new',
    name: 'LaboratoryNew',
    component: () => import('@/views/LaboratoryEdit.vue'),
    meta: {
      title: '添加实验室',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/laboratories/:id',
    name: 'LaboratoryDetail',
    component: () => import('@/views/LaboratoryDetail.vue'),
    meta: {
      title: '实验室详情'
    }
  },
  {
    path: '/laboratories/:id/edit',
    name: 'LaboratoryEdit',
    component: () => import('@/views/LaboratoryEdit.vue'),
    meta: {
      title: '编辑实验室',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/reservations/create',
    name: 'ReservationCreate',
    component: () => import('@/views/ReservationCreate.vue'),
    meta: {
      title: '创建预约'
    }
  },
  {
    path: '/reservations',
    name: 'ReservationList',
    component: () => import('@/views/ReservationList.vue'),
    meta: {
      title: '我的预约'
    }
  },
  {
    path: '/reservations/calendar',
    name: 'ReservationCalendar',
    component: () => import('@/views/ReservationCalendar.vue'),
    meta: {
      title: '预约日历'
    }
  },
  {
    path: '/reservations/approval',
    name: 'ApprovalList',
    component: () => import('@/views/ApprovalList.vue'),
    meta: {
      title: '预约审批',
      requiresRole: ['TEACHER', 'ADMIN']
    }
  },
  {
    path: '/reservations/:id',
    name: 'ReservationDetail',
    component: () => import('@/views/ReservationDetail.vue'),
    meta: {
      title: '预约详情'
    }
  },
  {
    path: '/reservations/:id/edit',
    name: 'ReservationEdit',
    component: () => import('@/views/ReservationCreate.vue'),
    meta: {
      title: '修改预约'
    }
  },
  {
    path: '/equipments',
    name: 'EquipmentList',
    component: () => import('@/views/EquipmentList.vue'),
    meta: {
      title: '设备列表'
    }
  },
  {
    path: '/equipments/new',
    name: 'EquipmentCreate',
    component: () => import('@/views/EquipmentEdit.vue'),
    meta: {
      title: '登记设备',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/equipments/:id',
    name: 'EquipmentDetail',
    component: () => import('@/views/EquipmentDetail.vue'),
    meta: {
      title: '设备详情'
    }
  },
  {
    path: '/equipments/:id/edit',
    name: 'EquipmentEdit',
    component: () => import('@/views/EquipmentEdit.vue'),
    meta: {
      title: '编辑设备',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/equipments/borrow',
    name: 'EquipmentBorrow',
    component: () => import('@/views/EquipmentBorrow.vue'),
    meta: {
      title: '设备借用'
    }
  },
  {
    path: '/equipments/return',
    name: 'EquipmentReturn',
    component: () => import('@/views/EquipmentReturn.vue'),
    meta: {
      title: '设备归还'
    }
  },
  {
    path: '/equipments/repair',
    name: 'EquipmentRepair',
    component: () => import('@/views/EquipmentRepair.vue'),
    meta: {
      title: '设备维修',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: {
      title: '系统仪表板'
    }
  },
  {
    path: '/statistics/reservation',
    name: 'StatisticsReservation',
    component: () => import('@/views/StatisticsReservation.vue'),
    meta: {
      title: '预约统计'
    }
  },
  {
    path: '/statistics/laboratory',
    name: 'StatisticsLaboratory',
    component: () => import('@/views/StatisticsLaboratory.vue'),
    meta: {
      title: '实验室使用统计'
    }
  },
  {
    path: '/statistics/equipment',
    name: 'StatisticsEquipment',
    component: () => import('@/views/StatisticsEquipment.vue'),
    meta: {
      title: '设备使用统计'
    }
  },
  {
    path: '/report/export',
    name: 'ReportExport',
    component: () => import('@/views/ReportExport.vue'),
    meta: {
      title: '报表导出',
      requiresRole: 'ADMIN'
    }
  },
  {
    path: '/notifications',
    name: 'NotificationCenter',
    component: () => import('@/views/NotificationCenter.vue'),
    meta: {
      title: '通知中心'
    }
  },
  // 404页面 - 必须放在最后
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 白名单路由（不需要认证）
 */
const whiteList = ['/login', '/register']

/**
 * 路由前置守卫
 * 处理页面标题设置、身份认证和权限检查
 */
router.beforeEach((to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 实验室预约系统`
  }

  const authStore = useAuthStore()

  // 从本地存储恢复状态
  if (!authStore.isLoggedIn) {
    authStore.restoreFromStorage()
  }

  // 检查是否需要认证
  const requiresAuth = to.meta.requiresAuth !== false

  // 白名单路由或不需要认证的路由
  if (whiteList.includes(to.path) || !requiresAuth) {
    next()
    return
  }

  // 检查是否已登录
  if (!authStore.isLoggedIn || !authStore.token) {
    ElMessage.warning('请先登录')
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }

  // 如果已登录，检查角色权限（如果路由要求特定角色）
  const requiresRole = to.meta.requiresRole as Role | Role[] | string | string[] | undefined
  if (requiresRole) {
    // 如果用户没有角色信息，可能是数据未加载完成，允许访问（后续会由API层控制）
    if (!authStore.userRole) {
      console.warn('用户已登录但角色信息未加载，允许访问:', to.path)
      next()
      return
    }
    
    if (!hasRole(authStore.userRole, requiresRole)) {
      ElMessage.warning('您没有权限访问该页面')
      next(from.path || '/home')
      return
    }
  }

  // 检查权限（如果路由要求特定权限）
  const requiresPermission = to.meta.requiresPermission as Permission | Permission[] | undefined
  if (requiresPermission) {
    // 如果用户没有角色信息，可能是数据未加载完成，允许访问（后续会由API层控制）
    if (!authStore.userRole) {
      console.warn('用户已登录但角色信息未加载，允许访问:', to.path)
      next()
      return
    }
    
    const permissions = Array.isArray(requiresPermission) 
      ? requiresPermission 
      : [requiresPermission]
    const hasAllPermissions = permissions.every(perm => 
      hasPermission(authStore.userRole!, perm)
    )
    if (!hasAllPermissions) {
      ElMessage.warning('您没有权限访问该页面')
      next(from.path || '/home')
      return
    }
  }

  // 如果路由没有特殊权限要求，已登录用户都可以访问
  // 通过所有检查，允许访问
  next()
})

/**
 * 路由后置守卫
 * 可用于页面访问统计、埋点、日志记录等
 */
router.afterEach((_to: RouteLocationNormalized) => {
  // 可以在这里添加页面访问统计、埋点等逻辑
  // 例如：发送页面访问事件到分析服务
  // analytics.track('page_view', { path: _to.fullPath })
})

export default router

