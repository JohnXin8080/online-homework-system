<template>
  <div class="page-card">
    <h3 class="page-title">我的提交记录</h3>
    <div class="toolbar">
      <el-select v-model="status" placeholder="全部状态" clearable style="width: 150px" @change="load">
        <el-option label="已提交" value="SUBMITTED" />
        <el-option label="已批改" value="GRADED" />
        <el-option label="已退回" value="RETURNED" />
      </el-select>
      <div class="grow" />
      <span class="text-muted">共 {{ total }} 条记录</span>
    </div>
    <el-table :data="list" v-loading="loading" size="default" empty-text="暂无提交记录">
      <el-table-column prop="assignmentTitle" label="作业标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="courseName" label="课程" width="170" show-overflow-tooltip />
      <el-table-column prop="submitTime" label="提交时间" width="170" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 'GRADED' ? 'success' : (row.status === 'RETURNED' ? 'danger' : 'warning')">
            {{ subStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="得分" width="100" align="center">
        <template #default="{ row }">{{ row.score ?? '-' }}<span class="text-muted"> / {{ row.fullScore }}</span></template>
      </el-table-column>
      <el-table-column prop="comment" label="教师评语" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push(`/assignments/${row.assignmentId}`)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { mySubmissions } from '../api'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const status = ref('')
const loading = ref(false)

const subStatusText = (s) => ({ SUBMITTED: '已提交', GRADED: '已批改', RETURNED: '已退回' }[s] || s)

const load = async () => {
  loading.value = true
  try {
    const data = await mySubmissions({ status: status.value || undefined, page: page.value, size: size.value })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
