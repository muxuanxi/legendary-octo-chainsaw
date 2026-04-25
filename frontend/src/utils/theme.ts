/**
 * 主题配置工具
 * 支持Element Plus主题定制、暗色模式、用户主题偏好
 */

import { useAppStore } from '@/stores'

// 主题类型
export type Theme = 'light' | 'dark'

// 主题配置
interface ThemeConfig {
  primaryColor: string
  successColor: string
  warningColor: string
  dangerColor: string
  infoColor: string
}

// 默认主题配置
const defaultThemeConfig: ThemeConfig = {
  primaryColor: '#409eff',
  successColor: '#67c23a',
  warningColor: '#e6a23c',
  dangerColor: '#f56c6c',
  infoColor: '#909399'
}

/**
 * 设置主题
 * @param theme 主题类型
 */
export function setTheme(theme: Theme): void {
  const appStore = useAppStore()
  appStore.setTheme(theme)
  
  const html = document.documentElement
  if (theme === 'dark') {
    html.classList.add('dark')
  } else {
    html.classList.remove('dark')
  }
  
  // 保存到localStorage
  localStorage.setItem('theme', theme)
}

/**
 * 获取当前主题
 */
export function getTheme(): Theme {
  const appStore = useAppStore()
  return appStore.theme || (localStorage.getItem('theme') as Theme) || 'light'
}

/**
 * 切换主题
 */
export function toggleTheme(): Theme {
  const currentTheme = getTheme()
  const newTheme: Theme = currentTheme === 'light' ? 'dark' : 'light'
  setTheme(newTheme)
  return newTheme
}

/**
 * 初始化主题
 * 从localStorage或系统偏好读取
 */
export function initTheme(): void {
  // 优先使用localStorage中的设置
  const savedTheme = localStorage.getItem('theme') as Theme | null
  
  if (savedTheme) {
    setTheme(savedTheme)
    return
  }
  
  // 如果没有保存的设置，使用系统偏好
  if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
    setTheme('dark')
  } else {
    setTheme('light')
  }
  
  // 监听系统主题变化
  if (window.matchMedia) {
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
      // 只有在没有手动设置主题时才跟随系统
      if (!localStorage.getItem('theme')) {
        setTheme(e.matches ? 'dark' : 'light')
      }
    })
  }
}

/**
 * 设置主题颜色
 * @param config 主题配置
 */
export function setThemeColors(config: Partial<ThemeConfig>): void {
  const themeConfig = { ...defaultThemeConfig, ...config }
  
  const root = document.documentElement
  root.style.setProperty('--el-color-primary', themeConfig.primaryColor)
  root.style.setProperty('--el-color-success', themeConfig.successColor)
  root.style.setProperty('--el-color-warning', themeConfig.warningColor)
  root.style.setProperty('--el-color-danger', themeConfig.dangerColor)
  root.style.setProperty('--el-color-info', themeConfig.infoColor)
  
  // 保存到localStorage
  localStorage.setItem('themeColors', JSON.stringify(themeConfig))
}

/**
 * 获取主题颜色配置
 */
export function getThemeColors(): ThemeConfig {
  const saved = localStorage.getItem('themeColors')
  if (saved) {
    try {
      return JSON.parse(saved)
    } catch {
      return defaultThemeConfig
    }
  }
  return defaultThemeConfig
}

/**
 * 重置主题颜色
 */
export function resetThemeColors(): void {
  setThemeColors(defaultThemeConfig)
  localStorage.removeItem('themeColors')
}

