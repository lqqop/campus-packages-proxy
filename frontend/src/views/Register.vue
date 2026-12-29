<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-logo">
        <img :src="brandPoster" alt="校园快递代取" class="brand-img" />
      </div>
      <h2 class="auth-title">创建账号</h2>
      <p class="auth-subtitle">注册校园快递代取账号</p>
      <el-form :model="form" label-width="70px" size="large">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="选填">
            <template #prefix><el-icon><Star /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="11位手机号" maxlength="11" @input="form.phone = form.phone.replace(/\D/g, '')">
            <template #prefix><el-icon><Phone /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" @click="register" style="width:100%">
          <el-icon style="margin-right:4px"><Plus /></el-icon>注册
        </el-button>
      </el-form>
      <p class="auth-footer">
        已有账号？<router-link to="/login">去登录</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'
import { ElMessage } from 'element-plus'
import { brandPoster } from '../assets/images'

const router = useRouter()
const form = reactive({ username: '', nickname: '', phone: '', password: '', confirmPassword: '' })

const register = async () => {
  if (!form.username) return ElMessage.warning('请输入用户名')
  if (!form.phone) return ElMessage.warning('请输入手机号')
  if (!/^1\d{10}$/.test(form.phone)) return ElMessage.warning('手机号需为11位数字且以1开头')
  if (!form.password) return ElMessage.warning('请输入密码')
  if (form.password !== form.confirmPassword) return ElMessage.warning('两次密码不一致')
  await request.post('/auth/register', {
    username: form.username,
    nickname: form.nickname,
    phone: form.phone,
    password: form.password
  })
  ElMessage.success('注册成功，请登录')
  router.push('/login')
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
.auth-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px 36px;
  width: 420px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
}
.auth-logo {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}
.brand-img {
  width: 88px;
  height: 88px;
  object-fit: contain;
}
.auth-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  text-align: center;
  color: var(--c-text);
}
.auth-subtitle {
  margin: 8px 0 28px;
  text-align: center;
  color: var(--c-text-muted);
  font-size: 14px;
}
.auth-footer {
  margin: 20px 0 0;
  text-align: center;
  color: var(--c-text-secondary);
  font-size: 14px;
}
</style>
