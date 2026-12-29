<template>
  <div>
    <el-row :gutter="12">
      <el-col v-for="card in cards" :key="card.label" :xs="12" :sm="8" :md="6" :lg="itemSpan">
        <div class="page-card stat-card">
          <div class="stat-icon" :style="{ background: card.color }">
            <el-icon :size="20"><component :is="card.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="12" class="mt">
      <el-col :xs="24" :md="15">
        <div class="page-card">
          <h3 class="page-title">{{ userStore.isStudent ? '待完成作业' : (userStore.isAdmin ? '最近发布的作业' : '待批改提交') }}</h3>
          <el-table :data="todoList" size="small" v-loading="loading" empty-text="暂无数据">
            <el-table-column prop="title" label="作业标题" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">{{ row.title || row.assignmentTitle }}</template>
            </el-table-column>
            <el-table-column prop="courseName" label="课程" width="150" show-overflow-tooltip />
            <el-table-column label="截止时间" width="160">
              <template #default="{ row }">{{ row.deadline || row.submitTime }}</template>
            </el-table-column>
            <el-table-column v-if="!userStore.isStudent" label="提交人数" width="100">
              <template #default="{ row }">{{ row.submittedCount ?? '-' }}/{{ row.totalCount ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="go(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :md="9">
        <div class="page-card">
          <h3 class="page-title">最新公告</h3>
          <el-timeline v-if="notices.length">
            <el-timeline-item v-for="n in notices" :key="n.id" :timestamp="n.createdAt" placement="top">
              <div class="notice-title" @click="$router.push('/notices')">{{ n.title }}</div>
              <div class="text-muted">{{ n.courseName || '全院公告' }} · {{ n.publisherName }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无公告" :image-size="70" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { latestNotices, overview, pageAssignments, pendingSubmissions } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const router = useRouter()
const data = ref({})
const notices = ref([])
const todoList = ref([])
const loading = ref(false)

const itemSpan = computed(() => (userStore.isStudent ? 6 : 6))

const cards = computed(() => {
  const d = data.value
  if (userStore.isStudent) {
    return [
      { label: '在修课程', value: d.courseTotal ?? 0, icon: 'Reading', color: '#409eff' },
      { label: '应交作业', value: d.assignmentTotal ?? 0, icon: 'Document', color: '#67c23a' },
      { label: '已提交', value: d.submissionTotal ?? 0, icon: 'Finished', color: '#e6a23c' },
      { label: '待完成', value: d.pendingGrade ?? 0, icon: 'AlarmClock', color: '#f56c6c' },
      { label: '平均得分', value: d.avgScore ?? '-', icon: 'TrendCharts', color: '#909399' },
      { label: '提交率(%)', value: d.submitRate ?? 0, icon: 'PieChart', color: '#8e44ad' }
    ]
  }
  const list = [
    { label: '课程总数', value: d.courseTotal ?? 0, icon: 'Reading', color: '#409eff' },
    { label: '作业总数', value: d.assignmentTotal ?? 0, icon: 'Document', color: '#67c23a' },
    { label: '累计提交', value: d.submissionTotal ?? 0, icon: 'Upload', color: '#e6a23c' },
    { label: '待批改', value: d.pendingGrade ?? 0, icon: 'EditPen', color: '#f56c6c' },
    { label: '平均分', value: d.avgScore ?? '-', icon: 'TrendCharts', color: '#909399' },
    { label: '提交率(%)', value: d.submitRate ?? 0, icon: 'PieChart', color: '#8e44ad' }
  ]
  if (userStore.isAdmin) {
    list.unshift({ label: '学生总数', value: d.studentTotal ?? 0, icon: 'User', color: '#2c5282' })
    list.splice(1, 0, { label: '教师总数', value: d.teacherTotal ?? 0, icon: 'Avatar', color: '#16a085' })
  }
  return list
})

const go = (row) => {
  if (row.assignmentId) {
    router.push(`/assignments/${row.assignmentId}`)
  } else {
    router.push(`/assignments/${row.id}`)
  }
}

onMounted(async () => {
  loading.value = true
  try {
    const [ov, ns] = await Promise.all([overview(), latestNotices(5)])
    data.value = ov
    notices.value = ns
    if (userStore.isStudent) {
      const page = await pageAssignments({ page: 1, size: 100 })
      todoList.value = page.list.filter((a) => !a.myStatus && a.status !== 'CLOSED').slice(0, 6)
    } else if (userStore.isTeacher) {
      todoList.value = (await pendingSubmissions()).slice(0, 6)
    } else {
      const page = await pageAssignments({ page: 1, size: 100 })
      todoList.value = page.list.filter((a) => a.status !== 'DRAFT').slice(0, 6)
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.mt {
  margin-top: 12px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  padding: 16px;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notice-title {
  font-size: 14px;
  cursor: pointer;
  color: #303133;
  margin-bottom: 2px;
}

.notice-title:hover {
  color: #409eff;
}
</style>
