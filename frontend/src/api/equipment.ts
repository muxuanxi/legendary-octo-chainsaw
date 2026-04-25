import request from './request'
import type {
  EquipmentDetailDTO,
  EquipmentCreateData,
  EquipmentUpdateData,
  EquipmentQueryParams,
  EquipmentBorrowData,
  EquipmentBorrowRecordDTO,
  EquipmentRepairData,
  EquipmentStatisticsDTO
} from '@/types/equipment'

/**
 * 设备相关API
 */
export const equipmentApi = {
  /**
   * 登记设备
   */
  create: (data: EquipmentCreateData) => {
    return request<{ data: EquipmentDetailDTO }>({
      url: '/equipments',
      method: 'post',
      data
    })
  },

  /**
   * 查询设备列表
   */
  getList: (params?: EquipmentQueryParams) => {
    return request<{ data: EquipmentDetailDTO[] }>({
      url: '/equipments',
      method: 'get',
      params
    })
  },

  /**
   * 获取设备详情
   */
  getById: (id: number) => {
    return request<{ data: EquipmentDetailDTO }>({
      url: `/equipments/${id}`,
      method: 'get'
    })
  },

  /**
   * 修改设备信息
   */
  update: (id: number, data: EquipmentUpdateData) => {
    return request<{ data: EquipmentDetailDTO }>({
      url: `/equipments/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除设备
   */
  delete: (id: number) => {
    return request({
      url: `/equipments/${id}`,
      method: 'delete'
    })
  },

  /**
   * 借用设备
   */
  borrow: (data: EquipmentBorrowData) => {
    return request<{ data: EquipmentBorrowRecordDTO }>({
      url: '/equipments/borrow',
      method: 'post',
      data
    })
  },

  /**
   * 归还设备
   */
  return: (borrowId: number) => {
    return request({
      url: `/equipments/return/${borrowId}`,
      method: 'put'
    })
  },

  /**
   * 登记维修记录
   */
  createRepair: (data: EquipmentRepairData) => {
    return request({
      url: '/equipments/repair',
      method: 'post',
      data
    })
  },

  /**
   * 查询借用记录
   */
  getBorrowRecords: (params?: {
    userId?: number
    equipmentId?: number
    startDate?: string
    endDate?: string
  }) => {
    return request<{ data: EquipmentBorrowRecordDTO[] }>({
      url: '/equipments/borrow/records',
      method: 'get',
      params
    })
  },

  /**
   * 设备使用统计
   */
  getStatistics: (startDate: string, endDate: string) => {
    return request<{ data: EquipmentStatisticsDTO[] }>({
      url: '/equipments/statistics',
      method: 'get',
      params: { startDate, endDate }
    })
  }
}

