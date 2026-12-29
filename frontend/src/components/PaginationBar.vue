<!--
- 统一分页组件
- 用法：<PaginationBar :total="total" :page="page" :size="size" @change="load" />
- page 从 0 开始（后端 PageRequest 约定），组件内部自动 +1 适配 el-pagination
-->
<template>
  <el-pagination
      layout="prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page + 1"
      @current-change="onChange"
      style="margin-top:12px; justify-content:flex-end" />
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 0 },   // 从 0 开始
  size: { type: Number, default: 10 }
})
const emit = defineEmits(['change'])

const onChange = (p) => {
  emit('change', p - 1)   // 转回从 0 开始的页码
}
</script>
