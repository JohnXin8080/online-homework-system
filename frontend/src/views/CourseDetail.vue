<template>
  <div v-if="course">
    <div class="page-card">
      <div class="head">
        <div>
          <h3 class="page-title">{{ course.courseName }} <el-tag size="small">{{ course.courseCode }}</el-tag></h3>
          <div class="meta">
            <span>授课教师：{{ course.teacherName }}</span>
            <span>学分：{{ course.credit }}</span>
            <span>学时：{{ course.hours }}</span>
            <span>学期：{{ course.term }}</span>
            <span>授课班级：{{ course.classNames || '未绑定' }}</span>
          </div>
          <div class="text-muted intro">{{ course.intro || '暂无课程简介' }}</div>
        </div>
        <el-button icon="Back" @click="$router.push('/courses')">返回</el-button>
      </div>
    </div>

    <div class="page-card mt">
      <el-tabs v-model="tab">
        <el-tab-pane label="作业列表" name="assignments">
          <el-table :data="assignments" v-loading="loading" size="small" empty-text="暂无作业">
            <el-table-column prop="title" label="作业标题" min-width="200" show-overflow-tooltip />
            <el-table-column label="截止时间" width="160">
              <template #default="{ row }">{{ row.deadline }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="提交情况" width="110" align="center">
              <template #default="{ row }">{{ row.submittedCount }}/{{ row.totalCount }}</template>
            </el-table-column>
            <el-table-column v-if="userStore.isStudent" label="我的状态" width="110">
              <template #default="{ row }">
                <el-tag v-if="row.myStatus === 'GRADED'" type="success" size="small">{{ row.myScore }} 分</el-tag>
                <el-tag v-else-if="row.myStatus" type="warning" size="small">已提交</el-tag>
                <el-tag v-else type="info" size="small">未提交</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="$router.push(`/assignments/${row.id}`)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="!userStore.isStudent" label="学生名单" name="students">
          <el-table :data="students" size="small" empty-text="暂无学生">
            <el-table-column prop="studentNo" label="学号" width="150" />
            <el-table-column prop="studentName" label="姓名" width="120" />
            <el-table-column prop="clazzName" label="班级" min-width="180" />
            <el-table-column prop="enrolledAt" label="选课时间" width="170" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="!userStore.isStudent" label="成绩统计" name="stats">
          <el-row :gutter="12">
            <el-col :xs="12" :sm="6"><div class="mini"><div class="stat-value">{{ stats.studentCount ?? 0 }}</div><div class="stat-label">选课人数</div></div></el-col>
            <el-col :xs="12" :sm="6"><div class="mini"><div class="stat-value">{{ stats.assignmentCount ?? 0 }}</div><div class="stat-label">已发布作业</div></div></el-col>
            <el-col :xs="12" :sm="6"><div class="mini"><div class="stat-value">{{ stats.avgScore ?? '-' }}</div><div class="stat-label">课程平均分</div></div></el-col>
            <el-col :xs="12" :sm="6"><div class="mini"><div class="stat-value">{{ stats.submitRate ?? 0 }}%</div><div class="stat-label">作业提交率</div></div></el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { courseStats, courseStudents, getCourse, pageAssignments } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const course = ref(null)
const assignments = ref([])
const students = ref([])
const stats = ref({})
const tab = ref('assignments')
const loading = ref(false)

const statusText = (s) => ({ DRAFT: '草稿', PUBLISHED: '进行中', CLOSED: '已截止' }[s] || s)
const statusType = (s) => ({ DRAFT: 'info', PUBLISHED: 'success', CLOSED: 'warning' }[s] || 'info')

onMounted(async () => {
  const id = route.params.id
  loading.value = true
  try {
    const detail = await getCourse(id)
    course.value = detail.course
    const page = await pageAssignments({ courseId: id, page: 1, size: 100 })
    assignments.value = page.list
    if (!userStore.isStudent) {
      const [stu, st] = await Promise.all([courseStudents(id), courseStats(id)])
      students.value = stu
      stats.value = st
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: #606266;
  font-size: 13px;
  margin-bottom: 8px;
}

.intro {
  max-width: 900px;
}

.mt {
  margin-top: 12px;
}

.mini {
  background: #f7f9fc;
  border-radius: 8px;
  padding: 14px;
  margin-bottom: 10px;
  text-align: center;
}
</style>
