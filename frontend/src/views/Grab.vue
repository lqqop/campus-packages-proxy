<!--
- 韩佳兵
- 待接单列表
- @version 1.0
-->
<template>
  <div>
    <h3>待接单列表</h3>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="pickupCode" label="取件码" />
      <el-table-column prop="pickupAddress" label="取件点" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="送达地址" />
      <el-table-column prop="reward" label="赏金" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="grab(row.id)">接单</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const rows = ref([])
const load = async () => {
  const pageData = await request.get('/orders/pending', { params: { page: 0, size: 20 } })
  rows.value = pageData.content || []
}
const grab = async (id) => {
  await request.put(`/orders/${id}/grab`)
  ElMessage.success('接单成功')
  load()
}
onMounted(load)
</script>