<template>
  <div class="page-container">
    <el-tabs v-model="tab">
      <el-tab-pane label="全部医嘱" name="all">
        <div class="toolbar">
          <el-input v-model="query.keyword" placeholder="医嘱名称" style="width:180px" clearable @keyup.enter="load" />
          <el-select v-model="query.orderType" placeholder="类型" clearable style="width:110px">
            <el-option label="长嘱" value="LONG" /><el-option label="临嘱" value="TEMP" />
          </el-select>
          <el-select v-model="query.matched" placeholder="匹配状态" clearable style="width:130px">
            <el-option label="已匹配" :value="1" /><el-option label="未匹配" :value="0" />
          </el-select>
          <el-button type="primary" @click="load">查询</el-button>
          <div class="spacer" />
          <el-button type="warning" @click="doMatchAll">一键匹配未匹配</el-button>
        </div>
        <el-table :data="records" border stripe>
          <el-table-column prop="patientName" label="患者" width="90" />
          <el-table-column prop="orderName" label="医嘱名称" min-width="160" />
          <el-table-column label="类型" width="80">
            <template #default="{ row }"><el-tag size="small" :type="row.orderType === 'LONG' ? '' : 'warning'">{{ row.orderType === 'LONG' ? '长嘱' : '临嘱' }}</el-tag></template>
          </el-table-column>
          <el-table-column label="次数" width="110">
            <template #default="{ row }">{{ row.usedTimes }}/{{ row.totalTimes }}</template>
          </el-table-column>
          <el-table-column prop="doctorName" label="开嘱医生" width="100" />
          <el-table-column label="匹配治疗项目" min-width="160">
            <template #default="{ row }">
              <el-tag v-for="m in row.matchedItems" :key="m.id" size="small" style="margin:2px"
                :type="m.isManual ? 'success' : 'info'">{{ m.itemName }}</el-tag>
              <span v-if="!row.matchedItems || !row.matchedItems.length" style="color:#c0c4cc">未匹配</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ row }"><el-button link type="primary" @click="doMatch(row)">匹配</el-button></template>
          </el-table-column>
        </el-table>
        <el-pagination style="margin-top:12px" background layout="total, prev, pager, next"
          :total="total" :current-page="query.current" :page-size="query.size" @current-change="onPage" />
      </el-tab-pane>

      <el-tab-pane label="患者长/临嘱汇总 (2.5)" name="summary">
        <div class="toolbar">
          <el-select v-model="patientId" filterable placeholder="选择患者" style="width:220px" @change="loadSummary">
            <el-option v-for="p in patients" :key="p.id" :label="`${p.name} (${p.bedNo})`" :value="p.id" />
          </el-select>
        </div>
        <el-row :gutter="16" v-if="patientId">
          <el-col :span="12">
            <el-card shadow="never">
              <template #header><el-tag>长嘱</el-tag> 汇总 ({{ summary.LONG ? summary.LONG.length : 0 }})</template>
              <el-table :data="summary.LONG" size="small" border>
                <el-table-column prop="orderName" label="医嘱" />
                <el-table-column label="次数" width="90">
                  <template #default="{ row }">{{ row.usedTimes }}/{{ row.totalTimes }}</template>
                </el-table-column>
                <el-table-column label="治疗项目">
                  <template #default="{ row }">
                    <el-tag v-for="m in row.matchedItems" :key="m.id" size="small" style="margin:2px">{{ m.itemName }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="never">
              <template #header><el-tag type="warning">临嘱</el-tag> 汇总 ({{ summary.TEMP ? summary.TEMP.length : 0 }})</template>
              <el-table :data="summary.TEMP" size="small" border>
                <el-table-column prop="orderName" label="医嘱" />
                <el-table-column label="次数" width="90">
                  <template #default="{ row }">{{ row.usedTimes }}/{{ row.totalTimes }}</template>
                </el-table-column>
                <el-table-column label="治疗项目">
                  <template #default="{ row }">
                    <el-tag v-for="m in row.matchedItems" :key="m.id" size="small" style="margin:2px">{{ m.itemName }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
        <el-empty v-else description="请选择患者查看其长嘱/临嘱汇总(供治疗师排程)" />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { pageOrder, matchOrder, matchAll, schedulable } from '@/api/order'
import { pagePatient } from '@/api/patient'

const tab = ref('all')
const query = reactive({ current: 1, size: 10, keyword: '', orderType: '', matched: null })
const records = ref([])
const total = ref(0)
const patients = ref([])
const patientId = ref(null)
const summary = ref({})

async function load() {
  const res = await pageOrder(query)
  records.value = res.data.records
  total.value = res.data.total
}
function onPage(p) { query.current = p; load() }

async function doMatch(row) {
  const res = await matchOrder(row.id)
  if (res.data > 0) ElMessage.success('匹配成功')
  else ElMessage.warning('未找到匹配规则')
  load()
}
async function doMatchAll() {
  const res = await matchAll(null)
  ElMessage.success(`已匹配 ${res.data} 条医嘱`)
  load()
}
async function loadSummary() {
  if (!patientId.value) return
  summary.value = (await schedulable(patientId.value)).data
}

watch(tab, async (v) => {
  if (v === 'summary' && !patients.value.length) {
    patients.value = (await pagePatient({ current: 1, size: 100, status: 'IN_HOSPITAL' })).data.records
  }
})

onMounted(load)
</script>
