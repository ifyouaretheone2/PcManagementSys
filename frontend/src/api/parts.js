import { apiClient } from './client'

export async function listParts(params = {}) {
  const { data } = await apiClient.get('/parts', { params })
  return data
}

export async function createPart(payload) {
  const { data } = await apiClient.post('/parts', payload)
  return data
}

export async function updatePart(id, payload) {
  const { data } = await apiClient.put(`/parts/${id}`, payload)
  return data
}

export async function deletePart(id) {
  const { data } = await apiClient.delete(`/parts/${id}`)
  return data
}

