import request from './request'

export const insLimits = () => request.get('/insurance/limits')
export const saveInsLimit = (data) => request.post('/insurance/limit', data)
export const removeInsLimit = (id) => request.delete(`/insurance/limit/${id}`)
export const insPreCheck = (patientId, itemId) => request.get('/insurance/pre-check', { params: { patientId, itemId } })
export const insRecordSheet = (patientId) => request.get(`/insurance/record-sheet/${patientId}`)
