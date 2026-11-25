/**
 * 应用入口文件
 * 初始化 Vue 应用，注册全局插件和组件
 */
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'

// 引入 Element Plus 组件库及样式
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 引入 Element Plus 图标并全局注册
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 引入全局时间格式化工具
import { installTimeFormat } from './utils/time'

// 引入全局样式
import './assets/css/global.css'

// 创建 Vue 应用实例
const app = createApp(App)

// 创建 Pinia 状态管理实例
const pinia = createPinia()

// 注册所有 Element Plus 图标为全局组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用插件
app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 安装全局时间格式化函数
installTimeFormat(app)

// 挂载应用
app.mount('#app')
