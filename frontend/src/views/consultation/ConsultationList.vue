<template>
  <div class="page-container">
    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" clearable style="width:130px" @change="load">
        <el-option label="申请" value="APPLY" /><el-option label="已分配" value="ASSIGNED" />
        <el-option label="治疗中" value="DOING" /><el-option label="完成" value="DONE" />
      </el-select>
      <el-button type="primary" @click="openAdd">登记会诊</el-button>
      <el-button type="warning" :disabled="!selected.length" @click="openBatch">批量分配 ({{ selected.length }})</el-button>
      <div class="spacer" />
      <el-tag type="info">全院需康复治疗患者会诊统一管理</el-tag>
    </div>

    <el-table :data="records" border stripe @selection-change="(v) => selected = v">
      <el-table-column type="selection" width="45" :selectable="(r) => r.status === 'APPLY'" />
      <el-table-column prop="patientName" label="患者" width="100" />
      <el-table-column prop="fromDeptName" label="申请科室" width="140" />
      <el-table-column prop="applyReason" label="会诊事由" min-width="180" show-overflow-tooltip />
      <el-table-column prop="applyTime" label="申请时间" width="160" />
      <el-table-column prop="assignedTherapistName" label="分配治疗师" width="110" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag size="small" :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 'APPLY'" link type="primary" @click="openAssign(row)">分配</el-button>
          <el-button v-if="row.status === 'ASSIGNED'" link type="success" @click="setStatus(row, 'DOING')">开始治疗</el-button>
          <el-button v-if="row.status === 'DOING'" link type="warning" @click="setStatus(row, 'DONE')">结束</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
      :total="total" :current-page="current" :page-size="10" @current-change="(p) => { current = p; load() }" />

    <el-dialog v-model="dialog" title="登记会诊" width="460px">
      <el-form label-width="90px">
        <el-form-item label="患者">
          <el-select v-model="form.patientId" filterable style="width:100%">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name} (${p.patientNo})`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请科室"><el-input v-model="form.fromDeptName" /></el-form-item>
        <el-form-item label="会诊事由"><el-input v-model="form.applyReason" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignDialog" title="分配治疗师" width="380px">
      <el-select v-model="assignTherapist" placeholder="选择治疗师" style="width:100%">
        <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
      </el-select>
      <template #footer>
        <el-button @click="assignDialog = false">取消</el-button>
        <el-button type="primary" @click="doAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pageConsultation, createConsultation, assignConsultation, batchAssignConsultation, consultStatus } from '@/api/consultation'
import { pagePatient } from '@/api/patient'
import { listTherapists } from '@/api/common'

const status = ref('')
const records = ref([])
const total = ref(0)
const current = ref(1)
const selected = ref([])
const dialog = ref(false)
const form = reactive({ patientId: null, fromDeptName: '', applyReason: '' })
const patients = ref([])
const therapists = ref([])
const assignDialog = ref(false)
const assignTherapist = ref(null)
const assignTarget = ref(null)
const batchMode = ref(false)

async function load() {
  const res = await pageConsultation({ current: current.value, size: 10, status: status.value || undefined })
  records.value = res.data.records
  total.value = res.data.total
}
function openAdd() { Object.assign(form, { patientId: null, fromDeptName: '', applyReason: '' }); dialog.value = true }
async function save() {
  if (!form.patientId) return ElMessage.warning('请选择患者')
  await createConsultation({ ...form, applyTime: new Date().toISOString() })
  ElMessage.success('已登记')
  dialog.value = false
  load()
}
function openAssign(row) { assignTarget.value = row; batchMode.value = false; assignTherapist.value = null; assignDialog.value = true }
function openBatch() { batchMode.value = true; assignTherapist.value = null; assignDialog.value = true }
async function doAssign() {
  if (!assignTherapist.value) return ElMessage.warning('请选择治疗师')
  if (batchMode.value) {
    const res = await batchAssignConsultation(assignTherapist.value, selected.value.map((s) => s.id))
    ElMessage.success(`已批量分配 ${res.data} 条`)
  } else {
    await assignConsultation(assignTarget.value.id, assignTherapist.value)
    ElMessage.success('已分配')
  }
  assignDialog.value = false
  load()
}
async function setStatus(row, s) { await consultStatus(row.id, s); load() }

const statusMap = { APPLY: '申请', ASSIGNED: '已分配', DOING: '治疗中', DONE: '完成' }
const statusText = (s) => statusMap[s] || s
const statusTag = (s) => ({ APPLY: 'info', ASSIGNED: 'primary', DOING: 'warning', DONE: 'success' }[s] || 'info')

onMounted(async () => {
  therapists.value = (await listTherapists()).data
  patients.value = (await pagePatient({ current: 1, size: 100 })).data.records
  load()
})
</script>
