<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-logo">
        <img :src="brandPoster" alt="校园快递代取" class="brand-img" />
      </div>
      <h2 class="auth-title">校园快递代取</h2>
      <p class="auth-subtitle">登录你的账号</p>
      <el-form :model="form" label-width="70px" size="large">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" @click="login" style="width:100%">
          <el-icon style="margin-right:4px"><Right /></el-icon>登录
        </el-button>
      </el-form>
      <p class="auth-footer">
        没有账号？<router-link to="/register">去注册</router-link>
      </p>
      <p class="auth-tip">测试账号：admin/123456（管理员），li/123456，zhang/123456</p>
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
const form = reactive({ username: 'li', password: '123456' })

const login = async () => {
  const data = await request.post('/auth/login', form)
  localStorage.setItem('user', JSON.stringify(data))
  ElMessage.success('登录成功')
  router.push('/publish')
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
  width: 400px;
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
.auth-tip {
  margin: 16px 0 0;
  text-align: center;
  color: var(--c-text-muted);
  font-size: 12px;
}
</style>
