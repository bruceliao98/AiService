<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <div class="stat-card" :style="{ background: c.color }">
          <div class="num">{{ c.value }}</div>
          <div class="label">{{ c.label }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never" header="医嘱概况">
          <div ref="orderChart" style="height:260px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="费用推送状态 (6.7)">
          <div ref="feeChart" style="height:260px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top:16px" header="快捷入口">
      <el-space wrap>
        <el-button v-for="q in quicks" :key="q.path" type="primary" plain @click="$router.push(q.path)">
          <el-icon style="margin-right:4px"><component :is="q.icon" /></el-icon>{{ q.label }}
        </el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverview } from '@/api/common'

const orderChart = ref()
const feeChart = ref()
const cards = reactive([
  { label: '在院患者', value: 0, color: 'linear-gradient(135deg,#1e88e5,#1565c0)' },
  { label: '今日排程', value: 0, color: 'linear-gradient(135deg,#43a047,#2e7d32)' },
  { label: '今日执行', value: 0, color: 'linear-gradient(135deg,#fb8c00,#ef6c00)' },
  { label: '未匹配医嘱', value: 0, color: 'linear-gradient(135deg,#e53935,#c62828)' }
])
const quicks = [
  { label: '康复患者', path: '/patient', icon: 'User' },
  { label: '患者查房', path: '/ward-round', icon: 'Notebook' },
  { label: '治疗排班', path: '/schedule', icon: 'Calendar' },
  { label: '治疗执行', path: '/execution', icon: 'CircleCheck' },
  { label: '费用监控', path: '/fee', icon: 'Money' }
]

onMounted(async () => {
  const res = await getOverview()
  const d = res.data
  cards[0].value = d.inHospital
  cards[1].value = d.todaySchedule
  cards[2].value = d.todayExecution
  cards[3].value = d.orderStat.unmatched
  await nextTick()
  renderOrder(d.orderStat)
  renderFee(d.feeStat)
})

function renderOrder(s) {
  echarts.init(orderChart.value).setOption({
    tooltip: {},
    legend: { bottom: 0 },
    series: [{
      type: 'pie', radius: ['40%', '70%'],
      data: [
        { name: '长嘱', value: s.long },
        { name: '临嘱', value: s.temp },
        { name: '未匹配', value: s.unmatched }
      ]
    }]
  })
}

function renderFee(s) {
  echarts.init(feeChart.value).setOption({
    tooltip: {},
    xAxis: { type: 'category', data: ['成功', '失败', '待推送'] },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar', barWidth: '45%',
      data: [
        { value: s.success, itemStyle: { color: '#43a047' } },
        { value: s.fail, itemStyle: { color: '#e53935' } },
        { value: s.pending, itemStyle: { color: '#fb8c00' } }
      ]
    }]
  })
}
</script>

<style scoped>
.stat-card { color: #fff; }
.stat-card .num { font-size: 34px; font-weight: bold; }
.stat-card .label { margin-top: 6px; opacity: .9; }
</style>
