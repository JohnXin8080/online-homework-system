<template>
  <div class="login-page">
    <div class="login-box">
      <div class="brand">
        <h1>计算机学科在线作业系统</h1>
        <p>江西理工大学 · 工业软件学院</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" prefix-icon="Lock" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
      </el-form>

      <el-divider content-position="center">演示账号（密码均为 123456）</el-divider>
      <div class="quick">
        <el-button size="small" @click="fill('admin')">管理员</el-button>
        <el-button size="small" @click="fill('liutingcang')">教师 刘廷苍</el-button>
        <el-button size="small" @click="fill('s1120245703')">学生 周满娇</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const fill = (username) => {
  form.username = username
  form.password = '123456'
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #2c5282 55%, #409eff 100%);
  padding: 20px;
}

.login-box {
  width: 420px;
  max-width: 100%;
  background: #fff;
  border-radius: 14px;
  padding: 34px 32px 26px;
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.25);
}

.brand {
  text-align: center;
  margin-bottom: 22px;
}

.brand h1 {
  font-size: 21px;
  margin: 0 0 6px;
  color: #1f2d3d;
}

.brand p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.login-btn {
  width: 100%;
  margin-top: 6px;
  letter-spacing: 4px;
}

.quick {
  display: flex;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
