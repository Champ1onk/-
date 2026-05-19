import request from './request'

export function getLatestStatus(deviceId) {
  return request.get(`/device-status/${deviceId}`)
}

export function getHistory(deviceId, params) {
  return request.get(`/device-status/${deviceId}/history`, { params })
}
