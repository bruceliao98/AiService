<template>
  <div class="page-container">
    <div class="toolbar">
      <el-select v-model="genPatient" filterable placeholder="选择患者生成文书" style="width:200px">
        <el-option v-for="p in patients" :key="p.id" :label="`${p.name}(${p.bedNo})`" :value="p.id" />
      </el-select>
      <el-select v-model="genStage" style="width:120px">
        <el-option label="入院" value="ADMIT" /><el-option label="中期" value="MID" /><el-option label="出院" value="DISCHARGE" />
      </el-select>
      <el-button type="primary" @click="generate">生成医保规范文书 (7.1)</el-button>
      <div class="spacer" />
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="records" border stripe>
      <el-table-column prop="title" label="文书标题" min-width="180" />
      <el-table-column prop="patientName" label="患者" width="90" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }"><el-tag size="small">{{ row.docType === 'INSURANCE' ? '医保文书' : row.docType }}</el-tag></template>
      </el-table-column>
      <el-table-column label="阶段" width="90">
        <template #default="{ row }">{{ stageText(row.stage) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-tag size="small" :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="signer" label="签名" width="90" />
      <el-table-column prop="createTime" label="生成时间" width="160" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="view(row)">查看</el-button>
          <el-button v-if="row.status === 'DRAFT'" link type="success" @click="sign(row)">签名</el-button>
          <el-button v-if="row.status === 'SIGNED'" link type="warning" @click="archive(row)">归档</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
      :total="total" :current-page="current" :page-size="10" @current-change="(p) => { current = p; load() }" />

    <el-dialog v-model="viewDialog" :title="curDoc.title" width="760px">
      <div v-html="curDoc.renderHtml" class="doc-html"></div>
      <template #footer>
        <el-button @click="printDoc">打印</el-button>
        <el-button type="primary" @click="viewDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { genDocument, pageDocument, documentDetail, signDocument, archiveDocument, removeDocument } from '@/api/document'
import { pagePatient } from '@/api/patient'

const patients = ref([])
const genPatient = ref(null)
const genStage = ref('MID')
const records = ref([])
const total = ref(0)
const current = ref(1)
const viewDialog = ref(false)
const curDoc = ref({})

async function load() {
  const res = await pageDocument({ current: current.value, size: 10 })
  records.value = res.data.records
  total.value = res.data.total
}
async function generate() {
  if (!genPatient.value) return ElMessage.warning('请选择患者')
  await genDocument(genPatient.value, genStage.value)
  ElMessage.success('文书已生成')
  load()
}
async function view(row) {
  curDoc.value = (await documentDetail(row.id)).data
  viewDialog.value = true
}
async function sign(row) { await signDocument(row.id); ElMessage.success('已签名'); load() }
async function archive(row) { await archiveDocument(row.id); ElMessage.success('已归档'); load() }
async function remove(row) { await removeDocument(row.id); load() }
function printDoc() {
  const w = window.open('', '_blank')
  w.document.write(`<html><head><meta charset="utf-8"><title>${curDoc.value.title}</title></head><body>${curDoc.value.renderHtml}</body></html>`)
  w.document.close(); w.print()
}

const stageMap = { ADMIT: '入院', MID: '中期', DISCHARGE: '出院' }
const stageText = (s) => stageMap[s] || s
const statusMap = { DRAFT: '草稿', SIGNED: '已签名', ARCHIVED: '已归档' }
const statusText = (s) => statusMap[s] || s
const statusTag = (s) => ({ DRAFT: 'info', SIGNED: 'success', ARCHIVED: 'primary' }[s] || 'info')

onMounted(async () => {
  patients.value = (await pagePatient({ current: 1, size: 100 })).data.records
  load()
})
</script>

<style scoped>
.doc-html { padding: 10px; max-height: 60vh; overflow: auto; }
:deep(.doc-html table) { width: 100%; border-collapse: collapse; }
:deep(.doc-html td), :deep(.doc-html th) { border: 1px solid #333; padding: 6px; }
</style>
