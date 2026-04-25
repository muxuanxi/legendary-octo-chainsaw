import request from './request'
import type {
  DashboardStatisticsDTO,
  DailyReservationStatisticsDTO,
  MonthlyReservationStatisticsDTO,
  SemesterReservationStatisticsDTO,
  LaboratoryUsageStatisticsDTO,
  EquipmentUsageStatisticsDTO,
  UserActivityStatisticsDTO,
  ExportRequestData,
  StatisticsQueryParams
} from '@/types/statistics'

/**
 * 统计相关API
 */
export const statisticsApi = {
  /**
   * 获取仪表板数据
   */
  getDashboardStatistics: () => {
    return request<{ data: DashboardStatisticsDTO }>({
      url: '/statistics/dashboard',
      method: 'get'
    })
  },

  /**
   * 每日预约统计
   */
  getDailyReservationStatistics: (params: { date: string }) => {
    return request<{ data: DailyReservationStatisticsDTO[] }>({
      url: '/statistics/reservation/daily',
      method: 'get',
      params
    })
  },

  /**
   * 月度预约统计
   */
  getMonthlyReservationStatistics: (params: { yearMonth: string }) => {
    return request<{ data: MonthlyReservationStatisticsDTO[] }>({
      url: '/statistics/reservation/monthly',
      method: 'get',
      params
    })
  },

  /**
   * 学期预约统计
   */
  getSemesterReservationStatistics: (params: { semester: string }) => {
    return request<{ data: SemesterReservationStatisticsDTO[] }>({
      url: '/statistics/reservation/semester',
      method: 'get',
      params
    })
  },

  /**
   * 实验室使用率统计
   */
  getLaboratoryUsageStatistics: (params: { startDate: string; endDate: string }) => {
    return request<{ data: LaboratoryUsageStatisticsDTO[] }>({
      url: '/statistics/laboratory/usage',
      method: 'get',
      params
    })
  },

  /**
   * 设备使用统计
   */
  getEquipmentUsageStatistics: (params: { startDate: string; endDate: string }) => {
    return request<{ data: EquipmentUsageStatisticsDTO[] }>({
      url: '/statistics/equipment/usage',
      method: 'get',
      params
    })
  },

  /**
   * 用户活跃度统计
   */
  getUserActivityStatistics: (params: { startDate: string; endDate: string }) => {
    return request<{ data: UserActivityStatisticsDTO[] }>({
      url: '/statistics/user/activity',
      method: 'get',
      params
    })
  },

  /**
   * 导出统计报表
   */
  exportStatistics: (data: ExportRequestData) => {
    return request({
      url: '/statistics/export',
      method: 'post',
      data,
      responseType: 'blob'
    })
  }
}

