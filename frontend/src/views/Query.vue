<template>
  <div>
    <h3>订单查询（按状态/楼栋分页）</h3>
    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="query.status" clearable style="width:120px">
          <el-option v-for="s in statuses" :key="s" :label="s" :value="s" />
        </el-select>
      </el-form-item>
      <el-form-item label="楼栋"><el-input v-model="query.building" clearable /></el-form-item>
      <el-button type="primary" @click="load">查询</el-button>
    </el-form>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" />
      <el-table-column prop="status" label="状态" />
    </el-table>
    <el-pagination layout="prev, pager, next" :total="total"
                   :page-size="10" @current-change="onPage" />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import request from '../api/request'

const statuses = ['待接单','已接单','已取件','已送达','已完成','已取消']
const query = reactive({ status:'', building:'' })
const rows = ref([])
const total = ref(0)
const page = ref(0)

const load = async () => {
  const data = await request.get('/orders/search', {
    params: { status: query.status || undefined, building: query.building || undefined, page: page.value, size: 10 }
  })
  rows.value = data.content || []
  total.value = data.totalElements || 0
}
const onPage = (p) => { page.value = p - 1; load() }
onMounted(load)
</script>