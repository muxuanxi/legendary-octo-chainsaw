/**
 * 用户相关类型定义
 */

/**
 * 用户信息
 */
export interface User {
  id: number
  username: string
  realName?: string
  userNumber?: string
  email?: string
  phone?: string
  roleName?: string
  roleCode?: string
  status: number
}

/**
 * 用户信息DTO
 */
export interface UserProfileDTO {
  id: number
  username: string
  realName?: string
  userNumber?: string
  email?: string
  phone?: string
  roleName?: string
  roleCode?: string
  status: number
}

/**
 * 登录数据
 */
export interface LoginData {
  username: string
  password: string
}

/**
 * 登录响应
 */
export interface LoginResponse {
  token: string
  userInfo: UserProfileDTO
}

/**
 * 注册数据
 */
export interface RegisterData {
  username: string
  password: string
  realName: string
  userNumber: string
  email?: string
  phone?: string
  roleCode: string
}

/**
 * 用户更新数据
 */
export interface UserUpdateData {
  email?: string
  phone?: string
  oldPassword: string
}

/**
 * 密码更新数据
 */
export interface PasswordUpdateData {
  oldPassword: string
  newPassword: string
}

/**
 * 用户查询参数
 */
export interface UserQueryParams {
  page?: number
  size?: number
  username?: string
  role?: string
  status?: number
}

/**
 * 分页结果
 */
export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

/**
 * 角色选项
 */
export interface RoleOption {
  label: string
  value: string
}

