import axios, { AxiosError } from 'axios'
import { ElMessage } from 'element-plus'
import type { ErrorResponse } from '../types/api'

export const http = axios.create({
  baseURL: '/backend',
  timeout: 120_000,
})

http.interceptors.response.use(
  response => response,
  (error: AxiosError<ErrorResponse>) => {
    const message =
      error.response?.data?.message ||
      error.message ||
      '请求失败，请确认后端服务是否已启动'
    ElMessage.error(message)
    return Promise.reject(error)
  },
)
