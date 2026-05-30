<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { askChat, createChatSession, getChatSession, listChatMessages } from '../api/chat'
import { useChatStore } from '../stores/chat'
import type { ChatMessage, ChatSession } from '../types/api'

const store = useChatStore()
const loading = ref(false)
const session = ref<ChatSession | null>(null)
const messages = ref<ChatMessage[]>([])
const sessionIdInput = ref<number>()
const question = ref('')
const createForm = reactive({ title: '', systemPrompt: '' })

async function createSession() {
  const created = await createChatSession({
    title: createForm.title || undefined,
    systemPrompt: createForm.systemPrompt || undefined,
  })
  session.value = created
  store.remember(created)
  await loadHistory(created.id)
  ElMessage.success('会话已创建')
}

async function openSession(id?: number) {
  if (!id) return
  session.value = await getChatSession(id)
  store.remember(session.value)
  await loadHistory(id)
}

async function loadHistory(id: number) {
  messages.value = await listChatMessages(id)
}

async function submitQuestion() {
  if (!session.value) {
    ElMessage.warning('请先创建或打开会话')
    return
  }
  if (!question.value.trim()) {
    ElMessage.warning('请输入问题')
    return
  }
  loading.value = true
  try {
    const response = await askChat(session.value.id, question.value)
    messages.value.push(response.userMessage, response.assistantMessage)
    question.value = ''
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">普通聊天</h1>
        <p class="page-subtitle">对接 /chat-sessions，会话列表接口缺失，所以最近会话存到浏览器本地。</p>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="8">
        <div class="panel">
          <el-form label-position="top">
            <el-form-item label="新会话标题">
              <el-input v-model="createForm.title" placeholder="可为空" />
            </el-form-item>
            <el-form-item label="系统提示词">
              <el-input v-model="createForm.systemPrompt" type="textarea" :rows="4" />
            </el-form-item>
            <el-button type="primary" style="width: 100%" @click="createSession">创建会话</el-button>
          </el-form>
        </div>

        <div class="panel" style="margin-top: 16px">
          <strong>打开已有会话</strong>
          <div class="toolbar" style="margin-top: 12px">
            <el-input-number v-model="sessionIdInput" :min="1" />
            <el-button @click="openSession(sessionIdInput)">打开</el-button>
          </div>
          <el-divider />
          <el-empty v-if="store.recentSessions.length === 0" description="暂无本地最近会话" :image-size="80" />
          <el-button
            v-for="item in store.recentSessions"
            :key="item.id"
            text
            style="display: block; width: 100%; text-align: left"
            @click="openSession(item.id)"
          >
            #{{ item.id }} {{ item.title }}
          </el-button>
        </div>
      </el-col>

      <el-col :xs="24" :lg="16">
        <div class="panel chat-panel">
          <div class="toolbar" style="justify-content: space-between">
            <strong>{{ session ? `#${session.id} ${session.title}` : '未选择会话' }}</strong>
            <el-button v-if="session" @click="loadHistory(session.id)">刷新历史</el-button>
          </div>
          <el-scrollbar height="480px" class="message-list">
            <el-empty v-if="messages.length === 0" description="暂无消息" />
            <div v-for="message in messages" :key="message.id" class="message" :class="message.role.toLowerCase()">
              <el-tag :type="message.role === 'USER' ? 'primary' : 'success'" effect="plain">{{ message.role }}</el-tag>
              <div class="message-content">{{ message.content }}</div>
            </div>
          </el-scrollbar>
          <div class="composer">
            <el-input v-model="question" type="textarea" :rows="3" placeholder="输入问题" @keydown.ctrl.enter="submitQuestion" />
            <el-button type="primary" :loading="loading" @click="submitQuestion">发送</el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.message-list {
  margin: 14px 0;
  padding-right: 8px;
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  align-items: flex-start;
}

.message-content {
  flex: 1;
  border: 1px solid #d9e0e7;
  border-radius: 8px;
  padding: 10px 12px;
  white-space: pre-wrap;
  line-height: 1.65;
  background: #fff;
}

.assistant .message-content {
  background: #f4fbf7;
}

.composer {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}
</style>
