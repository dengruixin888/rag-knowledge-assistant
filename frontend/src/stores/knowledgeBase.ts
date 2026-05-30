import { defineStore } from 'pinia'
import { ref } from 'vue'
import { listKnowledgeBases } from '../api/knowledgeBase'
import type { KnowledgeBase } from '../types/api'

export const useKnowledgeBaseStore = defineStore('knowledgeBase', () => {
  const items = ref<KnowledgeBase[]>([])
  const currentId = ref<number | null>(Number(localStorage.getItem('currentKnowledgeBaseId')) || null)
  const loading = ref(false)

  async function refresh(keyword?: string) {
    loading.value = true
    try {
      items.value = await listKnowledgeBases(keyword)
      if (!currentId.value && items.value.length > 0) {
        setCurrent(items.value[0].id)
      }
    } finally {
      loading.value = false
    }
  }

  function setCurrent(id: number | null) {
    currentId.value = id
    if (id) {
      localStorage.setItem('currentKnowledgeBaseId', String(id))
    } else {
      localStorage.removeItem('currentKnowledgeBaseId')
    }
  }

  return { items, currentId, loading, refresh, setCurrent }
})
