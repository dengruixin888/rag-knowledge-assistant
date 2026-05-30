<script setup lang="ts">
import {
  ChatLineRound,
  Collection,
  DataAnalysis,
  DocumentChecked,
  HomeFilled,
  Notebook,
} from '@element-plus/icons-vue'
</script>

<template>
  <el-container class="app-shell">
    <el-aside width="248px" class="side">
      <div class="brand">
        <div class="brand-mark">AI</div>
        <div>
          <div class="brand-title">RAG 控制台</div>
          <div class="brand-subtitle">Knowledge Studio</div>
        </div>
      </div>

      <el-menu router :default-active="$route.path" class="menu">
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        <el-menu-item index="/knowledge-bases">
          <el-icon><Collection /></el-icon>
          <span>知识库管理</span>
        </el-menu-item>
        <el-menu-item index="/rag-chat">
          <el-icon><ChatLineRound /></el-icon>
          <span>RAG 问答</span>
        </el-menu-item>
        <el-menu-item index="/rag-evaluation">
          <el-icon><DataAnalysis /></el-icon>
          <span>检索评测</span>
        </el-menu-item>
        <el-menu-item index="/chat-sessions">
          <el-icon><Notebook /></el-icon>
          <span>普通聊天</span>
        </el-menu-item>
        <el-menu-item index="/structured-extract">
          <el-icon><DocumentChecked /></el-icon>
          <span>结构化抽取</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div>
          <strong>后端地址</strong>
          <span class="muted"> /backend -> http://localhost:8080</span>
        </div>
        <el-tag type="success" effect="plain">无鉴权模式</el-tag>
      </el-header>
      <el-main class="main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.side {
  border-right: 1px solid #213943;
  background:
    linear-gradient(180deg, #102027 0%, #0b171d 100%);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 72px;
  padding: 0 20px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-mark {
  display: grid;
  width: 38px;
  height: 38px;
  place-items: center;
  border-radius: 8px;
  background: linear-gradient(135deg, #69d8a5, #f1c84b);
  color: #071b16;
  font-weight: 800;
  box-shadow: 0 12px 24px rgba(65, 184, 131, 0.22);
}

.brand-title {
  font-weight: 700;
}

.brand-subtitle {
  color: #9fb3bd;
  font-size: 12px;
}

.menu {
  border-right: none;
  background: transparent;
}

.menu :deep(.el-menu-item) {
  height: 44px;
  margin: 6px 10px;
  border-radius: 7px;
  color: #c8d5db;
}

.menu :deep(.el-menu-item.is-active) {
  background: #19343d;
  color: #6ee7b7;
  box-shadow: inset 3px 0 0 #6ee7b7;
}

.menu :deep(.el-menu-item:hover) {
  background: #19343d;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #d8e0e6;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
}

.main {
  padding: 24px;
}

@media (max-width: 900px) {
  .side {
    width: 72px !important;
  }

  .brand {
    justify-content: center;
    padding: 0;
  }

  .brand > div:last-child,
  .menu span {
    display: none;
  }
}
</style>
