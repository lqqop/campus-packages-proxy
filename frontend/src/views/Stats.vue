<template>
  <div>
    <h3>个人统计</h3>
    <el-card style="width:360px">
      <p>完成单数：{{ stats.finishedCount }}</p>
      <p>累计收入：{{ stats.totalIncome }}</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const stats = ref({})
onMounted(async () => {
  const user = JSON.parse(localStorage.getItem('user'))
  stats.value = await request.get(`/stats/user/${user.id}`)
})
</script>