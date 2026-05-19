import request from './request'

export function getBindingList(params) {
  return request.get('/bindings', { params })
}

export function applyBinding(data) {
  return request.post('/bindings', data)
}

export function approveBinding(id) {
  return request.put(`/bindings/${id}/approve`)
}

export function rejectBinding(id) {
  return request.put(`/bindings/${id}/reject`)
}
