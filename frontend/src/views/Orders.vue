<template>
  <div class="orders">
    <h2>预售订单</h2>
    <el-tabs v-model="activeTab" style="margin-bottom: 20px;">
      <el-tab-pane label="全部" name="all">
        <span slot="label">
          全部
          <el-badge :value="orderStats.all" :hidden="orderStats.all === 0" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="待成熟" name="PENDING_MATURE">
        <span slot="label">
          待成熟
          <el-badge :value="orderStats.PENDING_MATURE" :hidden="orderStats.PENDING_MATURE === 0" type="info" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="待采摘" name="PENDING_HARVEST">
        <span slot="label">
          待采摘
          <el-badge :value="orderStats.PENDING_HARVEST" :hidden="orderStats.PENDING_HARVEST === 0" type="warning" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="采摘中" name="HARVESTING">
        <span slot="label">
          采摘中
          <el-badge :value="orderStats.HARVESTING" :hidden="orderStats.HARVESTING === 0" type="primary" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="待发货" name="PENDING_SHIP">
        <span slot="label">
          待发货
          <el-badge :value="orderStats.PENDING_SHIP" :hidden="orderStats.PENDING_SHIP === 0" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="已发货" name="SHIPPED">
        <span slot="label">
          已发货
          <el-badge :value="orderStats.SHIPPED" :hidden="orderStats.SHIPPED === 0" type="success" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
      <el-tab-pane label="已退款" name="REFUNDED">
        <span slot="label">
          已退款
          <el-badge :value="orderStats.REFUNDED" :hidden="orderStats.REFUNDED === 0" type="danger" class="tab-badge"></el-badge>
        </span>
      </el-tab-pane>
    </el-tabs>
    <el-button type="primary" @click="showAddDialog">新增订单</el-button>
    <el-table :data="filteredOrders" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="orderNo" label="订单编号" width="150"></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="batchNo" label="批次编号" width="100"></el-table-column>
      <el-table-column prop="fruitType" label="水果类型" width="100"></el-table-column>
      <el-table-column prop="quantity" label="数量(kg)" width="80"></el-table-column>
      <el-table-column prop="totalAmount" label="总金额" width="100"></el-table-column>
      <el-table-column prop="address" label="地址" width="150"></el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template slot-scope="scope">
          <el-tag type="info" v-if="scope.row.status === 'PENDING_MATURE'">待成熟</el-tag>
          <el-tag type="warning" v-else-if="scope.row.status === 'PENDING_HARVEST'">待采摘</el-tag>
          <el-tag type="primary" v-else-if="scope.row.status === 'HARVESTING'">采摘中</el-tag>
          <el-tag v-else-if="scope.row.status === 'PENDING_SHIP'">待发货</el-tag>
          <el-tag type="success" v-else-if="scope.row.status === 'SHIPPED'">已发货</el-tag>
          <el-tag type="danger" v-else>已退款</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-select v-model="statusUpdate[scope.row.id]" placeholder="更新状态" size="mini" style="width: 100px; margin-right: 5px" @change="updateStatus(scope.row.id, statusUpdate[scope.row.id])">
            <el-option label="待成熟" value="PENDING_MATURE"></el-option>
            <el-option label="待采摘" value="PENDING_HARVEST"></el-option>
            <el-option label="采摘中" value="HARVESTING"></el-option>
            <el-option label="待发货" value="PENDING_SHIP"></el-option>
            <el-option label="已发货" value="SHIPPED"></el-option>
          </el-select>
          <el-button type="danger" size="mini" @click="cancelOrder(scope.row.id)" v-if="scope.row.status !== 'SHIPPED'">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增订单" :visible.sync="dialogVisible" width="600px">
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="用户ID" required>
          <el-input v-model="orderForm.userId" placeholder="请输入用户ID"></el-input>
        </el-form-item>
        <el-form-item label="批次" required>
          <el-select v-model="orderForm.batchId" placeholder="请选择批次" @change="onBatchChange" style="width: 100%;">
            <el-option v-for="batch in batches" :key="batch.id" :label="`${batch.batchNo} - ${batch.fruitType} (${batch.orchardName})`" :value="batch.id">
              <span style="float: left;">{{ batch.batchNo }} - {{ batch.fruitType }}</span>
              <span style="float: right; font-size: 12px; color: #8492a6;">
                成熟度: {{ batch.maturityPercentage }}% 
                <el-tag :type="getWeatherTagType(batch.weatherStatus)" size="mini" style="margin-left: 8px;">
                  {{ getWeatherText(batch.weatherStatus) }}
                </el-tag>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-alert v-if="selectedBatch" :title="getBatchStatusText()" :type="getBatchStatusType()" :closable="false" style="margin-bottom: 15px;">
          <div slot="default">
            <p>成熟度: {{ selectedBatch.maturityPercentage }}% ({{ getMaturityText(selectedBatch.maturityLevel) }})</p>
            <p>天气状态: {{ getWeatherText(selectedBatch.weatherStatus) }}</p>
            <p>可用库存: {{ selectedBatch.availableYield }} 公斤</p>
            <p>单用户限购: {{ maxPurchasePerUser }} 公斤</p>
            <p v-if="userPurchased > 0">您已购买: {{ userPurchased }} 公斤，还可购买: {{ Math.max(0, maxPurchasePerUser - userPurchased) }} 公斤</p>
          </div>
        </el-alert>
        
        <el-form-item label="购买数量" required>
          <el-input-number v-model="orderForm.quantity" :min="0.1" :step="0.5" :max="maxQuantity" @change="onQuantityChange"></el-input-number>
          <span style="margin-left: 10px; color: #8492a6;">公斤</span>
        </el-form-item>
        
        <el-alert v-if="quantityWarning" :title="quantityWarning" type="warning" :closable="false" style="margin-bottom: 15px;"></el-alert>
        
        <el-form-item label="收货地址" required>
          <el-input v-model="orderForm.address" placeholder="请输入收货地址"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="orderForm.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addOrder" :disabled="!canSubmit">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Orders',
  data() {
    return {
      orders: [],
      batches: [],
      dialogVisible: false,
      orderForm: {
        userId: '',
        batchId: '',
        quantity: 0,
        address: '',
        phone: ''
      },
      statusUpdate: {},
      maxPurchasePerUser: 100,
      quantityWarning: '',
      activeTab: 'all'
    }
  },
  computed: {
    orderStats() {
      const stats = {
        all: this.orders.length,
        PENDING_MATURE: 0,
        PENDING_HARVEST: 0,
        HARVESTING: 0,
        PENDING_SHIP: 0,
        SHIPPED: 0,
        REFUNDED: 0
      }
      this.orders.forEach(o => {
        if (stats[o.status] !== undefined) {
          stats[o.status]++
        }
      })
      return stats
    },
    filteredOrders() {
      if (this.activeTab === 'all') {
        return this.orders
      }
      return this.orders.filter(o => o.status === this.activeTab)
    },
    selectedBatch() {
      return this.batches.find(b => b.id === this.orderForm.batchId)
    },
    userPurchased() {
      if (!this.orderForm.userId) return 0
      const userOrders = this.orders.filter(o => 
        o.userId === this.orderForm.userId && o.status !== 'REFUNDED'
      )
      return userOrders.reduce((sum, o) => sum + o.quantity, 0)
    },
    maxQuantity() {
      if (!this.selectedBatch) return 0
      const stockLimit = this.selectedBatch.availableYield
      const userLimit = this.maxPurchasePerUser - this.userPurchased
      return Math.min(stockLimit, userLimit, this.maxPurchasePerUser)
    },
    canSubmit() {
      if (!this.orderForm.userId || !this.orderForm.batchId || !this.orderForm.quantity) return false
      if (!this.orderForm.address || !this.orderForm.phone) return false
      if (!this.selectedBatch) return false
      if (this.selectedBatch.status !== 'AVAILABLE') return false
      if (this.selectedBatch.maturityLevel === 'IMMATURE' && this.selectedBatch.maturityPercentage < 20) return false
      if (this.selectedBatch.weatherStatus === 'RAINY' || this.selectedBatch.weatherStatus === 'STORMY') return false
      if (this.userPurchased + this.orderForm.quantity > this.maxPurchasePerUser) return false
      return true
    }
  },
  mounted() {
    this.loadData()
    this.loadBatches()
  },
  methods: {
    loadData() {
      api.getOrders().then(data => {
        this.orders = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    },
    loadBatches() {
      api.getBatches().then(data => {
        this.batches = data
      }).catch(err => {})
    },
    showAddDialog() {
      this.orderForm = {
        userId: '',
        batchId: '',
        quantity: 0,
        address: '',
        phone: ''
      }
      this.quantityWarning = ''
      this.dialogVisible = true
    },
    onBatchChange() {
      this.quantityWarning = ''
      if (this.selectedBatch) {
        if (this.selectedBatch.status !== 'AVAILABLE') {
          this.$message.warning('该批次当前不可用')
        }
        if (this.selectedBatch.maturityLevel === 'IMMATURE' && this.selectedBatch.maturityPercentage < 20) {
          this.$message.warning('该果实尚未成熟，暂不能下单')
        }
        if (this.selectedBatch.weatherStatus === 'RAINY' || this.selectedBatch.weatherStatus === 'STORMY') {
          this.$message.warning('当前天气不适合采摘，暂不能下单')
        }
      }
    },
    onQuantityChange() {
      this.quantityWarning = ''
      if (this.userPurchased + this.orderForm.quantity > this.maxPurchasePerUser) {
        this.quantityWarning = `超出单用户购买上限，您已购买${this.userPurchased}公斤，最多还可购买${Math.max(0, this.maxPurchasePerUser - this.userPurchased)}公斤`
      }
      if (this.selectedBatch && this.orderForm.quantity > this.selectedBatch.availableYield) {
        this.quantityWarning = `超出可用库存，当前可用库存为${this.selectedBatch.availableYield}公斤`
      }
    },
    addOrder() {
      api.createOrder(this.orderForm).then(data => {
        this.$message.success('创建成功')
        this.dialogVisible = false
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '创建失败')
      })
    },
    updateStatus(id, status) {
      api.updateOrderStatus(id, status).then(data => {
        this.$message.success('状态更新成功')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '更新失败')
      })
    },
    cancelOrder(id) {
      this.$confirm('确认取消该订单?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        api.cancelOrder(id).then(data => {
          this.$message.success('订单已取消')
          this.loadData()
        }).catch(err => {
          this.$message.error('取消失败')
        })
      }).catch(() => {})
    },
    getWeatherText(status) {
      const map = {
        'SUNNY': '晴天',
        'CLOUDY': '多云',
        'RAINY': '雨天',
        'STORMY': '暴雨'
      }
      return map[status] || status
    },
    getWeatherTagType(status) {
      if (status === 'SUNNY' || status === 'CLOUDY') return 'success'
      return 'danger'
    },
    getMaturityText(level) {
      const map = {
        'IMMATURE': '未成熟',
        'NEAR_MATURE': '接近成熟',
        'PARTIALLY_MATURE': '部分成熟',
        'FULLY_MATURE': '完全成熟'
      }
      return map[level] || level
    },
    getBatchStatusText() {
      if (!this.selectedBatch) return ''
      if (this.selectedBatch.status !== 'AVAILABLE') {
        return '该批次当前不可用'
      }
      if (this.selectedBatch.maturityLevel === 'IMMATURE' && this.selectedBatch.maturityPercentage < 20) {
        return '该果实尚未成熟，暂不能下单'
      }
      if (this.selectedBatch.weatherStatus === 'RAINY' || this.selectedBatch.weatherStatus === 'STORMY') {
        return '当前天气不适合采摘，暂不能下单'
      }
      return '批次状态正常，可以下单'
    },
    getBatchStatusType() {
      if (!this.selectedBatch) return 'info'
      if (this.selectedBatch.status !== 'AVAILABLE') return 'error'
      if (this.selectedBatch.maturityLevel === 'IMMATURE' && this.selectedBatch.maturityPercentage < 20) return 'warning'
      if (this.selectedBatch.weatherStatus === 'RAINY' || this.selectedBatch.weatherStatus === 'STORMY') return 'warning'
      return 'success'
    }
  }
}
</script>

<style scoped>
.orders {
  padding: 0;
}
.tab-badge {
  margin-left: 5px;
}
</style>
