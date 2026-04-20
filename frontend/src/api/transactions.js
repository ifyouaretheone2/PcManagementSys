import { apiClient } from './client'

export async function listTransactions(params = {}) {
  const { data } = await apiClient.get('/transactions', { params })
  return data
}

export async function createTransaction(payload) {
  const { data } = await apiClient.post('/transactions', payload)
  return data
}

export async function batchDelete(ids) {
  const { data } = await apiClient.post('/batch/delete', { ids })
  return data
}

export async function batchAdjustStock(partIds, stock, operator, remark) {
  const { data } = await apiClient.post('/batch/adjust-stock', { partIds, stock, operator, remark })
  return data
}

export async function batchUpdateField(partIds, fieldName, value, operator, remark) {
  const { data } = await apiClient.post('/batch/update-field', { partIds, fieldName, value, operator, remark })
  return data
}
