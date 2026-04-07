import request from '../request'

export const roleApi = {
  list: () => request.get('/system/role/list'),
  getById: (id) => request.get(`/system/role/${id}`),
  add: (data) => request.post('/system/role', data),
  update: (id, data) => request.put(`/system/role/${id}`, data),
  delete: (id) => request.delete(`/system/role/${id}`),
  assignMenus: (id, menuIds) => request.put(`/system/role/${id}/menus`, menuIds),
  getRoleMenus: (id) => request.get(`/system/role/${id}/menus`)
}