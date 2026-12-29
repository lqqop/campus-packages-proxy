<template>
  <div class="page-card">
    <h3 class="page-title">{{ isAdmin ? '平台所有订单' : '我的订单' }}</h3>
    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable style="width:120px">
          <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
        </el-select>
      </el-form-item>
      <el-form-item label="楼栋">
        <el-input v-model="query.building" clearable>
          <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
        </el-input>
      </el-form-item>
      <el-button type="primary" @click="load">
        <el-icon style="margin-right:4px"><Search /></el-icon>查询
      </el-button>
    </el-form>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" width="160" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" :formatter="(row, col, v) => $fmtMoney(v)" />
      <el-table-column prop="status" label="状态" />
    </el-table>
    <PaginationBar :total="total" :page="page" :size="10" @change="onPage" />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted, getCurrentInstance } from 'vue'
import request from '../api/request'
import PaginationBar from '../components/PaginationBar.vue'

const { $ORDER_STATUS: S } = getCurrentInstance().proxy
const statuses = [S.PENDING, S.ACCEPTED, S.PICKED, S.DELIVERED, S.FINISHED, S.CANCELLED]
const query = reactive({ status:'', building:'' })
const rows = ref([])
const total = ref(0)
const page = ref(0)
const isAdmin = ref(false)

const load = async () => {
  const data = await request.get('/orders/search', {
    params: { status: query.status || undefined, building: query.building || undefined, page: page.value, size: 10 }
  })
  rows.value = data.content || []
  total.value = data.totalElements || 0
}
const onPage = (p) => { page.value = p; load() }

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
