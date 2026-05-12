<template>
  <div class="layout-container">
    <aside class="sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
        </div>
        <div class="logo-text">
          {{ t('system.logo') }}
          <span>{{ t('admin.sidebarTitle') }}</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section-title">{{ t('nav.overview') }}</div>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/dashboard' }" to="/admin/dashboard">
          <span class="nav-icon"><el-icon><DataAnalysis /></el-icon></span>
          {{ t('nav.dashboard') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/employee/all' }" to="/admin/employee/all">
          <span class="nav-icon"><el-icon><DataAnalysis /></el-icon></span>
          {{ t('nav.employeeList') }}
        </router-link>

        <div class="nav-section-title">{{ t('nav.attendanceSection') }}</div>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/attendance' }" to="/admin/attendance">
          <span class="nav-icon"><el-icon><Grid /></el-icon></span>
          {{ t('nav.attendance') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/attendance-chart' }" to="/admin/attendance-chart">
          <span class="nav-icon"><el-icon><TrendCharts /></el-icon></span>
          {{ t('nav.attendanceChart') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/leave' }" to="/admin/leave">
          <span class="nav-icon"><el-icon><DocumentChecked /></el-icon></span>
          {{ t('nav.leaveApproval') }}
          <el-badge v-if="pendingCount > 0" :value="pendingCount" :max="99" class="nav-badge" />
        </router-link>

        <div class="nav-section-title">{{ t('nav.commSection') }}</div>
        <router-link class="nav-item" :class="{ active: $route.path === '/admin/messages' }" to="/admin/messages">
          <span class="nav-icon"><el-icon><ChatDotRound /></el-icon></span>
          {{ t('nav.sendMessages') }}
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <div class="user-avatar" style="background: #7c3aed">{{ userInitial }}</div>
          <div>
            <div class="user-name">{{ user?.name }}</div>
            <div class="user-role">{{ t('admin.role') }}</div>
          </div>
          <button class="logout-btn" :title="t('action.logout')" @click="handleLogout">
            <el-icon size="18"><SwitchButton /></el-icon>
          </button>
        </div>
      </div>
    </aside>

    <div class="main-content">
      <header class="top-bar">
        <span class="top-bar-title">{{ pageTitle }}</span>
        <div class="top-bar-right">
          <LanguageSwitcher />
          <span class="text-sm text-gray">{{ todayStr }}</span>
        </div>
      </header>
      <main class="page-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import { adminLeaveApi } from '@/api'
import dayjs from 'dayjs'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const { t } = useI18n()

const user = computed(() => auth.user)
const userInitial = computed(() => user.value?.name?.charAt(0) || '管')
const todayStr = computed(() => dayjs().format(t('dateFormat')))
const pendingCount = ref(0)

const pageTitle = computed(() => {
  const map = {
    '/admin/dashboard': t('nav.dashboard'),
    '/admin/employee/all': t('nav.employeeList'),
    '/admin/attendance': t('nav.attendance'),
    '/admin/leave': t('nav.leaveApproval'),
    '/admin/messages': t('nav.sendMessages'),
    '/admin/attendance-chart': t('nav.attendanceChart'),
  }
  return map[route.path] || t('admin.sidebarTitle')
})

async function loadPendingCount() {
  try {
    const data = await adminLeaveApi.getList({ status: 'pending' })
    pendingCount.value = data.length
  } catch {}
}

function handleLogout() {
  auth.logout()
  router.push('/')
}

onMounted(loadPendingCount)
</script>

<style scoped>
.top-bar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.nav-badge { margin-left: auto; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
