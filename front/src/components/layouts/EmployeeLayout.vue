<template>
  <div class="layout-container">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
        </div>
        <div class="logo-text">
          {{ t('system.logo') }}
          <span>{{ t('employee.sidebarTitle') }}</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section-title">{{ t('nav.workplace') }}</div>
        <router-link class="nav-item" :class="{ active: $route.path === '/employee/dashboard' }" to="/employee/dashboard">
          <span class="nav-icon"><el-icon><Clock /></el-icon></span>
          {{ t('nav.clockIn') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/employee/monthly' }" to="/employee/monthly">
          <span class="nav-icon"><el-icon><Calendar /></el-icon></span>
          {{ t('nav.monthly') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/employee/leave' }" to="/employee/leave">
          <span class="nav-icon"><el-icon><Document /></el-icon></span>
          {{ t('nav.leave') }}
        </router-link>
        <router-link class="nav-item" :class="{ active: $route.path === '/employee/profile' }" to="/employee/profile">
          <span class="nav-icon"><el-icon><User /></el-icon></span>
          {{ t('nav.profile') }}
        </router-link>
        <div class="nav-section-title">{{ t('nav.messagesSection') }}</div>
        <router-link class="nav-item" :class="{ active: $route.path === '/employee/messages' }" to="/employee/messages">
          <span class="nav-icon"><el-icon><Message /></el-icon></span>
          {{ t('nav.messages') }}
          <el-badge v-if="unreadCount > 0" :value="unreadCount" :max="99" class="nav-badge" />
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <div class="user-avatar">{{ userInitial }}</div>
          <div>
            <div class="user-name">{{ user?.name }}</div>
            <div class="user-role">{{ user?.department || t('employee.role') }}</div>
          </div>
          <button class="logout-btn" :title="t('action.logout')" @click="handleLogout">
            <el-icon size="18"><SwitchButton /></el-icon>
          </button>
        </div>
      </div>
    </aside>

    <!-- Main -->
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
import { messageApi } from '@/api'
import dayjs from 'dayjs'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const { t, locale } = useI18n()

const user = computed(() => auth.user)
const userInitial = computed(() => user.value?.name?.charAt(0) || '员')
const todayStr = computed(() => dayjs().format(t('dateFormat')))
const unreadCount = ref(0)

const pageTitle = computed(() => {
  const map = {
    '/employee/dashboard': t('nav.clockIn'),
    '/employee/monthly': t('nav.monthly'),
    '/employee/leave': t('nav.leave'),
    '/employee/messages': t('nav.messages'),
    '/employee/profile': t('nav.profile'),
  }
  return map[route.path] || t('employee.sidebarTitle')
})

async function loadUnread() {
  try {
    const data = await messageApi.getList()
    unreadCount.value = data.filter(m => !m.read).length
  } catch {}
}

function handleLogout() {
  auth.logout()
  router.push('/')
}

onMounted(loadUnread)
</script>

<style scoped>
.top-bar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.nav-badge {
  margin-left: auto;
}
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
