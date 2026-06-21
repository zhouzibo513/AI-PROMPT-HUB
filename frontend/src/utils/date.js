// 时间格式化工具函数

// 将 ISO 时间字符串格式化为 yyyy-MM-dd HH:mm:ss
export function formatTime(t) {
  if (!t) return '-'
  return typeof t === 'string' ? t.replace('T', ' ').substring(0, 19) : '-'
}

// 将 ISO 时间字符串格式化为本地化中文时间
export function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}
