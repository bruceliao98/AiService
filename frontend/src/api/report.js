import request from './request'

export const reportWorkload = (params) => request.get('/report/workload', { params })
export const reportItemStat = (params) => request.get('/report/item-stat', { params })
export const reportTrend = (days) => request.get('/report/trend', { params: { days } })
