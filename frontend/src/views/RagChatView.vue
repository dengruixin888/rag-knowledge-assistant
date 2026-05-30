<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { askRag } from '../api/rag'
import { listKnowledgeBases } from '../api/knowledgeBase'
import { postTextStream } from '../utils/stream'
import type { KnowledgeBase, RagChatResponse, RagSource } from '../types/api'

const knowledgeBases = ref<KnowledgeBase[]>([])
const loading = ref(false)
const streaming = ref(false)
const answer = ref('')
const sources = ref<RagSource[]>([])
const meta = ref<Partial<RagChatResponse>>({})
const form = reactive({
  kdId: '',
  question: '',
  fileType: '',
  topK: 5,
  similarityThreshold: 0.35,
  stream: false,
  enableQueryRewrite: true,
})

const canAsk = computed(() => form.kdId && form.question.trim() && form.topK >= 3 && form.topK <= 8)

async function loadKnowledgeBases() {
  knowledgeBases.value = await listKnowledgeBases()
  if (!form.kdId && knowledgeBases.value.length) form.kdId = String(knowledgeBases.value[0].id)
}

async function submit() {
  if (!canAsk.value) {
    ElMessage.warning('请选择知识库并填写问题，topK 需在 3 到 8 之间')
    return
  }
  answer.value = ''
  sources.value = []
  meta.value = {}

  const payload = {
    question: form.question,
    kdId: form.kdId,
    fileType: form.fileType || undefined,
    topK: form.topK,
    similarityThreshold: form.similarityThreshold,
    stream: form.stream,
    enableQueryRewrite: form.enableQueryRewrite,
  }

  if (form.stream) {
    streaming.value = true
    try {
      await postTextStream('/backend/api/chat/stream', payload, chunk => {
        answer.value += chunk
      })
    } catch (error) {
      ElMessage.error(error instanceof Error ? error.message : '流式请求失败')
    } finally {
      streaming.value = false
    }
    return
  }

  loading.value = true
  try {
    const response = await askRag(payload)
    answer.value = response.message
    sources.value = response.sourceList || []
    meta.value = response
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
        <h1 class="page-title">RAG 问答</h1>
        <p class="page-subtitle">选择知识库后提问，支持 topK、相似度阈值和 Query Rewrite 配置。</p>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="8">
        <div class="panel">
          <el-form label-position="top">
            <el-form-item label="知识库">
              <el-select v-model="form.kdId" filterable placeholder="请选择知识库" style="width: 100%">
                <el-option v-for="item in knowledgeBases" :key="item.id" :label="item.name" :value="String(item.id)" />
              </el-select>
            </el-form-item>
            <el-form-item label="问题">
              <el-input v-model="form.question" type="textarea" :rows="7" maxlength="2000" show-word-limit />
            </el-form-item>
            <el-form-item label="文件类型过滤">
              <el-input v-model="form.fileType" placeholder="可选，例如 pdf、md、txt" />
            </el-form-item>
            <el-form-item label="TopK">
              <el-input-number v-model="form.topK" :min="3" :max="8" />
            </el-form-item>
            <el-form-item label="相似度阈值">
              <el-slider v-model="form.similarityThreshold" :min="0" :max="1" :step="0.05" show-input />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="form.enableQueryRewrite">启用问题改写</el-checkbox>
              <el-checkbox v-model="form.stream">流式回答</el-checkbox>
            </el-form-item>
            <el-button type="primary" :loading="loading || streaming" style="width: 100%" @click="submit">发送问题</el-button>
          </el-form>
        </div>
      </el-col>

      <el-col :xs="24" :lg="16">
        <div class="panel">
          <div class="toolbar" style="justify-content: space-between">
            <strong>回答</strong>
            <div>
              <el-tag v-if="meta.retrievalStrategy" type="success" effect="plain">{{ meta.retrievalStrategy }}</el-tag>
              <el-tag v-if="meta.vectorHitCount !== undefined" effect="plain">向量 {{ meta.vectorHitCount }}</el-tag>
              <el-tag v-if="meta.keywordHitCount !== undefined" effect="plain">关键词 {{ meta.keywordHitCount }}</el-tag>
            </div>
          </div>
          <div class="answer-box" v-loading="loading">{{ answer || '等待提问后显示回答。' }}</div>
        </div>

        <div class="panel" style="margin-top: 16px">
          <strong>来源片段</strong>
          <el-table :data="sources" style="margin-top: 12px" empty-text="普通/流式回答未返回结构化来源，或暂无来源">
            <el-table-column prop="serialNumber" label="#" width="64" />
            <el-table-column prop="fileName" label="文件" min-width="160" show-overflow-tooltip />
            <el-table-column prop="retrievalChannel" label="通道" width="110" />
            <el-table-column label="内容" min-width="260">
              <template #default="{ row }"><div class="source-context">{{ row.context }}</div></template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
