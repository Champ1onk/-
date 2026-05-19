import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUser, setUser, removeUser } from '../utils/auth'

export const useUserStore = defineStore('user', () => {
  const user = ref(getUser())

  function login(userData) {
    setUser(userData)
    user.value = userData
  }

  function logout() {
    removeUser()
    user.value = null
  }

  return { user, login, logout }
})
