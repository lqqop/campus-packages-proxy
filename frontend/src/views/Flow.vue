<template>
  <div class="page-card">
    <h3 class="page-title">接单列表</h3>
    <el-table :data="rows" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" width="160" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" :formatter="(row, col, v) => $fmtMoney(v)" />
      <el-table-column label="发布人" width="160">
        <template #default="{ row }">
          <span>{{ row.publisherName }}<br/><span style="color:#888">{{ row.publisherPhone || '未留电话' }}</span></span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="pendingAppealMap[row.id]" type="warning">申诉中</el-tag>
          <span v-else>{{ row.status }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <!-- 申诉中：只给撤销申诉，禁止流转 -->
          <el-button v-if="pendingAppealMap[row.id]" size="small" type="danger" @click="cancelAppeal(pendingAppealMap[row.id])">
            <el-icon style="margin-right:2px"><CircleClose /></el-icon>撤销申诉
          </el-button>
          <template v-else>
            <el-button v-if="row.status===$ORDER_STATUS.ACCEPTED" size="small" @click="action(row.id,'pickup')">
              <el-icon style="margin-right:2px"><Box /></el-icon>已取件
            </el-button>
            <el-button v-if="row.status===$ORDER_STATUS.ACCEPTED" size="small" type="warning" @click="openAppeal(row)">
              <el-icon style="margin-right:2px"><ChatDotRound /></el-icon>申诉
            </el-button>
            <el-button v-if="row.status===$ORDER_STATUS.PICKED" size="small" @click="action(row.id,'deliver')">
              <el-icon style="margin-right:2px"><Van /></el-icon>已送达
            </el-button>
            <span v-if="row.status===$ORDER_STATUS.DELIVERED" style="color:#999">待发布者确认完成</span>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <PaginationBar :total="total" :page="page" :size="size" @change="onPage" />

    <el-dialog v-model="appealDialog" title="申诉取消订单" width="420px">
      <el-form :model="appealForm" label-width="80px">
        <el-form-item label="订单号">
          <el-input v-model="appealForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="appealForm.appealType" style="width:100%">
            <el-option label="接错单了" value="接错单了" />
            <el-option label="取件码失效" value="取件码失效" />
            <el-option label="联系不上发布者" value="联系不上发布者" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
        <el-form-item label="原因">
          <el-input v-model="appealForm.reason" type="textarea" :rows="3" placeholder="请填写申诉原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="appealDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAppeal">提交申诉</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted } from 'vue'
import request from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import PaginationBar from '../components/PaginationBar.vue'

const rows = ref([])
const total = ref(0)
const size = 10
const page = ref(0)
const appealDialog = ref(false)
const appealForm = reactive({ orderId: null, orderNo: '', appealType: '接错单了', reason: '' })
// orderId -> 待审核申诉对象
const pendingAppealMap = ref({})

const load = async () => {
  const data = await request.get('/orders/my-grabbed', { params: { page: page.value, size } })
  rows.value = data.content || []
  total.value = data.totalElements || 0
  const appeals = await request.get('/appeals', { params: { page: 0, size: 100 } })
  const map = {}
  ;(appeals.content || []).forEach(a => {
    if (a.status === '待审核') map[a.orderId] = a
  })
  pendingAppealMap.value = map
}
const onPage = (p) => { page.value = p; load() }
const action = async (id, type) => {
  await request.put(`/orders/${id}/${type}`)
  ElMessage.success('操作成功')
  load()
}
const openAppeal = (row) => {
  appealForm.orderId = row.id
  appealForm.orderNo = row.orderNo
  appealForm.appealType = '接错单了'
  appealForm.reason = ''
  appealDialog.value = true
}
const submitAppeal = async () => {
  if (!appealForm.reason) {
    return ElMessage.warning('请填写申诉原因')
  }
  await request.post('/appeals', appealForm)
  ElMessage.success('已提交，请等待管理员审核')
  appealDialog.value = false
  load()
}
const cancelAppeal = async (appeal) => {
  await ElMessageBox.confirm('确定撤销这条申诉吗？撤销后可继续操作该订单', '提示', { type: 'warning' })
  await request.put(`/appeals/${appeal.id}/cancel`)
  ElMessage.success('已撤销申诉')
  load()
}
let pollTimer = null
onMounted(() => {
  load()
  pollTimer = setInterval(load, 8000)
})
onUnmounted(() => clearInterval(pollTimer))
</script>
