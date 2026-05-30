<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { evaluateRag } from '../api/rag'
import { listKnowledgeBases } from '../api/knowledgeBase'
import type { KnowledgeBase, RagEvaluationQuestion, RagEvaluationResponse } from '../types/api'

const knowledgeBases = ref<KnowledgeBase[]>([])
const loading = ref(false)
const result = ref<RagEvaluationResponse | null>(null)
const page = reactive({ current: 1, size: 10 })
const questionsText = ref(JSON.stringify([
  { question: '这个项目的核心技术栈是什么？', expectedKeywords: ['Spring', 'pgvector'] },
  { question: '文档上传后为什么要异步向量化？', expectedKeywords: ['异步'] },
], null, 2))

const form = reactive({
  kdId: '',
  fileType: 'pdf',
  topK: 5,
  similarityThreshold: 0.35,
})

const pagedItems = computed(() => {
  const items = result.value?.items || []
  const start = (page.current - 1) * page.size
  return items.slice(start, start + page.size)
})

async function loadKnowledgeBases() {
  knowledgeBases.value = await listKnowledgeBases()
  if (!form.kdId && knowledgeBases.value.length) form.kdId = String(knowledgeBases.value[0].id)
}

async function submit() {
  if (!form.kdId) {
    ElMessage.warning('请选择知识库')
    return
  }

  let questions: RagEvaluationQuestion[]
  try {
    questions = JSON.parse(questionsText.value)
  } catch {
    ElMessage.error('问题集不是合法 JSON')
    return
  }

  if (!Array.isArray(questions) || questions.length === 0) {
    ElMessage.warning('问题集至少需要一条数据')
    return
  }

  loading.value = true
  try {
    result.value = await evaluateRag({
      kdId: form.kdId,
      fileType: form.fileType || undefined,
      topK: form.topK,
      similarityThreshold: form.similarityThreshold,
      questions,
    })
    page.current = 1
  } finally {
    loading.value = false
  }
}

onMounted(loadKnowledgeBases)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">检索评测</h1>
        <p class="page-subtitle">调用 /api/chat/evaluate，统计召回命中率、平均召回数和耗时。</p>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="8">
        <div class="panel">
          <el-form label-position="top">
            <el-form-item label="知识库">
              <el-select v-model="form.kdId" style="width: 100%" filterable>
                <el-option v-for="item in knowledgeBases" :key="item.id" :label="item.name" :value="String(item.id)" />
              </el-select>
            </el-form-item>
            <el-form-item label="文件类型">
              <el-input v-model="form.fileType" placeholder="pdf/md/txt，可为空" />
            </el-form-item>
            <el-form-item label="TopK">
              <el-input-number v-model="form.topK" :min="1" :max="20" />
            </el-form-item>
            <el-form-item label="相似度阈值">
              <el-slider v-model="form.similarityThreshold" :min="0" :max="1" :step="0.05" show-input />
            </el-form-item>
            <el-form-item label="问题集 JSON">
              <el-input v-model="questionsText" type="textarea" :rows="12" />
            </el-form-item>
            <el-button type="primary" :loading="loading" style="width: 100%" @click="submit">开始评测</el-button>
          </el-form>
        </div>
      </el-col>

      <el-col :xs="24" :lg="16">
        <div class="panel">
          <el-row :gutter="12">
            <el-col :xs="12" :sm="6"><el-statistic title="总数" :value="result?.total || 0" /></el-col>
            <el-col :xs="12" :sm="6"><el-statistic title="命中" :value="result?.hitCount || 0" /></el-col>
            <el-col :xs="12" :sm="6">
              <el-statistic title="命中率" :value="result ? (result.hitRate * 100).toFixed(1) : 0" suffix="%" />
            </el-col>
            <el-col :xs="12" :sm="6">
              <el-statistic title="平均耗时" :value="result?.averageElapsedMs?.toFixed(0) || 0" suffix="ms" />
            </el-col>
          </el-row>
        </div>

        <div class="panel" style="margin-top: 16px">
          <el-table v-loading="loading" :data="pagedItems" empty-text="暂无评测结果">
            <el-table-column prop="hit" label="命中" width="82">
              <template #default="{ row }">
                <el-tag :type="row.hit ? 'success' : 'danger'" effect="plain">{{ row.hit ? '是' : '否' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="question" label="问题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="retrievedCount" label="召回" width="80" />
            <el-table-column prop="vectorHitCount" label="向量" width="80" />
            <el-table-column prop="keywordHitCount" label="关键词" width="90" />
            <el-table-column prop="elapsedMs" label="耗时(ms)" width="100" />
            <el-table-column prop="rewrittenQuestion" label="改写问题" min-width="220" show-overflow-tooltip />
          </el-table>
          <div class="table-footer">
            <el-pagination
              v-model:current-page="page.current"
              v-model:page-size="page.size"
              :page-sizes="[10, 20, 50]"
              :total="result?.items.length || 0"
              layout="total, sizes, prev, pager, next"
            />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
