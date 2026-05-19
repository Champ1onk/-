import request from './request'

export function getGroupList() {
  return request.get('/device-groups')
}

export function addGroup(data) {
  return request.post('/device-groups', data)
}

export function updateGroup(id, data) {
  return request.put(`/device-groups/${id}`, data)
}

export function deleteGroup(id) {
  return request.delete(`/device-groups/${id}`)
}
