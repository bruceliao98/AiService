<template>
  <div class="page-container">
    <div class="toolbar">
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" :clearable="false" @change="load" />
      <el-select v-model="filter.therapistId" placeholder="按治疗师" clearable style="width:140px" @change="load">
        <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
      </el-select>
      <el-select v-model="filter.roomId" placeholder="按治疗室" clearable style="width:150px" @change="load">
        <el-option v-for="r in rooms" :key="r.id" :label="r.roomName" :value="r.id" />
      </el-select>
      <el-button type="primary" @click="openAdd">新增排程</el-button>
      <div class="spacer" />
      <el-tag type="success" effect="plain">手工</el-tag>
      <el-tag type="info" effect="plain">非手工(器械)</el-tag>
      <el-button type="warning" plain @click="openContinue">指定日期自动延续</el-button>
    </div>

    <el-table :data="list" border stripe :row-class-name="rowClass">
      <el-table-column prop="startTime" label="开始" width="80" />
      <el-table-column prop="endTime" label="结束" width="80" />
      <el-table-column prop="patientName" label="患者" width="90" />
      <el-table-column prop="bedNo" label="床号" width="70" />
      <el-table-column prop="itemName" label="治疗项目" min-width="150">
        <template #default="{ row }">
          {{ row.itemName }}
          <el-tag size="small" :type="row.isManual ? 'success' : 'info'">{{ row.isManual ? '手工' : '器械' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="therapistName" label="治疗师" width="100" />
      <el-table-column prop="roomName" label="治疗室" width="120" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }"><el-tag size="small" :type="row.orderType === 'LONG' ? '' : 'warning'">{{ row.orderType === 'LONG' ? '长嘱' : '临嘱' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }"><el-tag size="small" :type="row.status === 'EXECUTED' ? 'success' : 'primary'">{{ row.status === 'EXECUTED' ? '已执行' : '已排' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'EXECUTED'" link type="danger" @click="cancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增排程 -->
    <el-dialog v-model="addDialog" title="新增排程" width="560px">
      <el-form label-width="90px">
        <el-form-item label="患者">
          <el-select v-model="form.patientId" filterable style="width:100%" @change="onPatientChange">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name} (${p.bedNo})`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗项目">
          <el-select v-model="form.itemId" filterable style="width:100%" @change="onItemChange">
            <el-option v-for="it in items" :key="it.id" :label="`${it.itemName} (${it.isManual ? '手工' : '器械'}, ${it.stdMinutes}min)`" :value="it.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗师">
          <el-select v-model="form.therapistId" style="width:100%">
            <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="治疗室">
          <el-select v-model="form.roomId" clearable style="width:100%">
            <el-option v-for="r in rooms" :key="r.id" :label="r.roomName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间">
          <el-time-select v-model="form.startTime" start="08:00" step="00:30" end="18:00" placeholder="开始" style="width:46%" @change="onItemChange" />
          <span style="margin:0 6px">~</span>
          <el-input v-model="form.endTime" style="width:40%" readonly placeholder="自动" />
        </el-form-item>
        <el-form-item label="时长(分)"><el-input-number v-model="form.duration" :min="10" :step="10" @change="recalcEnd" /></el-form-item>
        <el-form-item label="治疗说明"><el-input v-model="form.treatDesc" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <el-alert v-if="conflicts.length" type="error" :closable="false" style="margin-bottom:8px">
        <div v-for="(c, i) in conflicts" :key="i">⚠ {{ c.message }}</div>
      </el-alert>
      <template #footer>
        <el-button @click="addDialog = false">取消</el-button>
        <el-button @click="doCheck">冲突检测</el-button>
        <el-button type="primary" @click="doSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="continueDialog" title="指定日期自动延续" width="420px">
      <el-form label-width="90px">
        <el-form-item label="源日期"><el-date-picker v-model="cont.fromDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="目标日期"><el-date-picker v-model="cont.toDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="治疗师">
          <el-select v-model="cont.therapistId" clearable style="width:100%">
            <el-option v-for="t in therapists" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="continueDialog = false">取消</el-button>
        <el-button type="primary" @click="doContinue">延续</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scheduleBoard, checkConflict, createSchedule, cancelSchedule, continueSchedule, listRooms } from '@/api/schedule'
import { listTherapists } from '@/api/common'
import { listItems } from '@/api/order'
import { pagePatient } from '@/api/patient'

const date = ref(new Date().toISOString().slice(0, 10))
const filter = reactive({ therapistId: null, roomId: null })
const list = ref([])
const therapists = ref([])
const rooms = ref([])
const items = ref([])
const patients = ref([])
const addDialog = ref(false)
const conflicts = ref([])
const form = reactive({ patientId: null, itemId: null, therapistId: null, roomId: null, startTime: '08:00', endTime: '', duration: 30, treatDesc: '', orderType: 'LONG' })
const continueDialog = ref(false)
const cont = reactive({ fromDate: '', toDate: '', therapistId: null })

async function load() {
  list.value = (await scheduleBoard({ date: date.value, therapistId: filter.therapistId, roomId: filter.roomId })).data
}
function rowClass({ row }) { return row.isManual ? '' : 'row-device' }

async function openAdd() {
  Object.assign(form, { patientId: null, itemId: null, therapistId: therapists.value[0]?.id, roomId: null, startTime: '08:00', endTime: '08:30', duration: 30, treatDesc: '', orderType: 'LONG' })
  conflicts.value = []
  addDialog.value = true
}
function onItemChange() {
  const it = items.value.find((i) => i.id === form.itemId)
  if (it) { form.duration = it.stdMinutes; form.roomId = roomForCategory(it.category) }
  recalcEnd()
}
function roomForCategory(cat) {
  const map = { PT: 'ROOM-PT', OT: 'ROOM-OT', ST: 'ROOM-ST', PHY: 'ROOM-PHY' }
  return rooms.value.find((r) => r.roomCode === map[cat])?.id || null
}
function recalcEnd() {
  if (!form.startTime) return
  const [h, m] = form.startTime.split(':').map(Number)
  const t = h * 60 + m + (form.duration || 30)
  form.endTime = `${String(Math.floor(t / 60)).padStart(2, '0')}:${String(t % 60).padStart(2, '0')}`
}
function onPatientChange() {}

function payload() {
  return { ...form, scheduleDate: date.value }
}
async function doCheck() {
  conflicts.value = (await checkConflict(payload())).data
  if (!conflicts.value.length) ElMessage.success('无冲突')
}
async function doSave() {
  if (!form.patientId || !form.itemId || !form.therapistId) return ElMessage.warning('请完善患者/项目/治疗师')
  const c = (await checkConflict(payload())).data
  conflicts.value = c
  const hard = c.filter((x) => x.type !== 'ROOM')
  if (hard.length) {
    try {
      await ElMessageBox.confirm(`存在冲突: ${hard[0].message}，是否强制排程?`, '冲突提醒', { type: 'warning' })
    } catch { return }
    await createSchedule(payload(), true)
  } else {
    await createSchedule(payload(), false)
  }
  ElMessage.success('排程成功')
  addDialog.value = false
  load()
}
async function cancel(row) {
  await cancelSchedule(row.id)
  load()
}

function openContinue() {
  cont.fromDate = date.value
  cont.toDate = ''
  cont.therapistId = null
  continueDialog.value = true
}
async function doContinue() {
  if (!cont.fromDate || !cont.toDate) return ElMessage.warning('请选择日期')
  const res = await continueSchedule(cont)
  ElMessage.success(`已延续 ${res.data} 条排程`)
  continueDialog.value = false
  load()
}

onMounted(async () => {
  therapists.value = (await listTherapists()).data
  rooms.value = (await listRooms()).data
  items.value = (await listItems()).data
  patients.value = (await pagePatient({ current: 1, size: 100, status: 'IN_HOSPITAL' })).data.records
  load()
})
</script>

<style scoped>
:deep(.row-device) { background: #f4f4f5; }
</style>
