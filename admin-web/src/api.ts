import axios from 'axios'
import { ElMessage } from 'element-plus'
import { router } from './router'
import { clearAuth, getToken } from './auth'

// 列表暂为演示展示，登录始终连接后台，不提供演示登录入口。
export const demoMode = false
export interface LoginResult { token: string; username: string; nickName?: string; expiresIn?: number }
export const http = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || '/api', timeout: 20000 })
http.interceptors.request.use(config => {
 const token = getToken()
 if (token && config.url !== '/admin/login') config.headers.Authorization = `Bearer ${token}`
 return config
})
http.interceptors.response.use(response => {
 const body = response.data
 if (body && typeof body.code === 'number' && body.code !== 200 && body.code !== 0) {
  if (body.code === 401) { clearAuth(); void router.push('/login') }
  return Promise.reject(new Error(body.msg || body.message || '请求未完成'))
 }
 return response
}, error => {
 const status = error.response?.status
 if (status === 401) { clearAuth(); void router.push('/login') }
 const message = status === 403 ? '没有操作权限，请联系管理员'
  : status === 401 ? '登录已失效，请重新登录'
  : error.response?.data?.msg || error.response?.data?.message
  || '无法连接后台服务，请确认后台已在 9091 端口启动'
 return Promise.reject(new Error(message))
})
export async function login(username: string, password: string): Promise<LoginResult> {
 try {
  const response = await http.post('/admin/login', { username, password })
  const data = response.data.data
  if (!data || typeof data.token !== 'string' || !data.token.trim()
      || data.token === 'local-demo-session') throw new Error('登录响应未包含有效 Token')
  return { token: data.token, username: data.username || username,
   nickName: data.nickName, expiresIn: data.expiresIn }
 } catch (error) {
  const failure = error instanceof Error ? error : new Error('登录失败，请稍后重试')
  ElMessage.error(failure.message)
  throw failure
 }
}

export async function getMenus() {
 const response = await http.get('/admin/menu')
 const menus = response.data?.data
 if (!Array.isArray(menus)) throw new Error('菜单响应格式不正确')
 return menus as import('./navigation').MenuNode[]
}

export interface AdminRecord {
 id:number; userName:string; nickName:string; phoneNumber?:string;
 status:number|string; createTime?:string; roles?:{id:number;roleName:string}[];
}
export async function getAdminPage(page:number,pageSize:number):Promise<{records:AdminRecord[];total:number}> {
 const response=await http.get('/admin',{params:{page,pageSize}})
 const data=response.data?.data
 if(!data||!Array.isArray(data.list)||!Number.isSafeInteger(Number(data.total))||Number(data.total)<0)throw new Error('管理员分页响应格式不正确')
 return {records:data.list,total:Number(data.total)}
}


export interface RoleOption { id:number; roleName:string }
export async function getRoleOptions():Promise<RoleOption[]> {
 const {data:body}=await http.get('/admin/role')
 if(!Array.isArray(body?.data))throw new Error('角色选项响应格式不正确')
 return body.data
}
export async function addAdmin(data:{userName:string;nickName?:string;phoneNumber:string;password:string;roles:number[]}) {
 await http.post('/admin/add',data)
}
