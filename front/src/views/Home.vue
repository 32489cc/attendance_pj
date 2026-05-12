<template>
  <div class="home-page">
    <!-- 背景装饰 -->
    <div class="bg-decoration" aria-hidden="true">
      <div class="circle c1"></div>
      <div class="circle c2"></div>
      <div class="circle c3"></div>
    </div>

    <!-- 顶部导航 -->
    <header class="top-bar">
      <div class="top-bar-inner">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="white" aria-hidden="true">
              <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
            </svg>
          </div>
          <span class="logo-text">考勤管理系统</span>
        </div>
        <div class="lang-wrapper">
          <LanguageSwitcher />
        </div>
      </div>
    </header>

    <!-- Hero 区 -->
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-badge">企业级考勤解决方案</div>
        <h1 class="hero-title">员工考勤管理系统</h1>
        <p class="hero-slogan">
          智能化考勤管理，让出勤记录更简单、审批更高效、数据更透明
        </p>
        <div class="hero-actions">
          <button class="btn-primary" @click="router.push('/employee/login')">
            <el-icon><User /></el-icon>
            员工登录
          </button>
          <button class="btn-secondary" @click="router.push('/admin/login')">
            <el-icon><Setting /></el-icon>
            管理员登录
          </button>
        </div>
      </div>
    </section>

    <!-- 功能特性区 -->
    <section class="features">
      <div class="features-inner">
        <h2 class="section-title">核心功能</h2>
        <p class="section-subtitle">覆盖考勤管理全流程，满足企业日常运营需求</p>
        <div class="feature-cards">
          <div
            v-for="feature in features"
            :key="feature.key"
            class="feature-card"
          >
            <div class="feature-icon" :style="{ background: feature.bg }">
              <el-icon :size="28" :color="feature.color">
                <component :is="feature.icon" />
              </el-icon>
            </div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="footer">
      <p>© 2026 员工考勤管理系统 · 保留所有权利</p>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Setting, Clock, DataAnalysis, Document, Bell } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const auth = useAuthStore()

// 已登录用户直接跳转到对应 dashboard
onMounted(() => {
  if (auth.isLoggedIn) {
    router.push(auth.user?.role === 'admin' ? '/admin' : '/employee')
  }
})

const features = [
  {
    key: 'clock',
    icon: Clock,
    title: '打卡管理',
    desc: '支持上下班打卡记录，实时掌握员工出勤状态，自动识别迟到、早退、缺勤等异常情况。',
    bg: '#eff6ff',
    color: '#1a56db',
  },
  {
    key: 'report',
    icon: DataAnalysis,
    title: '考勤报表',
    desc: '月度考勤数据一览，图表直观呈现出勤趋势，支持导出 PDF 报告，便于存档与审计。',
    bg: '#f0fdf4',
    color: '#16a34a',
  },
  {
    key: 'leave',
    icon: Document,
    title: '请假审批',
    desc: '在线提交请假申请，管理员实时审批，支持年假、病假、事假等多种假期类型管理。',
    bg: '#fdf4ff',
    color: '#9333ea',
  },
  {
    key: 'message',
    icon: Bell,
    title: '消息通知',
    desc: '审批结果即时通知，系统公告统一下发，确保员工与管理层之间信息畅通无阻。',
    bg: '#fff7ed',
    color: '#ea580c',
  },
]
</script>

<style scoped>
/* ── 整体布局 ── */
.home-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e2a3b 0%, #1a56db 60%, #1e429f 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

/* ── 背景装饰圆圈 ── */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.circle {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.c1 { width: 600px; height: 600px; top: -220px; right: -180px; }
.c2 { width: 360px; height: 360px; bottom: -120px; left: -100px; }
.c3 { width: 240px; height: 240px; top: 45%; left: 8%; }

/* ── 顶部导航 ── */
.top-bar {
  position: relative;
  z-index: 10;
  padding: 20px 0;
}

.top-bar-inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(8px);
  flex-shrink: 0;
}

.logo-icon svg {
  width: 22px;
  height: 22px;
}

.logo-text {
  font-size: 17px;
  font-weight: 700;
  color: white;
  letter-spacing: 0.02em;
}

.lang-wrapper {
  color: rgba(255, 255, 255, 0.85);
}

/* ── Hero 区 ── */
.hero {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 32px 80px;
}

.hero-inner {
  text-align: center;
  max-width: 680px;
}

.hero-badge {
  display: inline-block;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 100px;
  padding: 5px 18px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
  letter-spacing: 0.04em;
  margin-bottom: 24px;
  backdrop-filter: blur(8px);
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  color: white;
  line-height: 1.15;
  margin-bottom: 20px;
  letter-spacing: -0.01em;
}

.hero-slogan {
  font-size: 17px;
  color: rgba(255, 255, 255, 0.75);
  line-height: 1.7;
  margin-bottom: 44px;
  max-width: 520px;
  margin-left: auto;
  margin-right: auto;
}

.hero-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn-primary,
.btn-secondary {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  letter-spacing: 0.02em;
}

.btn-primary {
  background: white;
  color: #1a56db;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.btn-primary:hover {
  background: #f0f7ff;
  transform: translateY(-2px);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.25);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.15);
  color: white;
  border: 1.5px solid rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(8px);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
  border-color: rgba(255, 255, 255, 0.6);
}

/* ── 功能特性区 ── */
.features {
  position: relative;
  z-index: 1;
  background: rgba(255, 255, 255, 0.04);
  backdrop-filter: blur(12px);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding: 64px 32px;
}

.features-inner {
  max-width: 1100px;
  margin: 0 auto;
  text-align: center;
}

.section-title {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin-bottom: 10px;
}

.section-subtitle {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 48px;
}

.feature-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.feature-card {
  background: rgba(255, 255, 255, 0.97);
  border-radius: 18px;
  padding: 32px 24px;
  text-align: left;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.2);
}

.feature-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 18px;
}

.feature-title {
  font-size: 16px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 10px;
}

.feature-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.65;
  margin: 0;
}

/* ── Footer ── */
.footer {
  position: relative;
  z-index: 1;
  padding: 24px 32px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.footer p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  margin: 0;
}

/* ── 响应式 ── */
@media (max-width: 900px) {
  .feature-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .hero-title {
    font-size: 32px;
  }

  .hero-slogan {
    font-size: 15px;
  }

  .feature-cards {
    grid-template-columns: 1fr;
  }

  .top-bar-inner {
    padding: 0 20px;
  }

  .hero {
    padding: 40px 20px 60px;
  }

  .features {
    padding: 48px 20px;
  }
}
</style>
