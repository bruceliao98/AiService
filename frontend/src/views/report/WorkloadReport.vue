<template>
  <div class="page-container">
    <div class="toolbar">
      <el-date-picker v-model="range" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" @change="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :span="14">
        <el-card shadow="never" header="治疗师工作量 (区分手工/非手工, 8.4)">
          <div ref="workloadChart" style="height:340px"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" header="治疗项目分布">
          <div ref="itemChart" style="height:340px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" header="近7日执行趋势" style="margin-top:16px">
      <div ref="trendChart" style="height:280px"></div>
    </el-card>

    <el-card shadow="never" header="工作量明细" style="margin-top:16px">
      <el-table :data="workload" border>
        <el-table-column prop="therapistName" label="治疗师" />
        <el-table-column prop="manual" label="手工操作" />
        <el-table-column prop="device" label="非手工(器械)" />
        <el-table-column prop="total" label="合计" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { reportWorkload, reportItemStat, reportTrend } from '@/api/report'

const range = ref([])
const workload = ref([])
const workloadChart = ref()
const itemChart = ref()
const trendChart = ref()

async function load() {
  const params = range.value && range.value.length ? { start: range.value[0], end: range.value[1] } : {}
  const [w, it, tr] = await Promise.all([reportWorkload(params), reportItemStat(params), reportTrend(7)])
  workload.value = w.data
  await nextTick()
  renderWorkload(w.data)
  renderItem(it.data)
  renderTrend(tr.data)
}

function renderWorkload(data) {
  echarts.init(workloadChart.value).setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['手工', '非手工'] },
    grid: { left: 60, right: 20, bottom: 30, top: 40 },
    xAxis: { type: 'category', data: data.map((d) => d.therapistName) },
    yAxis: { type: 'value' },
    series: [
      { name: '手工', type: 'bar', stack: 't', itemStyle: { color: '#43a047' }, data: data.map((d) => d.manual) },
      { name: '非手工', type: 'bar', stack: 't', itemStyle: { color: '#90a4ae' }, data: data.map((d) => d.device) }
    ]
  })
}
function renderItem(data) {
  echarts.init(itemChart.value).setOption({
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: ['40%', '70%'], data }]
  })
}
function renderTrend(data) {
  echarts.init(trendChart.value).setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, bottom: 30, top: 20 },
    xAxis: { type: 'category', data: data.dates },
    yAxis: { type: 'value' },
    series: [{ type: 'line', smooth: true, areaStyle: {}, itemStyle: { color: '#1e88e5' }, data: data.counts }]
  })
}

onMounted(load)
</script>
