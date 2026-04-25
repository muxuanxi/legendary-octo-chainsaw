import axios, { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse, AxiosError, CancelTokenSource } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'
import { useAuthStore } from '@/stores/auth'

// 请求重试配置
interface RetryConfig {
  retries: number
  retryDelay: number
  retryCondition?: (error: AxiosError) => boolean
}

// 默认重试配置
const defaultRetryConfig: RetryConfig = {
  retries: 3,
  retryDelay: 1000,
  retryCondition: (error: AxiosError) => {
    // 网络错误或5xx错误时重试
    return !error.response || (error.response.status >= 500 && error.response.status < 600)
  }
}

// 请求取消Token映射
const cancelTokenMap = new Map<string, CancelTokenSource>()

/**
 * 创建取消Token
 */
function createCancelToken(key: string): CancelTokenSource {
  // 如果已存在，先取消之前的请求
  const existingToken = cancelTokenMap.get(key)
  if (existingToken) {
    existingToken.cancel('请求被新请求取消')
  }
  
  const source = axios.CancelToken.source()
  cancelTokenMap.set(key, source)
  return source
}

/**
 * 移除取消Token
 */
function removeCancelToken(key: string): void {
  cancelTokenMap.delete(key)
}

/**
 * 请求重试
 */
async function retryRequest(
  axiosInstance: AxiosInstance,
  config: InternalAxiosRequestConfig,
  retryConfig: RetryConfig = defaultRetryConfig
): Promise<AxiosResponse> {
  let lastError: AxiosError
  
  for (let i = 0; i <= retryConfig.retries; i++) {
    try {
      return await axiosInstance.request(config)
    } catch (error) {
      lastError = error as AxiosError
      
      // 检查是否应该重试
      if (i < retryConfig.retries && retryConfig.retryCondition && retryConfig.retryCondition(lastError)) {
        // 等待后重试
        await new Promise(resolve => setTimeout(resolve, retryConfig.retryDelay * (i + 1)))
        continue
      }
      
      throw lastError
    }
  }
  
  throw lastError!
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 在拦截器内部获取 store，避免在模块顶层调用
    try {
      const authStore = useAuthStore()
      
      // 添加Token
      if (authStore.token && config.headers) {
        config.headers.Authorization = `Bearer ${authStore.token}`
      }
    } catch (error) {
      // 如果 store 未初始化，忽略错误（可能在 SSR 环境中）
      console.warn('AuthStore not available:', error)
    }
    
    // 添加请求ID（用于取消请求）
    const requestId = config.url + JSON.stringify(config.params || config.data || {})
    const cancelToken = createCancelToken(requestId)
    config.cancelToken = cancelToken.token
    
    // 添加请求时间戳
    config.metadata = { startTime: Date.now() }
    
    return config
  },
  (error: AxiosError) => {
    console.error('请求拦截器错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    const config = response.config as InternalAxiosRequestConfig & { metadata?: { startTime: number } }
    
    // 计算请求耗时
    if (config.metadata?.startTime) {
      const duration = Date.now() - config.metadata.startTime
      if (import.meta.env.VITE_DEBUG === 'true') {
        console.log(`请求 ${config.url} 耗时: ${duration}ms`)
      }
    }
    
    // 移除取消Token
    const requestId = config.url + JSON.stringify(config.params || config.data || {})
    removeCancelToken(requestId)
    
    // 检查响应格式：如果返回的是 ResponseResult 格式
    if (res && typeof res === 'object' && 'success' in res) {
      // 如果 success 为 false，视为错误
      if (res.success === false) {
        const errorMessage = res.message || '请求失败'
        
        // 401: 未授权，跳转到登录页
        if (res.code === 'AUTHENTICATION_FAILED' || res.code === 401) {
          try {
            const authStore = useAuthStore()
            authStore.logout()
            ElMessageBox.confirm('登录状态已过期，请重新登录', '系统提示', {
              confirmButtonText: '重新登录',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              router.push('/login')
            })
          } catch (e) {
            // 如果 store 未初始化，直接跳转
            router.push('/login')
          }
        } else {
          // 其他错误显示消息
          ElMessage.error(errorMessage)
        }
        
        return Promise.reject(new Error(errorMessage))
      }
      
      // success 为 true，返回数据
      return res
    }
    
    // 兼容旧格式：如果返回的状态码不是200，则视为错误
    if (res.code && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    // 如果不是标准格式，直接返回
    return res
  },
  async (error: AxiosError) => {
    const config = error.config as InternalAxiosRequestConfig & { 
      metadata?: { startTime: number }
      _retry?: boolean
    }
    
    // 移除取消Token
    if (config?.url) {
      const requestId = config.url + JSON.stringify(config.params || config.data || {})
      removeCancelToken(requestId)
    }
    
    // 请求被取消
    if (axios.isCancel(error)) {
      console.log('请求已取消:', error.message)
      return Promise.reject(error)
    }
    
    // 处理错误响应
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 400:
          ElMessage.error((data as any)?.message || '请求参数错误')
          break
        case 401:
          const authStore = useAuthStore()
          authStore.logout()
          ElMessageBox.confirm('登录状态已过期，请重新登录', '系统提示', {
            confirmButtonText: '重新登录',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            router.push('/login')
          })
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          // 不显示错误消息，由后端返回的具体错误信息决定
          const errorMessage = (data as any)?.message || '服务器内部错误'
          ElMessage.error(errorMessage)
          break
        case 502:
          ElMessage.error('网关错误')
          break
        case 503:
          ElMessage.error('服务不可用')
          break
        case 504:
          ElMessage.error('网关超时')
          break
        default:
          ElMessage.error((data as any)?.message || `请求失败 (${status})`)
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      // 其他错误
      ElMessage.error(error.message || '请求失败')
    }
    
    // 自动重试（仅对特定错误）
    if (config && !config._retry && defaultRetryConfig.retryCondition && defaultRetryConfig.retryCondition(error)) {
      config._retry = true
      try {
        return await retryRequest(service, config)
      } catch (retryError) {
        return Promise.reject(retryError)
      }
    }
    
    return Promise.reject(error)
  }
)

/**
 * 取消请求
 * @param url 请求URL
 * @param params 请求参数（可选）
 */
export function cancelRequest(url: string, params?: any): void {
  const requestId = url + JSON.stringify(params || {})
  const cancelToken = cancelTokenMap.get(requestId)
  if (cancelToken) {
    cancelToken.cancel('请求被手动取消')
    removeCancelToken(requestId)
  }
}

/**
 * 取消所有请求
 */
export function cancelAllRequests(): void {
  cancelTokenMap.forEach((token, key) => {
    token.cancel('所有请求被取消')
  })
  cancelTokenMap.clear()
}

export default service
