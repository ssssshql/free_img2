import request from '@/utils/request'

export function likeImage(imageId) {
  return request.post(`/favorite/${imageId}`)
}

export function unlikeImage(imageId) {
  return request.delete(`/favorite/${imageId}`)
}

export function getMyFavorites(params) {
  return request.get('/favorite/mine', { params })
}
