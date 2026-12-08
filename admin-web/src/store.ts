import { reactive, watch } from 'vue'
export interface Admin { id: number; userName: string; nickName: string; phone: string; roleIds: number[]; status: number; createdAt: string }
export interface Role { id: number; name: string; code: string; description: string; status: number; menuIds: number[] }
export interface Menu { id: number; parentId: number; name: string; type: 'M'|'C'|'F'; path: string; perms: string; order: number; status: number }
export interface Activity { id: number; action: string; target: string; time: string }
interface Data { users: Admin[]; roles: Role[]; menus: Menu[]; activities: Activity[] }
const initial: Data = {
 users: [
 { id: 100, userName: 'admin', nickName: '系统管理员', phone: '13800138000', roleIds: [1], status: 0, createdAt: '2026-12-01' },
 { id: 101, userName: 'lin.chen', nickName: '陈林', phone: '13900139000', roleIds: [2], status: 0, createdAt: '2026-12-02' },
 { id: 102, userName: 'zhou.yu', nickName: '周予', phone: '13700137000', roleIds: [3], status: 0, createdAt: '2026-12-03' },
 { id: 103, userName: 'li.xia', nickName: '李夏', phone: '13600136000', roleIds: [2,3], status: 0, createdAt: '2026-12-04' },
 { id: 104, userName: 'guest.review', nickName: '访客审核', phone: '', roleIds: [3], status: 1, createdAt: '2026-12-05' }],
 roles: [
 { id: 1, name: '超级管理员', code: 'ADMIN', description: '管理系统内的全部账号与访问权限', status: 1, menuIds: [1,2,3,4,5,6,7,8] },
 { id: 2, name: '运营管理员', code: 'OPERATOR', description: '维护日常账号，查看系统运行概况', status: 1, menuIds: [1,2,3,4] },
 { id: 3, name: '只读成员', code: 'VIEWER', description: '查看工作台及管理员列表', status: 1, menuIds: [1,2,3] }],
 menus: [
 { id: 1, parentId: 0, name: '工作台', type: 'C', path: '/overview', perms: 'dashboard:view', order: 1, status: 0 },
 { id: 2, parentId: 0, name: '系统管理', type: 'M', path: '/system', perms: '', order: 2, status: 0 },
 { id: 3, parentId: 2, name: '管理员管理', type: 'C', path: '/users', perms: 'user:list', order: 1, status: 0 },
 { id: 4, parentId: 3, name: '新增管理员', type: 'F', path: '', perms: 'user:add', order: 1, status: 0 },
 { id: 5, parentId: 3, name: '编辑管理员', type: 'F', path: '', perms: 'user:edit', order: 2, status: 0 },
 { id: 6, parentId: 2, name: '角色管理', type: 'C', path: '/roles', perms: 'role:list', order: 2, status: 0 },
 { id: 7, parentId: 2, name: '菜单权限', type: 'C', path: '/menus', perms: 'menu:list', order: 3, status: 0 },
 { id: 8, parentId: 7, name: '配置菜单', type: 'F', path: '', perms: 'menu:edit', order: 1, status: 0 }],
 activities: [{ id: 1, action: '创建角色', target: '只读成员', time: '初始演示记录' }, { id: 2, action: '配置菜单权限', target: '系统管理', time: '初始演示记录' }, { id: 3, action: '初始化工作空间', target: '序章管理控制台', time: '初始演示记录' }],
}
let restored: Data = initial
try { const raw = localStorage.getItem('learning-admin-demo-v1'); if (raw) { const value = JSON.parse(raw); if (Array.isArray(value.users) && Array.isArray(value.roles) && Array.isArray(value.menus) && Array.isArray(value.activities)) restored = value } } catch { /* 使用初始演示数据 */ }
export const db = reactive<Data>(restored)
watch(db, value => localStorage.setItem('learning-admin-demo-v1', JSON.stringify(value)), { deep: true })
export const nextId = (items: {id:number}[]) => Math.max(0, ...items.map(item => item.id)) + 1
export function record(action: string, target: string) { db.activities.unshift({ id: Date.now(), action, target, time: new Date().toLocaleString('zh-CN', { hour12: false }) }); db.activities.splice(20) }
