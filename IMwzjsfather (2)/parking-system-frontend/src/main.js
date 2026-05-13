/**
 * 前端应用入口文件
 * 作用：这是分布式停车管理系统前端应用的入口文件，负责初始化Vue应用，加载全局配置和组件，构建完整的前端应用环境。
 * 核心技术：基于Vue 3框架，集成Element Plus组件库、Vue Router路由管理、全局样式等。
 * 结构设计：使用Vue 3的createApp API创建应用实例，依次注册Element Plus组件库和Vue Router路由，最后将应用挂载到DOM元素上。
 * 系统作用：作为前端应用的入口点，该文件初始化了整个前端应用的运行环境，加载了所有必要的依赖和配置。它将App.vue作为根组件，通过Vue Router管理页面路由，使用Element Plus提供UI组件支持，应用全局样式，最终构建出一个完整的单页应用。所有前端功能都是从这个文件开始启动和运行的。
 */
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/styles/global.css'

const app = createApp(App)
app.use(ElementPlus) // 注册Element Plus组件库
app.use(router) // 注册Vue Router路由
app.mount('#app') // 将应用挂载到DOM元素上
