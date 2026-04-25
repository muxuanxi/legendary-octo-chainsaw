import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import 'dayjs/locale/en'
import relativeTime from 'dayjs/plugin/relativeTime'
import customParseFormat from 'dayjs/plugin/customParseFormat'
import duration from 'dayjs/plugin/duration'
import isBetween from 'dayjs/plugin/isBetween'
import weekday from 'dayjs/plugin/weekday'
import isoWeek from 'dayjs/plugin/isoWeek'
import weekOfYear from 'dayjs/plugin/weekOfYear'

// 扩展dayjs插件
dayjs.extend(relativeTime)
dayjs.extend(customParseFormat)
dayjs.extend(duration)
dayjs.extend(isBetween)
dayjs.extend(weekday)
dayjs.extend(isoWeek)
dayjs.extend(weekOfYear)

// 设置默认语言
const savedLocale = localStorage.getItem('language') || 'zh'
dayjs.locale(savedLocale === 'zh' ? 'zh-cn' : 'en')

/**
 * 设置dayjs语言
 * @param locale 语言代码
 */
export function setDayjsLocale(locale: 'zh' | 'en') {
  dayjs.locale(locale === 'zh' ? 'zh-cn' : 'en')
}

/**
 * 格式化日期时间
 * @param date 日期
 * @param format 格式
 */
export function formatDateTime(date: string | Date | number, format: string = 'YYYY-MM-DD HH:mm:ss'): string {
  return dayjs(date).format(format)
}

/**
 * 格式化日期
 * @param date 日期
 * @param format 格式
 */
export function formatDate(date: string | Date | number, format: string = 'YYYY-MM-DD'): string {
  return dayjs(date).format(format)
}

/**
 * 格式化时间
 * @param date 日期
 * @param format 格式
 */
export function formatTime(date: string | Date | number, format: string = 'HH:mm:ss'): string {
  return dayjs(date).format(format)
}

/**
 * 相对时间（如：3分钟前）
 * @param date 日期
 */
export function fromNow(date: string | Date | number): string {
  return dayjs(date).fromNow()
}

/**
 * 相对时间（如：3分钟后）
 * @param date 日期
 */
export function toNow(date: string | Date | number): string {
  return dayjs(date).toNow()
}

/**
 * 获取当前时间戳
 */
export function getCurrentTimestamp(): number {
  return dayjs().valueOf()
}

/**
 * 获取当前日期时间字符串
 */
export function getCurrentDateTime(format: string = 'YYYY-MM-DD HH:mm:ss'): string {
  return dayjs().format(format)
}

export default dayjs
