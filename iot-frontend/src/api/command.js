import request from './request'

export function sendCommand(data) {
  return request.post('/commands', data)
}

export function getCommandList(params) {
  return request.get('/commands', { params })
}
