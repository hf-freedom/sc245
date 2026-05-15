<template>
  <div class="abnormals">
    <h2>异常记录</h2>
    <el-table :data="abnormals" border style="width: 100%; margin-top: 20px">
      <el-table-column prop="type" label="异常类型" width="120">
        <template slot-scope="scope">
          <el-tag type="danger" v-if="scope.row.type === 'INSUFFICIENT_YIELD'">产量不足</el-tag>
          <el-tag type="warning" v-else-if="scope.row.type === 'WEATHER_DELAY'">天气延期</el-tag>
          <el-tag type="info" v-else-if="scope.row.type === 'QUALITY_FAILED'">品控不合格</el-tag>
          <el-tag v-else>用户退款</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="relatedId" label="关联ID" width="150"></el-table-column>
      <el-table-column prop="relatedType" label="关联类型" width="100"></el-table-column>
      <el-table-column prop="description" label="描述" width="250"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag type="warning" v-if="scope.row.status === 'PENDING'">待处理</el-tag>
          <el-tag type="success" v-else>已处理</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handler" label="处理人" width="100"></el-table-column>
      <el-table-column prop="handleResult" label="处理结果" width="150"></el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="160"></el-table-column>
      <el-table-column label="操作" width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="primary" @click="showHandleDialog(scope.row.id)" v-if="scope.row.status === 'PENDING'">处理</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="处理异常" :visible.sync="dialogVisible" width="500px">
      <el-form :model="handleForm" label-width="100px">
        <el-form-item label="处理人">
          <el-input v-model="handleForm.handler"></el-input>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input v-model="handleForm.handleResult" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleAbnormal">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Abnormals',
  data() {
    return {
      abnormals: [],
      dialogVisible: false,
      currentId: '',
      handleForm: {
        handler: '',
        handleResult: ''
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      api.getAbnormals().then(data => {
        this.abnormals = data
      }).catch(err => {
        this.$message.error('加载数据失败')
      })
    },
    showHandleDialog(id) {
      this.currentId = id
      this.handleForm = {
        handler: '',
        handleResult: ''
      }
      this.dialogVisible = true
    },
    handleAbnormal() {
      api.handleAbnormal(this.currentId, this.handleForm.handler, this.handleForm.handleResult).then(data => {
        this.$message.success('处理成功')
        this.dialogVisible = false
        this.loadData()
      }).catch(err => {
        this.$message.error(err.message || '处理失败')
      })
    }
  }
}
</script>

<style scoped>
.abnormals {
  padding: 0;
}
</style>
