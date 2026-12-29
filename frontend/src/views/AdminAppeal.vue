<template>
  <div class="page-card">
    <h3 class="page-title">{{ isAdmin ? '申诉审核（管理员）' : '我的申诉记录' }}</h3>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderId" label="订单ID" />
      <el-table-column prop="appealType" label="类型" />
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="handleRemark" label="处理备注" />
      <el-table-column v-if="isAdmin" label="操作" width="220">
        <template #default="{ row }">
          <template v-if="row.status==='待审核'">
            <el-button size="small" type="success" @click="handle(row.id,'approve')">
              <el-icon style="margin-right:2px"><CircleCheck /></el-icon>通过
            </el-button>
            <el-button size="small" type="danger" @click="handle(row.id,'reject')">
              <el-icon style="margin-right:2px"><CircleClose /></el-icon>驳回
            </el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <PaginationBar :total="total" :page="page" :size="size" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'
import PaginationBar from '../components/PaginationBar.vue'

const rows = ref([])
const total = ref(0)
const size = 10
const page = ref(0)
const isAdmin = ref(false)

const load = async () => {
  const data = await request.get('/appeals', { params: { page: page.value, size } })
  rows.value = data.content || []
  total.value = data.totalElements || 0
}
const onPage = (p) => { page.value = p; load() }

const handle = async (id, type) => {
  await request.put(`/appeals/${id}/${type}`, null, { params: { remark: '管理员处理' } })
  ElMessage.success('已处理')
  load()
}

let pollTimer = null
onMounted(async () => {
  try {
    const raw = localStorage.getItem('user')
    if (raw) {
      const user = JSON.parse(raw)
      isAdmin.value = user.role === 'ADMIN'
    }
  } catch (e) {
    // ignore
  }
  await load()
  pollTimer = setInterval(load, 8000)
})
onUnmounted(() => clearInterval(pollTimer))
</script>
