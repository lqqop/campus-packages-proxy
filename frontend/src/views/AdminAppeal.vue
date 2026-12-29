<template>
  <div>
    <h3>申诉审核（管理员）</h3>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单ID" />
      <el-table-column prop="appealType" label="类型" />
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <template v-if="row.status==='待审核'">
            <el-button size="small" type="success" @click="handle(row.id,'approve')">通过</el-button>
            <el-button size="small" type="danger" @click="handle(row.id,'reject')">驳回</el-button>
          </template>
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
  const data = await request.get('/appeals', { params: { page:0, size:20 } })
  rows.value = data.content || []
}
const handle = async (id, type) => {
  await request.put(`/appeals/${id}/${type}`, null, { params: { remark: '管理员处理' } })
  ElMessage.success('已处理')
  load()
}
onMounted(load)
</script>