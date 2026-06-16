<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="6"><div class="stat-card" style="background:linear-gradient(135deg,#43a047,#2e7d32)"><div class="num">{{ monitor.successCount || 0 }}</div><div>推送成功</div></div></el-col>
      <el-col :span="6"><div class="stat-card" style="background:linear-gradient(135deg,#e53935,#c62828)"><div class="num">{{ monitor.failCount || 0 }}</div><div>推送失败</div></div></el-col>
      <el-col :span="6"><div class="stat-card" style="background:linear-gradient(135deg,#fb8c00,#ef6c00)"><div class="num">{{ monitor.pendingCount || 0 }}</div><div>待推送</div></div></el-col>
      <el-col :span="6"><div class="stat-card" style="background:linear-gradient(135deg,#1e88e5,#1565c0)"><div class="num">¥{{ recon.netAmount || 0 }}</div><div>今日净收费</div></div></el-col>
    </el-row>

    <div class="toolbar" style="margin-top:16px">
      <el-button type="warning" @click="retry">重推失败/待推送</el-button>
      <el-button @click="load">刷新</el-button>
      <el-tag type="info">6.7 实时费用监控: 核对推送成功/失败列表, 失败附原因可溯源</el-tag>
    </div>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><el-tag type="danger">失败列表 (含失败原因)</el-tag></template>
          <el-table :data="monitor.failList" size="small" border height="320">
            <el-table-column prop="patientName" label="患者" width="80" />
            <el-table-column prop="itemName" label="项目" />
            <el-table-column prop="amount" label="金额" width="80" />
            <el-table-column prop="failReason" label="失败原因" show-overflow-tooltip />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><el-tag type="success">成功列表</el-tag></template>
          <el-table :data="monitor.successList" size="small" border height="320">
            <el-table-column prop="patientName" label="患者" width="80" />
            <el-table-column prop="itemName" label="项目" />
            <el-table-column prop="amount" label="金额" width="80" />
            <el-table-column label="类型" width="80">
              <template #default="{ row }"><el-tag size="small" :type="row.feeType === 'REFUND' ? 'warning' : 'success'">{{ row.feeType === 'REFUND' ? '退费' : '计费' }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button v-if="row.feeType === 'CHARGE'" link type="danger" @click="refund(row)">退费</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { feeMonitor, retryFee, refundFee, feeReconciliation } from '@/api/fee'

const monitor = ref({})
const recon = ref({})

async function load() {
  monitor.value = (await feeMonitor()).data
  recon.value = (await feeReconciliation()).data
}
async function retry() {
  const res = await retryFee()
  ElMessage.success(`已重推 ${res.data} 条`)
  load()
}
async function refund(row) {
  const { value } = await ElMessageBox.prompt('退费备注', '退费', { inputPlaceholder: '请输入退费原因' })
  await refundFee(row.id, value)
  ElMessage.success('退费已提交')
  load()
}

onMounted(load)
</script>

<style scoped>
.stat-card .num { font-size: 30px; font-weight: bold; }
</style>
