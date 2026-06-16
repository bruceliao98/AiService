<template>
  <div class="page-container">
    <el-tabs v-model="tab">
      <el-tab-pane label="待执行任务" name="todo">
        <div class="toolbar">
          <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" :clearable="false" @change="loadTodo" />
          <el-button type="primary" :disabled="!selected.length" @click="batchExec">批量执行 ({{ selected.length }})</el-button>
          <div class="spacer" />
          <el-tag>颜色区分: </el-tag><el-tag type="success">手工</el-tag><el-tag type="info">器械</el-tag>
        </div>
        <el-table :data="todo" border stripe @selection-change="(v) => selected = v" :row-class-name="rc">
          <el-table-column type="selection" width="45" />
          <el-table-column prop="startTime" label="时间" width="120">
            <template #default="{ row }">{{ row.startTime }}-{{ row.endTime }}</template>
          </el-table-column>
          <el-table-column prop="patientName" label="患者" width="90" />
          <el-table-column prop="itemName" label="治疗项目" min-width="140" />
          <el-table-column prop="therapistName" label="治疗师" width="100" />
          <el-table-column prop="treatDesc" label="治疗说明" show-overflow-tooltip />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button link type="primary" @click="openExec(row)">执行</el-button>
              <el-button link type="info" @click="markUn(row)">未做</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="执行记录" name="done">
        <div class="toolbar">
          <el-date-picker v-model="recDate" type="date" value-format="YYYY-MM-DD" @change="loadRec" />
          <el-button @click="loadRec">查询</el-button>
        </div>
        <el-table :data="records" border stripe>
          <el-table-column prop="executeTime" label="执行时间" width="160" />
          <el-table-column prop="patientName" label="患者" width="90" />
          <el-table-column prop="itemName" label="治疗项目" min-width="140" />
          <el-table-column prop="therapistName" label="执行人" width="100" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }"><el-tag size="small" :type="row.execStatus === 'DONE' ? 'success' : 'info'">{{ row.execStatus === 'DONE' ? '已做' : '未做' }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="treatRecord" label="治疗记录" show-overflow-tooltip />
        </el-table>
        <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
          :total="recTotal" :current-page="recCurrent" :page-size="10" @current-change="(p) => { recCurrent = p; loadRec() }" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="execDialog" title="执行治疗" width="480px">
      <el-form label-width="90px">
        <el-form-item label="患者">{{ execForm.patientName }}</el-form-item>
        <el-form-item label="治疗项目">{{ execForm.itemName }}</el-form-item>
        <el-form-item label="治疗记录"><el-input v-model="execForm.treatRecord" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="执行方式">
          <el-select v-model="execForm.groupType" clearable style="width:100%">
            <el-option label="单人" :value="null" /><el-option label="轮组" value="ROTATE" />
            <el-option label="同组" value="SAME" /><el-option label="值班" value="DUTY" />
          </el-select>
        </el-form-item>
        <el-form-item label="拆分人数"><el-input-number v-model="execForm.splitCount" :min="1" :max="5" /></el-form-item>
        <el-form-item label="后续去向">
          <el-select v-model="execForm.nextAction" clearable style="width:100%">
            <el-option label="结束治疗" value="END" /><el-option label="转本科室" value="STAY" /><el-option label="转其它科室" value="TRANSFER" />
          </el-select>
        </el-form-item>
        <el-form-item label="患者签字"><el-switch v-model="execForm.patientSign" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="execDialog = false">取消</el-button>
        <el-button type="primary" @click="doExec">确认执行</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scheduleBoard } from '@/api/schedule'
import { executeSchedule, batchExecute, markUndone, pageExecution } from '@/api/execution'

const tab = ref('todo')
const date = ref(new Date().toISOString().slice(0, 10))
const todo = ref([])
const selected = ref([])
const execDialog = ref(false)
const execForm = reactive({})
const recDate = ref('')
const records = ref([])
const recTotal = ref(0)
const recCurrent = ref(1)

async function loadTodo() {
  const all = (await scheduleBoard({ date: date.value })).data
  todo.value = all.filter((s) => s.status !== 'EXECUTED')
}
function rc({ row }) { return row.isManual ? '' : 'row-device' }

function openExec(row) {
  Object.assign(execForm, { scheduleId: row.id, patientName: row.patientName, itemName: row.itemName, treatRecord: row.treatDesc || '', groupType: null, splitCount: 1, nextAction: null, patientSign: 0 })
  execDialog.value = true
}
async function doExec() {
  await executeSchedule({ ...execForm })
  ElMessage.success('执行完成, 已生成治疗记录并计费')
  execDialog.value = false
  loadTodo()
}
async function batchExec() {
  await ElMessageBox.confirm(`确认批量执行 ${selected.value.length} 项治疗?`, '提示')
  const res = await batchExecute(selected.value.map((s) => s.id))
  ElMessage.success(`已执行 ${res.data} 项`)
  loadTodo()
}
async function markUn(row) {
  const { value } = await ElMessageBox.prompt('未做原因', '标记未做', { inputPlaceholder: '请输入原因' })
  await markUndone({ scheduleId: row.id, remark: value })
  ElMessage.success('已标记')
  loadTodo()
}

async function loadRec() {
  const res = await pageExecution({ current: recCurrent.value, size: 10, date: recDate.value || undefined })
  records.value = res.data.records
  recTotal.value = res.data.total
}

onMounted(() => { loadTodo(); loadRec() })
</script>

<style scoped>
:deep(.row-device) { background: #f4f4f5; }
</style>
