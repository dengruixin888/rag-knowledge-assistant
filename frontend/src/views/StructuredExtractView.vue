<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { extractStructuredInfo } from '../api/experimental'
import type { StructuredExtractResponse } from '../types/api'

const message = ref('张三，25岁，来自杭州，男。')
const loading = ref(false)
const result = ref<StructuredExtractResponse | null>(null)

async function submit() {
  if (!message.value.trim()) {
    ElMessage.warning('请输入待抽取文本')
    return
  }
  loading.value = true
  try {
    result.value = await extractStructuredInfo(message.value)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">结构化抽取</h1>
        <p class="page-subtitle">实验接口 /Json/chat：从文本中抽取姓名、年龄、城市和性别。</p>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="10">
        <div class="panel">
          <el-input v-model="message" type="textarea" :rows="10" maxlength="1000" show-word-limit />
          <el-button type="primary" :loading="loading" style="width: 100%; margin-top: 14px" @click="submit">
            开始抽取
          </el-button>
        </div>
      </el-col>
      <el-col :xs="24" :lg="14">
        <div class="panel" v-loading="loading">
          <el-descriptions title="抽取结果" :column="1" border>
            <el-descriptions-item label="姓名">{{ result?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ result?.age || '-' }}</el-descriptions-item>
            <el-descriptions-item label="城市">{{ result?.city || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ result?.gender || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>
