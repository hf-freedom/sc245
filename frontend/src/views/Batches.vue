<template>
  <div class="batches">
    <h2>果园批次</h2>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="4">
        <el-button type="primary" @click="showAddDialog">新增批次</el-button>
      </el-col>
      <el-col :span="4">
        <el-button type="warning" @click="showCompensationDialog">延期补偿</el-button>
      </el-col>
      <el-col :span="12" style="text-align: right;">
        <span style="margin-right: 30px;">已锁定预售份额: {{ totalLockedYield }} kg</span>
        <span>包装库存: {{ packingInventory.total }} / 可用: {{ packingInventory.available }}</span>
      </el-col>
    </el-row>
    <el-table :data="batches" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="batchNo" label="批次编号" width="120"></el-table-column>
      <el-table-column prop="fruitType" label="水果类型" width="100"></el-table-column>
      <el-table-column prop="orchardName" label="果园名称" width="120"></el-table-column>
      <el-table-column prop="totalYield" label="总产量(kg)" width="100"></el-table-column>
      <el-table-column prop="availableYield" label="可用产量(kg)" width="110"></el-table-column>
      <el-table-column prop="lockedYield" label="锁定产量(kg)" width="110"></el-table-column>
      <el-table-column prop="maturityLevel" label="成熟度等级" width="120">
        <template slot-scope="scope">
          <el-tag>{{ scope.row.maturityLevel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="weatherStatus" label="天气状态" width="100">
        <template slot-scope="scope">
          <el-tag type="success" v-if="scope.row.weatherStatus === 'SUNNY'">晴天</el-tag>
          <el-tag type="warning" v-else-if="scope.row.weatherStatus === 'CLOUDY'">多云</el-tag>
          <el-tag type="danger" v-else>雨天</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag type="success" v-if="scope.row.status === 'AVAILABLE'">可用</el-tag>
          <el-tag type="warning" v-else-if="scope.row.status === 'OCCUPIED'">已占用</el-tag>
          <el-tag type="danger" v-else>异常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-select v-model="statusUpdate[scope.row.id]" placeholder="更新状态" size="mini" style="width: 80px; margin-right: 5px" @change="updateStatus(scope.row.id, statusUpdate[scope.row.id])">
            <el-option label="可用" value="AVAILABLE"></el-option>
            <el-option label="已占用" value="OCCUPIED"></el-option>
            <el-option label="异常" value="ABNORMAL"></el-option>
          </el-select>
          <el-select v-model="weatherUpdate[scope.row.id]" placeholder="更新天气" size="mini" style="width: 80px" @change="updateWeather(scope.row.id, weatherUpdate[scope.row.id])">
            <el-option label="晴天" value="SUNNY"></el-option>
            <el-option label="多云" value="CLOUDY"></el-option>
            <el-option label="雨天" value="RAINY"></el-option>
            <el-option label="暴雨" value="STORMY"></el-option>
          </el-select>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增批次" :visible.sync="dialogVisible" width="600px">
      <el-form :model="batchForm" label-width="120px">
        <el-form-item label="批次编号" required>
          <el-input v-model="batchForm.batchNo"></el-input>
        </el-form-item>
        <el-form-item label="水果类型" required>
          <el-input v-model="batchForm.fruitType"></el-input>
        </el-form-item>
        <el-form-item label="果园名称" required>
          <el-input v-model="batchForm.orchardName"></el-input>
        </el-form-item>
        <el-form-item label="总产量" required>
          <el-input-number v-model="batchForm.totalYield" :min="0" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="预计成熟日期" required>
          <el-date-picker v-model="batchForm.expectedMatureDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="采摘产能" required>
          <el-input-number v-model="batchForm.harvestCapacity" :min="0" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addBatch">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="延期补偿" :visible.sync="compensationDialogVisible" width="600px">
      <el-form :model="compensationForm" label-width="100px">
        <el-form-item label="选择订单" required>
          <el-select v-model="compensationForm.orderId" placeholder="请选择订单" style="width: 100%;">
            <el-option v-for="order in orders" :key="order.id" :value="order.id">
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
  name: 'Batches',
  data() {
    return {
      batches: [],
      orders: [],
      dialogVisible: false,
      compensationDialogVisible: false,
      batchForm: {
        batchNo: '',
        fruitType: '',
        orchardName: '',
        totalYield: 0,
        expectedMatureDate: '',
        harvestCapacity: 0
      },
      compensationForm: {
        orderId: '',
        amount: 0,
        reason: ''
      },
      statusUpdate: {},
      weatherUpdate: {},
      totalPackingInventory: 500
    }
  },
  computed: {
    totalLockedYield() {
      return this.batches.reduce((sum, b) => sum + (b.lockedYield || 0), 0)
    },
    packingInventory() {
      const locked = Math.floor(this.totalLockedYield / 10)
      return {
        total: this.totalPackingInventory,
        available: this.totalPackingInventory - locked,
        locked
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadOrders()
  },
  methods: {
    loadData() {
      api.getBatches().then(data => {
        this.batches = data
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
      this.batchForm = {
        batchNo: '',
        fruitType: '',
        orchardName: '',
        totalYield: 0,
        expectedMatureDate: '',
        harvestCapacity: 0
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
    addBatch() {
      api.createBatch(this.batchForm).then(data => {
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
    updateStatus(id, status) {
      api.updateBatchStatus(id, status).then(data => {
        this.$message.success('状态更新成功')
        this.loadData()
      }).catch(err => {
        this.$message.error('更新失败')
      })
    },
    updateWeather(id, status) {
      api.updateBatchWeather(id, status).then(data => {
        this.$message.success('天气更新成功')
        this.loadData()
      }).catch(err => {
        this.$message.error('更新失败')
      })
    }
  }
}
</script>

<style scoped>
.batches {
  padding: 0;
}
</style>
