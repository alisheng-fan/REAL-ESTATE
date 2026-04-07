import request from '../request'

export const projApplyApi = {
  list: (params) => request.get('/proj/apply/list', { params }),
  getById: (id) => request.get(`/proj/apply/${id}`),
  submit: (data) => request.post('/proj/apply', data),
  update: (id, data) => request.put(`/proj/apply/${id}`, data),
  delete: (id) => request.delete(`/proj/apply/${id}`),
  submitAction: (id, data) => request.put(`/proj/apply/${id}/submit`, data),
  getRecords: (id) => request.get(`/proj/apply/${id}/records`),
  uploadAttachment: (applyId, file) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('applyId', applyId)
    return request.post('/proj/apply/attachment/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const projPublicityApi = {
  list: () => request.get('/proj/publicity/list'),
  getById: (id) => request.get(`/proj/publicity/${id}`),
  maintain: (id, content) => request.put(`/proj/publicity/${id}/maintain`, { content })
}