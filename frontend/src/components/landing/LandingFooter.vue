<template>
  <footer class="footer">
    <div class="footer__inner">
      <div class="footer__brand">
        <router-link to="/" class="footer__logo-link">
          <span class="navbar__logo">
            <svg viewBox="0 0 48 48" fill="none">
              <rect width="48" height="48" rx="14" fill="currentColor" fill-opacity="0.15"/>
              <path d="M14 18a4 4 0 1 1 8 0 4 4 0 0 1-8 0zm12 0a4 4 0 1 1 8 0 4 4 0 0 1-8 0zM16 28l4-4 4 4 4-6 6 10H12l4-4z" fill="currentColor"/>
            </svg>
          </span>
          AI PromptHub
        </router-link>
        <p>发现、创作、分享高质量的 AI 提示词</p>
      </div>
      <div class="footer__links">
        <div class="footer__col">
          <strong>导航</strong>
          <a href="#hero">首页</a>
          <a href="#features">功能</a>
          <a href="#how-it-works">使用流程</a>
          <router-link to="/prompts">提示词广场</router-link>
        </div>
        <div class="footer__col">
          <strong>账号</strong>
          <router-link to="/auth?mode=login">登录</router-link>
          <router-link to="/auth?mode=register">注册</router-link>
        </div>
        <div class="footer__col">
          <strong>功能</strong>
          <span>提示词创作</span>
          <span>分类与收藏</span>
          <span>社区分享</span>
        </div>
      </div>
    </div>
    <div class="footer__bottom">
      <span>&copy; 2026 AI PromptHub. All rights reserved.</span>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  border-top: 1px solid #e2e8f0;
  padding: 56px 24px 32px;
  background: #fff;
}

.footer__inner {
  max-width: 1200px; margin: 0 auto;
  display: flex; gap: 80px;
}

.footer__brand { max-width: 240px; }

.footer__logo-link {
  display: flex; align-items: center; gap: 10px;
  text-decoration: none;
  color: #1e293b; font-weight: 700; font-size: 17px;
  margin-bottom: 8px;
}

.footer__logo-link .navbar__logo {
  width: 32px; height: 32px; color: #6366f1;
}

.footer__brand p {
  font-size: 14px; color: #64748b; margin-top: 8px;
}

.footer__links { display: flex; gap: 64px; }

.footer__col { display: flex; flex-direction: column; gap: 10px; }

.footer__col strong {
  font-size: 14px; font-weight: 700; color: #1e293b; margin-bottom: 4px;
}

.footer__col a {
  color: #64748b; text-decoration: none; font-size: 14px;
  transition: color 0.2s;
}
.footer__col a:hover { color: #6366f1; }

.footer__col span {
  color: #94a3b8; font-size: 14px;
}

.footer__bottom {
  max-width: 1200px; margin: 40px auto 0;
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
  text-align: center;
  font-size: 13px; color: #94a3b8;
}

@media (max-width: 1024px) {
  .footer__inner { flex-direction: column; gap: 40px; }
  .footer__links { gap: 40px; }
}

@media (max-width: 640px) {
  .footer__links { flex-direction: column; gap: 28px; }
}
</style>
