import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

// 全局金额格式化：空值/非数字显示 '--'，合法数字统一保留两位小数（模板内通过 $fmtMoney(v) 使用）
app.config.globalProperties.$fmtMoney = (v) => {
    if (v === null || v === undefined || v === '') return '--'
    const n = Number(v)
    if (isNaN(n)) return '--'
    return n.toFixed(2)
}

// 全局订单状态常量：与后端 OrderStatus 保持一致，避免散落硬编码中文字符串
app.config.globalProperties.$ORDER_STATUS = {
    PENDING: '待接单',
    ACCEPTED: '已接单',
    PICKED: '已取件',
    DELIVERED: '已送达',
    FINISHED: '已完成',
    CANCELLED: '已取消',
}

// 全局注册 Element Plus 图标组件（如 <el-icon><User /></el-icon> 可直接使用）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.use(router).use(ElementPlus, { locale: zhCn }).mount('#app')
