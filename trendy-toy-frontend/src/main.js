import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router' // 新增引入 router

const app = createApp(App)

app.use(ElementPlus)
app.use(router) // 挂载 router
app.mount('#app')