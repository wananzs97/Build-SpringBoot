const SOURCE = 'backend-v1'
export function clearAuth() {
 for (const key of ['admin-token','admin-name','admin-nickname','admin-auth-source','admin-expires-at']) sessionStorage.removeItem(key)
}
export function getToken(): string | null {
 const token = sessionStorage.getItem('admin-token')
 const expiration = Number(sessionStorage.getItem('admin-expires-at'))
 if (!token || token === 'local-demo-session' || sessionStorage.getItem('admin-auth-source') !== SOURCE
     || (expiration > 0 && Date.now() >= expiration)) {
  clearAuth()
  return null
 }
 return token
}
export function saveAuth(data: {token:string;username:string;nickName?:string;expiresIn?:number}) {
 clearAuth()
 sessionStorage.setItem('admin-token', data.token)
 sessionStorage.setItem('admin-name', data.username)
 sessionStorage.setItem('admin-nickname', data.nickName || data.username)
 sessionStorage.setItem('admin-auth-source', SOURCE)
 if (typeof data.expiresIn === 'number' && data.expiresIn > 0) sessionStorage.setItem('admin-expires-at', String(Date.now()+data.expiresIn*1000))
}
