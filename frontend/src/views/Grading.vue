<template>
  <div class="page-card">
    <h3 class="page-title">待批改作业</h3>
    <div class="toolbar">
      <span class="text-muted">共 {{ list.length }} 份待批改提交</span>
      <div class="grow" />
      <el-button icon="Refresh" @click="load">刷新</el-button>
    </div>
    <el-table :data="list" v-loading="loading" size="default" empty-text="暂无待批改作业">
      <el-table-column prop="assignmentTitle" label="作业标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="courseName" label="课程" width="160" show-overflow-tooltip />
      <el-table-column prop="studentNo" label="学号" width="140" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column prop="submitTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/assignments/${row.assignmentId}`)">查看作业</el-button>
          <el-button link type="primary" @click="openGrade(row)">批改</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="批改作业" width="500px">
      <el-form label-width="80px">
        <el-form-item label="学生">{{ current.studentName }}（{{ current.studentNo }}）</el-form-item>
        <el-form-item label="提交内容">
          <div class="sub-content">{{ current.content || '（无文字内容）' }}</div>
        </el-form-item>
        <el-form-item label="附件">
          <a v-if="current.filePath" :href="current.filePath" target="_blank">{{ current.fileName }}</a>
          <span v-else class="text-muted">无附件</span>
        </el-form-item>
        <el-form-item label="得分">
          <el-input-number v-model="score" :min="0" :max="current.fullScore || 100" />
          <span class="text-muted ml">满分 {{ current.fullScore || 100 }}</span>
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="comment" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存批改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { gradeSubmission, pendingSubmissions } from '../api'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const current = ref({})
const score = ref(100)
const comment = ref('')

const load = async () => {
  loading.value = true
  try {
    list.value = await pendingSubmissions()
  } finally {
    loading.value = false
  }
}

const openGrade = (row) => {
  current.value = { ...row }
  score.value = row.fullScore || 100
  comment.value = ''
  visible.value = true
}

const save = async () => {
  saving.value = true
  try {
    await gradeSubmission(current.value.id, { score: score.value, comment: comment.value })
    ElMessage.success('批改成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.ml {
  margin-left: 10px;
}

.sub-content {
  background: #f7f9fc;
  border-radius: 6px;
  padding: 10px;
  width: 100%;
  max-height: 140px;
  overflow-y: auto;
  white-space: pre-wrap;
  line-height: 1.7;
}
</style>
