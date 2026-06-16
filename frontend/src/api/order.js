import request from './request'

export const pageOrder = (params) => request.get('/order/page', { params })
export const matchOrder = (id) => request.post(`/order/${id}/match`)
export const matchAll = (patientId) => request.post('/order/match-all', null, { params: { patientId } })
export const schedulable = (patientId) => request.get(`/order/patient/${patientId}/schedulable`)
export const unmatchedOrders = () => request.get('/order/unmatched')
export const listItems = () => request.get('/order/items')
export const orderStat = () => request.get('/order/stat')
