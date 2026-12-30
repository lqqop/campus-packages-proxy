<!--
- 韩佳兵
- 待接单列表
- @version 1.2
-->
<template>
  <div class="page-card">
    <h3 class="page-title">待接单列表</h3>
    <el-form inline style="margin-bottom:12px">
      <el-form-item label="楼栋">
        <el-input v-model="building" placeholder="按楼栋筛选" clearable style="width:160px" @keyup.enter="load">
          <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
        </el-input>
      </el-form-item>
      <el-button type="primary" @click="resetAndLoad">
        <el-icon style="margin-right:4px"><Search /></el-icon>查询
      </el-button>
    </el-form>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" width="160" />
      <el-table-column prop="pickupCode" label="取件码" />
      <el-table-column prop="pickupAddress" label="取件点" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="送达地址" />
      <el-table-column prop="reward" label="赏金" :formatter="(row, col, v) => $fmtMoney(v)" />
      <el-table-column label="发布人" width="160">
        <template #default="{ row }">
          <span>{{ row.publisherName }}<br/><span style="color:#888">{{ row.publisherPhone || '未留电话' }}</span></span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="grab(row.id)">
            <el-icon style="margin-right:2px"><Van /></el-icon>接单
          </el-button>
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
const building = ref('')
const page = ref(0)
const size = 10
const total = ref(0)

const load = async () => {
  const pageData = await request.get('/orders/pending', {
    params: { page: page.value, size: size, building: building.value || undefined }
  })
  rows.value = pageData.content || []
  total.value = pageData.totalElements || 0
}
const resetAndLoad = () => { page.value = 0; load() }
const onPage = (p) => { page.value = p; load() }

const grab = async (id) => {
  await request.put(`/orders/${id}/grab`)
  ElMessage.success('接单成功')
  load()
}
let pollTimer = null
onMounted(() => {
  load()
  pollTimer = setInterval(load, 8000)
})
onUnmounted(() => clearInterval(pollTimer))
</script>
