<template>
  <div class="page-container">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名/病历号/诊断" style="width:220px" clearable @keyup.enter="load" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width:120px">
        <el-option label="在院" value="IN_HOSPITAL" />
        <el-option label="出院" value="DISCHARGED" />
      </el-select>
      <el-select v-model="query.source" placeholder="来源" clearable style="width:130px">
        <el-option label="本科" value="INPATIENT" />
        <el-option label="门诊" value="OUTPATIENT" />
        <el-option label="会诊" value="CONSULT" />
        <el-option label="外病区" value="OTHER_WARD" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <div class="spacer" />
      <el-radio-group v-model="viewMode">
        <el-radio-button value="card">卡片</el-radio-button>
        <el-radio-button value="list">列表</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="viewMode === 'card'">
      <el-row :gutter="12">
        <el-col :span="6" v-for="p in records" :key="p.id" style="margin-bottom:12px">
          <el-card shadow="hover" class="pcard" @click="openDetail(p)">
            <div class="pc-head">
              <span class="pc-name">{{ p.name }}</span>
              <el-tag size="small" :type="p.gender === '男' ? 'primary' : 'danger'">{{ p.gender }} {{ p.age }}岁</el-tag>
            </div>
            <div class="pc-row">病历号: {{ p.patientNo }}</div>
            <div class="pc-row">床号: {{ p.bedNo }} · {{ p.deptName }}</div>
            <div class="pc-row diag">{{ p.diagnosis }}</div>
            <div class="pc-foot">
              <el-tag size="small" :type="sourceTag(p.source)">{{ sourceText(p.source) }}</el-tag>
              <span>负责人: {{ p.chargeName || '-' }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-table v-else :data="records" border stripe>
      <el-table-column prop="patientNo" label="病历号" width="120" />
      <el-table-column prop="name" label="姓名" width="90" />
      <el-table-column prop="gender" label="性别" width="60" />
      <el-table-column prop="age" label="年龄" width="60" />
      <el-table-column prop="bedNo" label="床号" width="80" />
      <el-table-column prop="deptName" label="科室" width="110" />
      <el-table-column prop="diagnosis" label="诊断" show-overflow-tooltip />
      <el-table-column label="来源" width="90">
        <template #default="{ row }"><el-tag size="small" :type="sourceTag(row.source)">{{ sourceText(row.source) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="chargeName" label="负责人" width="100" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }"><el-button link type="primary" @click="openDetail(row)">详情</el-button></template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
      :total="total" :current-page="query.current" :page-size="query.size" @current-change="onPage" />

    <el-drawer v-model="drawer" :title="current.name + ' 康复档案'" size="46%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="病历号">{{ current.patientNo }}</el-descriptions-item>
        <el-descriptions-item label="性别/年龄">{{ current.gender }} / {{ current.age }}</el-descriptions-item>
        <el-descriptions-item label="床号">{{ current.bedNo }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ current.deptName }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ current.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="入院时间" :span="2">{{ current.admitTime }}</el-descriptions-item>
      </el-descriptions>

      <div class="sec-title">
        <span>负责人 (1.10)</span>
        <el-button size="small" type="primary" @click="addAssign">添加</el-button>
      </div>
      <el-table :data="assignments" size="small" border>
        <el-table-column label="角色" width="140">
          <template #default="{ row }">{{ roleText(row.roleType) }}</template>
        </el-table-column>
        <el-table-column prop="therapistName" label="治疗师" />
        <el-table-column prop="treatGroup" label="治疗组" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }"><el-button link type="danger" @click="delAssign(row)">删除</el-button></template>
        </el-table-column>
      </el-table>

      <div class="sec-title"><span>治疗记录</span></div>
      <el-timeline>
        <el-timeline-item v-for="e in execs" :key="e.id" :timestamp="e.executeTime" placement="top">
          <el-tag size="small" :type="e.execStatus === 'DONE' ? 'success' : 'info'">{{ e.execStatus === 'DONE' ? '已做' : '未做' }}</el-tag>
          {{ e.itemName }} · {{ e.therapistName }}
          <div style="color:#909399;font-size:12px">{{ e.treatRecord }}</div>
        </el-timeline-item>
        <el-empty v-if="!execs.length" description="暂无治疗记录" :image-size="60" />
      </el-timeline>
    </el-drawer>

    <el-dialog v-model="assignDialog" title="添加负责人" width="420px">
      <el-form label-width="80px">
        <el-form-item label="角色">
          <el-select v-model="assignForm.roleType" style="width:100%">
            <el-option label="主要负责人" value="MAIN" />
            <el-option label="治疗组负责人" value="GROUP_LEADER" />
            <el-option label="首诊治疗师" value="FIRST_DIAG" />
            <el-option label="管床治疗师" value="BED_MANAGER" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗师">
          <el-select v-model="assignForm.therapistId" style="width:100%">
            <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗组">
          <el-input v-model="assignForm.treatGroup" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { pagePatient, getAssignments, saveAssignment, removeAssignment } from '@/api/patient'
import { executionByPatient } from '@/api/execution'
import { listTherapists } from '@/api/common'

const viewMode = ref('card')
const query = reactive({ current: 1, size: 8, keyword: '', status: '', source: '' })
const records = ref([])
const total = ref(0)
const drawer = ref(false)
const current = ref({})
const assignments = ref([])
const execs = ref([])
const therapists = ref([])
const assignDialog = ref(false)
const assignForm = reactive({ patientId: null, roleType: 'MAIN', therapistId: null, treatGroup: '' })

async function load() {
  const res = await pagePatient(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }

async function openDetail(p) {
  current.value = p
  drawer.value = true
  const [a, e] = await Promise.all([getAssignments(p.id), executionByPatient(p.id)])
  assignments.value = a.data
  execs.value = e.data
}

function addAssign() {
  assignForm.patientId = current.value.id
  assignForm.roleType = 'MAIN'
  assignForm.therapistId = null
  assignForm.treatGroup = ''
  assignDialog.value = true
}
async function saveAssign() {
  if (!assignForm.therapistId) return ElMessage.warning('请选择治疗师')
  await saveAssignment({ ...assignForm })
  ElMessage.success('已保存')
  assignDialog.value = false
  assignments.value = (await getAssignments(current.value.id)).data
}
async function delAssign(row) {
  await removeAssignment(row.id)
  assignments.value = (await getAssignments(current.value.id)).data
}

const sourceMap = { INPATIENT: '本科', OUTPATIENT: '门诊', CONSULT: '会诊', OTHER_WARD: '外病区', OTHER: '外院' }
const sourceText = (s) => sourceMap[s] || s
const sourceTag = (s) => ({ INPATIENT: 'primary', OUTPATIENT: 'success', CONSULT: 'warning', OTHER_WARD: 'info' }[s] || 'info')
const roleMap = { MAIN: '主要负责人', GROUP_LEADER: '治疗组负责人', FIRST_DIAG: '首诊治疗师', BED_MANAGER: '管床治疗师' }
const roleText = (r) => roleMap[r] || r

onMounted(async () => {
  await load()
  therapists.value = (await listTherapists()).data
})
</script>

<style scoped>
.pcard { cursor: pointer; }
.pc-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.pc-name { font-size: 17px; font-weight: bold; }
.pc-row { color: #606266; font-size: 13px; line-height: 1.8; }
.pc-row.diag { color: #303133; min-height: 38px; }
.pc-foot { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; font-size: 12px; color: #909399; }
.sec-title { display: flex; justify-content: space-between; align-items: center; margin: 18px 0 10px; font-weight: bold; border-left: 3px solid #1e88e5; padding-left: 8px; }
</style>
