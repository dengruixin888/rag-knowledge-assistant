<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type UploadRequestOptions } from 'element-plus'
import { getKnowledgeBase } from '../api/knowledgeBase'
import {
  deleteDocument,
  getDocumentStatus,
  listDocuments,
  revectorizeDocument,
  uploadDocument,
} from '../api/document'
import type { DocumentStatus, KnowledgeBase, KnowledgeDocument } from '../types/api'

const route = useRoute()
const id = computed(() => Number(route.params.id))
const knowledgeBase = ref<KnowledgeBase | null>(null)
const documents = ref<KnowledgeDocument[]>([])
const loading = ref(false)
const filters = reactive<{ keyword: string; status: DocumentStatus | '' }>({ keyword: '', status: '' })
const page = reactive({ current: 1, size: 10 })
let timer: number | undefined

const pagedDocuments = computed(() => {
  const start = (page.current - 1) * page.size
  return documents.value.slice(start, start + page.size)
})

const statusOptions: { label: string; value: DocumentStatus }[] = [
  { label: '待向量化', value: 'PENDING_VECTORIZATION' },
  { label: '处理中', value: 'PROCESSING_VECTORIZATION' },
  { label: '已完成', value: 'VECTORIZED' },
  { label: '失败', value: 'VECTORIZATION_FAILED' },
]

async function loadBase() {
  knowledgeBase.value = await getKnowledgeBase(id.value)
}

async function loadDocuments() {
  loading.value = true
  try {
    documents.value = await listDocuments(id.value, filters)
    page.current = 1
  } finally {
    loading.value = false
  }
}

async function handleUpload(options: UploadRequestOptions) {
  await uploadDocument(id.value, options.file)
  ElMessage.success('上传成功，后台正在向量化')
  await loadDocuments()
}

async function refreshStatus(row: KnowledgeDocument) {
  const latest = await getDocumentStatus(row.id)
  const index = documents.value.findIndex(item => item.id === row.id)
  if (index >= 0) documents.value[index] = latest
}

async function remove(row: KnowledgeDocument) {
  await ElMessageBox.confirm(`确认删除文档「${row.fileName}」？`, '删除确认', { type: 'warning' })
  await deleteDocument(row.id)
  ElMessage.success('已删除')
  await loadDocuments()
}

async function revectorize(row: KnowledgeDocument) {
  await revectorizeDocument(row.id)
  ElMessage.success('已重新加入向量化队列')
  await loadDocuments()
}

function statusType(status: DocumentStatus) {
  if (status === 'VECTORIZED') return 'success'
  if (status === 'VECTORIZATION_FAILED') return 'danger'
  if (status === 'PROCESSING_VECTORIZATION') return 'warning'
  return 'info'
}

onMounted(async () => {
  await Promise.all([loadBase(), loadDocuments()])
  timer = window.setInterval(() => {
    if (documents.value.some(item => ['PENDING_VECTORIZATION', 'PROCESSING_VECTORIZATION'].includes(item.status))) {
      loadDocuments()
    }
  }, 5000)
})

onUnmounted(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ knowledgeBase?.name || '知识库详情' }}</h1>
        <p class="page-subtitle">{{ knowledgeBase?.description || '管理文档上传、状态轮询、删除和重新向量化。' }}</p>
      </div>
      <el-upload :show-file-list="false" :http-request="handleUpload" accept=".pdf,.txt,.md,.doc,.docx,.json">
        <el-button type="primary">上传文档</el-button>
      </el-upload>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-input v-model="filters.keyword" clearable placeholder="搜索文件名" style="width: 260px" @keyup.enter="loadDocuments" />
        <el-select v-model="filters.status" clearable placeholder="状态" style="width: 180px">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button type="primary" @click="loadDocuments">查询</el-button>
        <el-button @click="filters.keyword = ''; filters.status = ''; loadDocuments()">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="pagedDocuments" style="margin-top: 14px" empty-text="暂无文档">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="fileName" label="文件名" min-width="220" show-overflow-tooltip />
        <el-table-column prop="contentType" label="类型" min-width="150" show-overflow-tooltip />
        <el-table-column label="大小" width="110">
          <template #default="{ row }">{{ (row.fileSize / 1024).toFixed(1) }} KB</template>
        </el-table-column>
        <el-table-column label="状态" width="150">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="plain">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusMessage" label="说明" min-width="220" show-overflow-tooltip />
        <el-table-column prop="lastErrorMessage" label="错误" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="refreshStatus(row)">刷新</el-button>
            <el-button link type="warning" @click="revectorize(row)">重新向量化</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[10, 20, 50]"
          :total="documents.length"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>
