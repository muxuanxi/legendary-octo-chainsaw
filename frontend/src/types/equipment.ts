/**
 * 设备相关类型定义
 */

/**
 * 设备信息
 */
export interface Equipment {
  id: number
  labId: number
  labName: string
  equipmentName: string
  equipmentModel?: string
  equipmentNumber: string
  quantity: number
  availableQuantity: number
  status: number
  purchaseDate?: string
  warrantyPeriod?: number
  description?: string
}

/**
 * 设备详情DTO
 */
export interface EquipmentDetailDTO {
  id: number
  labId: number
  labName: string
  equipmentName: string
  equipmentModel?: string
  equipmentNumber: string
  quantity: number
  availableQuantity: number
  status: number
  purchaseDate?: string
  warrantyPeriod?: number
  description?: string
  createTime?: string
}

/**
 * 设备创建数据
 */
export interface EquipmentCreateData {
  labId: number
  equipmentName: string
  equipmentModel?: string
  equipmentNumber: string
  quantity: number
  purchaseDate?: string
  warrantyPeriod?: number
  description?: string
}

/**
 * 设备更新数据
 */
export interface EquipmentUpdateData {
  equipmentName?: string
  equipmentModel?: string
  quantity?: number
  status?: number
  purchaseDate?: string
  warrantyPeriod?: number
  description?: string
}

/**
 * 设备查询参数
 */
export interface EquipmentQueryParams {
  labId?: number
  equipmentName?: string
  status?: number
}

/**
 * 设备借用数据
 */
export interface EquipmentBorrowData {
  equipmentId: number
  borrowTime: string
  expectedReturnTime: string
  borrowPurpose?: string
}

/**
 * 设备借用记录DTO
 */
export interface EquipmentBorrowRecordDTO {
  id: number
  equipmentId: number
  equipmentName: string
  equipmentNumber: string
  userId: number
  userName: string
  borrowTime: string
  expectedReturnTime: string
  actualReturnTime?: string
  status: number
  borrowPurpose?: string
  remark?: string
  createTime?: string
}

/**
 * 设备维修数据
 */
export interface EquipmentRepairData {
  equipmentId: number
  repairPerson?: string
  repairDescription?: string
  repairCost?: number
}

/**
 * 设备统计DTO
 */
export interface EquipmentStatisticsDTO {
  equipmentId: number
  equipmentName: string
  equipmentNumber: string
  borrowCount: number
  repairCount: number
  totalRepairCost: number
}

/**
 * 设备状态选项
 */
export interface EquipmentStatusOption {
  label: string
  value: number
  type: string
}

