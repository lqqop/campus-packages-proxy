<template>
  <div>
    <h3>我的钱包</h3>
    <el-card style="width:320px;margin-bottom:16px">
      <p>当前余额：<b>{{ balance }}</b></p>
    </el-card>
    <h4>流水明细</h4>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单ID" />
      <el-table-column prop="direction" label="方向" />
      <el-table-column prop="amount" label="金额" />
      <el-table-column prop="balanceAfter" label="入账后余额" />
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const balance = ref(0)
const rows = ref([])
onMounted(async () => {
  balance.value = await request.get('/wallet/balance')
  const data = await request.get('/wallet/logs', { params: { page:0, size:20 } })
  rows.value = data.content || []
})
</script>