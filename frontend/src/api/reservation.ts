import request from './request'
import type {
  ReservationDetailDTO,
  ReservationCreateData,
  ReservationUpdateData,
  ReservationQueryParams,
  ApproveData,
  ConflictCheckParams,
  ReservationCalendarDTO,
  PageResult
} from '@/types/reservation'

/**
 * 预约相关API
 */
export const reservationApi = {
  /**
   * 创建预约
   */
  create: (data: ReservationCreateData) => {
    return request<{ data: ReservationDetailDTO }>({
      url: '/reservations',
      method: 'post',
      data
    })
  },

  /**
   * 查询我的预约
   */
  getMyReservations: (params?: ReservationQueryParams) => {
    return request<{ data: ReservationDetailDTO[] }>({
      url: '/reservations',
      method: 'get',
      params
    })
  },

  /**
   * 获取预约详情
   */
  getById: (id: number) => {
    return request<{ data: ReservationDetailDTO }>({
      url: `/reservations/${id}`,
      method: 'get'
    })
  },

  /**
   * 修改预约
   */
  update: (id: number, data: ReservationUpdateData) => {
    return request<{ data: ReservationDetailDTO }>({
      url: `/reservations/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 取消预约
   */
  cancel: (id: number) => {
    return request({
      url: `/reservations/${id}`,
      method: 'delete'
    })
  },

  /**
   * 获取待审核预约列表
   */
  getPending: (page: number = 0, size: number = 10) => {
    return request<{ data: PageResult<ReservationDetailDTO> }>({
      url: '/reservations/pending',
      method: 'get',
      params: { page, size }
    })
  },

  /**
   * 审核预约
   */
  approve: (id: number, data: ApproveData) => {
    return request<{ data: ReservationDetailDTO }>({
      url: `/reservations/${id}/approve`,
      method: 'put',
      data
    })
  },

  /**
   * 检查时间冲突
   */
  checkConflict: (params: ConflictCheckParams) => {
    return request<{ data: boolean }>({
      url: '/reservations/conflict',
      method: 'get',
      params
    })
  },

  /**
   * 获取实验室预约日历数据
   */
  getCalendar: (labId: number, month: string) => {
    return request<{ data: ReservationCalendarDTO[] }>({
      url: '/reservations/calendar',
      method: 'get',
      params: { labId, month }
    })
  }
}

