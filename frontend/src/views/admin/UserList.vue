<template>
  <div class="page-card">
    <h3 class="page-title">用户管理</h3>
    <div class="toolbar">
      <el-radio-group v-model="query.role" @change="reload">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="STUDENT">学生</el-radio-button>
        <el-radio-button label="TEACHER">教师</el-radio-button>
        <el-radio-button label="ADMIN">管理员</el-radio-button>
      </el-radio-group>
      <el-select v-model="query.clazzId" placeholder="全部班级" clearable style="width: 200px" @change="reload">
        <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="姓名 / 账号 / 学号" clearable style="width: 200px" @keyup.enter="reload" />
      <el-button type="primary" icon="Search" @click="reload">查询</el-button>
      <div class="grow" />
      <el-button type="success" icon="Plus" @click="openDialog()">新增用户</el-button>
    </div>

    <el-table :data="list" v-loading="loading" size="default" empty-text="暂无用户">
      <el-table-column prop="username" label="账号" width="140" />
      <el-table-column prop="realName" label="姓名" width="100" />
      <el-table-column prop="userNo" label="学号/工号" width="140" />
      <el-table-column label="角色" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.role === 'ADMIN' ? 'danger' : (row.role === 'TEACHER' ? 'warning' : 'success')">
            {{ roleText(row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="clazzName" label="班级" min-width="160" />
      <el-table-column prop="majorName" label="专业" min-width="140" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="primary" @click="handleReset(row)">重置密码</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggle(row)">{{ row.status === 1 ? '停用' : '启用' }}</el-button>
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

    <el-dialog v-model="visible" :title="form.id ? '编辑用户' : '新增用户'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" :disabled="!!form.id" style="width: 100%">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="如 s1120245703" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="学号/工号">
          <el-input v-model="form.userNo" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.role === 'STUDENT'" label="所属班级">
          <el-select v-model="form.clazzId" placeholder="请选择班级" style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="`${c.className}（${c.majorName}）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-alert v-if="!form.id" type="info" :closable="false" title="新增用户默认密码为 123456" />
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
import {
  changeUserStatus,
  createUser,
  deleteUser,
  listClasses,
  pageUsers,
  resetPassword,
  updateUser
} from '../../api'

const list = ref([])
const total = ref(0)
const classes = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const formRef = ref()

const query = reactive({ role: '', clazzId: null, keyword: '', page: 1, size: 10 })
const form = reactive({
  id: null, role: 'STUDENT', username: '', realName: '', userNo: '', gender: '男', clazzId: null, email: '', phone: ''
})
const rules = {
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const roleText = (r) => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[r] || r)

const load = async () => {
  loading.value = true
  try {
    const data = await pageUsers({ ...query, role: query.role || undefined })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const reload = () => {
  query.page = 1
  load()
}

const openDialog = (row) => {
  Object.assign(form, {
    id: null, role: 'STUDENT', username: '', realName: '', userNo: '', gender: '男', clazzId: null, email: '', phone: ''
  })
  if (row) {
    Object.assign(form, {
      id: row.id, role: row.role, username: row.username, realName: row.realName, userNo: row.userNo,
      gender: row.gender || '男', clazzId: row.clazzId, email: row.email, phone: row.phone
    })
  }
  visible.value = true
}

const save = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateUser(form.id, { ...form })
    } else {
      await createUser({ ...form })
    }
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleReset = async (row) => {
  await ElMessageBox.confirm(`确认将「${row.realName}」的密码重置为 123456？`, '提示', { type: 'warning' })
  await resetPassword(row.id)
  ElMessage.success('密码已重置')
}

const toggle = async (row) => {
  await changeUserStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('状态已更新')
  load()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除用户「${row.realName}」？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  classes.value = await listClasses({})
})
</script>
