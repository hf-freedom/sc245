<template>
  <div id="app">
    <el-container style="height: 100vh; border: 1px solid #eee">
      <el-aside width="200px" style="background-color: rgb(238, 241, 246)">
        <el-menu router default-active="/dashboard">
          <el-menu-item index="/dashboard">
            <i class="el-icon-s-data"></i>
            <span slot="title">数据概览</span>
          </el-menu-item>
          <el-menu-item index="/batches">
            <i class="el-icon-office-building"></i>
            <span slot="title">果园批次</span>
          </el-menu-item>
          <el-menu-item index="/orders">
            <i class="el-icon-s-order"></i>
            <span slot="title">预售订单</span>
          </el-menu-item>
          <el-menu-item index="/plans">
            <i class="el-icon-date"></i>
            <span slot="title">采摘计划</span>
          </el-menu-item>
          <el-menu-item index="/maturity">
            <i class="el-icon-s-check"></i>
            <span slot="title">成熟度检查</span>
          </el-menu-item>
          <el-menu-item index="/shipments">
            <i class="el-icon-truck"></i>
            <span slot="title">物流发货</span>
          </el-menu-item>
          <el-menu-item index="/abnormals">
            <i class="el-icon-warning"></i>
            <span slot="title">异常记录</span>
          </el-menu-item>
          <el-menu-item index="/compensations">
            <i class="el-icon-money"></i>
            <span slot="title">延期补偿</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header style="text-align: right; font-size: 12px">
          <span>农产品采摘预售履约系统</span>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}

.el-header {
  background-color: #409EFF;
  color: white;
  line-height: 60px;
  font-size: 18px !important;
  text-align: left !important;
  padding-left: 20px;
}

.el-aside {
  color: #333;
}
</style>
