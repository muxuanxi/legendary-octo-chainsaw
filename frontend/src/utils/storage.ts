/**
 * 本地存储工具函数
 */

const prefix = 'lab_reservation_'

/**
 * 设置本地存储
 */
export const setStorage = (key: string, value: any): void => {
  try {
    const data = JSON.stringify(value)
    localStorage.setItem(`${prefix}${key}`, data)
  } catch (error) {
    console.error('设置本地存储失败:', error)
  }
}

/**
 * 获取本地存储
 */
export const getStorage = <T = any>(key: string): T | null => {
  try {
    const data = localStorage.getItem(`${prefix}${key}`)
    return data ? JSON.parse(data) : null
  } catch (error) {
    console.error('获取本地存储失败:', error)
    return null
  }
}

/**
 * 删除本地存储
 */
export const removeStorage = (key: string): void => {
  localStorage.removeItem(`${prefix}${key}`)
}

/**
 * 清空所有本地存储
 */
export const clearStorage = (): void => {
  const keys = Object.keys(localStorage)
  keys.forEach((key) => {
    if (key.startsWith(prefix)) {
      localStorage.removeItem(key)
    }
  })
}

