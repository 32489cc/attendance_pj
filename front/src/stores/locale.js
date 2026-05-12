import { defineStore } from 'pinia'
import { ref } from 'vue'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import 'dayjs/locale/ja'

const dayjsLocaleMap = {
  'zh-CN': 'zh-cn',
  'ja': 'ja',
  'en': 'en',
}

export const useLocaleStore = defineStore('locale', () => {
  const current = ref(localStorage.getItem('locale') || 'zh-CN')

  function setLocale(code) {
    current.value = code
    localStorage.setItem('locale', code)
    dayjs.locale(dayjsLocaleMap[code] || 'en')
  }

  // apply on init
  dayjs.locale(dayjsLocaleMap[current.value] || 'en')

  return { current, setLocale }
})
