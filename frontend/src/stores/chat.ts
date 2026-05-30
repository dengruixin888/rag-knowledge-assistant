import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { ChatSession } from '../types/api'

const STORAGE_KEY = 'recentChatSessions'

export const useChatStore = defineStore('chat', () => {
  const recentSessions = ref<ChatSession[]>(loadSessions())

  function remember(session: ChatSession) {
    const existing = recentSessions.value.filter(item => item.id !== session.id)
    recentSessions.value = [session, ...existing].slice(0, 10)
    localStorage.setItem(STORAGE_KEY, JSON.stringify(recentSessions.value))
  }

  return { recentSessions, remember }
})

function loadSessions(): ChatSession[] {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
  } catch {
    return []
  }
}
