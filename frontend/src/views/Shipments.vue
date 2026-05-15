<template>
  <div class="shipments">
    <h2>物流发货</h2>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="4">
        <el-button type="primary" @click="showAddDialog">新增发货单</el-button>
      </el-col>
      <el-col :span="4">
        <el-button type="warning" @click="showCompensationDialog">延期补偿</el-button>
      </el-col>
    </el-row>
    
    <el-table :data="shipments" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="shipmentNo" label="发货单号" width="150"></el-table-column>
      <el-table-column prop="orderNo" label="订单编号" width="150"></el-table-column>
      <el-table-column prop="logisticsCompany" label="物流公司" width="120"></el-table-column>
      <el-table-column prop="trackingNo" label="运单号" width="150"></el-table-column>
      <el-table-column prop="quantity" label="数量(kg)" width="100"></el-table-column>
      <el-table-column prop="receiver" label="收件人" width="100"></el-table-column>
      <el-table-column prop="receiverAddress" label="收件地址" width="200"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag type="info" v-if="scope.row.status === 'CREATED'">已创建</el-tag>
          <el-tag type="success" v-else>已发货</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="scope">
          <el-button size="mini" type="success" @click="ship(scope.row.id)" v-if="scope.row.status === 'CREATED'">发货</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增发货单" :visible.sync="dialogVisible" width="600px">
      <el-form :model="shipmentForm" label-width="100px">
        <el-form-item label="选择订单" required>
          <el-select v-model="shipmentForm.orderId" placeholder="请选择订单" style="width: 100%;">
            <el-option v-for="order in orders" :key="order.id" :value="order.id">
              <span>{{ order.orderNo }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px;">
                {{ order.fruitType }} - {{ order.quantity }}kg - {{ order.userName }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="物流公司" required>
          <el-input v-model="shipmentForm.logisticsCompany"></el-input>
        </el-form-item>
        <el-form-item label="运单号" required>
          <el-input v-model="shipmentForm.trackingNo"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addShipment">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="延期补偿" :visible.sync="compensationDialogVisible" width="600px">
      <el-form :model="compensationForm" label-width="100px">
        <el-form-item label="选择订单" required>
          <el-select v-model="compensationForm.orderId" placeholder="请选择订单" style="width: 100%;">
            <el-option v-for="order in allOrders" :key="order.id" :value="order.id">
              <span>{{ order.orderNo }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px;">
                {{ order.fruitType }} - {{ order.quantity }}kg - {{ order.status }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="补偿金额" required>
          <el-input-number v-model="compensationForm.amount" :min="0" :precision="2" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="补偿原因" required>
          <el-input v-model="compensationForm.reason" type="textarea" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="compensationDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="createCompensation">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Shipments',
  data() {
    return {
      shipments: [],
      orders: [],
      allOrders: [],
      dialogVisible: false,
      compensationDialogVisible: false,
      shipmentForm: {
        orderId: '',
        logisticsCompany: '',
        trackingNo: ''
      },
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
      api.getShipments().then(data => {
        this.shipments = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    },
    loadOrders() {
      api.getOrders().then(data => {
        this.allOrders = data
        this.orders = data.filter(o => o.status === 'PENDING_SHIP')
      }).catch(err => {})
    },
    showAddDialog() {
      this.shipmentForm = {
        orderId: '',
        logisticsCompany: '',
        trackingNo: ''
      }
      this.dialogVisible = true
    },
    showCompensationDialog() {
      this.compensationForm = {
        orderId: '',
        amount: 0,
        reason: ''
      }
      this.compensationDialogVisible = true
    },
    addShipment() {
      api.createShipment(this.shipmentForm.orderId, this.shipmentForm.logisticsCompany, this.shipmentForm.trackingNo).then(data => {
        this.$message.success('创建成功')
        this.dialogVisible = false
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '创建失败')
      })
    },
    createCompensation() {
      api.createCompensation(this.compensationForm.orderId, this.compensationForm.amount, this.compensationForm.reason).then(data => {
        this.$message.success('补偿创建成功')
        this.compensationDialogVisible = false
      }).catch(err => {
        this.$message.error(err.message || '创建失败')
      })
    },
    ship(id) {
      api.ship(id).then(data => {
        this.$message.success('发货成功')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '操作失败')
      })
    }
  }
}
</script>

<style scoped>
.shipments {
  padding: 0;
}
</style>
