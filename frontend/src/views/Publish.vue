<template>
  <div>
    <h3>发布代取订单</h3>
    <el-form :model="form" label-width="90px" style="max-width:500px">
      <el-form-item label="取件码"><el-input v-model="form.pickupCode" /></el-form-item>
      <el-form-item label="取件点"><el-input v-model="form.pickupAddress" /></el-form-item>
      <el-form-item label="送达楼栋"><el-input v-model="form.deliveryBuilding" /></el-form-item>
      <el-form-item label="送达地址"><el-input v-model="form.deliveryAddress" /></el-form-item>
      <el-form-item label="赏金"><el-input v-model.number="form.reward" type="number" /></el-form-item>
      <el-button type="primary" @click="submit">发布</el-button>
    </el-form>

    <h3 style="margin-top:30px">我发布的订单</h3>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="pickupCode" label="取件码" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button v-if="row.status==='待接单'" size="small" @click="cancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'

const form = reactive({ pickupCode:'', pickupAddress:'', deliveryBuilding:'', deliveryAddress:'', reward:5 })
const list = ref([])

const load = async () => { list.value = await request.get('/orders/my-published') }
const submit = async () => {
  await request.post('/orders', form)
  ElMessage.success('发布成功')
  load()
}
const cancel = async (id) => {
  await request.put(`/orders/${id}/cancel`)
  ElMessage.success('已取消')
  load()
}
onMounted(load)
</script>