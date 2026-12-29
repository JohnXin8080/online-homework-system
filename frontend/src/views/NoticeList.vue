<template>
  <div class="page-card">
    <h3 class="page-title">通知公告</h3>
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="标题 / 内容关键字" clearable style="width: 240px" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <div class="grow" />
      <el-button v-if="!userStore.isStudent" type="success" icon="Plus" @click="openDialog">发布公告</el-button>
    </div>

    <div v-loading="loading">
      <div v-for="n in list" :key="n.id" class="notice-item">
        <div class="notice-head">
          <span class="title">
            <el-tag v-if="n.top === 1" type="danger" size="small" effect="dark">置顶</el-tag>
            {{ n.title }}
          </span>
          <span class="text-muted">{{ n.createdAt }}</span>
        </div>
        <div class="text-muted sub">
          {{ n.courseName || '全院公告' }} · {{ n.publisherName }}
          <el-button v-if="!userStore.isStudent" link type="danger" size="small" @click="handleDelete(n)">删除</el-button>
        </div>
        <div class="content">{{ n.content }}</div>
      </div>
      <el-empty v-if="!loading && !list.length" description="暂无公告" />
    </div>

    <div class="pager">
      <el-pagination v-model:current-page="page" :page-size="size" :total="total" layout="total, prev, pager, next" @current-change="load" />
    </div>

    <el-dialog v-model="visible" title="发布公告" width="560px">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="关联课程">
          <el-select v-model="form.courseId" placeholder="不选则为全院公告" clearable style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.top" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="5" maxlength="2000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteNotice, pageCourses, pageNotices, saveNotice } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(5)
const keyword = ref('')
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const courses = ref([])
const form = reactive({ title: '', content: '', courseId: null, top: 0 })

const load = async () => {
  loading.value = true
  try {
    const data = await pageNotices({ keyword: keyword.value || undefined, page: page.value, size: size.value })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  Object.assign(form, { title: '', content: '', courseId: null, top: 0 })
  visible.value = true
}

const save = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  saving.value = true
  try {
    await saveNotice({ ...form })
    ElMessage.success('发布成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (n) => {
  await ElMessageBox.confirm(`确认删除公告「${n.title}」？`, '提示', { type: 'warning' })
  await deleteNotice(n.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  if (!userStore.isStudent) {
    const data = await pageCourses({ page: 1, size: 100 })
    courses.value = data.list
  }
})
</script>

<style scoped>
.notice-item {
  border-bottom: 1px solid #ebeef5;
  padding: 14px 4px;
}

.notice-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.title {
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}

.sub {
  margin: 4px 0 8px;
}

.content {
  color: #606266;
  font-size: 13px;
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>
