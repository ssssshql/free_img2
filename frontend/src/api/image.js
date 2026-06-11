import request from '@/utils/request'

export function generate(data) {
  return request.post('/image/generate', data)
}

export function editImage(formData) {
  return request.post('/image/edit', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getTask(id) {
  return request.get(`/image/task/${id}`)
}

export function getMyImages(params) {
  return request.get('/image/mine', { params })
}

export function getMyTasks(params) {
  return request.get('/image/tasks', { params })
}

export function deleteTask(id) {
  return request.delete(`/image/task/${id}`)
}

export function toggleVisibility(id) {
  return request.put(`/image/${id}/visibility`)
}

export function deleteImage(id) {
  return request.delete(`/image/${id}`)
}

export function getImageDetail(id) {
  return request.get(`/image/${id}`)
}
