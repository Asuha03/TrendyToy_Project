import axios from 'axios'
import { ElMessage } from 'element-plus'

// 1. 创建全局唯一的 Axios 实例
const service = axios.create({
  // 🌟 得益于 vite.config.js 的代理配置，开发环境直接写 / 即可，自动享受跨域代理
  baseURL: '', 
  timeout: 10000 // 请求超时时间设定为 10 秒
})

// 2. 请求拦截器 (可以在此统一挂载 Token 等认证信息)
service.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 3. 响应拦截器 (统一错误处理，消灭页面的冗余报错代码)
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果后端直接返回了字符串类型的错误提示（比如我们在 Service 里 return 的 "登录失败：..."）
    if (typeof res === 'string' && (res.includes('失败') || res.includes('错误') || res.includes('不存在'))) {
      ElMessage.error(res)
      return Promise.reject(new Error(res))
    }
    return res
  },
  error => {
    // 统一拦截网络异常、服务崩盘（500）等系统级错误
    ElMessage.error(error.message || '系统繁忙，请稍后再试')
    return Promise.reject(error)
  }
)

export default service