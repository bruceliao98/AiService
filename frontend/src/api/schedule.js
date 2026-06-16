import request from './request'

export const scheduleBoard = (params) => request.get('/schedule/board', { params })
export const checkConflict = (data) => request.post('/schedule/check-conflict', data)
export const createSchedule = (data, force) => request.post('/schedule', data, { params: { force } })
export const updateSchedule = (data) => request.put('/schedule', data)
export const cancelSchedule = (id) => request.delete(`/schedule/${id}`)
export const continueSchedule = (params) => request.post('/schedule/continue', null, { params })
export const listRooms = () => request.get('/schedule/rooms')
