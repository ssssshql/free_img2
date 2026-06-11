import request from '@/utils/request'

export function getUsers(params) {
  return request.get('/admin/users', { params })
}

export function approveUser(id) {
  return request.put(`/admin/users/${id}/approve`)
}

export function rejectUser(id) {
  return request.put(`/admin/users/${id}/reject`)
}

export function banUser(id) {
  return request.put(`/admin/users/${id}/ban`)
}

export function getStats() {
  return request.get('/admin/stats')
}

export function createInviteCode(data) {
  return request.post('/admin/invite-code', data)
}

export function getInviteCodes(params) {
  return request.get('/admin/invite-codes', { params })
}

export function disableInviteCode(id) {
  return request.delete(`/admin/invite-code/${id}`)
}

export function getPromptTemplates(params) {
  return request.get('/admin/prompt-templates', { params })
}

export function createPromptTemplate(data) {
  return request.post('/admin/prompt-template', data)
}

export function updatePromptTemplate(id, data) {
  return request.put(`/admin/prompt-template/${id}`, data)
}

export function deletePromptTemplate(id) {
  return request.delete(`/admin/prompt-template/${id}`)
}

export function getConfigs() {
  return request.get('/admin/configs')
}

export function updateConfig(key, data) {
  return request.put(`/admin/config/${key}`, data)
}
