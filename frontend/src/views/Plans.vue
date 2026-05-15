<template>
  <div class="plans">
    <h2>采摘计划</h2>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="4">
        <el-button type="primary" @click="showAddDialog">新增计划</el-button>
      </el-col>
      <el-col :span="4">
        <el-button type="warning" @click="showCompensationDialog">延期补偿</el-button>
      </el-col>
      <el-col :span="8" style="text-align: right;">
        <span style="margin-right: 20px;">可用工人: {{ availableWorkers }} 人</span>
        <span>已锁定人力: {{ lockedWorkers }} 人</span>
      </el-col>
    </el-row>
    <el-table :data="plans" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="planNo" label="计划编号" width="150"></el-table-column>
      <el-table-column prop="batchNo" label="批次编号" width="100"></el-table-column>
      <el-table-column prop="planDate" label="计划日期" width="120"></el-table-column>
      <el-table-column prop="planQuantity" label="计划数量(kg)" width="120"></el-table-column>
      <el-table-column prop="requiredWorkers" label="所需工人" width="80"></el-table-column>
      <el-table-column prop="assignedWorkers" label="已分配" width="80"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag type="info" v-if="scope.row.status === 'DRAFT'">草稿</el-tag>
          <el-tag type="warning" v-else-if="scope.row.status === 'CONFIRMED'">已确认</el-tag>
          <el-tag type="primary" v-else-if="scope.row.status === 'IN_PROGRESS'">进行中</el-tag>
          <el-tag type="success" v-else-if="scope.row.status === 'COMPLETED'">已完成</el-tag>
          <el-tag type="danger" v-else>已取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template slot-scope="scope">
          <el-button size="mini" type="success" @click="confirmPlan(scope.row.id)" v-if="scope.row.status === 'DRAFT'">确认</el-button>
          <el-button size="mini" type="primary" @click="startPlan(scope.row.id)" v-if="scope.row.status === 'CONFIRMED'">开始采摘</el-button>
          <el-button size="mini" type="success" @click="completePlan(scope.row.id)" v-if="scope.row.status === 'IN_PROGRESS'">完成</el-button>
          <el-button size="mini" type="danger" @click="cancelPlan(scope.row.id)" v-if="scope.row.status !== 'COMPLETED' && scope.row.status !== 'CANCELLED'">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增采摘计划" :visible.sync="dialogVisible" width="600px">
      <el-form :model="planForm" label-width="100px">
        <el-form-item label="选择批次" required>
          <el-select v-model="planForm.batchId" placeholder="请选择批次" style="width: 100%;">
            <el-option v-for="batch in batches" :key="batch.id" :value="batch.id">
              <span>{{ batch.batchNo }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px;">
                {{ batch.fruitType }} - 可用{{ batch.availableYield }}kg - 产能{{ batch.harvestCapacity }}kg
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="计划日期" required>
          <el-date-picker v-model="planForm.planDate" type="date" value-format="yyyy-MM-dd" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="计划数量" required>
          <el-input-number v-model="planForm.planQuantity" :min="0" :max="maxPlanQuantity" style="width: 100%;"></el-input-number>
          <span v-if="selectedBatch" style="margin-left: 10px; color: #8492a6;">
            最大可采摘: {{ selectedBatch.harvestCapacity }}kg
          </span>
        </el-form-item>
        <el-form-item label="所需工人" required>
          <el-input-number v-model="planForm.requiredWorkers" :min="0" :max="availableWorkers" style="width: 100%;"></el-input-number>
          <span style="margin-left: 10px; color: #8492a6;">可用工人: {{ availableWorkers }}人</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="planForm.remark" type="textarea" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addPlan" :disabled="!canCreatePlan">确 定</el-button>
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
  name: 'Plans',
  data() {
    return {
      plans: [],
      batches: [],
      orders: [],
      dialogVisible: false,
      compensationDialogVisible: false,
      totalWorkers: 20,
      planForm: {
        batchId: '',
        planDate: '',
        planQuantity: 0,
        requiredWorkers: 0,
        remark: ''
      },
      compensationForm: {
        orderId: '',
        amount: 0,
        reason: ''
      }
    }
  },
  computed: {
    lockedWorkers() {
      return this.plans
        .filter(p => p.status === 'CONFIRMED' || p.status === 'IN_PROGRESS')
        .reduce((sum, p) => sum + (p.assignedWorkers || 0), 0)
    },
    availableWorkers() {
      return this.totalWorkers - this.lockedWorkers
    },
    selectedBatch() {
      return this.batches.find(b => b.id === this.planForm.batchId)
    },
    maxPlanQuantity() {
      return this.selectedBatch ? this.selectedBatch.harvestCapacity : 0
    },
    canCreatePlan() {
      if (!this.planForm.batchId || !this.planForm.planDate) return false
      if (this.planForm.planQuantity <= 0 || this.planForm.requiredWorkers <= 0) return false
      if (this.selectedBatch && this.planForm.planQuantity > this.selectedBatch.harvestCapacity) return false
      if (this.planForm.requiredWorkers > this.availableWorkers) return false
      return true
    }
  },
  mounted() {
    this.loadData()
    this.loadBatches()
    this.loadOrders()
  },
  methods: {
    loadData() {
      api.getPlans().then(data => {
        this.plans = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    },
    loadBatches() {
      api.getBatches().then(data => {
        this.batches = data
      }).catch(err => {})
    },
    loadOrders() {
      api.getOrders().then(data => {
        this.orders = data
      }).catch(err => {})
    },
    showAddDialog() {
      this.planForm = {
        batchId: '',
        planDate: '',
        planQuantity: 0,
        requiredWorkers: 0,
        remark: ''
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
    addPlan() {
      api.createPlan(this.planForm).then(data => {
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
    confirmPlan(id) {
      api.confirmPlan(id).then(data => {
        this.$message.success('计划已确认，人力已锁定')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '操作失败')
      })
    },
    startPlan(id) {
      api.startPlan(id).then(data => {
        this.$message.success('开始采摘')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '操作失败')
      })
    },
    completePlan(id) {
      api.completePlan(id).then(data => {
        this.$message.success('采摘完成，人力已释放')
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '操作失败')
      })
    },
    cancelPlan(id) {
      this.$confirm('确认取消该计划? 将释放已锁定的人力', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        api.cancelPlan(id).then(data => {
          this.$message.success('计划已取消，人力已释放')
          this.loadData()
        }).catch(err => {
          this.$message.error(err.message || '取消失败')
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.plans {
  padding: 0;
}
</style>
