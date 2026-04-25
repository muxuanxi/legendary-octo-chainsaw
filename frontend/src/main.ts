import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import en from 'element-plus/dist/locale/en.mjs'
import App from './App.vue'
import router from './router'
import { setupI18n, getLocale } from './utils/i18n'
import { setupPermissionDirectives } from './directives/permission'
import { initTheme } from './utils/theme'
import './styles/index.scss'
import './styles/theme.scss'
// FullCalendar样式（仅在需要时导入）
// import '@fullcalendar/daygrid/index.css'
// import '@fullcalendar/timegrid/index.css'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)

// 根据当前语言设置Element Plus语言
const locale = getLocale()
app.use(ElementPlus, {
  locale: locale === 'zh' ? zhCn : en,
})

// 初始化国际化
setupI18n(app)

// 初始化主题
initTheme()

// 注册权限指令
setupPermissionDirectives(app)

app.mount('#app')

