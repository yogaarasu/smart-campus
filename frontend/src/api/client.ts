import axios from 'axios'

const TOKEN_KEY = 'sc_token'
export const tokenStore = {
  get: () => sessionStorage.getItem(TOKEN_KEY),
  set: (t: string) => sessionStorage.setItem(TOKEN_KEY, t),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
}

export const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE ?? '/api' })

api.interceptors.request.use((cfg) => {
  const t = tokenStore.get()
  if (t) cfg.headers.Authorization = `Bearer ${t}`
  return cfg
})

api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err.response?.status === 401 && !location.pathname.startsWith('/login')) {
      tokenStore.clear()
      location.href = '/login'
    }
    return Promise.reject(err)
  },
)

/** Turns any API failure into a sentence the user can act on. */
export function errorMessage(e: unknown): string {
  const d: any = (e as any)?.response?.data
  if (d?.details) return Object.values(d.details).join('. ')
  return d?.message ?? 'Could not reach the server. Check your connection and try again'
}

/** Fetches a PDF/XLSX with the auth header and opens or saves it. */
export async function openFile(url: string, params?: object, save?: string) {
  const res = await api.get(url, { params, responseType: 'blob' })
  const href = URL.createObjectURL(res.data)
  if (save) {
    const a = document.createElement('a')
    a.href = href
    a.download = save
    a.click()
  } else window.open(href, '_blank')
  setTimeout(() => URL.revokeObjectURL(href), 60_000)
}
