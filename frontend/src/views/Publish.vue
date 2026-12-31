<!--
- 李涛
- 发布订单 + 我的发布订单管理
- @version 1.1
-->
<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">发布代取订单</h3>
      <div class="publish-layout">
        <el-form :model="form" label-width="90px" class="publish-form">
          <el-form-item label="取件码">
            <el-input v-model="form.pickupCode">
              <template #prefix><el-icon><Box /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="取件点">
            <el-input v-model="form.pickupAddress">
              <template #prefix><el-icon><Location /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="送达楼栋">
            <el-input v-model="form.deliveryBuilding">
              <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="送达地址">
            <el-input v-model="form.deliveryAddress">
              <template #prefix><el-icon><MapLocation /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="赏金">
            <el-input v-model="form.reward" placeholder="最低3元" @input="onRewardInput">
              <template #prefix><el-icon><Money /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" @click="submit">
            <el-icon style="margin-right:4px"><Promotion /></el-icon>发布订单
          </el-button>
        </el-form>
        <div class="publish-banner">
          <img src="/express-agent-banner.png" alt="校园快递代取" />
        </div>
      </div>
    </div>

    <div class="page-card">
    <h3 class="page-title">我发布的订单</h3>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="订单号" width="160" />
      <el-table-column prop="pickupCode" label="取件码" />
      <el-table-column prop="deliveryBuilding" label="楼栋" />
      <el-table-column prop="deliveryAddress" label="地址" />
      <el-table-column prop="reward" label="赏金" :formatter="(row, col, v) => $fmtMoney(v)" />
      <el-table-column label="接单人" width="160">
        <template #default="{ row }">
          <span v-if="row.courierName">{{ row.courierName }}<br/><span style="color:#888">{{ row.courierPhone || '未留电话' }}</span></span>
          <span v-else style="color:#999">未接单</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="pendingAppealMap[row.id]" type="warning">申诉中</el-tag>
          <span v-else>{{ row.status }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="380">
        <template #default="{ row }">
          <!-- 申诉中：只给撤销申诉，禁止其他操作 -->
          <el-button v-if="pendingAppealMap[row.id]" size="small" type="danger" @click="cancelAppeal(pendingAppealMap[row.id])">撤销申诉</el-button>
          <template v-else>
            <el-button v-if="row.status===$ORDER_STATUS.PENDING" size="small" @click="cancel(row.id)">取消</el-button>
            <el-button v-if="row.status===$ORDER_STATUS.ACCEPTED" size="small" type="warning" @click="openAppeal(row)">申诉取消</el-button>
            <template v-if="row.status===$ORDER_STATUS.DELIVERED">
              <el-button size="small" type="success" @click="finish(row.id)">确认完成</el-button>
              <el-button size="small" type="warning" @click="openAppeal(row)">申诉</el-button>
            </template>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <PaginationBar :total="total" :page="page" :size="size" @change="onPage" />
    </div>

    <el-dialog v-model="appealDialog" title="申诉取消订单" width="420px">
      <el-form :model="appealForm" label-width="80px">
        <el-form-item label="订单号">
          <el-input v-model="appealForm.orderNo" disabled />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="appealForm.appealType" style="width:100%">
            <el-option label="不需要代取了" value="不需要代取了" />
            <el-option label="接单者超时未取" value="接单者超时未取" />
            <el-option label="未送达指定地点" value="未送达指定地点" />
            <el-option label="物品丢失/损坏" value="物品丢失/损坏" />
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

const form = reactive({ pickupCode:'', pickupAddress:'', deliveryBuilding:'', deliveryAddress:'', reward:'' })

const list = ref([])
const total = ref(0)
const size = 10
const page = ref(0)
const appealDialog = ref(false)
const appealForm = reactive({ orderId: null, orderNo: '', appealType: '接单者超时未取', reason: '' })
// orderId -> 待审核申诉对象
const pendingAppealMap = ref({})

/** 实时清洗金额：仅保留数字 + 单个小数点，小数最多两位，输入第三位直接截断 */
const onRewardInput = (val) => {
  let v = String(val)
  // 去掉非数字和非小数点字符（负号、e/E、多个点）
  v = v.replace(/[^\d.]/g, '')
  // 只保留第一个小数点
  const parts = v.split('.')
  if (parts.length > 2) {
    v = parts[0] + '.' + parts.slice(1).join('')
  }
  // 小数部分最多两位
  if (v.indexOf('.') >= 0) {
    const [intPart, decPart] = v.split('.')
    v = intPart + '.' + (decPart || '').slice(0, 2)
  }
  form.reward = v
}

const load = async () => {
  const pageData = await request.get('/orders/my-published', { params: { page: page.value, size } })
  list.value = pageData.content || []
  total.value = pageData.totalElements || 0
  // 同时拉我的申诉列表，建立 orderId -> 待审核申诉 的映射
  const appeals = await request.get('/appeals', { params: { page: 0, size: 100 } })
  const map = {}
  ;(appeals.content || []).forEach(a => {
    if (a.status === '待审核') map[a.orderId] = a
  })
  pendingAppealMap.value = map
}
const onPage = (p) => { page.value = p; load() }
const submit = async () => {
  const reward = parseFloat(form.reward)
  if (isNaN(reward)) {
    return ElMessage.warning('请输入有效赏金')
  }
  await request.post('/orders', { ...form, reward })
  ElMessage.success('发布成功')
  load()
}
const cancel = async (id) => {
  await request.put(`/orders/${id}/cancel`)
  ElMessage.success('已取消')
  load()
}
const finish = async (id) => {
  await request.put(`/orders/${id}/finish`)
  ElMessage.success('已确认完成')
  load()
}
const openAppeal = (row) => {
  appealForm.orderId = row.id
  appealForm.orderNo = row.orderNo
  appealForm.appealType = '接单者超时未取'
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
  await ElMessageBox.confirm('确定撤销这条申诉吗？撤销后订单恢复可操作', '提示', { type: 'warning' })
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

<style scoped>
.publish-layout {
  display: flex;
  gap: 32px;
  align-items: flex-start;
}

.publish-form {
  flex: 0 0 480px;
}

.publish-banner {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

.publish-banner img {
  max-width: 100%;
  max-height: 280px;
  object-fit: contain;
  border-radius: 8px;
}
</style>
