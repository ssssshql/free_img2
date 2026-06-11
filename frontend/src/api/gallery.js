import request from '@/utils/request'

export function getGallery(params) {
  return request.get('/gallery', { params })
}

export function getGalleryDetail(id) {
  return request.get(`/gallery/${id}`)
}
