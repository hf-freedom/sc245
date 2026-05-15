<template>
  <div class="dashboard">
    <h2>数据概览</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">总订单数</div>
          <div class="stat-value">{{ dashboard.sales ? dashboard.sales.totalOrders : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">待处理订单</div>
          <div class="stat-value">{{ dashboard.sales ? dashboard.sales.pendingOrders : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">已发货订单</div>
          <div class="stat-value">{{ dashboard.sales ? dashboard.sales.shippedOrders : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">总批次</div>
          <div class="stat-value">{{ dashboard.batch ? dashboard.batch.totalBatches : 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">采摘计划</div>
          <div class="stat-value">{{ dashboard.batch ? dashboard.batch.totalPlans : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">发货单</div>
          <div class="stat-value">{{ dashboard.batch ? dashboard.batch.totalShipments : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">异常记录</div>
          <div class="stat-value">{{ dashboard.batch ? dashboard.batch.totalAbnormals : 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-title">补偿记录</div>
          <div class="stat-value">{{ dashboard.batch ? dashboard.batch.totalCompensations : 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top: 20px">
      <div slot="header">销售统计</div>
      <p>总销售额: {{ dashboard.sales ? dashboard.sales.totalAmount : 0 }} 元</p>
      <p>已发货销售额: {{ dashboard.sales ? dashboard.sales.shippedAmount : 0 }} 元</p>
      <p>总销售量: {{ dashboard.sales ? dashboard.sales.totalQuantity : 0 }} 公斤</p>
      <p>已发货量: {{ dashboard.sales ? dashboard.sales.shippedQuantity : 0 }} 公斤</p>
    </el-card>
    <el-button type="primary" style="margin-top: 20px" @click="loadData">刷新数据</el-button>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Dashboard',
  data() {
    return {
      dashboard: {
        sales: {},
        batch: {}
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      api.getDashboardData().then(data => {
        this.dashboard = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 0;
}
.stat-card {
  text-align: center;
}
.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
</style>
