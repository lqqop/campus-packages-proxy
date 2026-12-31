<template>
  <div>
    <div class="page-card">
      <h3 class="page-title">我的钱包</h3>
      <div class="balance-area">
        <el-card class="balance-card">
          <div class="balance-row">
            <div class="balance-icon">
              <el-icon><Wallet /></el-icon>
            </div>
            <div>
              <p class="balance-label">当前余额（元）</p>
              <p class="balance-value">¥ {{ $fmtMoney(balance) }}</p>
            </div>
            <el-button type="primary" @click="rechargeDialog = true">
              <el-icon style="margin-right:4px"><Plus /></el-icon>充值
            </el-button>
          </div>
        </el-card>
        <img :src="laicai" alt="来财" class="balance-gif" />
      </div>
    </div>
    <div class="page-card">
      <h4 style="margin:0 0 12px">流水明细</h4>
      <el-table :data="rows" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="orderId" label="订单ID" />
        <el-table-column prop="direction" label="方向" />
        <el-table-column prop="amount" label="金额" :formatter="(row, col, v) => $fmtMoney(v)" />
        <el-table-column prop="balanceAfter" label="入账后余额" :formatter="(row, col, v) => $fmtMoney(v)" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createdAt" label="时间" />
      </el-table>
      <PaginationBar :total="total" :page="page" :size="size" @change="onPage" />
    </div>

    <el-dialog v-model="rechargeDialog" title="充值" width="360px">
      <el-form :model="rechargeForm" label-width="70px">
        <el-form-item label="金额">
          <el-input v-model="rechargeForm.amount" placeholder="1~200元" @input="onAmountInput" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="rechargeForm.remark" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialog = false">取消</el-button>
        <el-button type="primary" @click="doRecharge">确认充值</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'
import PaginationBar from '../components/PaginationBar.vue'
import { laicai } from '../assets/images'

const balance = ref(0)
const rows = ref([])
const total = ref(0)
const size = 10
const page = ref(0)
const rechargeDialog = ref(false)
const rechargeForm = reactive({ amount: '', remark: '' })

/** 实时清洗金额：仅保留数字 + 单个小数点，小数最多两位 */
const onAmountInput = (val) => {
  let v = String(val)
  v = v.replace(/[^\d.]/g, '')
  const parts = v.split('.')
  if (parts.length > 2) {
    v = parts[0] + '.' + parts.slice(1).join('')
  }
  if (v.indexOf('.') >= 0) {
    const [intPart, decPart] = v.split('.')
    v = intPart + '.' + (decPart || '').slice(0, 2)
  }
  rechargeForm.amount = v
}

const load = async () => {
  balance.value = await request.get('/wallet/balance')
  const data = await request.get('/wallet/logs', { params: { page: page.value, size } })
  rows.value = data.content || []
  total.value = data.totalElements || 0
}
const onPage = (p) => { page.value = p; load() }

const doRecharge = async () => {
  const amount = parseFloat(rechargeForm.amount)
  if (isNaN(amount) || amount <= 0) {
    return ElMessage.warning('请输入有效金额')
  }
  if (amount > 200) {
    return ElMessage.warning('单笔充值上限200元')
  }
  await request.post('/wallet/recharge', { amount, remark: rechargeForm.remark })
  ElMessage.success('充值成功')
  rechargeDialog.value = false
  rechargeForm.remark = ''
  rechargeForm.amount = ''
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
/* 余额卡片 + 右侧动图：横向并排，渐变背景填充中间空白 */
.balance-area {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px 24px;
  border-radius: var(--radius);
  background: linear-gradient(135deg, #f0f7ff 0%, #f5f7fa 50%, #f0f9ff 100%);
  border: 1px solid var(--c-border);
}
.balance-card {
  max-width: 480px;
  overflow: hidden;
}
.balance-row {
  display: flex;
  align-items: center;
  gap: 16px;
}
.balance-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}
.balance-label {
  margin: 0;
  font-size: 13px;
  color: var(--c-text-muted);
}
.balance-value {
  margin: 4px 0 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--c-text);
}
.balance-row .el-button {
  margin-left: auto;
}
.balance-gif {
  width: 160px;
  height: 100px;
  object-fit: contain;
  flex-shrink: 0;
  margin-left: auto;
}
</style>
