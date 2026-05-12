<template>
  <div class="lang-switcher">
    <button
      v-for="lang in langs"
      :key="lang.code"
      class="lang-btn"
      :class="{ active: locale === lang.code }"
      @click="switchLang(lang.code)"
    >
      {{ lang.label }}
    </button>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { useLocaleStore } from '@/stores/locale'

const { locale } = useI18n()
const localeStore = useLocaleStore()

const langs = [
  { code: 'zh-CN', label: '中文' },
  { code: 'ja', label: '日本語' },
  { code: 'en', label: 'EN' },
]

function switchLang(code) {
  localeStore.setLocale(code)
  locale.value = code
}
</script>

<style scoped>
.lang-switcher {
  display: flex;
  gap: 2px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 3px;
}

.lang-btn {
  font-size: 12px;
  font-weight: 500;
  padding: 4px 10px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  background: transparent;
  color: inherit;
  opacity: 0.65;
  transition: all 0.15s;
  white-space: nowrap;
}

.lang-btn:hover {
  opacity: 0.9;
  background: rgba(255, 255, 255, 0.15);
}

.lang-btn.active {
  opacity: 1;
  background: rgba(255, 255, 255, 0.25);
  font-weight: 600;
}
</style>
