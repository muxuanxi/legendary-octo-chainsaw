<template>
  <div class="user-profile-container">
    <el-card>
      <template #header>
        <h3>个人中心</h3>
      </template>
      <el-tabs v-model="activeTab" type="card">
        <!-- 个人信息 -->
        <el-tab-pane label="个人信息" name="info">
          <el-form
            :model="userForm"
            :rules="userRules"
            ref="userFormRef"
            label-width="120px"
            style="max-width: 600px"
          >
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userForm.realName" disabled />
            </el-form-item>
            <el-form-item label="学号/工号">
              <el-input v-model="userForm.userNumber" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-input v-model="userForm.roleName" disabled />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" clearable />
            </el-form-item>
            <el-form-item label="电话" prop="phone">
              <el-input
                v-model="userForm.phone"
                placeholder="请输入手机号码"
                clearable
                maxlength="11"
              />
            </el-form-item>
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="userForm.oldPassword"
                type="password"
                placeholder="请输入原密码以验证身份"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="updateLoading" @click="handleUpdateProfile">
                保存修改
              </el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            :model="passwordForm"
            :rules="passwordRules"
            ref="passwordFormRef"
            label-width="120px"
            style="max-width: 600px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（6-20个字符）"
                show-password
              />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">
                修改密码
              </el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { userApi } from '@/api/user'
import type { UserProfileDTO, UserUpdateData, PasswordUpdateData } from '@/types/user'

const activeTab = ref('info')
const userFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const updateLoading = ref(false)
const passwordLoading = ref(false)

const userForm = reactive<Partial<UserProfileDTO> & { oldPassword: string }>({
  username: '',
  realName: '',
  userNumber: '',
  roleName: '',
  email: '',
  phone: '',
  oldPassword: ''
})

const passwordForm = reactive<PasswordUpdateData & { confirmPassword: string }>({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 验证手机号
const validatePhone = (rule: any, value: string, callback: any) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号码'))
  } else {
    callback()
  }
}

// 验证确认密码
const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const userRules = reactive<FormRules>({
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }]
})

const passwordRules = reactive<FormRules>({
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度必须在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await userApi.getProfile()
    if (res.data) {
      Object.assign(userForm, res.data)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取用户信息失败')
  }
}

// 更新个人信息
const handleUpdateProfile = async () => {
  if (!userFormRef.value) return

  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      updateLoading.value = true
      try {
        const updateData: UserUpdateData = {
          email: userForm.email,
          phone: userForm.phone,
          oldPassword: userForm.oldPassword
        }
        const res = await userApi.updateProfile(updateData)
        if (res.data) {
          Object.assign(userForm, res.data)
          userForm.oldPassword = ''
          ElMessage.success('修改成功')
        }
      } catch (error: any) {
        ElMessage.error(error.message || '修改失败')
      } finally {
        updateLoading.value = false
      }
    }
  })
}

// 修改密码
const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        const { confirmPassword, ...passwordData } = passwordForm
        await userApi.updatePassword(passwordData)
        ElMessage.success('密码修改成功')
        resetPasswordForm()
      } catch (error: any) {
        ElMessage.error(error.message || '密码修改失败')
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

// 重置表单
const resetForm = () => {
  loadUserInfo()
  userForm.oldPassword = ''
  userFormRef.value?.clearValidate()
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.user-profile-container {
  padding: 20px;

  h3 {
    margin: 0;
  }
}
</style>

