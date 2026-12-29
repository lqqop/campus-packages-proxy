<template>
  <div>
    <h3>我接的单 / 状态流转</h3>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button v-if="row.status==='已接单'" size="small" @click="action(row.id,'pickup')">已取件</el-button>
          <el-button v-if="row.status==='已取件'" size="small" @click="action(row.id,'deliver')">已送达</el-button>
          <el-button v-if="row.status==='已送达'" size="small" type="success" @click="action(row.id,'finish')">确认完成</el-button>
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
const load = async () => { rows.value = await request.get('/orders/my-grabbed') }
const action = async (id, type) => {
  await request.put(`/orders/${id}/${type}`)
  ElMessage.success('操作成功')
  load()
}
onMounted(load)
</script>