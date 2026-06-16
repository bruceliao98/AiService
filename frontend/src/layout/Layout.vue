<template>
  <el-container class="app">
    <el-aside :width="collapse ? '64px' : '210px'" class="aside">
      <div class="logo-bar">
        <span v-if="!collapse">医养通 · 康复</span>
        <span v-else>医</span>
      </div>
      <el-menu :default-active="route.path" router :collapse="collapse" background-color="#1f2d3d" text-color="#c0c4cc" active-text-color="#ffd04b">
        <el-menu-item v-for="m in menus" :key="m.path" :index="'/' + m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <template #title>{{ m.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-icon class="fold" @click="collapse = !collapse"><Fold /></el-icon>
        <span class="sys-title">上海宏康医院 · HealthVcan 康复信息平台</span>
        <div class="spacer" />
        <el-button size="small" type="success" plain :loading="syncing" @click="doSync">
          <el-icon><Refresh /></el-icon> HIS同步
        </el-button>
        <el-dropdown @command="onCommand" style="margin-left:16px">
          <span class="user">
            <el-icon><UserFilled /></el-icon>
            {{ userStore.realName }} ({{ userStore.deptName }})
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>角色: {{ userStore.roles.join(', ') }}</el-dropdown-item>
              <el-dropdown-item command="screen">数字大屏</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive :max="8">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { syncHis } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapse = ref(false)
const syncing = ref(false)

const menus = computed(() => {
  const layout = router.options.routes.find((r) => r.path === '/')
  return layout.children
    .filter((c) => c.meta && c.meta.title)
    .map((c) => ({ path: c.path, title: c.meta.title, icon: c.meta.icon }))
})

async function doSync() {
  syncing.value = true
  try {
    const res = await syncHis()
    ElMessage.success(`HIS同步完成: 新增患者 ${res.data.patients} 名, 新增医嘱 ${res.data.orders} 条`)
  } finally {
    syncing.value = false
  }
}

function onCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确认退出登录?', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  } else if (cmd === 'screen') {
    window.open('/screen', '_blank')
  }
}
</script>

<style scoped>
.app { height: 100%; }
.aside { background: #1f2d3d; transition: width .2s; }
.logo-bar {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-weight: bold;
  letter-spacing: 2px;
  background: #18222e;
}
.aside :deep(.el-menu) { border-right: none; }
.header {
  display: flex;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.fold { font-size: 20px; cursor: pointer; margin-right: 14px; }
.sys-title { font-weight: bold; color: #303133; }
.spacer { flex: 1; }
.user { cursor: pointer; display: flex; align-items: center; gap: 4px; color: #303133; }
.main { background: #f0f2f5; padding: 0; }
</style>
