<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :span="6">
        <el-card shadow="never" header="评定量表">
          <el-input v-model="scaleKw" placeholder="搜索量表" clearable size="small" @input="loadScales" style="margin-bottom:8px" />
          <el-radio-group v-model="cat" size="small" style="margin-bottom:8px" @change="loadScales">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="成人">成人</el-radio-button>
            <el-radio-button value="儿童">儿童</el-radio-button>
          </el-radio-group>
          <el-scrollbar height="460px">
            <div v-for="s in scales" :key="s.id" class="scale-item" :class="{ active: curScale && curScale.id === s.id }" @click="selectScale(s)">
              <div>
                <el-tag v-if="s.pinned" size="small" type="danger" effect="plain">置顶</el-tag>
                <el-tag v-if="s.scaleType === 'ADL'" size="small" type="warning">ADL</el-tag>
                {{ s.scaleName }}
              </div>
              <div class="scale-meta">{{ s.scaleCode }} · 满分 {{ s.totalScore }}</div>
            </div>
          </el-scrollbar>
        </el-card>
      </el-col>

      <el-col :span="curScale && curScale.scaleType === 'ADL' ? 11 : 18">
        <el-card shadow="never">
          <template #header>
            <div class="card-head">
              <span>{{ curScale ? curScale.scaleName : '请选择量表' }}</span>
              <div v-if="curScale">
                <el-select v-model="patientId" filterable placeholder="选择患者" size="small" style="width:160px;margin-right:8px">
                  <el-option v-for="p in patients" :key="p.id" :label="`${p.name}(${p.bedNo})`" :value="p.id" />
                </el-select>
                <el-select v-model="stage" placeholder="阶段" size="small" style="width:110px">
                  <el-option label="入院评估" value="ADMIT" /><el-option label="中期评估" value="MID" /><el-option label="出院评估" value="DISCHARGE" />
                </el-select>
              </div>
            </div>
          </template>
          <el-scrollbar height="440px" v-if="curScale">
            <div v-for="(it, idx) in items" :key="it.id" class="assess-row">
              <div class="ar-name">{{ idx + 1 }}. {{ it.itemName }}
                <el-tag v-if="it.adlDifficulty" size="small" effect="plain">难度 {{ it.adlDifficulty }}</el-tag>
              </div>
              <el-select v-model="scoreMap[it.id]" placeholder="选择" size="small" style="width:100%" @change="onScoreChange">
                <el-option v-for="(op, i) in parseOptions(it.optionsJson)" :key="i" :label="`${op.label} (${op.score}分)`" :value="op.score" />
              </el-select>
            </div>
          </el-scrollbar>
          <el-empty v-else description="从左侧选择量表开始评估" />
          <div v-if="curScale" class="submit-bar">
            <span>总分: <b style="font-size:18px;color:#e6622b">{{ totalScore }}</b></span>
            <el-button type="primary" @click="submit">提交评估</el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :span="7" v-if="curScale && curScale.scaleType === 'ADL'">
        <el-card shadow="never" header="ADL 智能评估 (3.4)" class="adl-card">
          <template v-if="adl">
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="总分">{{ adl.totalScore }}</el-descriptions-item>
              <el-descriptions-item label="患者能力值">
                <el-tag type="warning" size="large">{{ adl.abilityValue }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="能力分级">{{ adl.level }}</el-descriptions-item>
            </el-descriptions>
            <div class="ladder-title">阶梯式康复方案</div>
            <el-steps direction="vertical" :active="adl.ladderPlan.length" style="margin-left:6px">
              <el-step v-for="(p, i) in adl.ladderPlan" :key="i" :title="p" status="process" />
            </el-steps>
            <el-empty v-if="!adl.ladderPlan.length" :image-size="50" description="暂无进阶训练项" />
            <div class="suggestion">{{ adl.suggestion }}</div>
            <el-divider>条目能力匹配</el-divider>
            <div v-for="a in adl.items" :key="a.scaleItemId" class="ana-row">
              <span>{{ a.itemName }}</span>
              <el-tag size="small" :type="statusTag(a.status)">{{ statusText(a.status) }}</el-tag>
            </div>
          </template>
          <el-empty v-else :image-size="60" description="录入条目后自动测算能力值与阶梯方案" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listScales, scaleItems, adlEvaluate, submitAssess } from '@/api/assessment'
import { pagePatient } from '@/api/patient'

const scales = ref([])
const scaleKw = ref('')
const cat = ref('')
const curScale = ref(null)
const items = ref([])
const scoreMap = reactive({})
const patients = ref([])
const patientId = ref(null)
const stage = ref('ADMIT')
const adl = ref(null)

const totalScore = computed(() => Object.values(scoreMap).reduce((s, v) => s + (Number(v) || 0), 0))

async function loadScales() {
  scales.value = (await listScales({ category: cat.value, keyword: scaleKw.value })).data
}
async function selectScale(s) {
  curScale.value = s
  adl.value = null
  Object.keys(scoreMap).forEach((k) => delete scoreMap[k])
  items.value = (await scaleItems(s.id)).data
}
function parseOptions(json) {
  try { return JSON.parse(json || '[]') } catch { return [] }
}
async function onScoreChange() {
  if (curScale.value && curScale.value.scaleType === 'ADL') {
    const details = items.value.filter((it) => scoreMap[it.id] !== undefined)
      .map((it) => ({ scaleItemId: it.id, score: scoreMap[it.id] }))
    if (details.length) adl.value = (await adlEvaluate(curScale.value.id, details)).data
  }
}
async function submit() {
  if (!patientId.value) return ElMessage.warning('请选择患者')
  const details = items.value.map((it) => ({ scaleItemId: it.id, score: scoreMap[it.id] || 0 }))
  await submitAssess({ patientId: patientId.value, scaleId: curScale.value.id, stage: stage.value, details })
  ElMessage.success('评估已提交')
}

const statusMap = { MASTERED: '已掌握', TARGET: '训练目标', TOO_HARD: '暂过难' }
const statusText = (s) => statusMap[s] || s
const statusTag = (s) => ({ MASTERED: 'success', TARGET: 'warning', TOO_HARD: 'info' }[s] || 'info')

onMounted(async () => {
  await loadScales()
  patients.value = (await pagePatient({ current: 1, size: 100, status: 'IN_HOSPITAL' })).data.records
})
</script>

<style scoped>
.scale-item { padding: 8px 10px; border-radius: 6px; cursor: pointer; margin-bottom: 4px; }
.scale-item:hover { background: #f0f7ff; }
.scale-item.active { background: #e6f0fb; border-left: 3px solid #1e88e5; }
.scale-meta { font-size: 12px; color: #909399; margin-top: 2px; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
.assess-row { padding: 8px 4px; border-bottom: 1px dashed #ebeef5; }
.ar-name { margin-bottom: 6px; font-size: 14px; }
.submit-bar { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 10px; border-top: 1px solid #ebeef5; }
.adl-card { background: #fffdf7; }
.ladder-title { font-weight: bold; margin: 12px 0 8px; color: #e6622b; }
.suggestion { background: #fff7e6; padding: 8px; border-radius: 6px; font-size: 13px; color: #ad6800; margin-top: 8px; }
.ana-row { display: flex; justify-content: space-between; padding: 4px 0; font-size: 13px; }
</style>
