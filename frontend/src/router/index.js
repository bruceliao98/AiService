import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/screen',
    name: 'Screen',
    component: () => import('@/views/screen/BigScreen.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '工作台', icon: 'Odometer' } },
      { path: 'patient', name: 'Patient', component: () => import('@/views/patient/PatientList.vue'), meta: { title: '康复患者', icon: 'User' } },
      { path: 'ward-round', name: 'WardRound', component: () => import('@/views/patient/WardRound.vue'), meta: { title: '患者查房', icon: 'Notebook' } },
      { path: 'order', name: 'Order', component: () => import('@/views/order/OrderList.vue'), meta: { title: '康复医嘱', icon: 'Document' } },
      { path: 'schedule', name: 'Schedule', component: () => import('@/views/schedule/ScheduleBoard.vue'), meta: { title: '治疗排班', icon: 'Calendar' } },
      { path: 'execution', name: 'Execution', component: () => import('@/views/execution/ExecutionList.vue'), meta: { title: '治疗执行', icon: 'CircleCheck' } },
      { path: 'fee', name: 'Fee', component: () => import('@/views/fee/FeeMonitor.vue'), meta: { title: '治疗费用', icon: 'Money' } },
      { path: 'assessment', name: 'Assessment', component: () => import('@/views/assessment/AssessmentList.vue'), meta: { title: '康复评定', icon: 'DataLine' } },
      { path: 'document', name: 'Document', component: () => import('@/views/document/DocumentList.vue'), meta: { title: '电子文书', icon: 'Tickets' } },
      { path: 'insurance', name: 'Insurance', component: () => import('@/views/insurance/InsuranceLimit.vue'), meta: { title: '医保风控', icon: 'Lock' } },
      { path: 'report', name: 'Report', component: () => import('@/views/report/WorkloadReport.vue'), meta: { title: '数据报表', icon: 'PieChart' } },
      { path: 'outpatient', name: 'Outpatient', component: () => import('@/views/outpatient/AppointmentList.vue'), meta: { title: '门诊治疗', icon: 'Clock' } },
      { path: 'consultation', name: 'Consultation', component: () => import('@/views/consultation/ConsultationList.vue'), meta: { title: '会诊治疗', icon: 'Share' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.public) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
