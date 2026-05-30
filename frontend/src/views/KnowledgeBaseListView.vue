<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createKnowledgeBase, deleteKnowledgeBase, listKnowledgeBases } from '../api/knowledgeBase'
import { useKnowledgeBaseStore } from '../stores/knowledgeBase'
import type { KnowledgeBase } from '../types/api'

const router = useRouter()
const store = useKnowledgeBaseStore()
const loading = ref(false)
const keyword = ref('')
const items = ref<KnowledgeBase[]>([])
const dialogVisible = ref(false)
const form = reactive({ name: '', description: '' })
const page = reactive({ current: 1, size: 10 })

const pagedItems = computed(() => {
  const start = (page.current - 1) * page.size
  return items.value.slice(start, start + page.size)
})

async function load() {
  loading.value = true
  try {
    items.value = await listKnowledgeBases(keyword.value)
    store.items = items.value
    page.current = 1
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入知识库名称')
    return
  }
  await createKnowledgeBase({ name: form.name, description: form.description || undefined })
  ElMessage.success('知识库已创建')
  dialogVisible.value = false
  form.name = ''
  form.description = ''
  await load()
}

async function remove(row: KnowledgeBase) {
  await ElMessageBox.confirm(`确认删除知识库「${row.name}」？`, '删除确认', { type: 'warning' })
  await deleteKnowledgeBase(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">知识库管理</h1>
        <p class="page-subtitle">创建知识库，进入详情后上传文档并查看向量化状态。</p>
      </div>
      <el-button type="primary" @click="dialogVisible = true">新增知识库</el-button>
    </div>

    <div class="panel">
      <div class="toolbar">
        <el-input v-model="keyword" clearable placeholder="搜索名称或描述" style="width: 280px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="keyword = ''; load()">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="pagedItems" style="margin-top: 14px" empty-text="暂无知识库">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="description" label="描述" min-width="240" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" min-width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/knowledge-bases/${row.id}`)">管理文档</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[10, 20, 50]"
          :total="items.length"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="新增知识库" width="520px">
      <el-form label-width="84px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
