<template>
  <div style="width:360px;margin:100px auto">
    <h2>校园快递代取登录</h2>
    <el-form :model="form" label-width="70px">
      <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
      <el-form-item label="密码"><el-input v-model="form.password" type="password" /></el-form-item>
      <el-button type="primary" @click="login">登录</el-button>
    </el-form>
    <p>测试账号：admin/123456（管理员），li/123456，zhang/123456</p>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = reactive({ username: 'li', password: '123456' })

const login = async () => {
  const data = await request.post('/auth/login', form)
  localStorage.setItem('user', JSON.stringify(data))
  ElMessage.success('登录成功')
  router.push('/publish')
}
</script>