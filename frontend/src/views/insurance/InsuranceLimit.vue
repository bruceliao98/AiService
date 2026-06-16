<template>
  <div class="page-container">
    <el-tabs v-model="tab">
      <el-tab-pane label="医保限额配置 (11.2)" name="limit">
        <div class="toolbar">
          <el-button type="primary" @click="openAdd">新增限额</el-button>
          <el-divider direction="vertical" />
          <span style="color:#909399">前置检测演示:</span>
          <el-select v-model="chk.patientId" filterable placeholder="患者" size="small" style="width:140px">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
          <el-select v-model="chk.itemId" filterable placeholder="治疗项目" size="small" style="width:200px">
            <el-option v-for="it in items" :key="it.id" :label="it.itemName" :value="it.id" />
          </el-select>
          <el-button size="small" @click="doCheck">检测</el-button>
          <el-tag v-if="checkResult" :type="checkResult.warn ? 'danger' : 'success'">{{ checkResult.message }}</el-tag>
        </div>
        <el-table :data="limits" border stripe>
          <el-table-column prop="itemCode" label="项目编码" width="120" />
          <el-table-column prop="itemName" label="项目名称" />
          <el-table-column prop="insuranceDate" label="医保起始" width="120" />
          <el-table-column prop="limitTimes" label="限次" width="90" />
          <el-table-column prop="limitAmount" label="限额" width="90" />
          <el-table-column label="自费" width="80">
            <template #default="{ row }"><el-tag size="small" :type="row.isSelfPay ? 'warning' : 'success'">{{ row.isSelfPay ? '自费' : '医保' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="del(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="医保治疗记录单 (11.3)" name="sheet">
        <div class="toolbar">
          <el-select v-model="sheetPatient" filterable placeholder="选择患者" style="width:200px" @change="loadSheet">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name}(${p.bedNo})`" :value="p.id" />
          </el-select>
          <el-button v-if="sheet" @click="printSheet">打印记录单</el-button>
        </div>
        <div v-if="sheet" class="sheet">
          <h2 style="text-align:center">康复医保治疗记录单</h2>
          <p>姓名: {{ sheet.name }} &nbsp; 病历号: {{ sheet.patientNo }} &nbsp; 诊断: {{ sheet.diagnosis }}</p>
          <el-table :data="sheet.rows" border size="small">
            <el-table-column prop="itemName" label="治疗项目" />
            <el-table-column prop="part" label="治疗部位" width="110" />
            <el-table-column prop="times" label="次数" width="60" />
            <el-table-column prop="dose" label="剂量" width="110" />
            <el-table-column prop="startTime" label="开始时间" width="140" />
            <el-table-column prop="endTime" label="结束时间" width="140" />
            <el-table-column prop="reaction" label="特殊反应" width="110" />
            <el-table-column prop="therapist" label="治疗师签名" width="100" />
          </el-table>
        </div>
        <el-empty v-else description="选择患者生成医保治疗记录单(含部位/次数/剂量/起止/特殊反应/签名)" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialog" :title="form.id ? '编辑限额' : '新增限额'" width="420px">
      <el-form label-width="90px">
        <el-form-item label="项目编码"><el-input v-model="form.itemCode" /></el-form-item>
        <el-form-item label="项目名称"><el-input v-model="form.itemName" /></el-form-item>
        <el-form-item label="医保起始"><el-date-picker v-model="form.insuranceDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="限次"><el-input-number v-model="form.limitTimes" :min="0" /></el-form-item>
        <el-form-item label="自费"><el-switch v-model="form.isSelfPay" :active-value="1" :inactive-value="0" /></el-form-item>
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
import { insLimits, saveInsLimit, removeInsLimit, insPreCheck, insRecordSheet } from '@/api/insurance'
import { pagePatient } from '@/api/patient'
import { listItems } from '@/api/order'

const tab = ref('limit')
const limits = ref([])
const patients = ref([])
const items = ref([])
const dialog = ref(false)
const form = reactive({ id: null, itemCode: '', itemName: '', insuranceDate: '', limitTimes: 0, isSelfPay: 0 })
const chk = reactive({ patientId: null, itemId: null })
const checkResult = ref(null)
const sheetPatient = ref(null)
const sheet = ref(null)

async function load() { limits.value = (await insLimits()).data }
function openAdd() { Object.assign(form, { id: null, itemCode: '', itemName: '', insuranceDate: '', limitTimes: 0, isSelfPay: 0 }); dialog.value = true }
function openEdit(row) { Object.assign(form, row); dialog.value = true }
async function save() { await saveInsLimit({ ...form }); ElMessage.success('已保存'); dialog.value = false; load() }
async function del(row) { await removeInsLimit(row.id); load() }
async function doCheck() {
  if (!chk.patientId || !chk.itemId) return ElMessage.warning('请选择患者与项目')
  checkResult.value = (await insPreCheck(chk.patientId, chk.itemId)).data
}
async function loadSheet() { if (sheetPatient.value) sheet.value = (await insRecordSheet(sheetPatient.value)).data }
function printSheet() {
  const rows = sheet.value.rows.map((r) => `<tr><td>${r.itemName}</td><td>${r.part}</td><td>${r.times}</td><td>${r.dose}</td><td>${r.startTime}</td><td>${r.endTime}</td><td>${r.reaction}</td><td>${r.therapist || ''}</td></tr>`).join('')
  const html = `<html><head><meta charset="utf-8"><title>医保治疗记录单</title><style>table{width:100%;border-collapse:collapse}td,th{border:1px solid #333;padding:6px;font-size:12px}</style></head><body><h2 style="text-align:center">康复医保治疗记录单</h2><p>姓名: ${sheet.value.name} 病历号: ${sheet.value.patientNo} 诊断: ${sheet.value.diagnosis}</p><table><tr><th>治疗项目</th><th>部位</th><th>次数</th><th>剂量</th><th>开始</th><th>结束</th><th>特殊反应</th><th>签名</th></tr>${rows}</table></body></html>`
  const w = window.open('', '_blank'); w.document.write(html); w.document.close(); w.print()
}

onMounted(async () => {
  load()
  patients.value = (await pagePatient({ current: 1, size: 100 })).data.records
  items.value = (await listItems()).data
})
</script>

<style scoped>
.sheet { background: #fff; padding: 16px; }
</style>
