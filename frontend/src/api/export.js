import api from '@/utils/api'
import { ElMessage } from 'element-plus'

// 数据导出——后端直接返回文件流，不走 Result<T> 包装

// 导出单个 Prompt
export async function exportPromptApi(id, format = 'json') {
  try {
    const res = await api.get(`/export/prompts/${id}`, {
      params: { format },
      responseType: 'blob',
    })
    downloadBlob(res, `prompt_${id}.${ext(format)}`, mime(format))
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

// 批量导出 Prompt 列表
export async function exportPromptsApi(format = 'json', size = 20) {
  try {
    const res = await api.get('/export/prompts', {
      params: { format, size },
      responseType: 'blob',
    })
    downloadBlob(res, `prompts.${ext(format)}`, mime(format))
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

function ext(format) {
  return format === 'markdown' ? 'md' : format
}

function mime(format) {
  switch (format) {
    case 'csv': return 'text/csv'
    case 'markdown': return 'text/markdown'
    default: return 'application/json'
  }
}

function downloadBlob(blob, filename, type) {
  const url = window.URL.createObjectURL(new Blob([blob], { type }))
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  window.URL.revokeObjectURL(url)
}
