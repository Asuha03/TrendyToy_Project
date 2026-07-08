<template>
  <div class="login-wrapper">
    <div class="login-box">
      <div class="login-header">
        <h2>{{ isLoginMode ? '登录 TrendyToy' : '注册新账号' }}</h2>
        <p>{{ isLoginMode ? '开启你的跨境潮玩之旅' : '立刻加入，发现全球限量潮玩' }}</p>
      </div>
      
      <el-form :model="form" label-position="top">
        <el-form-item label="请选择您的身份">
          <el-radio-group v-model="form.role" style="width: 100%;">
            <el-radio-button label="USER" style="flex: 1; text-align: center;">🛍️ 买家</el-radio-button>
            <el-radio-button label="SELLER" style="flex: 1; text-align: center;">🏪 卖家</el-radio-button>
            <el-radio-button label="ADMIN" style="flex: 1; text-align: center;">⚙️ 管理员</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="账号名称">
          <el-input v-model="form.username" placeholder="请输入账号 (如: User_1000)" size="large" clearable>
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="登录密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password @keyup.enter="handleSubmit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-button type="primary" size="large" class="submit-btn" @click="handleSubmit">
          {{ isLoginMode ? '立即登录' : '确认注册' }}
        </el-button>

        <div class="toggle-mode">
          <span v-if="isLoginMode">还没有账号？ <a @click="isLoginMode = false">立即注册</a></span>
          <span v-else>已有账号？ <a @click="isLoginMode = true">直接登录</a></span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const isLoginMode = ref(true) // 🌟 控制当前是登录还是注册

const form = ref({
  username: '',
  password: '',
  role: 'USER'
})

const handleSubmit = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入账号和密码！')
    return
  }
  
  try {
    // 🌟 根据模式不同，调用不同的接口
    const url = isLoginMode.value 
      ? 'http://localhost:8080/api/user/login' 
      : 'http://localhost:8080/api/user/register'
      
    const res = await axios.post(url, form.value)
    
    if (typeof res.data === 'string' && res.data.includes('失败')) {
      ElMessage.error(res.data)
    } else {
      if (isLoginMode.value) {
        // 登录成功逻辑
        ElMessage.success('欢迎回来！')
        localStorage.setItem('currentUser', JSON.stringify(res.data))
        setTimeout(() => {
          if (res.data.role === 'ADMIN') router.push('/admin')
          else router.push('/')
        }, 600)
      } else {
        // 注册成功逻辑，自动切回登录页面
        ElMessage.success(res.data)
        isLoginMode.value = true 
        form.value.password = '' // 清空密码让用户重新输入以策安全
      }
    }
  } catch (error) {
    ElMessage.error('网络请求失败，请检查后端服务！')
  }
}
</script>

<style scoped>
/* 样式基本保持不变，新增了底部切换链接的样式 */
.login-wrapper { height: 100vh; display: flex; justify-content: center; align-items: center; background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 99%, #fecfef 100%); }
.login-box { width: 400px; background: white; padding: 40px; border-radius: 16px; box-shadow: 0 10px 30px rgba(0,0,0,0.1); }
.login-header { text-align: center; margin-bottom: 30px; }
.login-header h2 { margin: 0; font-size: 26px; color: #ff5000; font-weight: 900; }
.login-header p { color: #888; font-size: 14px; margin-top: 8px; }
.submit-btn { width: 100%; margin-top: 10px; font-size: 16px; font-weight: bold; border-radius: 8px; background: linear-gradient(to right, #ff5000, #ff8c00); border: none; }
.submit-btn:hover { opacity: 0.9; }
:deep(.el-radio-button__inner) { width: 100%; }

/* 🌟 新增样式 */
.toggle-mode { text-align: center; margin-top: 20px; font-size: 14px; color: #666; }
.toggle-mode a { color: #ff5000; font-weight: bold; cursor: pointer; text-decoration: underline; }
.toggle-mode a:hover { opacity: 0.8; }
</style>