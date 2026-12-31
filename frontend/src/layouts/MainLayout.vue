<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '210px'" class="aside">
      <div class="logo">
        <el-icon><Notebook /></el-icon>
        <span v-if="!collapsed">在线作业系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#1f2d3d"
        text-color="#c0c9d4"
        active-text-color="#ffd04b"
        router
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <span class="page-name">{{ route.meta.title || '工作台' }}</span>
        </div>
        <div class="header-right">
          <el-tag size="small" :type="roleTagType" effect="dark" round>{{ userStore.roleName }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="28" class="avatar">{{ shortName }}</el-avatar>
              <span class="hide-sm">{{ userStore.user?.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(window.innerWidth < 900)

const allMenus = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  { path: '/courses', title: '课程管理', icon: 'Reading' },
  { path: '/assignments', title: '作业管理', icon: 'Document' },
  { path: '/questions', title: '题库管理', icon: 'Collection', roles: ['TEACHER', 'ADMIN'] },
  { path: '/grading', title: '作业批改', icon: 'EditPen', roles: ['TEACHER', 'ADMIN'] },
  { path: '/my-submissions', title: '我的提交', icon: 'Finished', roles: ['STUDENT'] },
  { path: '/notices', title: '通知公告', icon: 'Bell' },
  { path: '/users', title: '用户管理', icon: 'User', roles: ['ADMIN'] },
  { path: '/majors', title: '专业管理', icon: 'School', roles: ['ADMIN'] },
  { path: '/classes', title: '班级管理', icon: 'OfficeBuilding', roles: ['ADMIN'] }
]

const menus = computed(() => allMenus.filter((m) => !m.roles || m.roles.includes(userStore.role)))

const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))
const shortName = computed(() => (userStore.user?.realName || 'U').slice(0, 1))

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  await ElMessageBox.confirm('确认退出登录吗？', '提示', { type: 'warning' })
  userStore.logout()
  router.push('/login')
}

const onResize = () => {
  collapsed.value = window.innerWidth < 900
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  if (!userStore.user) {
    userStore.refresh().catch(() => {})
  }
})
onUnmounted(() => window.removeEventListener('resize', onResize))
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: #1f2d3d;
  transition: width 0.2s;
  overflow-x: hidden;
}

.logo {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 18px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.aside :deep(.el-menu) {
  border-right: none;
}

.header {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  padding: 0 18px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  font-size: 18px;
  cursor: pointer;
  color: #606266;
}

.page-name {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.avatar {
  background: #409eff;
}

.main {
  padding: 16px;
  overflow-y: auto;
}
</style>
