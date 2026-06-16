<template>
  <div class="screen">
    <div class="head">
      <div class="logo">医养通 · 康复</div>
      <div class="title">上海宏康医院 · 康复治疗实时大屏</div>
      <div class="clock">{{ clock }}</div>
    </div>

    <div class="stats">
      <div class="stat"><div class="n">{{ board.inHospital || 0 }}</div><div class="l">在院患者</div></div>
      <div class="stat"><div class="n">{{ board.scheduleCount || 0 }}</div><div class="l">今日排程</div></div>
      <div class="stat"><div class="n">{{ board.executedCount || 0 }}</div><div class="l">已执行</div></div>
      <div class="stat"><div class="n">{{ progress }}%</div><div class="l">执行进度</div></div>
    </div>

    <div class="board">
      <div class="board-title">今日治疗安排 ({{ board.date }})</div>
      <table>
        <thead>
          <tr><th>时间</th><th>患者</th><th>床号</th><th>治疗项目</th><th>治疗师</th><th>治疗室</th><th>状态</th></tr>
        </thead>
        <tbody>
          <tr v-for="s in (board.schedules || [])" :key="s.id">
            <td>{{ s.startTime }}-{{ s.endTime }}</td>
            <td>{{ s.patientName }}</td>
            <td>{{ s.bedNo }}</td>
            <td>{{ s.itemName }}</td>
            <td>{{ s.therapistName }}</td>
            <td>{{ s.roomName }}</td>
            <td><span :class="['badge', s.status === 'EXECUTED' ? 'done' : 'wait']">{{ s.status === 'EXECUTED' ? '已执行' : '待执行' }}</span></td>
          </tr>
          <tr v-if="!board.schedules || !board.schedules.length"><td colspan="7" style="text-align:center;padding:30px">今日暂无治疗安排</td></tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { screenBoard } from '@/api/screen'

const board = ref({})
const clock = ref('')
let timer = null
let clockTimer = null

const progress = computed(() => {
  if (!board.value.scheduleCount) return 0
  return Math.round((board.value.executedCount / board.value.scheduleCount) * 100)
})

async function load() {
  try { board.value = (await screenBoard()).data } catch (e) {}
}
function tick() {
  const d = new Date()
  clock.value = d.toLocaleString('zh-CN')
}

onMounted(() => {
  load(); tick()
  timer = setInterval(load, 15000)
  clockTimer = setInterval(tick, 1000)
})
onUnmounted(() => { clearInterval(timer); clearInterval(clockTimer) })
</script>

<style scoped>
.screen { min-height: 100vh; background: linear-gradient(135deg, #041c3f, #0a2e5c); color: #e8f0ff; padding: 24px; font-family: "Microsoft YaHei"; }
.head { display: flex; align-items: center; justify-content: space-between; border-bottom: 2px solid #1e5a9c; padding-bottom: 14px; }
.logo { font-size: 22px; font-weight: bold; background: rgba(255,255,255,.12); padding: 4px 12px; border-radius: 6px; }
.title { font-size: 30px; font-weight: bold; letter-spacing: 3px; color: #4fc3f7; }
.clock { font-size: 18px; color: #90caf9; }
.stats { display: flex; gap: 20px; margin: 24px 0; }
.stat { flex: 1; background: rgba(30,90,160,.25); border: 1px solid #1e5a9c; border-radius: 10px; padding: 20px; text-align: center; }
.stat .n { font-size: 44px; font-weight: bold; color: #4fc3f7; }
.stat .l { margin-top: 8px; color: #b0c4de; }
.board { background: rgba(10,40,80,.4); border: 1px solid #1e5a9c; border-radius: 10px; padding: 18px; }
.board-title { font-size: 20px; margin-bottom: 12px; color: #4fc3f7; }
table { width: 100%; border-collapse: collapse; font-size: 16px; }
th { background: rgba(30,90,160,.5); padding: 12px; text-align: left; }
td { padding: 11px 12px; border-bottom: 1px solid rgba(30,90,160,.3); }
.badge { padding: 3px 10px; border-radius: 10px; font-size: 13px; }
.badge.done { background: #2e7d32; }
.badge.wait { background: #ef6c00; }
</style>
