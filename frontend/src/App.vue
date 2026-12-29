<template>
  <el-container>
    <el-header style="display:flex;align-items:center;gap:16px;border-bottom:1px solid #ddd">
      <router-link to="/publish">发布</router-link>
      <router-link to="/grab">接单</router-link>
      <router-link to="/flow">我接的单</router-link>
      <router-link to="/query">查询</router-link>
      <router-link to="/stats">统计</router-link>
      <router-link to="/wallet">钱包</router-link>
      <router-link to="/admin/appeal">申诉审核</router-link>
    </el-header>
    <el-main><router-view /></el-main>
  </el-container>
</template>