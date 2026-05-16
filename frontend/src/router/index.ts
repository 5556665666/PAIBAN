import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/components/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'Dashboard', component: () => import('@/views/Dashboard.vue') },
      { path: 'organizations', name: 'OrganizationList', component: () => import('@/views/OrganizationList.vue'), meta: { adminOnly: true } },
      { path: 'departments', name: 'DepartmentList', component: () => import('@/views/DepartmentList.vue'), meta: { adminOnly: true } },
      { path: 'positions', name: 'PositionList', component: () => import('@/views/PositionList.vue'), meta: { adminOnly: true } },
      { path: 'employees', name: 'EmployeeList', component: () => import('@/views/EmployeeList.vue'), meta: { adminOnly: true } },
      { path: 'shift-templates', name: 'ShiftTemplateList', component: () => import('@/views/ShiftTemplateList.vue'), meta: { adminOnly: true } },
      { path: 'schedule-generate', name: 'ScheduleGenerate', component: () => import('@/views/ScheduleGenerate.vue'), meta: { adminOnly: true } },
      { path: 'manual-schedule', name: 'ManualSchedule', component: () => import('@/views/ManualSchedule.vue'), meta: { adminOnly: true } },
      { path: 'schedule-versions', name: 'ScheduleVersionList', component: () => import('@/views/ScheduleVersionList.vue'), meta: { adminOnly: true } },
      { path: 'leave-requests', name: 'LeaveRequestList', component: () => import('@/views/LeaveRequestList.vue'), meta: { adminOnly: true } },
      { path: 'reports', name: 'ReportList', component: () => import('@/views/ReportList.vue'), meta: { adminOnly: true } },
      { path: 'my-schedule', name: 'MySchedule', component: () => import('@/views/MySchedule.vue') },
      { path: 'my-leaves', name: 'MyLeaves', component: () => import('@/views/MyLeaves.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null

  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next(user?.role === 'ADMIN' ? '/' : '/my-schedule')
  } else if (to.meta.adminOnly && user?.role !== 'ADMIN') {
    next('/my-schedule')
  } else if (to.path === '/' && user?.role === 'EMPLOYEE') {
    next('/my-schedule')
  } else {
    next()
  }
})

export default router
