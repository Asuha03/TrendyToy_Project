<template>
  <div class="login-wrapper">
    <!-- 梦幻流动背景光晕 -->
    <div class="orb-galaxy">
      <div class="orb-neon pink-orb"></div>
      <div class="orb-neon purple-orb"></div>
    </div>

    <div class="login-glass-box">
      <div class="login-header">
        <div class="logo-text" @click="router.push('/')">TrendyToy</div>
        <h2>{{ isLoginMode ? '欢迎登入幻境' : '创建时空跃迁凭证' }}</h2>
        <p>{{ isLoginMode ? '验证身份信息以继续探索' : '注册并解锁全球限量潮玩数据' }}</p>
      </div>
      
      <el-form :model="form" label-position="top" class="trendy-form">
        <el-form-item label="请确认您的探索序列 (身份)">
          <el-radio-group v-model="form.role" class="trendy-radio-group">
            <el-radio-button label="USER">🛍️ 漫游者</el-radio-button>
            <el-radio-button label="SELLER">🏪 补给商</el-radio-button>
            <el-radio-button label="ADMIN">⚙️ 造梦师</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="访问标识 (账号)">
          <el-input v-model="form.username" placeholder="请输入标识ID (如: User_1000)" size="large" clearable class="glass-input">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="加密密钥 (密码)">
          <el-input v-model="form.password" type="password" placeholder="请输入核心密钥" size="large" show-password @keyup.enter="handleSubmit" class="glass-input">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-button size="large" class="submit-btn" @click="handleSubmit">
          {{ isLoginMode ? '启动折跃 (登录)' : '生成凭证 (注册)' }}
        </el-button>

        <div class="toggle-mode">
          <span v-if="isLoginMode">尚未记录波长？ <a @click="isLoginMode = false">立即注册</a></span>
          <span v-else>已存在波段？ <a @click="isLoginMode = true">直接登入</a></span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const isLoginMode = ref(true)
const form = ref({ username: '', password: '', role: 'USER' })

/**
 * 调度登录或注册请求
 */
const handleSubmit = async () => {
  if (!form.value.username || !form.value.password) { 
    ElMessage.warning('标识与密钥不可为空')
    return 
  }
  try {
    const res = isLoginMode.value 
      ? await userLogin(form.value) 
      : await userRegister(form.value)

    if (typeof res === 'string' && res.includes('失败')) { 
      ElMessage.error(res) 
    } else {
      if (isLoginMode.value) {
        ElMessage.success('登录成功')
        localStorage.setItem('currentUser', JSON.stringify(res))
        setTimeout(() => { 
          if (res.role === 'ADMIN') {
            router.push('/admin')
          } else {
            router.push('/')
          }
        }, 600)
      } else {
        ElMessage.success(res)
        isLoginMode.value = true
        form.value.password = '' 
      }
    }
  } catch (error) { 
    console.error(error)
  }
}
</script>

<style scoped>
.login-wrapper { 
  height: 100vh; 
  display: flex; 
  justify-content: center; 
  align-items: center; 
  background: #0b0720; 
  position: relative; 
  overflow: hidden; 
}

.orb-galaxy {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  z-index: 1;
  overflow: hidden;
}

.orb-neon {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.35;
  animation: floatOrb 12s infinite alternate ease-in-out;
}

.pink-orb {
  width: 350px;
  height: 350px;
  background: #f72585;
  top: 15%;
  left: 20%;
}

.purple-orb {
  width: 400px;
  height: 400px;
  background: #7b2cbf;
  bottom: 15%;
  right: 20%;
  animation-delay: -6s;
}

@keyframes floatOrb {
  0% {
    transform: translate(0, 0) scale(1);
  }
  100% {
    transform: translate(50px, 40px) scale(1.15);
  }
}

.login-glass-box { 
  width: 420px; 
  background: rgba(255, 255, 255, 0.04); 
  backdrop-filter: blur(30px); 
  -webkit-backdrop-filter: blur(30px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  padding: 45px 40px; 
  border-radius: 24px; 
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.4); 
  z-index: 10; 
  box-sizing: border-box;
}

.login-header { 
  text-align: center; 
  margin-bottom: 35px; 
}

.logo-text { 
  font-size: 32px; 
  font-weight: 900; 
  background: linear-gradient(135deg, #7b2cbf, #f72585, #ff9e00); 
  -webkit-background-clip: text; 
  -webkit-text-fill-color: transparent; 
  letter-spacing: 1px; 
  margin-bottom: 10px;
  cursor: pointer;
}

.login-header h2 { 
  margin: 0; 
  font-size: 21px; 
  color: #fff; 
  font-weight: 800; 
  letter-spacing: 0.5px;
}

.login-header p { 
  color: rgba(255, 255, 255, 0.5); 
  font-size: 13px; 
  margin-top: 8px; 
  font-weight: 500;
}

.trendy-form :deep(.el-form-item__label) { 
  color: rgba(255, 255, 255, 0.7) !important; 
  font-weight: 600; 
  font-size: 13px; 
  padding-bottom: 6px;
}

.trendy-radio-group { 
  width: 100%; 
  display: flex; 
  border-radius: 12px; 
  overflow: hidden; 
  border: 1px solid rgba(255, 255, 255, 0.08); 
}

:deep(.el-radio-button) { 
  flex: 1; 
}

:deep(.el-radio-button__inner) { 
  width: 100%; 
  background: rgba(255, 255, 255, 0.03); 
  color: rgba(255, 255, 255, 0.8); 
  border: none; 
  padding: 12px 0; 
  font-weight: 800;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) { 
  background: linear-gradient(135deg, #7b2cbf, #f72585); 
  box-shadow: none;
  color: #fff;
}

/* 🌟 核心修复：彻底将内部容器和真实 input 的背景设为完全透明 */
.glass-input :deep(.el-input__wrapper) { 
  background: rgba(255, 255, 255, 0.06) !important; 
  box-shadow: none !important; 
  border: 1px solid rgba(255, 255, 255, 0.08) !important; 
  border-radius: 12px; 
  transition: 0.3s;
}

.glass-input :deep(.el-input__wrapper.is-focus) { 
  border-color: #f72585 !important; 
  background: rgba(255, 255, 255, 0.1) !important;
}

.glass-input :deep(.el-input__inner) { 
  background: transparent !important;
  color: #fff !important; 
  font-weight: 600;
}

.glass-input :deep(.el-icon) { 
  color: rgba(255, 255, 255, 0.4);
}

/* 🌟 核心修复：拦截并消灭 Chrome 等浏览器自动填充带来的恶心白框/蓝底 */
.glass-input :deep(.el-input__inner:-webkit-autofill),
.glass-input :deep(.el-input__inner:-webkit-autofill:hover),
.glass-input :deep(.el-input__inner:-webkit-autofill:focus),
.glass-input :deep(.el-input__inner:-webkit-autofill:active) {
  -webkit-text-fill-color: #fff !important;
  transition: background-color 50000s ease-in-out 0s !important; /* 延迟背景色填充时间，等同于禁用背景色 */
}

.submit-btn { 
  width: 100%; 
  margin-top: 15px; 
  font-size: 16px; 
  font-weight: 900; 
  height: 50px; 
  border-radius: 12px; 
  background: linear-gradient(135deg, #7b2cbf, #f72585); 
  border: none; 
  color: #fff; 
  letter-spacing: 1px; 
  transition: 0.3s;
}

.submit-btn:hover { 
  box-shadow: 0 8px 25px rgba(247, 37, 133, 0.4); 
  transform: translateY(-2px);
}

.toggle-mode { 
  text-align: center; 
  margin-top: 25px; 
  font-size: 13px; 
  color: rgba(255, 255, 255, 0.5); 
}

.toggle-mode a { 
  color: #f72585; 
  font-weight: 800; 
  cursor: pointer; 
  text-decoration: none; 
  margin-left: 5px; 
  transition: 0.3s;
}

.toggle-mode a:hover { 
  color: #fff; 
  text-shadow: 0 0 10px #f72585;
}
</style>