import { createI18n } from 'vue-i18n'
import type { App } from 'vue'
import zh from './i18n/zh'
import en from './i18n/en'
import dayjs from '@/utils/date'

const messages = {
  zh,
  en
}

// 从localStorage获取语言设置，默认为中文
const savedLocale = localStorage.getItem('language') || 'zh'

const i18n = createI18n({
  legacy: false,
  locale: savedLocale,
  fallbackLocale: 'zh',
  messages,
  globalInjection: true // 全局注入$t函数
})

/**
 * 设置语言
 * @param locale 语言代码
 */
export function setLocale(locale: 'zh' | 'en') {
  i18n.global.locale.value = locale
  localStorage.setItem('language', locale)
  
  // 同步更新dayjs语言
  if (locale === 'zh') {
    dayjs.locale('zh-cn')
  } else {
    dayjs.locale('en')
  }
}

/**
 * 获取当前语言
 */
export function getLocale(): 'zh' | 'en' {
  return i18n.global.locale.value as 'zh' | 'en'
}

/**
 * 切换语言
 */
export function toggleLocale() {
  const currentLocale = getLocale()
  const newLocale = currentLocale === 'zh' ? 'en' : 'zh'
  setLocale(newLocale)
  return newLocale
}

/**
 * 初始化i18n
 */
export function setupI18n(app: App) {
  app.use(i18n)
  
  // 初始化dayjs语言
  const locale = getLocale()
  if (locale === 'zh') {
    dayjs.locale('zh-cn')
  } else {
    dayjs.locale('en')
  }
}

export default i18n
