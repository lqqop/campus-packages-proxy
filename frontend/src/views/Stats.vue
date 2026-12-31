<template>
  <div class="page-card stats-page">
    <h3 class="page-title">个人统计</h3>
    <div class="stats-illustration">
      <img :src="statistics" alt="统计报表" />
    </div>
    <div class="stat-row">
      <div class="stat-card">
        <div class="stat-icon blue">
          <el-icon><Finished /></el-icon>
        </div>
        <div class="stat-body">
          <p class="stat-label">完成单数</p>
          <p class="stat-value">{{ stats.finishedCount ?? 0 }}<span class="stat-unit">单</span></p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-body">
          <p class="stat-label">累计收入</p>
          <p class="stat-value">¥{{ $fmtMoney(stats.totalIncome) }}<span class="stat-unit">元</span></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '../api/request'
import { statistics } from '../assets/images'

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
.stats-page {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - 104px);
}
.stats-illustration {
  margin-bottom: 24px;
  border-radius: var(--radius);
  overflow: hidden;
  border: 1px solid var(--c-border);
}
.stats-illustration img {
  display: block;
  width: 100%;
  height: 220px;
  object-fit: cover;
}
.stat-row {
  flex: 1 1 auto;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  align-content: center;
}
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border: 1px solid var(--c-border);
  border-radius: var(--radius);
  padding: 20px 24px;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.stat-card:hover {
  border-color: var(--c-primary);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.08);
}
.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
  flex-shrink: 0;
}
.stat-icon.blue {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}
.stat-icon.green {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}
.stat-body {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.stat-label {
  margin: 0;
  font-size: 13px;
  color: var(--c-text-muted);
}
.stat-value {
  margin: 0;
  font-size: 26px;
  font-weight: 600;
  color: var(--c-text);
  line-height: 1.2;
  font-family: ui-monospace, Consolas, monospace;
}
.stat-unit {
  font-size: 13px;
  font-weight: 400;
  color: var(--c-text-muted);
  margin-left: 4px;
  font-family: -apple-system, sans-serif;
}
@media (max-width: 768px) {
  .stat-row {
    grid-template-columns: 1fr;
  }
}
</style>
