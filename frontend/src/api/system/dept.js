import request from '../request'

export const deptApi = {
  list: () => request.get('/system/dept/list'),
  getById: (id) => request.get(`/system/dept/${id}`),
  add: (data) => request.post('/system/dept', data),
  update: (id, data) => request.put(`/system/dept/${id}`, data),
  delete: (id) => request.delete(`/system/dept/${id}`)
}