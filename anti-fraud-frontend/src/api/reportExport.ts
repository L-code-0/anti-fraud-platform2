// 报告导出API
import request from './request'

// 导出测试报告PDF
export function exportTestReport(recordId) {
  return request({
    url: `/api/report/export/test/${recordId}`,
    method: 'get',
    responseType: 'blob'
  })
}
