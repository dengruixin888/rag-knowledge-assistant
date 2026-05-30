import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '../layouts/AppLayout.vue'
import DashboardView from '../views/DashboardView.vue'
import KnowledgeBaseListView from '../views/KnowledgeBaseListView.vue'
import KnowledgeBaseDetailView from '../views/KnowledgeBaseDetailView.vue'
import RagChatView from '../views/RagChatView.vue'
import RagEvaluationView from '../views/RagEvaluationView.vue'
import ChatSessionView from '../views/ChatSessionView.vue'
import StructuredExtractView from '../views/StructuredExtractView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: AppLayout,
      children: [
        { path: '', name: 'dashboard', component: DashboardView },
        { path: 'knowledge-bases', name: 'knowledge-bases', component: KnowledgeBaseListView },
        { path: 'knowledge-bases/:id', name: 'knowledge-base-detail', component: KnowledgeBaseDetailView },
        { path: 'rag-chat', name: 'rag-chat', component: RagChatView },
        { path: 'rag-evaluation', name: 'rag-evaluation', component: RagEvaluationView },
        { path: 'chat-sessions', name: 'chat-sessions', component: ChatSessionView },
        { path: 'structured-extract', name: 'structured-extract', component: StructuredExtractView },
      ],
    },
  ],
})

export default router
