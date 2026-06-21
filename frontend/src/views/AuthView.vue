<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AuthLayout from '@/components/auth/AuthLayout.vue'
import LoginForm from '@/components/auth/LoginForm.vue'
import RegisterForm from '@/components/auth/RegisterForm.vue'

const route = useRoute()

const mode = computed(() =>
  route.query.mode === 'register' ? 'register' : 'login',
)

const layoutProps = computed(() =>
  mode.value === 'login'
    ? {
        title: '欢迎回来',
        subtitle: '登录你的账号，继续探索 AI PromptHub',
      }
    : {
        title: '创建账号',
        subtitle: '加入我们，开启高效提示词之旅',
      },
)
</script>

<template>
  <AuthLayout :title="layoutProps.title" :subtitle="layoutProps.subtitle">
    <Transition name="form-switch" mode="out-in">
      <LoginForm v-if="mode === 'login'" key="login" />
      <RegisterForm v-else key="register" />
    </Transition>
  </AuthLayout>
</template>

<style scoped>
.form-switch-enter-active,
.form-switch-leave-active {
  transition:
    opacity 0.3s cubic-bezier(0.16, 1, 0.3, 1),
    transform 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.form-switch-enter-from {
  opacity: 0;
  transform: translateY(12px) scale(0.97);
}

.form-switch-leave-to {
  opacity: 0;
  transform: translateY(-12px) scale(0.97);
}
</style>
