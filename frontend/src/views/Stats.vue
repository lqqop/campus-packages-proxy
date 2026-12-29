<template>
  <div class="page-card">
    <h3 class="page-title">个人统计</h3>
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-icon blue">
          <el-icon><Finished /></el-icon>
        </div>
        <div class="stat-body">
          <p class="stat-label">完成单数</p>
          <p class="stat-value">{{ stats.finishedCount }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-body">
          <p class="stat-label">累计收入</p>
          <p class="stat-value">¥ {{ $fmtMoney(stats.totalIncome) }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '../api/request'

const stats = ref({})
const load = async () => {
  const user = JSON.parse(localStorage.getItem('user'))
  stats.value = await request.get(`/stats/user/${user.id}`)
}
let pollTimer = null
onMounted(() => {
  load()
  pollTimer = setInterval(load, 8000)
})
onUnmounted(() => clearInterval(pollTimer))
</script>

<style scoped>
.stat-row {
  display: flex;
  gap: 16px;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  background: #fff;
  border: 1px solid var(--c-border);
  border-radius: var(--radius);
  padding: 18px 22px;
  min-width: 240px;
}
.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
}
.stat-icon.blue { background: linear-gradient(135deg, #409eff, #66b1ff); }
.stat-icon.green { background: linear-gradient(135deg, #67c23a, #85ce61); }
.stat-label {
  margin: 0;
  font-size: 13px;
  color: var(--c-text-muted);
}
.stat-value {
  margin: 4px 0 0;
  font-size: 22px;
  font-weight: 600;
  color: var(--c-text);
}
</style>
