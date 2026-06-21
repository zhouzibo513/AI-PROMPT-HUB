import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // ===== 公开页面 =====
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
    },
    {
      path: '/auth',
      name: 'auth',
      component: () => import('../views/AuthView.vue'),
    },

    // ===== 普通用户页面（使用 AppLayout） =====
    {
      path: '/prompts',
      name: 'prompts',
      component: () => import('../views/PromptListView.vue'),
    },
    {
      path: '/prompts/create',
      name: 'prompt-create',
      component: () => import('../views/PromptCreateView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/prompts/:id',
      name: 'prompt-detail',
      component: () => import('../views/PromptDetailView.vue'),
      // 公开可访问，无需登录即可浏览，交互操作（收藏/评论/评分）需登录
    },
    {
      path: '/my/prompts',
      name: 'my-prompts',
      component: () => import('../views/MyPromptsView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/ProfileView.vue'),
      meta: { requiresAuth: true },
    },
    {
      path: '/notifications',
      name: 'notifications',
      component: () => import('../views/NotificationsView.vue'),
      meta: { requiresAuth: true },
    },

    // ===== 管理员页面（使用 AdminLayout） =====
    {
      path: '/admin',
      name: 'admin-dashboard',
      component: () => import('../views/admin/AdminDashboardView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/prompts',
      name: 'admin-prompts',
      component: () => import('../views/admin/AdminPromptsView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/logs',
      name: 'admin-logs',
      component: () => import('../views/admin/AdminLogsView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/categories',
      name: 'admin-categories',
      component: () => import('../views/admin/AdminCategoriesView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/users',
      name: 'admin-users',
      component: () => import('../views/admin/AdminUsersView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/notifications',
      name: 'admin-notifications',
      component: () => import('../views/admin/AdminNotificationsView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/sensitive-words',
      name: 'admin-sensitive-words',
      component: () => import('../views/admin/AdminSensitiveWordsView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/system-configs',
      name: 'admin-system-configs',
      component: () => import('../views/admin/AdminSystemConfigView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },
    {
      path: '/admin/ai-configs',
      name: 'admin-ai-configs',
      component: () => import('../views/admin/AdminAIConfigView.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
    },

    // ===== 404 兜底路由（必须放最后） =====
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('../views/NotFoundView.vue'),
    },
  ],
})

// 路由守卫
router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { path: '/auth', query: { mode: 'login', redirect: to.fullPath } }
  }

  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return { path: '/prompts' }
  }
})

export default router
