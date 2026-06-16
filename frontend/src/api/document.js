import request from './request'

export const genDocument = (patientId, stage) => request.post('/document/generate', null, { params: { patientId, stage } })
export const pageDocument = (params) => request.get('/document/page', { params })
export const documentDetail = (id) => request.get(`/document/${id}`)
export const signDocument = (id) => request.post(`/document/${id}/sign`)
export const archiveDocument = (id) => request.post(`/document/${id}/archive`)
export const removeDocument = (id) => request.delete(`/document/${id}`)
