<template>
  <div class="page-card">
    <h3 class="page-title">{{ userStore.isStudent ? '我的作业' : '作业管理' }}</h3>
    <div class="toolbar">
      <el-select v-model="query.courseId" placeholder="全部课程" clearable style="width: 190px" @change="load">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-select v-if="!userStore.isStudent" v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="load">
        <el-option label="草稿" value="DRAFT" />
        <el-option label="进行中" value="PUBLISHED" />
        <el-option label="已截止" value="CLOSED" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="作业标题关键字" clearable style="width: 200px" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <div class="grow" />
      <el-button v-if="!userStore.isStudent" type="success" icon="Plus" @click="openDialog">发布作业</el-button>
    </div>

    <el-table :data="list" v-loading="loading" size="default" empty-text="暂无作业">
      <el-table-column prop="title" label="作业标题" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          <el-link type="primary" :underline="false" @click="$router.push(`/assignments/${row.id}`)">{{ row.title }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="courseName" label="课程" width="160" show-overflow-tooltip />
      <el-table-column label="类型" width="95" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="typeTag(row.assignmentType)">{{ typeText(row.assignmentType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="截止时间" width="165">
        <template #default="{ row }">{{ row.deadline }}</template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="{ row }">
          <el-tag size="small" :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交/应交" width="110" align="center">
        <template #default="{ row }">{{ row.submittedCount }}/{{ row.totalCount }}</template>
      </el-table-column>
      <el-table-column v-if="userStore.isStudent" label="我的状态" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.myStatus === 'GRADED'" type="success" size="small">{{ row.myScore }} 分</el-tag>
          <el-tag v-else-if="row.myStatus === 'RETURNED'" type="danger" size="small">已退回</el-tag>
          <el-tag v-else-if="row.myStatus" type="warning" size="small">已提交</el-tag>
          <el-tag v-else type="info" size="small">未提交</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="!userStore.isStudent" label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/assignments/${row.id}`)">批改</el-button>
          <el-button v-if="row.status === 'DRAFT'" link type="success" @click="handlePublish(row)">发布</el-button>
          <el-button v-if="row.status === 'PUBLISHED'" link type="warning" @click="handleClose(row)">截止</el-button>
          <el-button link type="primary" @click="handleExport(row)">导出</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="load"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="发布作业" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseName}（${c.term}）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="作业类型" prop="assignmentType">
          <el-select v-model="form.assignmentType" placeholder="请选择作业类型" style="width: 100%">
            <el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="作业要求" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="满分">
          <el-input-number v-model="form.fullScore" :min="1" :max="150" />
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-alert type="info" :closable="false" title="新建的作业为草稿状态，需在列表中点击“发布”后学生才能看到并提交。" />
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  closeAssignment,
  createAssignment,
  deleteAssignment,
  exportAssignmentUrl,
  pageAssignments,
  pageCourses,
  publishAssignment
} from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const courses = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ courseId: null, status: '', keyword: '', page: 1, size: 10 })
const form = reactive({ courseId: null, assignmentType: 'SHORT_ANSWER', title: '', content: '', fullScore: 100, deadline: '' })
const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  assignmentType: [{ required: true, message: '请选择作业类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入作业要求', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

const typeOptions = [
  { value: 'CHOICE', label: '选择题' },
  { value: 'TRUE_FALSE', label: '判断题' },
  { value: 'FILL', label: '填空题' },
  { value: 'SHORT_ANSWER', label: '简答题' },
  { value: 'PROGRAM', label: '程序题' }
]
const typeText = (t) => typeOptions.find((o) => o.value === t)?.label || '简答题'
const typeTag = (t) => ({ CHOICE: 'primary', TRUE_FALSE: 'success', FILL: 'warning', PROGRAM: 'danger' }[t] || 'info')

const statusText = (s) => ({ DRAFT: '草稿', PUBLISHED: '进行中', CLOSED: '已截止' }[s] || s)
const statusType = (s) => ({ DRAFT: 'info', PUBLISHED: 'success', CLOSED: 'warning' }[s] || 'info')

const load = async () => {
  loading.value = true
  try {
    const data = await pageAssignments(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  Object.assign(form, { courseId: query.courseId || null, assignmentType: 'SHORT_ANSWER', title: '', content: '', fullScore: 100, deadline: '' })
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await createAssignment({ ...form })
    ElMessage.success('已保存为草稿')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handlePublish = async (row) => {
  await ElMessageBox.confirm(`确认发布「${row.title}」？发布后学生即可看到并提交。`, '提示', { type: 'warning' })
  await publishAssignment(row.id)
  ElMessage.success('已发布')
  load()
}

const handleClose = async (row) => {
  await ElMessageBox.confirm(`确认提前截止「${row.title}」？截止后学生不能再提交。`, '提示', { type: 'warning' })
  await closeAssignment(row.id)
  ElMessage.success('已截止')
  load()
}

const handleExport = (row) => {
  const token = localStorage.getItem('token')
  fetch(exportAssignmentUrl(row.id), { headers: { Authorization: `Bearer ${token}` } })
    .then((res) => res.blob())
    .then((blob) => {
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${row.title}-成绩.csv`
      a.click()
      URL.revokeObjectURL(url)
    })
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除「${row.title}」？`, '提示', { type: 'warning' })
  await deleteAssignment(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  const data = await pageCourses({ page: 1, size: 100 })
  courses.value = data.list
})
</script>
