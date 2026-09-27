import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { useUserStore } from './stores/user'
import './styles/index.scss'

const app = createApp(App)

app.use(createPinia())
app.use(router)
// 控件整体偏大，字体也偏大，看着不费眼
app.use(ElementPlus, { size: 'large', locale: zhCn })

// 启动时恢复本地登录态，已过期就自动清掉
useUserStore().initSession()

app.mount('#app')
