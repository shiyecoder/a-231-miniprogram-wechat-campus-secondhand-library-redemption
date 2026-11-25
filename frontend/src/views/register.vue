<template>
  <div class="register-container">
    <div class="bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>
    <div class="register-card">
      <div class="card-header">
        <div class="logo-icon">
          <el-icon :size="36" color="#1677ff"><Reading /></el-icon>
        </div>
        <h2 class="title">创建账号</h2>
        <p class="subtitle">加入校园图书漂流平台</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleRegister">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号（选填）" prefix-icon="Phone" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister" class="register-btn">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="register-footer">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = ref({ username: '', password: '', confirmPassword: '', nickname: '', phone: '' })
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (r, v, cb) => v !== form.value.password ? cb(new Error('两次密码不一致')) : cb(), trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await register(form.value)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.msg || '注册失败')
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f5ff;
  position: relative;
  overflow: hidden;
}
.bg-shapes {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.5;
}
.shape-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, #bae0ff 0%, transparent 70%);
  top: -200px;
  right: -100px;
}
.shape-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, #d6e4ff 0%, transparent 70%);
  bottom: -150px;
  left: -100px;
}
.shape-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, #e6f4ff 0%, transparent 70%);
  top: 50%;
  left: 10%;
}
.shape-4 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, #bae0ff 0%, transparent 70%);
  top: 20%;
  right: 15%;
}
.register-card {
  position: relative;
  z-index: 1;
  width: 420px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  border-radius: 20px;
  padding: 40px 40px 30px;
  box-shadow: 0 8px 32px rgba(22, 119, 255, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.6);
}
.card-header {
  text-align: center;
  margin-bottom: 28px;
}
.logo-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #e6f4ff 0%, #bae0ff 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.title {
  font-size: 22px;
  font-weight: 700;
  color: #141414;
  margin: 0 0 6px;
  letter-spacing: 1px;
}
.subtitle {
  font-size: 14px;
  color: #8c8c8c;
  margin: 0;
}
.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, #1677ff 0%, #4096ff 100%);
  border: none;
  font-weight: 500;
  letter-spacing: 4px;
}
.register-btn:hover {
  background: linear-gradient(135deg, #4096ff 0%, #1677ff 100%);
}
.register-footer {
  text-align: center;
  color: #8c8c8c;
  font-size: 14px;
  margin-top: 4px;
}
.register-footer a {
  color: #1677ff;
  text-decoration: none;
  font-weight: 500;
}
.register-footer a:hover {
  text-decoration: underline;
}
:deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e0e0e0 inset;
  transition: box-shadow 0.3s;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #91caff inset;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #1677ff inset;
}
</style>
