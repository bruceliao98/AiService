<template>
  <div class="page-container">
    <div class="toolbar">
      <el-button type="primary" @click="openCreate">新建查房</el-button>
      <el-select v-model="status" placeholder="状态" clearable style="width:130px" @change="load">
        <el-option label="计划" value="PLAN" />
        <el-option label="进行中" value="DOING" />
        <el-option label="已完成" value="DONE" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="records" border stripe>
      <el-table-column prop="roundNo" label="查房单号" width="180" />
      <el-table-column prop="title" label="主题" />
      <el-table-column prop="roundDate" label="查房日期" width="120" />
      <el-table-column prop="leaderName" label="负责人" width="100" />
      <el-table-column prop="patientCount" label="患者数" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="openManage(row)">查房</el-button>
          <el-button link type="success" @click="printRound(row)">打印安排表</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
      :total="total" :current-page="current" :page-size="size" @current-change="onPage" />

    <!-- 新建查房 -->
    <el-dialog v-model="createDialog" title="新建查房" width="640px">
      <el-form label-width="90px">
        <el-form-item label="查房主题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="查房日期">
          <el-date-picker v-model="form.roundDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="选择患者">
          <el-select v-model="form.patientIds" multiple filterable style="width:100%" placeholder="可多选(顺序即查房顺序)">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name} (${p.bedNo})`" :value="p.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialog = false">取消</el-button>
        <el-button type="primary" @click="doCreate">创建</el-button>
      </template>
    </el-dialog>

    <!-- 查房管理 -->
    <el-drawer v-model="manageDrawer" :title="`查房: ${currentRound.title || ''}`" size="60%">
      <div class="toolbar">
        <el-tag>顺序可拖动调整</el-tag>
        <div class="spacer" />
        <el-button size="small" @click="setStatus('DOING')">开始查房</el-button>
        <el-button size="small" type="success" @click="setStatus('DONE')">结束并留档</el-button>
      </div>
      <el-table :data="details" border row-key="id">
        <el-table-column label="顺序" width="70">
          <template #default="{ $index }">{{ $index + 1 }}</template>
        </el-table-column>
        <el-table-column prop="patientName" label="患者" width="90" />
        <el-table-column prop="bedNo" label="床号" width="70" />
        <el-table-column prop="diagnosis" label="诊断" show-overflow-tooltip />
        <el-table-column label="查房记录" min-width="200">
          <template #default="{ row }">
            <el-input v-model="row.roundRecord" type="textarea" :rows="1" placeholder="录入查房意见" @blur="saveRecord(row)" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.finished ? 'success' : 'info'">{{ row.finished ? '已查' : '待查' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="finish(row)">完成</el-button>
            <el-button link type="danger" @click="removeDetail(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  pageWardRound, createWardRound, wardRoundDetails, wardRoundSaveRecord,
  wardRoundRemoveDetail, wardRoundUpdateStatus, pagePatient
} from '@/api/patient'

const records = ref([])
const total = ref(0)
const current = ref(1)
const size = ref(10)
const status = ref('')
const patients = ref([])
const createDialog = ref(false)
const form = reactive({ title: '', roundDate: '', patientIds: [] })
const manageDrawer = ref(false)
const currentRound = ref({})
const details = ref([])

async function load() {
  const res = await pageWardRound({ current: current.value, size: size.value, status: status.value })
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { current.value = p; load() }

async function openCreate() {
  form.title = '康复科治疗组查房'
  form.roundDate = new Date().toISOString().slice(0, 10)
  form.patientIds = []
  if (!patients.value.length) patients.value = (await pagePatient({ current: 1, size: 100, status: 'IN_HOSPITAL' })).data.records
  createDialog.value = true
}
async function doCreate() {
  if (!form.patientIds.length) return ElMessage.warning('请选择患者')
  await createWardRound({ round: { title: form.title, roundDate: form.roundDate }, patientIds: form.patientIds })
  ElMessage.success('查房已创建')
  createDialog.value = false
  load()
}

async function openManage(row) {
  currentRound.value = row
  manageDrawer.value = true
  details.value = (await wardRoundDetails(row.id)).data
}
async function saveRecord(row) {
  await wardRoundSaveRecord({ detailId: row.id, record: row.roundRecord, finished: false })
}
async function finish(row) {
  await wardRoundSaveRecord({ detailId: row.id, record: row.roundRecord, finished: true })
  row.finished = 1
  ElMessage.success('已完成')
}
async function removeDetail(row) {
  await wardRoundRemoveDetail(row.id)
  details.value = (await wardRoundDetails(currentRound.value.id)).data
}
async function setStatus(s) {
  await wardRoundUpdateStatus(currentRound.value.id, s)
  ElMessage.success(s === 'DONE' ? '查房已结束并留档' : '已开始查房')
  load()
}

function printRound(row) {
  wardRoundDetails(row.id).then((res) => {
    const list = res.data
    const rows = list.map((d, i) => `<tr><td>${i + 1}</td><td>${d.patientName}</td><td>${d.bedNo || ''}</td><td>${d.patientNo}</td><td>${d.diagnosis || ''}</td><td></td></tr>`).join('')
    const html = `<html><head><meta charset="utf-8"><title>查房安排表</title>
      <style>body{font-family:'Microsoft YaHei'}h2{text-align:center}table{width:100%;border-collapse:collapse}td,th{border:1px solid #333;padding:6px;font-size:13px}</style>
      </head><body><h2>${row.title} - 查房安排表</h2>
      <p>查房日期: ${row.roundDate} &nbsp; 负责人: ${row.leaderName || ''}</p>
      <table><thead><tr><th>顺序</th><th>患者</th><th>床号</th><th>病历号</th><th>诊断</th><th>查房记录</th></tr></thead>
      <tbody>${rows}</tbody></table></body></html>`
    const w = window.open('', '_blank')
    w.document.write(html)
    w.document.close()
    w.print()
  })
}

const statusMap = { PLAN: '计划', DOING: '进行中', DONE: '已完成' }
const statusText = (s) => statusMap[s] || s
const statusTag = (s) => ({ PLAN: 'info', DOING: 'warning', DONE: 'success' }[s] || 'info')

onMounted(load)
</script>
