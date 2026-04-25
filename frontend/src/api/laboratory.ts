import request from './request'
import type {
  LaboratoryDetailDTO,
  LaboratoryCreateData,
  LaboratoryUpdateData,
  LaboratoryQueryParams,
  AvailableLaboratoryParams,
  LaboratoryScheduleDTO,
  LaboratoryStatisticsDTO,
  PageResult
} from '@/types/laboratory'

/**
 * 实验室相关API
 */
export const laboratoryApi = {
  /**
   * 添加实验室
   */
  create: (data: LaboratoryCreateData) => {
    return request<{ data: LaboratoryDetailDTO }>({
      url: '/laboratories',
      method: 'post',
      data
    })
  },

  /**
   * 修改实验室信息
   */
  update: (id: number, data: LaboratoryUpdateData) => {
    return request<{ data: LaboratoryDetailDTO }>({
      url: `/laboratories/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除实验室
   */
  delete: (id: number) => {
    return request({
      url: `/laboratories/${id}`,
      method: 'delete'
    })
  },

  /**
   * 获取实验室详情
   */
  getById: (id: number) => {
    return request<{ data: LaboratoryDetailDTO }>({
      url: `/laboratories/${id}`,
      method: 'get'
    })
  },

  /**
   * 分页查询实验室列表
   */
  getList: (params: LaboratoryQueryParams) => {
    return request<{ data: PageResult<LaboratoryDetailDTO> }>({
      url: '/laboratories',
      method: 'get',
      params
    })
  },

  /**
   * 查询可用实验室
   */
  getAvailable: (params: AvailableLaboratoryParams) => {
    return request<{ data: LaboratoryDetailDTO[] }>({
      url: '/laboratories/available',
      method: 'get',
      params
    })
  },

  /**
   * 获取实验室预约时间表
   */
  getSchedule: (id: number, date: string) => {
    return request<{ data: LaboratoryScheduleDTO[] }>({
      url: `/laboratories/${id}/schedule`,
      method: 'get',
      params: { date }
    })
  },

  /**
   * 实验室使用统计
   */
  getStatistics: (startDate: string, endDate: string) => {
    return request<{ data: LaboratoryStatisticsDTO[] }>({
      url: '/laboratories/statistics',
      method: 'get',
      params: { startDate, endDate }
    })
  }
}

