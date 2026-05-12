<template>
  <div class="login-page">
    <div class="login-left">
      <div class="login-left-content">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="white"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>
        </div>
        <h1>管理员后台</h1>
        <p>使用管理员账号登录，全面掌握企业考勤动态</p>
        <ul class="features">
          <li><el-icon><Grid /></el-icon> 全员考勤数据查看</li>
          <li><el-icon><DocumentChecked /></el-icon> 请假申请审批</li>
          <li><el-icon><ChatDotRound /></el-icon> 群发与单独消息通知</li>
          <li><el-icon><DataAnalysis /></el-icon> 多维度数据统计</li>
        </ul>
      </div>
    </div>

    <div class="login-right">
      <div class="login-form-wrap">
        <div class="back-link" @click="$router.push('/')">
          <el-icon><ArrowLeft /></el-icon> 返回选择
        </div>

        <div class="form-header">
          <div class="avatar-icon"><el-icon size="28"><Setting /></el-icon></div>
          <h2>管理员登录</h2>
          <p>请输入管理员账号和密码</p>
        </div>

        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @keyup.enter="handleLogin">
          <el-form-item label="管理员账号" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入账号"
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
          <el-button
            type="primary"
            size="large"
            class="submit-btn admin-btn"
            :loading="loading"
            @click="handleLogin"
          >
            管理员登录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = ref({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await authApi.adminLogin({ username: form.value.username, password: form.value.password })
      // Expected: { token: string, user: { id, name, role: 'admin' } }
      auth.setAuth(res.token, res.user)
      ElMessage.success('登录成功')
      router.push('/admin/dashboard')
    } catch (err) {
      ElMessage.error(err?.message || '账号或密码错误')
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
  background: linear-gradient(160deg, #5b21b6 0%, #1e2a3b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: white;
}

.login-left-content { max-width: 380px; }

.brand-logo {
  width: 56px; height: 56px;
  background: rgba(255,255,255,0.2);
  border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 32px;
}
.brand-logo svg { width: 32px; height: 32px; }

.login-left h1 { font-size: 32px; font-weight: 700; margin-bottom: 12px; }
.login-left p { font-size: 15px; opacity: 0.75; margin-bottom: 36px; line-height: 1.6; }

.features { list-style: none; display: flex; flex-direction: column; gap: 14px; }
.features li { display: flex; align-items: center; gap: 12px; font-size: 15px; opacity: 0.85; }

.login-right {
  width: 480px; background: white;
  display: flex; align-items: center; justify-content: center;
  padding: 60px 48px;
}

.login-form-wrap { width: 100%; max-width: 360px; }

.back-link {
  display: flex; align-items: center; gap: 6px;
  font-size: 13px; color: #6b7280; cursor: pointer;
  margin-bottom: 32px; transition: color 0.15s;
}
.back-link:hover { color: #7c3aed; }

.form-header { margin-bottom: 32px; }

.avatar-icon {
  width: 56px; height: 56px; background: #f3e8ff;
  border-radius: 16px; display: flex; align-items: center; justify-content: center;
  color: #7c3aed; margin-bottom: 16px;
}

.form-header h2 { font-size: 24px; font-weight: 700; color: #1a1a2e; margin-bottom: 6px; }
.form-header p { font-size: 14px; color: #6b7280; }

.submit-btn {
  width: 100%; height: 46px; font-size: 16px;
  font-weight: 600; border-radius: 10px; margin-top: 8px;
}

.admin-btn { background: #7c3aed; border-color: #7c3aed; }
.admin-btn:hover { background: #6d28d9; border-color: #6d28d9; }

@media (max-width: 768px) {
  .login-left { display: none; }
  .login-right { width: 100%; padding: 40px 24px; }
}
</style>
