<template>
  <el-container class="layout-container">
    <!-- 头部 -->
    <el-header class="layout-header">
      <div class="header-left">
        <h1 class="logo">实验室预约系统</h1>
      </div>
      <div class="header-right">
        <el-space>
          <NotificationBell v-if="authStore.isLoggedIn" />
          <el-dropdown v-if="authStore.isLoggedIn" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="authStore.userInfo?.avatar">
                {{ authStore.username?.charAt(0).toUpperCase() }}
              </el-avatar>
              <span class="username">{{ authStore.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else type="primary" @click="goToLogin">登录</el-button>
        </el-space>
      </div>
    </el-header>

    <el-container>
      <!-- 侧边栏导航 -->
      <el-aside v-if="authStore.isLoggedIn" width="200px" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          router
          class="sidebar-menu"
          :collapse="false"
        >
          <el-menu-item index="/home">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-menu-item index="/dashboard" v-if="authStore.isLoggedIn">
            <el-icon><DataBoard /></el-icon>
            <span>仪表板</span>
          </el-menu-item>

          <el-sub-menu index="laboratory">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>实验室</span>
            </template>
            <el-menu-item index="/laboratories">实验室列表</el-menu-item>
            <el-menu-item index="/laboratories/new" v-if="authStore.hasRole('ADMIN')">
              添加实验室
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="reservation">
            <template #title>
              <el-icon><Calendar /></el-icon>
              <span>预约管理</span>
            </template>
            <el-menu-item index="/reservations/create">创建预约</el-menu-item>
            <el-menu-item index="/reservations">我的预约</el-menu-item>
            <el-menu-item index="/reservations/calendar">预约日历</el-menu-item>
            <el-menu-item index="/reservations/approval" v-if="authStore.hasRole(['TEACHER', 'ADMIN'])">
              待审批
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="equipment">
            <template #title>
              <el-icon><Box /></el-icon>
              <span>设备管理</span>
            </template>
            <el-menu-item index="/equipments">设备列表</el-menu-item>
            <el-menu-item index="/equipments/borrow">设备借用</el-menu-item>
            <el-menu-item index="/equipments/return">设备归还</el-menu-item>
            <el-menu-item index="/equipments/repair" v-if="authStore.hasRole('ADMIN')">
              设备维修
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="statistics" v-if="authStore.hasRole(['TEACHER', 'ADMIN'])">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>统计分析</span>
            </template>
            <el-menu-item index="/statistics/reservation">预约统计</el-menu-item>
            <el-menu-item index="/statistics/laboratory">实验室统计</el-menu-item>
            <el-menu-item index="/statistics/equipment">设备统计</el-menu-item>
            <el-menu-item index="/report/export" v-if="authStore.hasRole('ADMIN')">
              报表导出
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/users" v-if="authStore.hasRole('ADMIN')">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>

          <el-menu-item index="/notifications" v-if="authStore.isLoggedIn">
            <el-icon><Bell /></el-icon>
            <span>通知中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  User,
  SwitchButton,
  ArrowDown,
  DataBoard,
  OfficeBuilding,
  Calendar,
  Box,
  DataAnalysis,
  UserFilled,
  Bell
} from '@element-plus/icons-vue'
import NotificationBell from './NotificationBell.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const handleCommand = (command: string) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      authStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    })
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.layout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: var(--el-bg-color);
  border-bottom: 1px solid var(--el-border-color);
  padding: 0 20px;

  .header-left {
    .logo {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: 4px;
      transition: background-color 0.3s;

      &:hover {
        background-color: var(--el-fill-color-light);
      }

      .username {
        font-size: 14px;
        color: var(--el-text-color-primary);
      }
    }
  }
}

.layout-aside {
  background-color: var(--el-bg-color);
  border-right: 1px solid var(--el-border-color);

  .sidebar-menu {
    border-right: none;
    height: 100%;
  }
}

.layout-main {
  background-color: var(--el-bg-color-page);
  padding: 20px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

