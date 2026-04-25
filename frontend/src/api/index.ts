import request from './request'

// 示例API接口
export const healthCheck = () => {
  return request({
    url: '/api/health',
    method: 'get'
  })
}

// 导出用户API（已迁移到user.ts）
export { userApi } from './user'

// 导出实验室API
export { laboratoryApi } from './laboratory'

// 导出预约API
export { reservationApi } from './reservation'

// 导出设备API
export { equipmentApi } from './equipment'

// 导出统计API
export { statisticsApi } from './statistics'

// 导出通知API
export { notificationApi } from './notification'

