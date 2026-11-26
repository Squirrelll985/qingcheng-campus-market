import { reactive, computed } from 'vue'

const TOKEN_KEY = 'qh_token'
const USER_KEY = 'qh_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

const isLogin = computed(() => Boolean(state.token && state.user))
const isAdmin = computed(() => state.user?.role === 'ADMIN')

export function setSession(token, user) {
  state.token = token || ''
  state.user = user || null
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
  if (user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  } else {
    localStorage.removeItem(USER_KEY)
  }
}

export function updateUser(user) {
  state.user = user
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearSession() {
  setSession('', null)
}

export function useUserStore() {
  return { state, isLogin, isAdmin, setSession, updateUser, clearSession }
}
