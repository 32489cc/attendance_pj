import { createI18n } from 'vue-i18n'
import zhCN from './zh-CN.js'
import ja from './ja.js'
import en from './en.js'

const savedLocale = localStorage.getItem('locale') || 'zh-CN'

const i18n = createI18n({
  legacy: false,
  locale: savedLocale,
  fallbackLocale: 'zh-CN',
  messages: {
    'zh-CN': zhCN,
    'ja': ja,
    'en': en,
  },
})

export default i18n
