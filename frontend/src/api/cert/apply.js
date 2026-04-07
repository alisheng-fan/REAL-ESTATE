import request from '../request'

export const certApplyApi = {
  list: (params) => request.get('/cert/apply/list', { params }),
  getById: (id) => request.get(`/cert/apply/${id}`),
  submit: (data) => request.post('/cert/apply', data),
  update: (id, data) => request.put(`/cert/apply/${id}`, data),
  delete: (id) => request.delete(`/cert/apply/${id}`),
  submitSupply: (id, data) => request.put(`/cert/apply/${id}/submit`, data),
  getRecords: (id) => request.get(`/cert/apply/${id}/records`),
  getRecordsByApplyNo: (applyNo) => request.get('/cert/apply/records/by-apply-no', { params: { applyNo } }),
  getAllRecords: () => request.get('/cert/apply/records/all'),
  uploadAttachment: (applyId, file) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('applyId', applyId)
    return request.post('/cert/apply/attachment/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  deleteAttachment: (id) => request.delete(`/cert/apply/attachment/${id}`)
}