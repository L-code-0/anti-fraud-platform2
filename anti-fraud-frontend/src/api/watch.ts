// 视频观看记录API
import request from './request'

// 保存观看进度
export function saveWatchProgress(data) {
  return request({
    url: '/api/watch/progress',
    method: 'post',
    data
  })
}

// 获取观看进度
export function getWatchProgress(contentId) {
  return request({
    url: `/api/watch/progress/${contentId}`,
    method: 'get'
  })
}

// 标记为已完成
export function markWatchCompleted(contentId) {
  return request({
    url: `/api/watch/complete/${contentId}`,
    method: 'post'
  })
}
