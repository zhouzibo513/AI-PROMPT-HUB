<script setup>
import { ref } from 'vue'
import AdminLayout from '@/components/layout/AdminLayout.vue'
import { broadcastNotificationApi } from '@/api/common'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Promotion, ChatLineSquare } from '@element-plus/icons-vue'

const form = ref({
  title: '',
  content: '',
})
const sending = ref(false)

async function handleSend() {
  if (!form.value.title.trim() || !form.value.content.trim()) {
    ElMessage.warning('请填写通知标题和内容')
    return
  }

  try {
    await ElMessageBox.confirm(
      '此通知将发送给所有注册用户，确定发送吗？',
      '确认广播通知',
      { confirmButtonText: '确认发送', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return // 用户取消
  }

  sending.value = true
  try {
    const res = await broadcastNotificationApi(form.value)
    ElMessage.success(`通知已发送，共推送给 ${res.totalRecipients} 位用户`)
    form.value.title = ''
    form.value.content = ''
  } catch {
    ElMessage.error('发送通知失败，请重试')
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <AdminLayout>
    <div class="admin-notification">
      <div class="admin-notification__header">
        <h1>
          <el-icon :size="24" style="vertical-align: middle; margin-right: 8px;"><Promotion /></el-icon>
          广播通知
        </h1>
        <p class="admin-notification__desc">向所有注册用户发送系统通知，通知将通过消息队列异步推送</p>
      </div>

      <div class="notification-form-card">
        <el-form :model="form" label-position="top" class="notification-form">
          <el-form-item label="通知标题">
            <el-input
              v-model="form.title"
              placeholder="请输入通知标题，如：系统维护通知"
              maxlength="200"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-form-item label="通知内容">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请输入通知内容，详细说明通知事项..."
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="sending"
              @click="handleSend"
              size="large"
            >
              <el-icon><Promotion /></el-icon>
              {{ sending ? '发送中...' : '发送广播通知' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="notification-tips">
          <el-icon :size="16" color="var(--brand-500)"><ChatLineSquare /></el-icon>
          <div>
            <p><strong>提示：</strong></p>
            <ul>
              <li>广播通知将发送给系统中所有注册用户</li>
              <li>通知类型为「系统通知」，用户可在通知列表中查看</li>
              <li>通知通过 RabbitMQ 消息队列异步处理，大量用户时不会阻塞</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.admin-notification {
  max-width: 720px;
}

.admin-notification__header {
  margin-bottom: 28px;
}

.admin-notification__header h1 {
  font-size: 24px;
  font-weight: 800;
  color: var(--neutral-900);
  margin: 0 0 8px;
  display: flex;
  align-items: center;
}

.admin-notification__desc {
  font-size: 14px;
  color: var(--neutral-500);
  margin: 0;
}

.notification-form-card {
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--neutral-200);
  padding: 28px;
}

.notification-form {
  margin-bottom: 20px;
}

.notification-tips {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: var(--brand-50, #f0f5ff);
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--neutral-600);
  line-height: 1.6;
}

.notification-tips p {
  margin: 0 0 4px;
}

.notification-tips ul {
  margin: 0;
  padding-left: 16px;
}

.notification-tips li {
  margin-bottom: 2px;
}
</style>
