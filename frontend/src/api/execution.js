import request from './request'

export const executeSchedule = (data) => request.post('/execution/execute', data)
export const batchExecute = (ids) => request.post('/execution/batch-execute', ids)
export const markUndone = (data) => request.post('/execution/undone', data)
export const updateRecord = (id, treatRecord) => request.post(`/execution/${id}/record`, null, { params: { treatRecord } })
export const pageExecution = (params) => request.get('/execution/page', { params })
export const executionByPatient = (patientId) => request.get(`/execution/patient/${patientId}`)
