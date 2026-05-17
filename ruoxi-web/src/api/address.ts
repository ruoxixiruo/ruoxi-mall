import request from './request'

export const addressApi = {
  list: () =>
    request.get('/address'),
  add: (data: Record<string, any>) =>
    request.post('/address', data),
  update: (id: number, data: Record<string, any>) =>
    request.put(`/address/${id}`, data),
  remove: (id: number) =>
    request.delete(`/address/${id}`),
  setDefault: (id: number) =>
    request.put(`/address/${id}/default`)
}
