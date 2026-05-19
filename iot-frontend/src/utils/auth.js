const TOKEN_KEY = 'iot_user'

export function getUser() {
  const str = localStorage.getItem(TOKEN_KEY)
  return str ? JSON.parse(str) : null
}

export function setUser(user) {
  localStorage.setItem(TOKEN_KEY, JSON.stringify(user))
}

export function removeUser() {
  localStorage.removeItem(TOKEN_KEY)
}

export function isLoggedIn() {
  return !!getUser()
}

export function isAdmin() {
  const user = getUser()
  return user && user.role === 'admin'
}
