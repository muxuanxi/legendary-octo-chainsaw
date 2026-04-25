/**
 * 请求工具函数
 * 提供常用的HTTP请求方法封装
 */

import request from '@/api/request'

/**
 * GET请求
 */
export const get = <T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> => {
  return request({
    url,
    method: 'get',
    params,
    ...config
  })
}

/**
 * POST请求
 */
export const post = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return request({
    url,
    method: 'post',
    data,
    ...config
  })
}

/**
 * PUT请求
 */
export const put = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return request({
    url,
    method: 'put',
    data,
    ...config
  })
}

/**
 * DELETE请求
 */
export const del = <T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> => {
  return request({
    url,
    method: 'delete',
    params,
    ...config
  })
}

/**
 * PATCH请求
 */
export const patch = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return request({
    url,
    method: 'patch',
    data,
    ...config
  })
}

