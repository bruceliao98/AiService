import request from './request'

export const pageConsultation = (params) => request.get('/consultation/page', { params })
export const createConsultation = (data) => request.post('/consultation', data)
export const assignConsultation = (id, therapistId) => request.post(`/consultation/${id}/assign/${therapistId}`)
export const batchAssignConsultation = (therapistId, ids) => request.post(`/consultation/batch-assign/${therapistId}`, ids)
export const consultStatus = (id, status) => request.post(`/consultation/${id}/status/${status}`)
export const consultPatients = () => request.get('/consultation/patients')
