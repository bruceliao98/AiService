<template>
  <div class="login-bg">
    <div class="login-box">
      <div class="login-left">
        <div class="brand">
          <div class="logo">医养通</div>
          <h1>HealthVcan 康复信息平台</h1>
          <p>上海宏康医院 · 专业康复系统 V5.0</p>
          <ul>
            <li>患者 · 医嘱 · 评定 · 排程 · 执行全闭环</li>
            <li>与 HIS / 电子病历 / 集成平台数据对接</li>
            <li>医保合规 · 智能评估 · 工作量统计</li>
          </ul>
        </div>
      </div>
      <div class="login-form">
        <h2>用户登录</h2>
        <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="onSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" size="large" placeholder="用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="密码" :prefix-icon="Lock" />
          </el-form-item>
          <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="onSubmit">登 录</el-button>
        </el-form>
        <div class="demo-tip">
          <el-divider>演示账号 (密码均为 123456)</el-divider>
          <el-tag v-for="a in accounts" :key="a.u" class="acc" @click="fill(a.u)">{{ a.label }}</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const accounts = [
  { u: 'admin', label: '管理员 admin' },
  { u: 'zhangll', label: '治疗师长 zhangll' },
  { u: 'litherapist', label: '治疗师 litherapist' },
  { u: 'doctorsun', label: '医生 doctorsun' }
]

function fill(u) {
  form.username = u
  form.password = '123456'
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login({ ...form })
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // message handled in interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-bg {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e88e5 0%, #1565c0 100%);
}
.login-box {
  width: 880px;
  height: 480px;
  display: flex;
  background: #fff;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0,0,0,.25);
}
.login-left {
  flex: 1.2;
  background: linear-gradient(135deg, #2196f3, #0d47a1);
  color: #fff;
  display: flex;
  align-items: center;
  padding: 40px;
}
.brand .logo {
  font-size: 30px;
  font-weight: bold;
  letter-spacing: 4px;
  background: rgba(255,255,255,.2);
  display: inline-block;
  padding: 6px 14px;
  border-radius: 8px;
  margin-bottom: 18px;
}
.brand h1 { font-size: 24px; margin: 8px 0; }
.brand p { opacity: .85; margin-bottom: 20px; }
.brand ul { padding-left: 18px; line-height: 2; opacity: .9; }
.login-form {
  flex: 1;
  padding: 50px 40px;
}
.login-form h2 { margin-bottom: 28px; color: #303133; }
.demo-tip { margin-top: 16px; }
.acc { margin: 4px; cursor: pointer; }
</style>
