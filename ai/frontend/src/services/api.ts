import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
const API_KEY = import.meta.env.VITE_API_KEY || 'demo-api-key'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'X-API-Key': API_KEY,
  },
})

export interface AnalysisResponse {
  image_id: string
  keypoints: {
    left_eye: number[][]
    right_eye: number[][]
  }
  masks: {
    dark_circle: string
    eye_bag: string
    conjunctiva: string
  }
  metrics: {
    dark_circle_score: number
    eye_bag_score?: number
    conjunctiva_red_ratio: number
  }
  recommendations: Array<{
    code: string
    score: number
    text: string
  }>
  warnings: string[]
}

export const analyzeImage = async (file: File): Promise<{ data: AnalysisResponse }> => {
  const formData = new FormData()
  formData.append('image', file)

  const response = await apiClient.post<AnalysisResponse>('/api/v1/analyze', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return response
}


