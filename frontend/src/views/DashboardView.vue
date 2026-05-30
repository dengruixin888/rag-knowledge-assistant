<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { listKnowledgeBases } from '../api/knowledgeBase'
import { listDocuments } from '../api/document'
import type { KnowledgeBase, KnowledgeDocument } from '../types/api'

const router = useRouter()
const loading = ref(false)
const knowledgeBases = ref<KnowledgeBase[]>([])
const documents = ref<KnowledgeDocument[]>([])

const vectorizedCount = computed(() => documents.value.filter(item => item.status === 'VECTORIZED').length)
const processingCount = computed(() =>
  documents.value.filter(item => ['PENDING_VECTORIZATION', 'PROCESSING_VECTORIZATION'].includes(item.status)).length,
)
const failedCount = computed(() => documents.value.filter(item => item.status === 'VECTORIZATION_FAILED').length)

async function load() {
  loading.value = true
  try {
    knowledgeBases.value = await listKnowledgeBases()
    const groups = await Promise.all(
      knowledgeBases.value.map(kb => listDocuments(kb.id, {}).catch(() => [])),
    )
    documents.value = groups.flat()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="page-header">
      <div>
        <h1 class="page-title">首页概览</h1>
        <p class="page-subtitle">查看知识库、文档向量化状态和常用入口。</p>
      </div>
      <el-button type="primary" @click="router.push('/knowledge-bases')">进入知识库</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="metric-card" shadow="never"><el-statistic title="知识库" :value="knowledgeBases.length" /></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="metric-card" shadow="never"><el-statistic title="文档总数" :value="documents.length" /></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="metric-card" shadow="never"><el-statistic title="已向量化" :value="vectorizedCount" /></el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card class="metric-card" shadow="never"><el-statistic title="待处理/处理中" :value="processingCount" /></el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="15">
        <div class="panel">
          <div class="toolbar" style="justify-content: space-between">
            <strong>最近知识库</strong>
            <el-button link type="primary" @click="router.push('/knowledge-bases')">查看全部</el-button>
          </div>
          <el-table :data="knowledgeBases.slice(0, 6)" empty-text="暂无知识库">
            <el-table-column prop="name" label="名称" min-width="160" />
            <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="110">
              <template #default="{ row }">
                <el-button link type="primary" @click="router.push(`/knowledge-bases/${row.id}`)">管理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="9">
        <div class="panel">
          <strong>状态分布</strong>
          <el-descriptions :column="1" border style="margin-top: 14px">
            <el-descriptions-item label="已向量化">{{ vectorizedCount }}</el-descriptions-item>
            <el-descriptions-item label="待处理/处理中">{{ processingCount }}</el-descriptions-item>
            <el-descriptions-item label="失败">{{ failedCount }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
