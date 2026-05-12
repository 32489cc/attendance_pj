<template>
  <div class="login-page">
    <div class="login-left">
      <div class="login-left-content">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="white"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
        </div>
        <h1>欢迎回来</h1>
        <p>使用您的员工账号登录，开始今天的工作</p>
        <ul class="features">
          <li><el-icon><Clock /></el-icon> 一键上下班打卡</li>
          <li><el-icon><Calendar /></el-icon> 查看月度考勤记录</li>
          <li><el-icon><Document /></el-icon> 在线申请请假</li>
          <li><el-icon><Message /></el-icon> 接收管理通知</li>
        </ul>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form-wrap">
        <div class="back-link" @click="$router.push('/')">
          <el-icon><ArrowLeft /></el-icon> 返回选择
        </div>

        <div class="form-header">
          <div class="avatar-icon"><el-icon size="28"><User /></el-icon></div>
          <h2>员工登录</h2>
          <p>请输入您的工号和密码</p>
        </div>

        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @keyup.enter="handleLogin">
          <el-form-item label="工号 / 用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入工号或用户名"
              size="large"
              prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住账号</el-checkbox>
          </div>
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const rememberMe = ref(true)

const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  const saved = localStorage.getItem('employee_username')
  if (saved) form.value.username = saved
})

async function handleLogin() {
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await authApi.employeeLogin({ username: form.value.username, password: form.value.password })
      // Expected response: { token: string, user: { id, name, department, position, role: 'employee' } }
      auth.setAuth(res.token, res.user)
      if (rememberMe.value) localStorage.setItem('employee_username', form.value.username)
      ElMessage.success(`欢迎回来，${res.user.name}！`)
      router.push('/employee/dashboard')
    } catch (err) {
      ElMessage.error(err?.message || '用户名或密码错误')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: linear-gradient(160deg, #1a56db 0%, #1e2a3b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: white;
}

.login-left-content {
  max-width: 380px;
}

.brand-logo {
  width: 56px;
  height: 56px;
  background: rgba(255,255,255,0.2);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32px;
}

.brand-logo svg { width: 32px; height: 32px; }

.login-left h1 {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 12px;
}

.login-left p {
  font-size: 15px;
  opacity: 0.75;
  margin-bottom: 36px;
  line-height: 1.6;
}

.features {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.features li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  opacity: 0.85;
}

.login-right {
  width: 480px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 48px;
}

.login-form-wrap {
  width: 100%;
  max-width: 360px;
}

.back-link {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
  cursor: pointer;
  margin-bottom: 32px;
  transition: color 0.15s;
}

.back-link:hover { color: #1a56db; }

.form-header {
  margin-bottom: 32px;
}

.avatar-icon {
  width: 56px;
  height: 56px;
  background: #eff6ff;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1a56db;
  margin-bottom: 16px;
}

.form-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 6px;
}

.form-header p {
  font-size: 14px;
  color: #6b7280;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 10px;
}

@media (max-width: 768px) {
  .login-left { display: none; }
  .login-right { width: 100%; padding: 40px 24px; }
}
</style>
