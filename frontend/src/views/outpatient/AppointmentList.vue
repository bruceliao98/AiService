<template>
  <div class="page-container">
    <div class="toolbar">
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" clearable @change="load" />
      <el-select v-model="status" placeholder="状态" clearable style="width:120px" @change="load">
        <el-option label="已预约" value="BOOKED" /><el-option label="已到" value="ARRIVED" />
        <el-option label="完成" value="DONE" /><el-option label="取消" value="CANCEL" />
      </el-select>
      <el-button type="primary" @click="openAdd">新建预约</el-button>
      <div class="spacer" />
      <el-tag type="info">门诊随到随治: 预约 → 到院签到 → 治疗完成</el-tag>
    </div>

    <el-table :data="records" border stripe>
      <el-table-column prop="appointDate" label="预约日期" width="120" />
      <el-table-column prop="appointTime" label="时间" width="90" />
      <el-table-column prop="patientName" label="患者" width="100" />
      <el-table-column prop="itemName" label="治疗项目" min-width="140" />
      <el-table-column prop="therapistName" label="治疗师" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag size="small" :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button v-if="row.status === 'BOOKED'" link type="success" @click="setStatus(row, 'ARRIVED')">签到</el-button>
          <el-button v-if="row.status === 'ARRIVED'" link type="primary" @click="setStatus(row, 'DONE')">完成</el-button>
          <el-button v-if="row.status !== 'DONE'" link type="info" @click="setStatus(row, 'CANCEL')">取消</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
      :total="total" :current-page="current" :page-size="10" @current-change="(p) => { current = p; load() }" />

    <el-dialog v-model="dialog" title="新建门诊预约" width="460px">
      <el-form label-width="90px">
        <el-form-item label="门诊患者">
          <el-select v-model="form.patientId" filterable style="width:100%">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name} (${p.patientNo})`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗项目">
          <el-select v-model="form.itemId" filterable style="width:100%">
            <el-option v-for="it in items" :key="it.id" :label="it.itemName" :value="it.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗师">
          <el-select v-model="form.therapistId" style="width:100%">
            <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期"><el-date-picker v-model="form.appointDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="预约时间"><el-time-select v-model="form.appointTime" start="08:00" step="00:30" end="17:30" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pageAppointment, createAppointment, apptStatus, removeAppointment, outpatients } from '@/api/outpatient'
import { listTherapists } from '@/api/common'
import { listItems } from '@/api/order'

const date = ref('')
const status = ref('')
const records = ref([])
const total = ref(0)
const current = ref(1)
const dialog = ref(false)
const form = reactive({ patientId: null, itemId: null, therapistId: null, appointDate: '', appointTime: '08:00' })
const patients = ref([])
const therapists = ref([])
const items = ref([])

async function load() {
  const res = await pageAppointment({ current: current.value, size: 10, date: date.value || undefined, status: status.value || undefined })
  records.value = res.data.records
  total.value = res.data.total
}
function openAdd() {
  Object.assign(form, { patientId: null, itemId: null, therapistId: therapists.value[0]?.id, appointDate: new Date().toISOString().slice(0, 10), appointTime: '08:00' })
  dialog.value = true
}
async function save() {
  if (!form.patientId) return ElMessage.warning('请选择患者')
  await createAppointment({ ...form })
  ElMessage.success('预约成功')
  dialog.value = false
  load()
}
async function setStatus(row, s) { await apptStatus(row.id, s); load() }
async function del(row) { await removeAppointment(row.id); load() }

const statusMap = { BOOKED: '已预约', ARRIVED: '已到', DONE: '完成', CANCEL: '取消' }
const statusText = (s) => statusMap[s] || s
const statusTag = (s) => ({ BOOKED: 'primary', ARRIVED: 'warning', DONE: 'success', CANCEL: 'info' }[s] || 'info')

onMounted(async () => {
  therapists.value = (await listTherapists()).data
  items.value = (await listItems()).data
  patients.value = (await outpatients()).data
  load()
})
</script>
