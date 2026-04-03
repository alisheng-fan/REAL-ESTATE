import request from '../request'

export const userApi = {
  list: (params) => request.get('/system/user/list', { params }),
  getById: (id) => request.get(`/system/user/${id}`),
  add: (data) => request.post('/system/user', data),
  update: (id, data) => request.put(`/system/user/${id}`, data),
  delete: (id) => request.delete(`/system/user/${id}`),
  resetPwd: (id) => request.put(`/system/user/${id}/reset-pwd`),
  assignRoles: (id, roleIds) => request.put(`/system/user/${id}/roles`, roleIds)
}