import request from '../request'

export const menuApi = {
  list: () => request.get('/system/menu/list'),
  getById: (id) => request.get(`/system/menu/${id}`),
  add: (data) => request.post('/system/menu', data),
  update: (id, data) => request.put(`/system/menu/${id}`, data),
  delete: (id) => request.delete(`/system/menu/${id}`)
}
