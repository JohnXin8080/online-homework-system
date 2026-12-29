<template>
  <div class="page-card">
    <h3 class="page-title">个人中心</h3>
    <el-row :gutter="16">
      <el-col :xs="24" :md="10">
        <div class="info-card">
          <el-avatar :size="64" class="avatar">{{ shortName }}</el-avatar>
          <div class="name">{{ user.realName }}</div>
          <el-tag :type="tagType" effect="dark" round>{{ userStore.roleName }}</el-tag>
          <el-descriptions :column="1" border size="small" class="desc">
            <el-descriptions-item label="账号">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="学号/工号">{{ user.userNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="班级">{{ user.clazzName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="专业">{{ user.majorName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ user.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ user.phone || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
      <el-col :xs="24" :md="14">
        <div class="info-card">
          <div class="sub-title">修改密码</div>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="pwd-form">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="form.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirm">
              <el-input v-model="form.confirm" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const user = computed(() => userStore.user || {})
const shortName = computed(() => (user.value.realName || 'U').slice(0, 1))
const tagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))
const formRef = ref()
const saving = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码不少于 6 位', trigger: 'blur' }],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

const submit = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    location.href = '/login'
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.info-card {
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 20px;
  height: 100%;
  text-align: center;
}

.avatar {
  background: #409eff;
  font-size: 24px;
}

.name {
  font-size: 18px;
  font-weight: 600;
  margin: 10px 0 6px;
}

.desc {
  margin-top: 16px;
  text-align: left;
}

.sub-title {
  font-size: 15px;
  font-weight: 600;
  text-align: left;
  margin-bottom: 16px;
}

.pwd-form {
  text-align: left;
  max-width: 420px;
}
</style>
