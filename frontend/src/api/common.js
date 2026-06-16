import request from './request'

export const getOverview = () => request.get('/dashboard/overview')

export const listTherapists = () => request.get('/system/therapists')
export const listDepts = () => request.get('/system/depts')
export const listDict = (type) => request.get(`/system/dict/${type}`)
