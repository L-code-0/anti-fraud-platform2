/**
 * 统一消息提示工具
 * 提供成功、失败、警告、info四种类型的消息提示
 */

import { ElMessage, MessageOptions } from 'element-plus'

/**
 * 成功提示
 */
export function success(message: string, options?: MessageOptions) {
  return ElMessage.success({
    message,
    type: 'success',
    duration: 3000,
    showClose: true,
    ...options
  })
}

/**
 * 失败提示
 */
export function error(message: string, options?: MessageOptions) {
  return ElMessage.error({
    message,
    type: 'error',
    duration: 5000,
    showClose: true,
    ...options
  })
}

/**
 * 警告提示
 */
export function warning(message: string, options?: MessageOptions) {
  return ElMessage.warning({
    message,
    type: 'warning',
    duration: 4000,
    showClose: true,
    ...options
  })
}

/**
 * 信息提示
 */
export function info(message: string, options?: MessageOptions) {
  return ElMessage.info({
    message,
    type: 'info',
    duration: 3000,
    showClose: true,
    ...options
  })
}

/**
 * 加载提示
 */
export function loading(message: string = '加载中...') {
  return ElMessage.loading({
    message,
    duration: 0,  // 不会自动关闭，需要手动关闭
    showClose: true
  })
}

/**
 * 统一处理API错误
 */
export function handleApiError(error: any, fallbackMessage: string = '操作失败') {
  if (error.response?.data?.message) {
    error(error.response.data.message)
  } else if (error.message) {
    error(error.message)
  } else {
    error(fallbackMessage)
  }
}

export default {
  success,
  error,
  warning,
  info,
  loading,
  handleApiError
}
