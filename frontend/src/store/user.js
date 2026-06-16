import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: null,
    username: '',
    realName: localStorage.getItem('realName') || '',
    userType: localStorage.getItem('userType') || '',
    deptName: localStorage.getItem('deptName') || '',
    roles: JSON.parse(localStorage.getItem('roles') || '[]')
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.roles.includes('ADMIN')
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      const d = res.data
      this.token = d.token
      this.userId = d.userId
      this.username = d.username
      this.realName = d.realName
      this.userType = d.userType
      this.deptName = d.deptName
      this.roles = d.roles || []
      localStorage.setItem('token', d.token)
      localStorage.setItem('realName', d.realName || '')
      localStorage.setItem('userType', d.userType || '')
      localStorage.setItem('deptName', d.deptName || '')
      localStorage.setItem('roles', JSON.stringify(this.roles))
      return d
    },
    logout() {
      this.token = ''
      this.roles = []
      localStorage.removeItem('token')
      localStorage.removeItem('realName')
      localStorage.removeItem('userType')
      localStorage.removeItem('deptName')
      localStorage.removeItem('roles')
    }
  }
})
