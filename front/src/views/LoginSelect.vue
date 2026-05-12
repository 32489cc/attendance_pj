<template>
  <div class="select-page">
    <div class="select-content">
      <div class="lang-bar">
        <LanguageSwitcher />
      </div>

      <div class="brand">
        <div class="brand-icon">
          <svg viewBox="0 0 24 24" fill="white"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
        </div>
        <h1 class="brand-name">{{ t('system.name') }}</h1>
        <p class="brand-desc">{{ t('system.desc') }}</p>
      </div>

      <div class="role-cards">
        <div class="role-card employee" @click="$router.push('/employee/login')">
          <div class="role-icon">
            <el-icon size="40"><User /></el-icon>
          </div>
          <h2>{{ t('employee.login') }}</h2>
          <p>{{ t('employee.desc') }}</p>
          <div class="role-features">
            <span><el-icon><Check /></el-icon> {{ t('employee.f1') }}</span>
            <span><el-icon><Check /></el-icon> {{ t('employee.f2') }}</span>
            <span><el-icon><Check /></el-icon> {{ t('employee.f3') }}</span>
          </div>
          <div class="role-btn">{{ t('employee.enter') }}</div>
        </div>

        <div class="role-card admin" @click="$router.push('/admin/login')">
          <div class="role-icon">
            <el-icon size="40"><Setting /></el-icon>
          </div>
          <h2>{{ t('admin.login') }}</h2>
          <p>{{ t('admin.desc') }}</p>
          <div class="role-features">
            <span><el-icon><Check /></el-icon> {{ t('admin.f1') }}</span>
            <span><el-icon><Check /></el-icon> {{ t('admin.f2') }}</span>
            <span><el-icon><Check /></el-icon> {{ t('admin.f3') }}</span>
          </div>
          <div class="role-btn">{{ t('admin.enter') }}</div>
        </div>
      </div>

      <p class="footer-text">{{ t('system.footer') }}</p>
    </div>

    <div class="bg-decoration">
      <div class="circle c1"></div>
      <div class="circle c2"></div>
      <div class="circle c3"></div>
    </div>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import { useRouter } from 'vue-router'
import { onMounted } from 'vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const { t } = useI18n()
const auth = useAuthStore()
const router = useRouter()

onMounted(() => {
  if (auth.isLoggedIn) {
    router.push(auth.user?.role === 'admin' ? '/admin' : '/employee')
  }
})
</script>

<style scoped>
.select-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e2a3b 0%, #1a56db 60%, #1e429f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.select-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 40px 20px;
  max-width: 800px;
  width: 100%;
}

.lang-bar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;
  color: rgba(255, 255, 255, 0.85);
}

.brand {
  margin-bottom: 48px;
}

.brand-icon {
  width: 72px;
  height: 72px;
  background: rgba(255,255,255,0.2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.3);
}

.brand-icon svg {
  width: 40px;
  height: 40px;
}

.brand-name {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin-bottom: 10px;
}

.brand-desc {
  font-size: 15px;
  color: rgba(255,255,255,0.7);
}

.role-cards {
  display: flex;
  gap: 24px;
  justify-content: center;
  flex-wrap: wrap;
}

.role-card {
  background: rgba(255,255,255,0.95);
  border-radius: 20px;
  padding: 36px 32px;
  width: 320px;
  cursor: pointer;
  transition: all 0.25s;
  text-align: left;
  border: 2px solid transparent;
}

.role-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 60px rgba(0,0,0,0.25);
}

.role-card.employee:hover { border-color: #1a56db; }
.role-card.admin:hover { border-color: #7c3aed; }

.role-icon {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.employee .role-icon { background: #eff6ff; color: #1a56db; }
.admin .role-icon { background: #f3e8ff; color: #7c3aed; }

.role-card h2 {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 8px;
}

.role-card p {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 20px;
  line-height: 1.5;
}

.role-features {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 24px;
}

.role-features span {
  font-size: 13px;
  color: #374151;
  display: flex;
  align-items: center;
  gap: 8px;
}

.employee .role-features span .el-icon { color: #1a56db; }
.admin .role-features span .el-icon { color: #7c3aed; }

.role-btn {
  font-size: 14px;
  font-weight: 600;
  padding: 12px 0;
  border-radius: 10px;
  text-align: center;
  transition: all 0.15s;
}

.employee .role-btn { background: #1a56db; color: white; }
.admin .role-btn { background: #7c3aed; color: white; }

.role-card:hover .role-btn {
  opacity: 0.9;
}

.footer-text {
  margin-top: 40px;
  font-size: 12px;
  color: rgba(255,255,255,0.4);
}

.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.08);
}

.c1 { width: 500px; height: 500px; top: -200px; right: -150px; }
.c2 { width: 300px; height: 300px; bottom: -100px; left: -80px; }
.c3 { width: 200px; height: 200px; top: 50%; left: 10%; }
</style>
