<template>
  <div class="maturity">
    <h2>成熟度检查</h2>
    <el-button type="primary" @click="showAddDialog">新增检查</el-button>
    <el-table :data="checks" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="batchNo" label="批次编号" width="120"></el-table-column>
      <el-table-column prop="maturityLevel" label="成熟度等级" width="120">
        <template slot-scope="scope">
          <el-tag>{{ scope.row.maturityLevel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="maturityPercentage" label="成熟度(%)" width="100"></el-table-column>
      <el-table-column prop="checker" label="检查人" width="100"></el-table-column>
      <el-table-column prop="checkResult" label="检查结果" width="150"></el-table-column>
      <el-table-column prop="remark" label="备注" width="150"></el-table-column>
      <el-table-column prop="checkTime" label="检查时间" width="160"></el-table-column>
    </el-table>

    <el-dialog title="新增成熟度检查" :visible.sync="dialogVisible" width="500px">
      <el-form :model="checkForm" label-width="100px">
        <el-form-item label="批次ID">
          <el-select v-model="checkForm.batchId" placeholder="请选择批次">
            <el-option v-for="batch in batches" :key="batch.id" :label="batch.batchNo" :value="batch.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="成熟度等级">
          <el-select v-model="checkForm.maturityLevel" placeholder="请选择">
            <el-option label="未成熟" value="IMMATURE"></el-option>
            <el-option label="接近成熟" value="NEAR_MATURE"></el-option>
            <el-option label="部分成熟" value="PARTIALLY_MATURE"></el-option>
            <el-option label="完全成熟" value="FULLY_MATURE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="成熟度百分比">
          <el-input-number v-model="checkForm.maturityPercentage" :min="0" :max="100"></el-input-number>
        </el-form-item>
        <el-form-item label="检查人">
          <el-input v-model="checkForm.checker"></el-input>
        </el-form-item>
        <el-form-item label="检查结果">
          <el-input v-model="checkForm.checkResult"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="checkForm.remark" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="addCheck">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Maturity',
  data() {
    return {
      checks: [],
      batches: [],
      dialogVisible: false,
      checkForm: {
        batchId: '',
        maturityLevel: '',
        maturityPercentage: 0,
        checker: '',
        checkResult: '',
        remark: ''
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadBatches()
  },
  methods: {
    loadData() {
      api.getMaturityChecks().then(data => {
        this.checks = data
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
      this.checkForm = {
        batchId: '',
        maturityLevel: '',
        maturityPercentage: 0,
        checker: '',
        checkResult: '',
        remark: ''
      }
      this.dialogVisible = true
    },
    addCheck() {
      api.createMaturityCheck(this.checkForm).then(data => {
        this.$message.success('创建成功')
        this.dialogVisible = false
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '创建失败')
      })
    }
  }
}
</script>

<style scoped>
.maturity {
  padding: 0;
}
</style>
