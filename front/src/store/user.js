import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const login = async (uname, pwd, uuid, code) => {
    const res = await request.post('/account/login', { uname, pwd, uuid, code })
    localStorage.setItem('token', res.data.tokenValue)
    token.value = res.data.tokenValue
    return res
  }

  const getUserInfo = async () => {
    const res = await request.get('/account/info')
    userInfo.value = res.data
    return res
  }

  const logout = async () => {
    await request.post('/account/logout')
    localStorage.removeItem('token')
    token.value = ''
    userInfo.value = null
  }

  return { token, userInfo, login, getUserInfo, logout }
})
