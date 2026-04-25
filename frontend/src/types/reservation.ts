/**
 * 预约相关类型定义
 */

/**
 * 预约信息
 */
export interface Reservation {
  id: number
  userId: number
  userName: string
  labId: number
  labName: string
  labNumber: string
  startTime: string
  endTime: string
  purpose?: string
  status: number
  approverId?: number
  approverName?: string
  approveTime?: string
  approveRemark?: string
  createTime: string
}

/**
 * 预约详情DTO
 */
export interface ReservationDetailDTO {
  id: number
  userId: number
  userName: string
  labId: number
  labName: string
  labNumber: string
  startTime: string
  endTime: string
  purpose?: string
  status: number
  approverId?: number
  approverName?: string
  approveTime?: string
  approveRemark?: string
  createTime: string
}

/**
 * 预约创建数据
 */
export interface ReservationCreateData {
  labId: number
  startTime: string
  endTime: string
  purpose?: string
  equipmentIds?: number[]
}

/**
 * 预约更新数据
 */
export interface ReservationUpdateData {
  startTime?: string
  endTime?: string
  purpose?: string
}

/**
 * 预约查询参数
 */
export interface ReservationQueryParams {
  status?: number
  startDate?: string
  endDate?: string
}

/**
 * 审批数据
 */
export interface ApproveData {
  status: number // 1-通过，2-拒绝
  remark?: string
}

/**
 * 时间冲突检查参数
 */
export interface ConflictCheckParams {
  labId: number
  startTime: string
  endTime: string
  excludeId?: number
}

/**
 * 预约日历数据
 */
export interface ReservationCalendarDTO {
  id: number
  startTime: string
  endTime: string
  status: number
  userName: string
  labName: string
  purpose?: string
  title: string
}

/**
 * 预约状态选项
 */
export interface ReservationStatusOption {
  label: string
  value: number
  color: string
}

