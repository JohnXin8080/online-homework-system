<template>
  <div class="page-card">
    <h3 class="page-title">班级管理</h3>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="班级名称 / 专业" clearable style="width: 220px" @keyup.enter="load" />
      <el-select v-model="majorId" placeholder="全部专业" clearable style="width: 200px" @change="load">
        <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
      </el-select>
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <div class="grow" />
      <el-button type="success" icon="Plus" @click="openDialog()">新增班级</el-button>
    </div>
    <el-table :data="list" v-loading="loading" empty-text="暂无班级">
      <el-table-column prop="className" label="班级名称" min-width="200" />
      <el-table-column prop="grade" label="年级" width="90" align="center" />
      <el-table-column prop="majorName" label="所属专业" min-width="170" />
      <el-table-column prop="headTeacherName" label="班主任" width="110" />
      <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑班级' : '新增班级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="如 24软件开发4班" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="如 2024" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="form.headTeacherId" clearable style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteClass, listClasses, listMajors, listTeachers, saveClass } from '../../api'

const list = ref([])
const majors = ref([])
const teachers = ref([])
const keyword = ref('')
const majorId = ref(null)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const formRef = ref()
const form = reactive({ id: null, className: '', grade: '2024', majorId: null, headTeacherId: null })
const rules = {
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    list.value = await listClasses({ keyword: keyword.value || undefined, majorId: majorId.value })
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, className: '', grade: '2024', majorId: null, headTeacherId: null })
  if (row) Object.assign(form, row)
  visible.value = true
}

const save = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveClass({ ...form })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除班级「${row.className}」？`, '提示', { type: 'warning' })
  await deleteClass(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  const [m, t] = await Promise.all([listMajors({}), listTeachers()])
  majors.value = m
  teachers.value = t
})
</script>
