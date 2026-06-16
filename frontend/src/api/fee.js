import request from './request'

export const pageFee = (params) => request.get('/fee/page', { params })
export const feeMonitor = (patientId) => request.get('/fee/monitor', { params: { patientId } })
export const retryFee = () => request.post('/fee/retry')
export const refundFee = (id, remark) => request.post(`/fee/${id}/refund`, null, { params: { remark } })
export const feeReconciliation = () => request.get('/fee/reconciliation')
export const feeStat = () => request.get('/fee/stat')
