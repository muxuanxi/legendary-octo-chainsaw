import request from './request'
import type {
  NotificationDTO,
  NotificationQueryParams,
  BatchDeleteRequest
} from '@/types/notification'
import type { PageResult } from '@/types/user'

/**
 * 通知相关API
 */
export const notificationApi = {
  /**
   * 获取用户通知（分页）
   */
  getNotifications: (params: NotificationQueryParams) => {
    return request<{ data: PageResult<NotificationDTO> }>({
      url: '/notifications',
      method: 'get',
      params
    })
  },

  /**
   * 获取未读通知数量
   */
  getUnreadCount: () => {
    return request<{ data: number }>({
      url: '/notifications/unread-count',
      method: 'get'
    })
  },

  /**
   * 标记为已读
   */
  markAsRead: (id: number) => {
    return request<{ data: null }>({
      url: `/notifications/${id}/read`,
      method: 'put'
    })
  },

  /**
   * 标记所有为已读
   */
  markAllAsRead: () => {
    return request<{ data: null }>({
      url: '/notifications/read-all',
      method: 'put'
    })
  },

  /**
   * 删除通知
   */
  deleteNotification: (id: number) => {
    return request<{ data: null }>({
      url: `/notifications/${id}`,
      method: 'delete'
    })
  },

  /**
   * 批量删除通知
   */
  batchDeleteNotifications: (data: BatchDeleteRequest) => {
    return request<{ data: null }>({
      url: '/notifications',
      method: 'delete',
      data
    })
  }
}

