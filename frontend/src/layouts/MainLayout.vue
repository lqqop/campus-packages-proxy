<template>
  <el-container>
    <el-header class="nav-bar">
      <div class="brand">
        <img :src="brandPoster" alt="logo" class="brand-logo" />
        <span>校园快递代取</span>
      </div>
      <nav class="nav-links">
        <router-link to="/publish">
          <el-icon><EditPen /></el-icon><span>发布</span>
        </router-link>
        <router-link to="/grab">
          <el-icon><Van /></el-icon><span>接单</span>
        </router-link>
        <router-link to="/flow">
          <el-icon><List /></el-icon><span>我的接单</span>
        </router-link>
        <router-link to="/query">
          <el-icon><Search /></el-icon><span>订单查询</span>
        </router-link>
        <router-link to="/stats">
          <el-icon><DataAnalysis /></el-icon><span>统计</span>
        </router-link>
        <router-link to="/wallet">
          <el-icon><Wallet /></el-icon><span>钱包</span>
        </router-link>
        <router-link v-if="isAdmin" to="/admin/appeal">
          <el-icon><Stamp /></el-icon><span>申诉审核</span>
        </router-link>
        <router-link v-else to="/admin/appeal">
          <el-icon><ChatDotRound /></el-icon><span>我的申诉</span>
        </router-link>
      </nav>
      <span style="flex:1"></span>
      <span v-if="nickname" class="user-welcome">
        <el-icon style="vertical-align:-2px;margin-right:2px"><User /></el-icon>{{ nickname }}
      </span>
      <el-button size="small" @click="openProfile">
        <el-icon style="margin-right:4px"><Edit /></el-icon>编辑资料
      </el-button>
      <el-button size="small" type="danger" plain @click="logout">
        <el-icon style="margin-right:4px"><SwitchButton /></el-icon>注销
      </el-button>
    </el-header>
    <el-main><router-view /></el-main>

    <el-dialog v-model="profileDialog" title="个人资料" width="420px">
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" maxlength="11" @input="profileForm.phone = profileForm.phone.replace(/\D/g, '')" />
        </el-form-item>
        <el-divider>修改密码</el-divider>
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileDialog = false">取消</el-button>
        <el-button @click="savePassword" :disabled="!hasPasswordChange">保存密码</el-button>
        <el-button type="primary" @click="saveProfile">保存资料</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api/request'
import { brandPoster } from '../assets/images'

const router = useRouter()
const nickname = ref('')
const isAdmin = ref(false)
const userId = ref(null)

const profileDialog = ref(false)
const profileForm = reactive({ nickname: '', phone: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const hasPasswordChange = computed(() =>
    passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword
)

onMounted(() => {
  try {
    const raw = localStorage.getItem('user')
    if (raw) {
      const user = JSON.parse(raw)
      nickname.value = user.nickname || user.username || ''
      isAdmin.value = user.role === 'ADMIN'
      userId.value = user.id
    }
  } catch (e) {
    localStorage.removeItem('user')
  }
})

const openProfile = () => {
  try {
    const raw = localStorage.getItem('user')
    if (raw) {
      const user = JSON.parse(raw)
      profileForm.nickname = user.nickname || ''
      profileForm.phone = user.phone || ''
    }
  } catch (e) {}
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  profileDialog.value = true
}

const saveProfile = async () => {
  if (!profileForm.phone) {
    return ElMessage.warning('手机号不能为空')
  }
  if (!/^1\d{10}$/.test(profileForm.phone)) {
    return ElMessage.warning('手机号需为11位数字且以1开头')
  }
  const updated = await request.put('/auth/profile', {
    nickname: profileForm.nickname,
    phone: profileForm.phone
  })
  // 同步刷新本地会话态
  localStorage.setItem('user', JSON.stringify(updated))
  nickname.value = updated.nickname || updated.username || nickname.value
  ElMessage.success('资料已更新')
  profileDialog.value = false
}

const savePassword = async () => {
  if (!passwordForm.oldPassword) return ElMessage.warning('请输入原密码')
  if (!passwordForm.newPassword) return ElMessage.warning('请输入新密码')
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    return ElMessage.warning('两次新密码不一致')
  }
  await request.put('/auth/password', {
    oldPassword: passwordForm.oldPassword,
    newPassword: passwordForm.newPassword
  })
  ElMessage.success('密码已修改，请重新登录')
  localStorage.removeItem('user')
  router.push('/login')
}

const logout = () => {
  localStorage.removeItem('user')
  ElMessage.success('已注销')
  router.push('/login')
}
</script>

<style scoped>
.nav-bar {
  display: flex;
  align-items: center;
  gap: 20px;
  background: #fff;
  border-bottom: 1px solid var(--c-border);
  padding: 0 24px;
  height: 56px;
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 0;
  z-index: 10;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--c-primary);
  white-space: nowrap;
}
.brand-logo {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  object-fit: cover;
}
.nav-links {
  display: flex;
  gap: 4px;
}
.nav-links a {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 6px;
  color: var(--c-text-secondary);
  font-size: 14px;
  transition: all 0.2s;
}
.nav-links a:hover {
  background: #ecf5ff;
  color: var(--c-primary);
}
.nav-links a.router-link-active {
  background: var(--c-primary);
  color: #fff;
}
.user-welcome {
  color: var(--c-text-muted);
  font-size: 13px;
  margin-right: 4px;
}
</style>
