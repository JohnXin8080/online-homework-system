<template>
  <div v-if="assignment">
    <div class="page-card">
      <div class="head">
        <div>
          <h3 class="page-title">{{ assignment.title }}</h3>
          <div class="meta">
            <span>课程：{{ assignment.courseName }}</span>
            <span>类型：{{ typeText(assignment.assignmentType) }}</span>
            <span>教师：{{ assignment.teacherName }}</span>
            <span>满分：{{ assignment.fullScore }}</span>
            <span>截止：{{ assignment.deadline }}</span>
          </div>
        </div>
        <div class="head-right">
          <el-tag :type="statusType(assignment.status)">{{ statusText(assignment.status) }}</el-tag>
          <el-button icon="Back" @click="$router.back()">返回</el-button>
        </div>
      </div>
      <el-divider />
      <div class="content-box">{{ assignment.content }}</div>
      <div v-if="assignment.attachmentPath" class="attach">
        <el-icon><Paperclip /></el-icon>
        <a :href="assignment.attachmentPath" target="_blank">{{ assignment.attachmentName }}</a>
      </div>
    </div>

    <!-- 学生视角 -->
    <div v-if="userStore.isStudent" class="page-card mt">
      <h3 class="page-title">我的提交</h3>
      <el-descriptions v-if="mySub" :column="2" border size="small" class="mb">
        <el-descriptions-item label="提交时间">{{ mySub.submitTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag size="small" :type="mySub.status === 'GRADED' ? 'success' : 'warning'">{{ subStatusText(mySub.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="得分">{{ mySub.score ?? '待批改' }}</el-descriptions-item>
        <el-descriptions-item label="教师评语">{{ mySub.comment || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="提交内容" :span="2">{{ mySub.content || '（无文字内容）' }}</el-descriptions-item>
      </el-descriptions>

      <template v-if="canSubmit">
        <el-form label-width="80px">
          <el-form-item label="文字内容">
            <el-input v-model="submitForm.content" type="textarea" :rows="4" maxlength="1000" show-word-limit placeholder="可填写实验总结、思路说明等" />
          </el-form-item>
          <el-form-item label="附件">
            <el-upload
              :action="UPLOAD_URL"
              :headers="uploadHeaders"
              :limit="1"
              :on-success="onUploadSuccess"
              :on-remove="() => { submitForm.fileName = ''; submitForm.filePath = '' }"
            >
              <el-button icon="Upload">选择文件</el-button>
              <template #tip>
                <div class="text-muted">支持 zip、docx、pdf、图片等，单个文件不超过 20MB</div>
              </template>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ mySub ? '更新提交' : '提交作业' }}</el-button>
            <span class="text-muted ml">{{ assignment.status === 'CLOSED' ? '作业已截止，无法提交' : '截止前可重复提交覆盖' }}</span>
          </el-form-item>
        </el-form>
      </template>
      <el-alert v-else-if="mySub" type="success" :closable="false" title="作业已批改，不能再修改提交。" />
    </div>

    <!-- 教师 / 管理员视角 -->
    <div v-else class="page-card mt">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane label="提交与批改" name="submissions">
          <div class="toolbar">
            <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 150px" @change="loadSubmissions">
              <el-option label="已提交待批改" value="SUBMITTED" />
              <el-option label="已批改" value="GRADED" />
              <el-option label="已退回" value="RETURNED" />
            </el-select>
            <span class="text-muted">应交 {{ assignment.totalCount }} 人，已交 {{ submissions.length }} 人</span>
            <div class="grow" />
            <el-button icon="Download" @click="handleExport">导出成绩</el-button>
          </div>
          <el-table :data="submissions" size="small" empty-text="暂无提交">
            <el-table-column prop="studentNo" label="学号" width="140" />
            <el-table-column prop="studentName" label="姓名" width="100" />
            <el-table-column prop="submitTime" label="提交时间" width="165" />
            <el-table-column label="是否迟交" width="95" align="center">
              <template #default="{ row }">
                <el-tag v-if="isLate(row)" type="danger" size="small">迟交</el-tag>
                <span v-else class="text-muted">正常</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 'GRADED' ? 'success' : (row.status === 'RETURNED' ? 'danger' : 'warning')">
                  {{ subStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="得分" width="80" align="center">
              <template #default="{ row }">{{ row.score ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="comment" label="评语" min-width="180" show-overflow-tooltip />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openGrade(row)">批改</el-button>
                <el-button link type="primary" @click="previewSubmission(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="成绩统计" name="stats">
          <el-row :gutter="12" class="mb">
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.submittedCount ?? 0 }}</div><div class="stat-label">已交人数</div></div></el-col>
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.gradedCount ?? 0 }}</div><div class="stat-label">已批人数</div></div></el-col>
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.lateCount ?? 0 }}</div><div class="stat-label">迟交人数</div></div></el-col>
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.avgScore ?? '-' }}</div><div class="stat-label">平均分</div></div></el-col>
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.maxScore ?? '-' }}</div><div class="stat-label">最高分</div></div></el-col>
            <el-col :xs="12" :sm="8" :md="4"><div class="mini"><div class="stat-value">{{ stats.passRate ?? 0 }}%</div><div class="stat-label">及格率</div></div></el-col>
          </el-row>
          <div ref="chartRef" class="chart"></div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="gradeVisible" title="批改作业" width="520px">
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
          <el-input-number v-model="gradeForm.score" :min="0" :max="assignment.fullScore" :step="1" />
          <span class="text-muted ml">满分 {{ assignment.fullScore }}</span>
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="gradeForm.comment" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="warning" :loading="saving" @click="handleGrade(true)">退回重做</el-button>
        <el-button type="primary" :loading="saving" @click="handleGrade(false)">保存批改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  assignmentStats,
  assignmentSubmissions,
  exportAssignmentUrl,
  getAssignment,
  gradeSubmission,
  mySubmission,
  returnSubmission,
  submitAssignment,
  UPLOAD_URL
} from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const assignment = ref(null)
const submissions = ref([])
const mySub = ref(null)
const stats = ref({})
const tab = ref('submissions')
const statusFilter = ref('')
const submitting = ref(false)
const saving = ref(false)
const gradeVisible = ref(false)
const current = ref({})
const chartRef = ref()
let chart = null

const submitForm = reactive({ content: '', fileName: '', filePath: '' })
const gradeForm = reactive({ score: 100, comment: '' })
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${localStorage.getItem('token')}` }))

const statusText = (s) => ({ DRAFT: '草稿', PUBLISHED: '进行中', CLOSED: '已截止' }[s] || s)
const statusType = (s) => ({ DRAFT: 'info', PUBLISHED: 'success', CLOSED: 'warning' }[s] || 'info')
const typeText = (t) => ({ CHOICE: '选择题', TRUE_FALSE: '判断题', FILL: '填空题', SHORT_ANSWER: '简答题', PROGRAM: '程序题' }[t] || '简答题')
const subStatusText = (s) => ({ SUBMITTED: '已提交', GRADED: '已批改', RETURNED: '已退回' }[s] || s)

const canSubmit = computed(() => {
  if (!assignment.value) return false
  if (assignment.value.status !== 'PUBLISHED') return false
  if (!mySub.value) return true
  return mySub.value.status !== 'GRADED'
})

const isLate = (row) => {
  if (!row.submitTime || !assignment.value?.deadline) return false
  return row.submitTime > assignment.value.deadline
}

const loadSubmissions = async () => {
  submissions.value = await assignmentSubmissions(route.params.id, { status: statusFilter.value || undefined })
}

const openGrade = (row) => {
  current.value = { ...row }
  gradeForm.score = row.score !== null && row.score !== undefined ? Number(row.score) : assignment.value.fullScore
  gradeForm.comment = row.comment || ''
  gradeVisible.value = true
}

const previewSubmission = (row) => {
  current.value = { ...row }
  gradeForm.score = row.score ?? 0
  gradeForm.comment = row.comment || ''
  gradeVisible.value = true
}

const handleGrade = async (returnBack) => {
  saving.value = true
  try {
    if (returnBack) {
      await returnSubmission(current.value.id, { score: gradeForm.score, comment: gradeForm.comment || '请按评语修改后重新提交' })
      ElMessage.success('已退回学生重做')
    } else {
      await gradeSubmission(current.value.id, { ...gradeForm })
      ElMessage.success('批改已保存')
    }
    gradeVisible.value = false
    loadSubmissions()
    loadStats()
    renderChart()
  } finally {
    saving.value = false
  }
}

const onUploadSuccess = (res) => {
  if (res.code === 200) {
    submitForm.fileName = res.data.fileName
    submitForm.filePath = res.data.filePath
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleSubmit = async () => {
  if (!submitForm.content && !submitForm.filePath) {
    ElMessage.warning('请填写文字内容或上传附件')
    return
  }
  submitting.value = true
  try {
    await submitAssignment(route.params.id, { ...submitForm })
    ElMessage.success('提交成功')
    mySub.value = await mySubmission(route.params.id)
  } finally {
    submitting.value = false
  }
}

const handleExport = () => {
  const token = localStorage.getItem('token')
  fetch(exportAssignmentUrl(route.params.id), { headers: { Authorization: `Bearer ${token}` } })
    .then((res) => res.blob())
    .then((blob) => {
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${assignment.value.title}-成绩.csv`
      a.click()
      URL.revokeObjectURL(url)
    })
}

const loadStats = async () => {
  stats.value = await assignmentStats(route.params.id)
}

const renderChart = async () => {
  await nextTick()
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  const dist = stats.value.distribution || []
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dist.map((d) => d.range) },
    yAxis: { type: 'value', name: '人数', minInterval: 1 },
    series: [
      {
        type: 'bar',
        barWidth: '45%',
        itemStyle: { borderRadius: [6, 6, 0, 0], color: '#409eff' },
        data: dist.map((d) => d.count),
        label: { show: true, position: 'top' }
      }
    ]
  })
}

const onTabChange = (name) => {
  if (name === 'stats') {
    renderChart()
  }
}

onMounted(async () => {
  assignment.value = await getAssignment(route.params.id)
  if (userStore.isStudent) {
    mySub.value = await mySubmission(route.params.id).catch(() => null)
    if (mySub.value) {
      submitForm.content = mySub.value.content || ''
      submitForm.fileName = mySub.value.fileName || ''
      submitForm.filePath = mySub.value.filePath || ''
    }
  } else {
    await loadSubmissions()
    await loadStats()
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

.head-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: #606266;
  font-size: 13px;
}

.content-box {
  white-space: pre-wrap;
  line-height: 1.9;
  color: #303133;
  font-size: 14px;
}

.attach {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #409eff;
}

.mt {
  margin-top: 12px;
}

.mb {
  margin-bottom: 12px;
}

.ml {
  margin-left: 10px;
}

.chart {
  width: 100%;
  height: 320px;
}

.mini {
  background: #f7f9fc;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 10px;
  text-align: center;
}

.sub-content {
  background: #f7f9fc;
  border-radius: 6px;
  padding: 10px;
  width: 100%;
  max-height: 160px;
  overflow-y: auto;
  white-space: pre-wrap;
  line-height: 1.7;
}
</style>
