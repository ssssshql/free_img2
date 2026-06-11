import axios from 'axios'
import router from '@/router'
import { useUserStore } from '@/stores/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = token
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 401) {
      handleAuthExpired()
      return Promise.reject(new Error(res.message || '登录已失效'))
    }
    if (res.code !== 200) {
      showToast(res.message || '请求失败', 'error')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        handleAuthExpired()
      } else {
        showToast(error.response.data?.message || '服务器错误', 'error')
      }
    } else {
      showToast('网络连接失败', 'error')
    }
    return Promise.reject(error)
  }
)

function handleAuthExpired() {
  useUserStore().clearAuth()
  const current = router.currentRoute.value
  if (current.path !== '/login') {
    router.push('/login')
    showToast('登录已失效，请重新登录', 'error')
  }
}

function showToast(message, type = 'info') {
  const existing = document.querySelectorAll('.custom-toast')
  existing.forEach(el => el.remove())

  const div = document.createElement('div')
  div.className = 'custom-toast'
  const color = type === 'error' ? '#ef4444' : type === 'success' ? '#10a37f' : '#a0a0a0'
  const icon = type === 'error'
    ? '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>'
    : type === 'success'
    ? '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>'
    : '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>'

  div.innerHTML = `<span style="color:${color}">${icon}</span><span style="color:#111">${message}</span>`
  Object.assign(div.style, {
    position: 'fixed',
    top: '20px',
    left: '50%',
    transform: 'translateX(-50%) translateY(-20px)',
    zIndex: '10000',
    background: '#fff',
    border: '1px solid #e5e5e5',
    borderRadius: '12px',
    padding: '12px 20px',
    display: 'flex',
    alignItems: 'center',
    gap: '10px',
    fontSize: '14px',
    fontFamily: "'Inter', 'Noto Sans SC', sans-serif",
    boxShadow: '0 4px 24px rgba(0,0,0,0.08)',
    opacity: '0',
    transition: 'all 0.3s ease'
  })
  document.body.appendChild(div)
  requestAnimationFrame(() => {
    div.style.opacity = '1'
    div.style.transform = 'translateX(-50%) translateY(0)'
  })
  setTimeout(() => {
    div.style.opacity = '0'
    div.style.transform = 'translateX(-50%) translateY(-20px)'
    setTimeout(() => div.remove(), 300)
  }, 3000)
}

export { showToast }

export default request
