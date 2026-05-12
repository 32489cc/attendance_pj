import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/login-select',
    name: 'LoginSelect',
    component: () => import('@/views/LoginSelect.vue')
  },
  {
    path: '/employee/login',
    name: 'EmployeeLogin',
    component: () => import('@/views/employee/Login.vue')
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue')
  },
  {
    path: '/employee',
    component: () => import('@/components/layouts/EmployeeLayout.vue'),
    meta: { requiresAuth: true, role: 'employee' },
    children: [
      { path: '', redirect: '/employee/dashboard' },
      { path: 'dashboard', name: 'EmployeeDashboard', component: () => import('@/views/employee/Dashboard.vue') },
      { path: 'monthly', name: 'MonthlyReport', component: () => import('@/views/employee/MonthlyReport.vue') },
      { path: 'leave', name: 'LeaveRequest', component: () => import('@/views/employee/LeaveRequest.vue') },
      { path: 'messages', name: 'EmployeeMessages', component: () => import('@/views/employee/Messages.vue') },
      { path: 'profile', name: 'EmployeeProfile', component: () => import('@/views/employee/Profile.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/components/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'attendance', name: 'AttendanceView', component: () => import('@/views/admin/AttendanceView.vue') },
      { path: 'leave', name: 'LeaveManagement', component: () => import('@/views/admin/LeaveManagement.vue') },
      { path: 'messages', name: 'AdminMessages', component: () => import('@/views/admin/Messages.vue') },
      { path: 'employee/all', name: 'EmployeeList', component: () => import('@/views/admin/EmployeeList.vue') },
      { path: 'attendance-chart', name: 'AttendanceChart', component: () => import('@/views/admin/AttendanceChart.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth) {
    if (!auth.isLoggedIn) {
      next('/')
      return
    }
    if (to.meta.role && auth.user?.role !== to.meta.role) {
      next(auth.user?.role === 'admin' ? '/admin' : '/employee')
      return
    }
  }
  next()
})

export default router
