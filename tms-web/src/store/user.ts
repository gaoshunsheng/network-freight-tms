import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '../api/request'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const login = async (loginForm: any) => {
    try {
      const res = await request.post('/user/login', loginForm)
      if (res.data.code === 200) {
        token.value = res.data.data.token
        userInfo.value = res.data.data
        localStorage.setItem('token', token.value)
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        ElMessage.success('登录成功')
        return true
      } else {
        ElMessage.error(res.data.msg || '登录失败')
        return false
      }
    } catch (error) {
      console.error(error)
      ElMessage.error('登录请求异常')
      return false
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    // Router redirect should be handled in component
  }

  return {
    token,
    userInfo,
    login,
    logout
  }
})
