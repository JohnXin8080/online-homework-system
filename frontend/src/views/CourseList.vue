<template>
  <div class="page-card">
    <h3 class="page-title">课程管理</h3>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="课程名称 / 编号 / 教师" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <el-button icon="Refresh" @click="reset">重置</el-button>
      <div class="grow" />
      <el-button v-if="!userStore.isStudent" type="success" icon="Plus" @click="openDialog()">新建课程</el-button>
    </div>

    <el-table :data="list" v-loading="loading" size="default" empty-text="暂无课程">
      <el-table-column prop="courseCode" label="课程编号" width="110" />
      <el-table-column prop="courseName" label="课程名称" min-width="150" />
      <el-table-column prop="teacherName" label="授课教师" width="100" />
      <el-table-column prop="credit" label="学分" width="70" align="center" />
      <el-table-column prop="hours" label="学时" width="70" align="center" />
      <el-table-column prop="term" label="学期" width="120" />
      <el-table-column prop="classNames" label="授课班级" min-width="180" show-overflow-tooltip />
      <el-table-column prop="studentCount" label="人数" width="70" align="center" />
      <el-table-column prop="assignmentCount" label="作业数" width="80" align="center" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/courses/${row.id}`)">详情</el-button>
          <el-button v-if="!userStore.isStudent" link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="!userStore.isStudent" link type="danger" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新建课程'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="课程编号" prop="courseCode">
          <el-input v-model="form.courseCode" placeholder="如 SE201" />
        </el-form-item>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" />
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credit" :min="1" :max="10" :step="0.5" />
          <span class="tip">学时</span>
          <el-input-number v-model="form.hours" :min="8" :max="128" :step="8" />
        </el-form-item>
        <el-form-item label="开课学期">
          <el-input v-model="form.term" placeholder="2026-2027-1" />
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" :disabled="userStore.isTeacher" placeholder="请选择" style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.realName}（${t.userNo}）`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课班级">
          <el-select v-model="form.classIds" multiple placeholder="可多选" style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="`${c.className}（${c.majorName}）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteCourse, getCourse, listClasses, listTeachers, pageCourses, saveCourse } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const teachers = ref([])
const classes = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ keyword: '', page: 1, size: 10 })
const form = reactive({ id: null, courseCode: '', courseName: '', credit: 3, hours: 48, term: '2026-2027-1', teacherId: null, intro: '', classIds: [] })
const rules = {
  courseCode: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const data = await pageCourses(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const reset = () => {
  query.keyword = ''
  query.page = 1
  load()
}

const openDialog = async (row) => {
  dialogVisible.value = true
  Object.assign(form, { id: null, courseCode: '', courseName: '', credit: 3, hours: 48, term: '2026-2027-1', teacherId: null, intro: '', classIds: [] })
  if (row) {
    const detail = await getCourse(row.id)
    Object.assign(form, {
      id: detail.course.id,
      courseCode: detail.course.courseCode,
      courseName: detail.course.courseName,
      credit: Number(detail.course.credit),
      hours: detail.course.hours,
      term: detail.course.term,
      teacherId: detail.course.teacherId,
      intro: detail.course.intro,
      classIds: detail.classIds
    })
  } else if (userStore.isTeacher) {
    form.teacherId = userStore.user.id
  }
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveCourse({ ...form })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除课程「${row.courseName}」吗？`, '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  if (!userStore.isStudent) {
    const [t, c] = await Promise.all([listTeachers(), listClasses({})])
    teachers.value = t
    classes.value = c
  }
})
</script>

<style scoped>
.tip {
  margin: 0 8px;
  color: #909399;
  font-size: 13px;
}
</style>
