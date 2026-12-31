import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'courses', name: 'courses', component: () => import('../views/CourseList.vue'), meta: { title: '课程管理' } },
      { path: 'courses/:id', name: 'courseDetail', component: () => import('../views/CourseDetail.vue'), meta: { title: '课程详情' } },
      { path: 'assignments', name: 'assignments', component: () => import('../views/AssignmentList.vue'), meta: { title: '作业管理' } },
      { path: 'assignments/:id', name: 'assignmentDetail', component: () => import('../views/AssignmentDetail.vue'), meta: { title: '作业详情' } },
      { path: 'questions', name: 'questions', component: () => import('../views/QuestionList.vue'), meta: { title: '题库管理', roles: ['TEACHER', 'ADMIN'] } },
      { path: 'grading', name: 'grading', component: () => import('../views/Grading.vue'), meta: { title: '作业批改', roles: ['TEACHER', 'ADMIN'] } },
      { path: 'my-submissions', name: 'mySubmissions', component: () => import('../views/MySubmissions.vue'), meta: { title: '我的提交', roles: ['STUDENT'] } },
      { path: 'notices', name: 'notices', component: () => import('../views/NoticeList.vue'), meta: { title: '通知公告' } },
      { path: 'users', name: 'users', component: () => import('../views/admin/UserList.vue'), meta: { title: '用户管理', roles: ['ADMIN'] } },
      { path: 'majors', name: 'majors', component: () => import('../views/admin/MajorList.vue'), meta: { title: '专业管理', roles: ['ADMIN'] } },
      { path: 'classes', name: 'classes', component: () => import('../views/admin/ClassList.vue'), meta: { title: '班级管理', roles: ['ADMIN'] } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '计算机学科在线作业系统'
  const token = localStorage.getItem('token')
  if (to.meta.public) {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.meta.roles && user && !to.meta.roles.includes(user.role)) {
    next('/dashboard')
    return
  }
  next()
})

export default router
