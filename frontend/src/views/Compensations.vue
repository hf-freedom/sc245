<template>
  <div class="compensations">
    <h2>延期补偿</h2>
    <el-button type="primary" @click="showAddDialog">新增补偿</el-button>
    <el-table :data="compensations" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="orderNo" label="订单编号" width="150"></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="amount" label="补偿金额" width="120"></el-table-column>
      <el-table-column prop="reason" label="补偿原因" width="200"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag type="warning" v-if="scope.row.status === 'PENDING'">待处理</el-tag>
          <el-tag type="success" v-else>已处理</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="160"></el-table-column>
      <el-table-column prop="processedAt" label="处理时间" width="160"></el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="scope">
          <el-button size="mini" type="success" @click="processCompensation(scope.row.id)" v-if="scope.row.status === 'PENDING'">处理</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增补偿" :visible.sync="dialogVisible" width="500px">
      <el-form :model="compensationForm" label-width="100px">
        <el-form-item label="订单ID">
          <el-select v-model="compensationForm.orderId" placeholder="请选择订单">
            <el-option v-for="order in orders" :key="order.id" :label="order.orderNo" :value="order.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="补偿金额">
          <el-input-number v-model="compensationForm.amount" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="补偿原因">
          <el-input v-model="compensationForm.reason" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addCompensation">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Compensations',
  data() {
    return {
      compensations: [],
      orders: [],
      dialogVisible: false,
      compensationForm: {
        orderId: '',
        amount: 0,
        reason: ''
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadOrders()
  },
  methods: {
    loadData() {
      api.getCompensations().then(data => {
        this.compensations = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    },
    loadOrders() {
      api.getOrders().then(data => {
        this.orders = data
      }).catch(err => {})
    },
    showAddDialog() {
      this.compensationForm = {
        orderId: '',
        amount: 0,
        reason: ''
      }
      this.dialogVisible = true
    },
    addCompensation() {
      api.createCompensation(this.compensationForm.orderId, this.compensationForm.amount, this.compensationForm.reason).then(data => {
        this.$message.success('创建成功')
        this.dialogVisible = false
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '创建失败')
      })
    },
    processCompensation(id) {
      api.processCompensation(id).then(data => {
        this.$message.success('处理成功')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '处理失败')
      })
    }
  }
}
</script>

<style scoped>
.compensations {
  padding: 0;
}
</style>
