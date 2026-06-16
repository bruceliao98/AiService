import request from './request'

export const pageAppointment = (params) => request.get('/outpatient/page', { params })
export const createAppointment = (data) => request.post('/outpatient', data)
export const apptStatus = (id, status) => request.post(`/outpatient/${id}/status/${status}`)
export const removeAppointment = (id) => request.delete(`/outpatient/${id}`)
export const outpatients = () => request.get('/outpatient/patients')
