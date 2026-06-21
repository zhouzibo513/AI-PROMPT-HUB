<template>
  <AppLayout>
    <div class="profile-page">
      <h1 class="page-title">个人中心</h1>

      <el-tabs v-model="activeTab" type="border-card">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <div v-if="!editing" style="max-width: 560px; margin-top: 8px">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="用户ID">{{ authStore.user?.userId }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ authStore.user?.username }}</el-descriptions-item>
              <el-descriptions-item label="昵称">{{ authStore.user?.nickname || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ authStore.user?.email || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="简介">{{ authStore.user?.bio || '未设置' }}</el-descriptions-item>
              <el-descriptions-item label="角色">
                <el-tag :type="authStore.isAdmin ? 'danger' : 'primary'" size="small">
                  {{ authStore.isAdmin ? '管理员' : '普通用户' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
            <el-button type="primary" style="margin-top: 16px" @click="startEdit">编辑信息</el-button>
          </div>

          <el-form v-else ref="profileFormRef" :model="profileForm" label-width="80px" style="max-width: 480px; margin-top: 16px">
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" placeholder="输入昵称" maxlength="50" />
            </el-form-item>
            <el-form-item label="邮箱" :rules="[{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]">
              <el-input v-model="profileForm.email" placeholder="输入邮箱" />
            </el-form-item>
            <el-form-item label="简介">
              <el-input v-model="profileForm.bio" type="textarea" :rows="3" placeholder="介绍一下自己" maxlength="500" show-word-limit />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="handleUpdateProfile">保存</el-button>
              <el-button @click="cancelEdit">取消</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 480px; margin-top: 16px">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="changingPwd" @click="handleChangePassword">确认修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 我的收藏 -->
        <el-tab-pane label="我的收藏" name="favorites">
          <el-table :data="favorites" v-loading="loadingFav" stripe style="width: 100%; margin-top: 8px">
            <el-table-column label="标题" min-width="200">
              <template #default="{ row }">
                <span class="link-text" @click="router.push(`/prompts/${row.promptId}`)">
                  {{ row.promptTitle || `Prompt #${row.promptId}` }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="收藏时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="danger" @click="handleRemoveFavorite(row.promptId)">取消收藏</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loadingFav && favorites.length === 0" description="暂无收藏" />
        </el-tab-pane>

        <!-- 我的评论 -->
        <el-tab-pane label="我的评论" name="comments">
          <el-table :data="comments" v-loading="loadingComment" stripe style="width: 100%; margin-top: 8px">
            <el-table-column prop="content" label="评论内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="Prompt" width="200">
              <template #default="{ row }">
                <span class="link-text" @click="router.push(`/prompts/${row.promptId}`)">
                  {{ row.promptTitle || `Prompt #${row.promptId}` }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="评论时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-popconfirm title="确定删除？" @confirm="handleDeleteComment(row.id)">
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loadingComment && comments.length === 0" description="暂无评论" />
        </el-tab-pane>

        <!-- 我的关注 -->
        <el-tab-pane label="我的关注" name="following">
          <el-table :data="following" v-loading="loadingFollow" stripe style="width: 100%; margin-top: 8px">
            <el-table-column label="作者" min-width="200">
              <template #default="{ row }">
                <div>
                  <div class="follow-user__name">{{ row.authorNickname || row.authorUsername }}</div>
                  <div class="follow-user__username">@{{ row.authorUsername }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="关注时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="danger" @click="handleUnfollow(row.authorId)">取消关注</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loadingFollow && following.length === 0" description="暂未关注任何人" />
        </el-tab-pane>

        <!-- 我的粉丝 -->
        <el-tab-pane label="我的粉丝" name="followers">
          <el-table :data="followers" v-loading="loadingFollow" stripe style="width: 100%; margin-top: 8px">
            <el-table-column label="用户" min-width="200">
              <template #default="{ row }">
                <div>
                  <div class="follow-user__name">{{ row.authorNickname || row.authorUsername }}</div>
                  <div class="follow-user__username">@{{ row.authorUsername }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="关注时间" width="180">
              <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loadingFollow && followers.length === 0" description="暂无粉丝" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </AppLayout>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppLayout from '@/components/layout/AppLayout.vue'
import { useAuthStore } from '@/stores/auth'
import { changePasswordApi, updateProfileApi } from '@/api/auth'
import { myFavoritesApi, removeFavoriteApi } from '@/api/favorites'
import { myCommentsApi, deleteCommentApi } from '@/api/comments'
import { myFollowingApi, myFollowersApi, unfollowAuthorApi } from '@/api/common'
import { formatTime } from '@/utils/date'

const router = useRouter()
const authStore = useAuthStore()
const activeTab = ref('info')

// ===== 编辑个人信息 =====
const editing = ref(false)
const savingProfile = ref(false)
const profileFormRef = ref()
const profileForm = reactive({ nickname: '', email: '', avatar: '', bio: '' })

function startEdit() {
  const u = authStore.user || {}
  profileForm.nickname = u.nickname || ''
  profileForm.email = u.email || ''
  profileForm.avatar = u.avatar || ''
  profileForm.bio = u.bio || ''
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

async function handleUpdateProfile() {
  savingProfile.value = true
  try {
    const res = await updateProfileApi({
      nickname: profileForm.nickname || null,
      email: profileForm.email || null,
      avatar: profileForm.avatar || null,
      bio: profileForm.bio || null,
    })
    authStore.updateUser(res)
    ElMessage.success('个人信息已更新')
    editing.value = false
  } catch {
    ElMessage.error('更新失败')
  } finally {
    savingProfile.value = false
  }
}

// ===== 修改密码 =====
const pwdFormRef = ref()
const changingPwd = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => {
        if (value !== pwdForm.newPassword) cb(new Error('两次密码不一致'))
        else cb()
      },
      trigger: 'blur',
    },
  ],
}

async function handleChangePassword() {
  try {
    await pwdFormRef.value?.validate()
  } catch {
    return // 校验不通过，中止提交
  }
  changingPwd.value = true
  try {
    await changePasswordApi({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    authStore.logout()
    router.push({ path: '/auth', query: { mode: 'login' } })
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '修改失败')
  } finally {
    changingPwd.value = false
  }
}

// ===== 收藏 =====
const favorites = ref([])
const loadingFav = ref(false)

async function loadFavorites() {
  loadingFav.value = true
  try {
    const res = await myFavoritesApi()
    favorites.value = res?.content || res?.list || res || []
  } catch { favorites.value = [] }
  finally { loadingFav.value = false }
}

async function handleRemoveFavorite(promptId) {
  try {
    await removeFavoriteApi(promptId)
    ElMessage.success('已取消收藏')
    loadFavorites()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

// ===== 评论 =====
const comments = ref([])
const loadingComment = ref(false)

async function loadComments() {
  loadingComment.value = true
  try {
    const res = await myCommentsApi()
    comments.value = res?.content || res?.list || res || []
  } catch { comments.value = [] }
  finally { loadingComment.value = false }
}

async function handleDeleteComment(id) {
  try {
    await deleteCommentApi(id)
    ElMessage.success('已删除')
    loadComments()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

// ===== 关注 =====
const following = ref([])
const followers = ref([])
const loadingFollow = ref(false)

async function loadFollowing() {
  loadingFollow.value = true
  try {
    following.value = await myFollowingApi()
  } catch { following.value = [] }
  finally { loadingFollow.value = false }
}

async function loadFollowers() {
  loadingFollow.value = true
  try {
    followers.value = await myFollowersApi()
  } catch { followers.value = [] }
  finally { loadingFollow.value = false }
}

async function handleUnfollow(authorId) {
  try {
    await unfollowAuthorApi(authorId)
    ElMessage.success('已取消关注')
    loadFollowing()
  } catch {
    ElMessage.error('操作失败')
  }
}

watch(activeTab, (tab) => {
  if (tab === 'favorites' && favorites.value.length === 0) loadFavorites()
  if (tab === 'comments' && comments.value.length === 0) loadComments()
  if (tab === 'following') loadFollowing()
  if (tab === 'followers') loadFollowers()
})
</script>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px;
}
.page-title {
  font-size: 24px;
  margin-bottom: 20px;
}
.link-text {
  color: var(--el-color-primary);
  cursor: pointer;
}
.link-text:hover {
  text-decoration: underline;
}
.follow-user__name {
  font-size: 14px;
  font-weight: 600;
  color: var(--neutral-800);
}
.follow-user__username {
  font-size: 12px;
  color: var(--neutral-400);
}
</style>
