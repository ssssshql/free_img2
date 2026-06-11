import request from '@/utils/request'

export function getRanking(params) {
  return request.get('/ranking', { params })
}

export function getPublicPromptTemplates(params) {
  return request.get('/prompt-templates', { params })
}

export function getPromptCategories() {
  return request.get('/prompt-templates/categories')
}

export function getPromptTemplateDetail(id) {
  return request.get('/prompt-templates/' + id)
}
