import request from './request'
import type {
  LoginData,
  LoginResponse,
  RegisterData,
  UserProfileDTO,
  UserUpdateData,
  PasswordUpdateData,
  UserQueryParams,
  PageResult
} from '@/types/user'

/**
 * 用户相关API
 */
export const userApi = {
  /**
   * 用户注册
   */
  register: (data: RegisterData) => {
    return request<{ data: UserProfileDTO }>({
      url: '/users/register',
      method: 'post',
      data
    })
  },

  /**
   * 用户登录
   */
  login: (data: LoginData) => {
    return request<{ data: LoginResponse }>({
      url: '/users/login',
      method: 'post',
      data
    })
  },

  /**
   * 获取当前用户信息
   */
  getProfile: () => {
    return request<{ data: UserProfileDTO }>({
      url: '/users/profile',
      method: 'get'
    })
  },

  /**
   * 更新个人信息
   */
  updateProfile: (data: UserUpdateData) => {
    return request<{ data: UserProfileDTO }>({
      url: '/users/profile',
      method: 'put',
      data
    })
  },

  /**
   * 修改密码
   */
  updatePassword: (data: PasswordUpdateData) => {
    return request({
      url: '/users/password',
      method: 'put',
      data
    })
  },

  /**
   * 根据ID查询用户
   */
  getUserById: (id: number) => {
    return request<{ data: UserProfileDTO }>({
      url: `/users/${id}`,
      method: 'get'
    })
  },

  /**
   * 分页查询用户列表
   */
  getUserList: (params: UserQueryParams) => {
    return request<{ data: PageResult<UserProfileDTO> }>({
      url: '/users',
      method: 'get',
      params
    })
  },

  /**
   * 修改用户状态
   */
  updateUserStatus: (id: number, status: number) => {
    return request({
      url: `/users/${id}/status`,
      method: 'put',
      data: status
    })
  },

  /**
   * 删除用户
   */
  deleteUser: (id: number) => {
    return request({
      url: `/users/${id}`,
      method: 'delete'
    })
  }
}

