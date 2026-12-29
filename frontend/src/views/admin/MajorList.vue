<template>
  <div class="page-card">
    <h3 class="page-title">专业管理</h3>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="专业名称 / 代码 / 学院" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <div class="grow" />
      <el-button type="success" icon="Plus" @click="openDialog()">新增专业</el-button>
    </div>
    <el-table :data="list" v-loading="loading" empty-text="暂无专业">
      <el-table-column prop="college" label="所属学院" min-width="160" />
      <el-table-column prop="majorCode" label="专业代码" width="130" />
      <el-table-column prop="majorName" label="专业名称" min-width="160" />
      <el-table-column prop="description" label="专业简介" min-width="260" show-overflow-tooltip />
      <el-table-column prop="classCount" label="班级数" width="90" align="center" />
      <el-table-column prop="studentCount" label="学生数" width="90" align="center" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑专业' : '新增专业'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="所属学院" prop="college">
          <el-input v-model="form.college" />
        </el-form-item>
        <el-form-item label="专业代码" prop="majorCode">
          <el-input v-model="form.majorCode" placeholder="如 080902" />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" />
        </el-form-item>
        <el-form-item label="专业简介">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="255" show-word-limit />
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
import { deleteMajor, listMajors, saveMajor } from '../../api'

const list = ref([])
const keyword = ref('')
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const formRef = ref()
const form = reactive({ id: null, college: '', majorCode: '', majorName: '', description: '' })
const rules = {
  college: [{ required: true, message: '请输入学院', trigger: 'blur' }],
  majorCode: [{ required: true, message: '请输入专业代码', trigger: 'blur' }],
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    list.value = await listMajors({ keyword: keyword.value || undefined })
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, college: '', majorCode: '', majorName: '', description: '' })
  if (row) Object.assign(form, row)
  visible.value = true
}

const save = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await saveMajor({ ...form })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除专业「${row.majorName}」？`, '提示', { type: 'warning' })
  await deleteMajor(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
