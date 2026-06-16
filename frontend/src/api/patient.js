import request from './request'

export const pagePatient = (params) => request.get('/patient/page', { params })
export const getPatient = (id) => request.get(`/patient/${id}`)
export const getAssignments = (id) => request.get(`/patient/${id}/assignments`)
export const saveAssignment = (data) => request.post('/patient/assignment', data)
export const removeAssignment = (id) => request.delete(`/patient/assignment/${id}`)
export const changeMainCharge = (id, therapistId) => request.post(`/patient/${id}/main-charge/${therapistId}`)

// 查房 1.7
export const pageWardRound = (params) => request.get('/ward-round/page', { params })
export const createWardRound = (data) => request.post('/ward-round', data)
export const wardRoundDetail = (id) => request.get(`/ward-round/${id}`)
export const wardRoundDetails = (id) => request.get(`/ward-round/${id}/details`)
export const wardRoundAddPatient = (id, patientId) => request.post(`/ward-round/${id}/patient/${patientId}`)
export const wardRoundReorder = (data) => request.post('/ward-round/reorder', data)
export const wardRoundSaveRecord = (data) => request.post('/ward-round/record', data)
export const wardRoundRemoveDetail = (detailId) => request.delete(`/ward-round/detail/${detailId}`)
export const wardRoundUpdateStatus = (id, status) => request.post(`/ward-round/${id}/status/${status}`)
