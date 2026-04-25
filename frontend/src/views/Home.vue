<template>
  <div class="home-container">
    <!-- 欢迎卡片 -->
    <el-card class="welcome-card">
      <div class="welcome-content">
        <h1>欢迎使用实验室预约系统</h1>
        <p class="subtitle">Laboratory Reservation System</p>
        <div class="status-info">
          <el-tag type="success" size="large">
            <el-icon><CircleCheck /></el-icon>
            系统运行正常
          </el-tag>
        </div>
      </div>
    </el-card>

    <!-- 未登录时显示登录提示 -->
    <el-card v-if="!authStore.isLoggedIn" class="login-prompt">
      <div class="prompt-content">
        <el-icon :size="64" color="#409EFF"><UserFilled /></el-icon>
        <h2>请先登录</h2>
        <p>登录后可以使用完整的系统功能</p>
        <div>
          <el-button type="primary" size="large" @click="goToLogin">立即登录</el-button>
          <el-button size="large" @click="goToRegister">注册账号</el-button>
        </div>
      </div>
    </el-card>

    <!-- 已登录时显示功能入口 -->
    <template v-else>
      <!-- 快速操作 -->
      <el-card class="quick-actions-card">
        <template #header>
          <div class="card-header">
            <span>快速操作</span>
          </div>
        </template>
        <div class="actions-grid">
          <el-button type="primary" @click="goToCreateReservation">
            <el-icon><Plus /></el-icon>
            创建预约
          </el-button>
          <el-button @click="goToReservations">
            <el-icon><List /></el-icon>
            我的预约
          </el-button>
          <el-button @click="goToLaboratories">
            <el-icon><OfficeBuilding /></el-icon>
            实验室列表
          </el-button>
          <el-button @click="goToEquipments">
            <el-icon><Box /></el-icon>
            设备列表
          </el-button>
          <el-button @click="goToDashboard" v-if="authStore.hasRole(['TEACHER', 'ADMIN'])">
            <el-icon><DataBoard /></el-icon>
            系统仪表板
          </el-button>
        </div>
      </el-card>

      <!-- 功能卡片 -->
      <div class="function-grid">
        <el-card class="function-card" @click="goToLaboratories">
          <div class="card-content">
            <el-icon :size="48" color="#409EFF"><OfficeBuilding /></el-icon>
            <h3>实验室管理</h3>
            <p>查看和管理实验室信息</p>
          </div>
        </el-card>

        <el-card class="function-card" @click="goToCreateReservation">
          <div class="card-content">
            <el-icon :size="48" color="#67C23A"><Calendar /></el-icon>
            <h3>创建预约</h3>
            <p>预约实验室使用时间</p>
          </div>
        </el-card>

        <el-card class="function-card" @click="goToReservations">
          <div class="card-content">
            <el-icon :size="48" color="#E6A23C"><List /></el-icon>
            <h3>我的预约</h3>
            <p>查看和管理我的预约记录</p>
          </div>
        </el-card>

        <el-card class="function-card" @click="goToEquipments">
          <div class="card-content">
            <el-icon :size="48" color="#F56C6C"><Box /></el-icon>
            <h3>设备管理</h3>
            <p>查看和借用实验室设备</p>
          </div>
        </el-card>

        <el-card class="function-card" @click="goToDashboard" v-if="authStore.hasRole(['TEACHER', 'ADMIN'])">
          <div class="card-content">
            <el-icon :size="48" color="#909399"><DataBoard /></el-icon>
            <h3>数据统计</h3>
            <p>查看系统使用统计和报表</p>
          </div>
        </el-card>

        <el-card class="function-card" @click="goToUsers" v-if="authStore.hasRole('ADMIN')">
          <div class="card-content">
            <el-icon :size="48" color="#606266"><UserFilled /></el-icon>
            <h3>用户管理</h3>
            <p>管理系统用户和权限</p>
          </div>
        </el-card>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  CircleCheck,
  UserFilled,
  Plus,
  List,
  OfficeBuilding,
  Box,
  DataBoard,
  Calendar
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const goToCreateReservation = () => {
  router.push('/reservations/create')
}

const goToReservations = () => {
  router.push('/reservations')
}

const goToLaboratories = () => {
  router.push('/laboratories')
}

const goToEquipments = () => {
  router.push('/equipments')
}

const goToDashboard = () => {
  router.push('/dashboard')
}

const goToUsers = () => {
  router.push('/users')
}
</script>

<style lang="scss" scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

.welcome-card {
  margin-bottom: 20px;

  .welcome-content {
    text-align: center;
    padding: 40px 20px;

    h1 {
      margin: 0 0 10px 0;
      font-size: 32px;
      color: var(--el-text-color-primary);
    }

    .subtitle {
      margin: 0 0 20px 0;
      font-size: 16px;
      color: var(--el-text-color-regular);
    }

    .status-info {
      margin-top: 20px;
    }
  }
}

.function-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;

  .function-card {
    cursor: pointer;
    transition: transform 0.3s, box-shadow 0.3s;

    &:hover {
      transform: translateY(-4px);
    }

    .card-content {
      text-align: center;
      padding: 20px;

      h3 {
        margin: 16px 0 8px 0;
        font-size: 18px;
        color: var(--el-text-color-primary);
      }

      p {
        margin: 0;
        font-size: 14px;
        color: var(--el-text-color-regular);
      }
    }
  }
}

.login-prompt {
  .prompt-content {
    text-align: center;
    padding: 60px 20px;

    h2 {
      margin: 20px 0 10px 0;
      color: var(--el-text-color-primary);
    }

    p {
      margin: 0 0 30px 0;
      color: var(--el-text-color-regular);
    }

    .el-button {
      margin: 0 10px;
    }
  }
}

.quick-actions {
  .actions-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }
}
</style>

