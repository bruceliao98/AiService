import request from './request'

export const listScales = (params) => request.get('/assessment/scales', { params })
export const scaleItems = (id) => request.get(`/assessment/scale/${id}/items`)
export const adlEvaluate = (scaleId, details) => request.post(`/assessment/adl-evaluate/${scaleId}`, details)
export const submitAssess = (data) => request.post('/assessment/submit', data)
export const assessRecords = (params) => request.get('/assessment/records', { params })
export const assessRecordDetail = (id) => request.get(`/assessment/record/${id}`)
export const assessCompare = (patientId, scaleId) => request.get('/assessment/compare', { params: { patientId, scaleId } })
