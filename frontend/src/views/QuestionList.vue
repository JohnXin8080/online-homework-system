<template>
  <div class="page-card">
    <h3 class="page-title">题库管理</h3>
    <div class="toolbar">
      <el-select v-model="query.courseId" placeholder="全部课程" clearable style="width: 190px" @change="load">
        <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
      </el-select>
      <el-select v-model="query.questionType" placeholder="全部题型" clearable style="width: 140px" @change="load">
        <el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="题干关键字" clearable style="width: 200px" @keyup.enter="load" />
      <el-button type="primary" icon="Search" @click="load">查询</el-button>
      <div class="grow" />
      <el-button type="success" icon="Plus" @click="openCreate">新增题目</el-button>
      <el-button type="primary" plain icon="Files" :disabled="selection.length === 0" @click="openPaper">
        组卷成作业（已选 {{ selection.length }} 题）
      </el-button>
    </div>

    <el-table :data="list" v-loading="loading" size="default" empty-text="题库暂无题目" @selection-change="onSelect">
      <el-table-column type="selection" width="45" />
      <el-table-column prop="stem" label="题干" min-width="320" show-overflow-tooltip />
      <el-table-column label="题型" width="95" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="typeTag(row.questionType)">{{ typeText(row.questionType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="courseName" label="所属课程" width="170" show-overflow-tooltip />
      <el-table-column label="分值" width="70" align="center">
        <template #default="{ row }">{{ row.score }}</template>
      </el-table-column>
      <el-table-column label="参考答案" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.answer || '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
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

    <!-- 新增 / 编辑题目 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑题目' : '新增题目'" width="680px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="95px">
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseName}（${c.term}）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型" prop="questionType">
          <el-select v-model="form.questionType" style="width: 100%" @change="onTypeChange">
            <el-option v-for="t in typeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="题干" prop="stem">
          <el-input v-model="form.stem" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item v-if="form.questionType === 'CHOICE'" label="选项" prop="optionLines">
          <el-input
            v-model="form.optionLines"
            type="textarea"
            :rows="4"
            placeholder="每行一个选项，例如：&#10;栈是先进后出的结构&#10;队列是先进后出的结构"
          />
          <div class="tip">每行一个选项，系统自动编号为 A、B、C、D…</div>
        </el-form-item>
        <el-form-item label="参考答案" prop="answer">
          <el-input
            v-model="form.answer"
            :placeholder="answerPlaceholder"
            maxlength="500"
            show-word-limit
          />
          <div class="tip">{{ answerTip }}</div>
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="form.score" :min="1" :max="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 组卷成作业 -->
    <el-dialog v-model="paperVisible" title="组卷成作业" width="640px">
      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 14px"
        :title="`已选 ${selection.length} 题，课程：${paperCourseName}，题型：${typeText(selection[0]?.questionType)}，合计 ${paperScore} 分`"
      />
      <el-form ref="paperRef" :model="paper" :rules="paperRules" label-width="95px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="paper.title" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="满分">
          <el-input-number v-model="paper.fullScore" :min="1" :max="500" />
          <span class="tip" style="margin-left: 8px">默认取所选题目分值之和</span>
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="paper.deadline"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择截止时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="作业要求">
          <el-input v-model="paper.remark" type="textarea" :rows="2" maxlength="300" placeholder="可选：补充说明，会放在题目列表前面" />
        </el-form-item>
        <el-alert
          type="warning"
          :closable="false"
          title="生成的作业为草稿状态，需到「作业管理」点击“发布”后学生才能看到。"
        />
      </el-form>
      <template #footer>
        <el-button @click="paperVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handlePaper">生成作业草稿</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAssignment,
  createQuestion,
  deleteQuestion,
  pageCourses,
  pageQuestions,
  updateQuestion
} from '../api'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const courses = ref([])
const selection = ref([])
const dialogVisible = ref(false)
const paperVisible = ref(false)
const formRef = ref()
const paperRef = ref()

const query = reactive({ courseId: null, questionType: '', keyword: '', page: 1, size: 10 })
const form = reactive({
  id: null,
  courseId: null,
  questionType: 'CHOICE',
  stem: '',
  optionLines: '',
  answer: '',
  analysis: '',
  score: 5
})
const paper = reactive({ title: '', fullScore: 10, deadline: '', remark: '' })

const typeOptions = [
  { value: 'CHOICE', label: '选择题' },
  { value: 'TRUE_FALSE', label: '判断题' },
  { value: 'FILL', label: '填空题' },
  { value: 'SHORT_ANSWER', label: '简答题' },
  { value: 'PROGRAM', label: '程序题' }
]
const typeText = (t) => typeOptions.find((o) => o.value === t)?.label || '简答题'
const typeTag = (t) => ({ CHOICE: 'primary', TRUE_FALSE: 'success', FILL: 'warning', PROGRAM: 'danger' }[t] || 'info')

const answerPlaceholder = computed(() => ({
  CHOICE: '填写正确选项字母，如 A',
  TRUE_FALSE: '填写 对 或 错',
  FILL: '填写标准答案，多个空用 / 分隔',
  SHORT_ANSWER: '填写参考答案要点（可留空）',
  PROGRAM: '填写参考代码或实现要点（可留空）'
}[form.questionType] || '请输入参考答案'))

const answerTip = computed(() => ({
  CHOICE: '填选项字母，如 A；多选题可写 AB',
  TRUE_FALSE: '判断题只能填 对 或 错',
  FILL: '多个空按顺序用 / 分隔，如 先进后出/先进先出',
  SHORT_ANSWER: '主观题可不填，批改时由教师人工评分',
  PROGRAM: '主观题可不填，批改时由教师人工评分'
}[form.questionType] || ''))

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  questionType: [{ required: true, message: '请选择题目类型', trigger: 'change' }],
  stem: [{ required: true, message: '请输入题干', trigger: 'blur' }],
  answer: [
    {
      validator: (rule, value, callback) => {
        const objective = ['CHOICE', 'TRUE_FALSE', 'FILL'].includes(form.questionType)
        if (objective && !value.trim()) {
          callback(new Error('选择、判断、填空题必须填写参考答案'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  optionLines: [
    {
      validator: (rule, value, callback) => {
        if (form.questionType !== 'CHOICE') {
          callback()
          return
        }
        const lines = value.split('\n').map((s) => s.trim()).filter(Boolean)
        if (lines.length < 2) {
          callback(new Error('选择题至少填写 2 个选项'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

const paperRules = {
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

const paperScore = computed(() => selection.value.reduce((sum, q) => sum + (q.score || 0), 0))
const paperCourseName = computed(() => selection.value[0]?.courseName || '')

const load = async () => {
  loading.value = true
  try {
    const data = await pageQuestions(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const onSelect = (rows) => {
  selection.value = rows
}

/** 选项文本行 <-> JSON 数组 */
const optionsToLines = (options) => {
  if (!options) return ''
  try {
    const arr = JSON.parse(options)
    return Array.isArray(arr) ? arr.map((o) => String(o).replace(/^[A-Z][.、]\s*/, '')).join('\n') : ''
  } catch (e) {
    return ''
  }
}
const linesToOptions = (lines) => {
  const arr = lines
    .split('\n')
    .map((s) => s.trim())
    .filter(Boolean)
  return arr.length ? JSON.stringify(arr) : null
}

const openCreate = () => {
  Object.assign(form, {
    id: null,
    courseId: query.courseId || null,
    questionType: query.questionType || 'CHOICE',
    stem: '',
    optionLines: '',
    answer: '',
    analysis: '',
    score: 5
  })
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    courseId: row.courseId,
    questionType: row.questionType,
    stem: row.stem,
    optionLines: optionsToLines(row.options),
    answer: row.answer || '',
    analysis: row.analysis || '',
    score: row.score
  })
  dialogVisible.value = true
}

const onTypeChange = () => {
  if (form.questionType !== 'CHOICE') {
    form.optionLines = ''
  }
}

const handleSave = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      courseId: form.courseId,
      questionType: form.questionType,
      stem: form.stem,
      options: form.questionType === 'CHOICE' ? linesToOptions(form.optionLines) : null,
      answer: form.answer,
      analysis: form.analysis,
      score: form.score
    }
    if (form.id) {
      await updateQuestion(form.id, payload)
      ElMessage.success('题目已更新')
    } else {
      await createQuestion(payload)
      ElMessage.success('题目已入库')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除该题「${row.stem.slice(0, 20)}…」？`, '提示', { type: 'warning' })
  await deleteQuestion(row.id)
  ElMessage.success('已删除')
  load()
}

/** 生成作业正文：每题 序号 + 题干 + 选项 */
const buildContent = () => {
  const parts = []
  if (paper.remark.trim()) {
    parts.push(paper.remark.trim(), '')
  }
  selection.value.forEach((q, i) => {
    let block = `${i + 1}. （${q.score} 分）${q.stem}`
    if (q.questionType === 'CHOICE' && q.options) {
      try {
        const arr = JSON.parse(q.options)
        block += '\n' + arr.map((o, idx) => `   ${String.fromCharCode(65 + idx)}. ${o}`).join('\n')
      } catch (e) {
        /* 选项解析失败时只输出题干 */
      }
    } else if (q.questionType === 'TRUE_FALSE') {
      block += '（　　）'
    } else if (q.questionType === 'FILL') {
      block += '\n（　　　　　　）'
    }
    parts.push(block, '')
  })
  return parts.join('\n').trim()
}

const openPaper = () => {
  if (!selection.value.length) {
    ElMessage.warning('请先勾选题目')
    return
  }
  const courseIds = new Set(selection.value.map((q) => q.courseId))
  if (courseIds.size > 1) {
    ElMessage.warning('组卷要求所选题目属于同一门课程')
    return
  }
  const types = new Set(selection.value.map((q) => q.questionType))
  if (types.size > 1) {
    ElMessage.warning('组卷要求所选题目为同一题型，便于作业类型统一')
    return
  }
  Object.assign(paper, {
    title: `${paperCourseName.value}-${typeText(selection.value[0].questionType)}练习（${selection.value.length}题）`,
    fullScore: paperScore.value,
    deadline: '',
    remark: '请按题目顺序作答。'
  })
  paperVisible.value = true
}

const handlePaper = async () => {
  await paperRef.value.validate()
  saving.value = true
  try {
    const first = selection.value[0]
    const created = await createAssignment({
      courseId: first.courseId,
      assignmentType: first.questionType,
      title: paper.title,
      content: buildContent(),
      fullScore: paper.fullScore,
      deadline: paper.deadline
    })
    paperVisible.value = false
    ElMessageBox.confirm('作业草稿已生成，是否现在去作业管理发布？', '提示', {
      confirmButtonText: '去发布',
      cancelButtonText: '稍后',
      type: 'success'
    })
      .then(() => router.push('/assignments'))
      .catch(() => {})
    return created
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  load()
  const data = await pageCourses({ page: 1, size: 100 })
  courses.value = data.list
})
</script>

<style scoped>
.tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.6;
}
</style>
