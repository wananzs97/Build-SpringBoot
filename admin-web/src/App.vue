<script setup lang="ts">
import { computed, nextTick, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { DataBoard, User, Key, Menu as MenuIcon, Search, Plus, ArrowRight, SwitchButton, Refresh, Lock, Monitor, Setting, Check } from '@element-plus/icons-vue'
import { demoMode, login, getMenus, getAdminPage, getRoleOptions, addAdmin } from './api'
import { clearAuth, saveAuth, getToken } from './auth'
import { db, nextId, record } from './store'
import type { Admin, Role, Menu } from './store'

import SidebarMenus from './SidebarMenus.vue'
import { navigationTree, navigationPages } from './navigation'
import type { AdminRecord, RoleOption } from './api'
import type { MenuNode } from './navigation'
const route = useRoute(), router = useRouter()
const backendMenus = ref<MenuNode[]>([]), menusLoading = ref(false), menusError = ref('')
const sidebarMenus = computed(()=>navigationTree(backendMenus.value))
let menuOwner: string | null = null, menuVersion = 0
async function loadMenus(){
 const token=getToken(), version=++menuVersion
 backendMenus.value=[]; menusError.value=''; menusLoading.value=false
 if(!token){menuOwner=null;return}
 menuOwner=token; menusLoading.value=true
 try{const data=await getMenus();if(version===menuVersion&&getToken()===token)backendMenus.value=data}
 catch(error){if(version===menuVersion)menusError.value=error instanceof Error?error.message:'菜单加载失败'}
 finally{if(version===menuVersion)menusLoading.value=false}
}
watch(()=>route.path,()=>{
 if(route.path==='/login'){menuVersion++;menuOwner=null;backendMenus.value=[];menusLoading.value=false;menusError.value=''}
 else if(getToken()!==menuOwner)void loadMenus()
},{immediate:true})
const nav = computed(()=>navigationPages(sidebarMenus.value).map(n=>({...n,caption:n.name,icon:n.path==='/users'?User:n.path==='/roles'?Key:MenuIcon})))
const current = computed(() => nav.value.find(n => n.path === route.path) || {name:route.path==='/overview'?'工作台':'管理页面',caption:'管理工作空间'})
const account = ref(''), password = ref(''), submitting = ref(false), mobileNav = ref(false)
const query = ref(''), status = ref<number | ''>(''), page = ref(1), pageSize = 6
const adminRecords=ref<AdminRecord[]>([]),adminTotal=ref(0),adminLoading=ref(false),adminError=ref('')
let adminRequestVersion=0
async function loadAdmins(){
 const version=++adminRequestVersion,token=getToken()
 adminRecords.value=[];adminTotal.value=0;adminError.value='';adminLoading.value=true
 try{const result=await getAdminPage(page.value,pageSize)
  if(version!==adminRequestVersion||getToken()!==token||route.path!=='/users')return
  adminRecords.value=result.records;adminTotal.value=result.total
 }catch(error){if(version===adminRequestVersion)adminError.value=error instanceof Error?error.message:'管理员加载失败'}
 finally{if(version===adminRequestVersion)adminLoading.value=false}
}
watch([()=>route.path,page],()=>{
 if(route.path==='/users')void loadAdmins()
 else{adminRequestVersion++;adminRecords.value=[];adminTotal.value=0;adminError.value='';adminLoading.value=false}
},{immediate:true})
const displayName = computed(() => { void route.path; return sessionStorage.getItem('admin-nickname') || sessionStorage.getItem('admin-name') || '管理员' })
const today = new Intl.DateTimeFormat('zh-CN', { month:'long',day:'numeric',weekday:'long' }).format(new Date())
const dialog = ref(false), editingId = ref<number | null>(null), saving = ref(false)
const form = reactive({ userName:'', nickName:'', phone:'', password:'', roleIds:[] as number[], status:0, name:'', code:'', description:'', parentId:0, type:'C' as Menu['type'], path:'', perms:'', order:1 })
const roleOptions=ref<RoleOption[]>([]),rolesLoading=ref(false),rolesError=ref('')
async function loadRoleOptions(){
 rolesLoading.value=true;rolesError.value='';roleOptions.value=[]
 try{roleOptions.value=await getRoleOptions()}catch(error){rolesError.value=error instanceof Error?error.message:'角色加载失败'}finally{rolesLoading.value=false}
}
const permissionDialog = ref(false), selectedRole = ref<Role | null>(null)
const treeRef = ref<{ setCheckedKeys:(keys:number[])=>void; getCheckedKeys:()=>number[]; getHalfCheckedKeys:()=>number[] }>()
const names = (ids:number[]) => ids.map(id => db.roles.find(r=>r.id===id)?.name).filter(Boolean)
const initials = (text:string) => text.slice(0,1)
const enabledCount = computed(() => db.users.filter(u=>u.status===0).length)
const filteredRoles = computed(() => db.roles.filter(r=>(r.name+' '+r.code).toLowerCase().includes(query.value.toLowerCase())))
function tree(parent=0): (Menu & {children?:ReturnType<typeof tree>})[] { return db.menus.filter(m=>m.parentId===parent).sort((a,b)=>a.order-b.order).map(m=>({...m, children: db.menus.some(c=>c.parentId===m.id) ? tree(m.id) : undefined})) }
const menuTree = computed(() => tree())
const typeLabels = { M:'目录', C:'菜单', F:'按钮' }
const stats = computed(()=>[
 {name:'管理员账号', value:db.users.length, note:`${enabledCount.value} 个账号正常启用`, icon:User, tone:'green'},
 {name:'角色分组', value:db.roles.length, note:`${db.roles.filter(r=>r.status===1).length} 个角色可分配`, icon:Key, tone:'blue'},
 {name:'权限资源', value:db.menus.filter(m=>m.perms).length, note:'覆盖页面与操作按钮', icon:Lock, tone:'amber'},
 {name:'菜单节点', value:db.menus.length, note:`${db.menus.filter(m=>m.type==='C').length} 个页面入口`, icon:MenuIcon, tone:'violet'},
])
watch(()=>route.path,()=>{query.value=''; status.value=''; page.value=1; mobileNav.value=false})
watch([query,status],()=>page.value=1)
async function submitLogin(){
 if(!account.value.trim() || !password.value){ElMessage.warning('请填写账号和密码');return}
 submitting.value=true
 try {const result=await login(account.value.trim(),password.value);saveAuth(result);password.value='';await router.push('/overview')}
 catch{/* 请求层已显示错误，保留账号供重试 */}
 finally{submitting.value=false}
}
async function logout(){try{await ElMessageBox.confirm('退出后需重新登录。当前演示数据会保留在本浏览器。','退出登录',{confirmButtonText:'退出登录',cancelButtonText:'取消',type:'warning'});clearAuth();await router.push('/login')}catch{/* 取消 */}}
function requireDemo(){if(!demoMode){ElMessage.warning('此管理接口尚未对接，暂不执行写入');return false}return true}
function openForm(kind:string, row?:Admin|Role|Menu){
 if(kind!=='users'&&!requireDemo())return
 if(kind==='users'&&row){ElMessage.warning('编辑接口尚未对接');return}
 editingId.value=row?.id??null
 Object.assign(form,{userName:'',nickName:'',phone:'',password:'',roleIds:[],status:kind==='roles'?1:0,name:'',code:'',description:'',parentId:0,type:'C',path:'',perms:'',order:1})
 if(row) Object.assign(form,JSON.parse(JSON.stringify(row)))
 dialog.value=true
 if(kind==='users')void loadRoleOptions()
}
const dialogTitle=computed(()=>`${editingId.value?'编辑':'新增'}${route.path==='/users'?'管理员':route.path==='/roles'?'角色':'菜单节点'}`)
async function saveForm(){
 if(saving.value)return
 const kind=route.path
 if(kind==='/users'){
  if(!/^[A-Za-z0-9_.-]{3,30}$/.test(form.userName)){ElMessage.warning('账号须为 3–30 位字母、数字、点、横线或下划线');return}
  if(form.phone&&!/^1\d{10}$/.test(form.phone)){ElMessage.warning('请填写有效手机号');return}
  if(form.password.length<8||new TextEncoder().encode(form.password).length>72){ElMessage.warning('密码至少 8 个字符，UTF-8 编码后不超过 72 字节');return}
  if(rolesLoading.value||rolesError.value||!form.roleIds.length){ElMessage.warning('请加载角色并至少选择一个角色');return}
  saving.value=true
  try{
   await addAdmin({userName:form.userName.trim(),nickName:form.nickName.trim()||undefined,phoneNumber:form.phone.trim(),password:form.password,roles:[...form.roleIds]})
   dialog.value=false;form.password='';ElMessage.success('管理员新增成功')
   if(page.value!==1)page.value=1;else await loadAdmins()
  }catch(error){ElMessage.error(error instanceof Error?error.message:'新增失败')}
  finally{saving.value=false}
  return
 }
 if(!requireDemo())return
 if(kind==='/roles'){
  if(!form.name.trim()||!/^[A-Z][A-Z0-9_]{1,49}$/.test(form.code)){ElMessage.warning('填写角色名称和大写英文角色代码，如 OPERATOR');return}
  if(db.roles.some(r=>r.id!==editingId.value&&r.code===form.code)){ElMessage.warning('角色代码已存在');return}
  if(editingId.value===1&&form.status!==1){ElMessage.warning('演示管理员角色不能停用');return}
  const old=db.roles.find(r=>r.id===editingId.value)
  const data:Role={id:editingId.value??nextId(db.roles),name:form.name.trim(),code:form.code,description:form.description,status:form.status,menuIds:old?[...old.menuIds]:[]}
  const index=db.roles.findIndex(r=>r.id===editingId.value);if(index<0)db.roles.push(data);else db.roles[index]=data
  record(editingId.value?'编辑角色':'新增角色',data.name)
 }else{
  if(!form.name.trim()){ElMessage.warning('请填写菜单名称');return}
  if(form.type==='F'&&!/^[\w:-]+$/.test(form.perms)){ElMessage.warning('按钮需填写权限标识，例如 user:add');return}
  if(form.type==='C'&&!form.path.startsWith('/')){ElMessage.warning('菜单路由需以 / 开头');return}
  if(form.parentId===editingId.value){ElMessage.warning('不能选择自己作为父级');return}
  if(form.perms&&db.menus.some(m=>m.id!==editingId.value&&m.perms===form.perms)){ElMessage.warning('权限标识已存在');return}
  const data:Menu={id:editingId.value??nextId(db.menus),name:form.name.trim(),parentId:form.parentId,type:form.type,path:form.type==='F'?'':form.path,perms:form.perms,order:form.order,status:form.status}
  const index=db.menus.findIndex(m=>m.id===editingId.value);if(index<0)db.menus.push(data);else db.menus[index]=data
  record(editingId.value?'编辑菜单':'新增菜单',data.name)
 }
 saving.value=true;dialog.value=false;form.password='';saving.value=false;ElMessage.success('已保存至本地演示数据')
}
function descendants(id:number):number[]{return [id,...db.menus.filter(m=>m.parentId===id).flatMap(m=>descendants(m.id))]}
const parentOptions=computed(()=>db.menus.filter(m=>m.type!=='F'&&(!editingId.value||!descendants(editingId.value).includes(m.id))))
async function removeItem(kind:string,row:Admin|Role|Menu){
 if(!requireDemo())return
 if(kind==='users'&&row.id===100){ElMessage.warning('不能删除当前演示管理员');return}
 if(kind==='roles'&&db.users.some(u=>u.roleIds.includes(row.id))){ElMessage.warning('该角色仍有关联管理员，请先解除分配');return}
 if(kind==='menus'&&db.menus.some(m=>m.parentId===row.id)){ElMessage.warning('请先删除该节点下的子节点');return}
 try{await ElMessageBox.confirm('此操作将更新本地演示数据，是否继续？','确认删除',{type:'warning',confirmButtonText:'删除',cancelButtonText:'取消'});const name='nickName'in row?row.nickName:row.name
 if(kind==='users')db.users.splice(db.users.findIndex(u=>u.id===row.id),1)
 if(kind==='roles')db.roles.splice(db.roles.findIndex(r=>r.id===row.id),1)
 if(kind==='menus'){db.menus.splice(db.menus.findIndex(m=>m.id===row.id),1);db.roles.forEach(r=>r.menuIds=r.menuIds.filter(id=>id!==row.id))}
 record('删除记录',name);ElMessage.success('已删除演示记录')
 }catch{/* 取消 */}
}
async function openPermissions(role:Role){if(!requireDemo())return;selectedRole.value=role;permissionDialog.value=true;await nextTick();treeRef.value?.setCheckedKeys(role.menuIds)}
function savePermissions(){if(!selectedRole.value)return;selectedRole.value.menuIds=[...new Set(treeRef.value?.getCheckedKeys()??[])];record('更新角色权限',selectedRole.value.name);permissionDialog.value=false;ElMessage.success('角色权限已保存至本地')}
function refresh(){if(route.path==='/users'){void loadAdmins();return}query.value='';status.value='';page.value=1;ElMessage.success('筛选已重置，当前显示本地演示数据')}
</script>

<template>
 <div v-if="route.path==='/login'" class="login-page">
  <section class="login-story"><div class="brand"><span class="brand-mark">序</span><div>序章<span>ADMIN WORKSPACE</span></div></div><div class="story-copy"><span class="eyebrow">让管理，井然有序</span><h1>每一个清晰的决策，<br>从这里开始。</h1><p>连接账号、角色与权限，<br>为日常运营建立一个有序的工作空间。</p><div class="story-graphic"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="graphic-core"><el-icon><Key/></el-icon></div><span class="graphic-chip chip-one"><el-icon><User/></el-icon> 账号管理</span><span class="graphic-chip chip-two"><el-icon><Check/></el-icon> 访问有界 · 协作有序</span></div></div><small>序章管理控制台 · Learning Project</small></section>
  <section class="login-right"><span class="login-top-label">后台管理系统</span><div class="login-card"><span class="eyebrow dark">WELCOME BACK</span><h2>欢迎回来</h2><p>登录你的管理工作空间。</p><div class="login-demo"><el-icon><Lock/></el-icon><div><strong>使用后台管理员账号登录</strong><span>账号由后台数据库维护，不提供默认演示账号。</span></div></div><el-form @submit.prevent="submitLogin" label-position="top"><el-form-item label="管理员账号"><el-input v-model="account" autocomplete="username" placeholder="请输入管理员账号" size="large" :prefix-icon="User"/></el-form-item><el-form-item label="登录密码"><el-input v-model="password" type="password" autocomplete="current-password" show-password placeholder="请输入登录密码" size="large" :prefix-icon="Lock"/></el-form-item><el-button type="primary" size="large" native-type="submit" :loading="submitting" class="login-submit">登录工作空间</el-button></el-form><div class="login-hint"><el-icon><Lock/></el-icon>仅限授权的后台管理人员访问</div></div><small>登录由后台验证；管理列表暂为演示展示。</small></section>
 </div>
 <div v-else class="shell">
  <div v-if="mobileNav" class="sidebar-backdrop" @click="mobileNav=false"></div>
  <aside class="sidebar" :class="{opened:mobileNav}"><div class="brand"><span class="brand-mark">序</span><div>序章<span>ADMIN WORKSPACE</span></div></div><div class="workspace-selector"><span class="workspace-dot">L</span><div><strong>Learning Project</strong><small>管理工作空间</small></div><el-icon><Setting/></el-icon></div><span class="nav-label">工作空间</span><nav><span v-if="menusLoading" class="menu-state">菜单加载中…</span><div v-else-if="menusError" class="menu-state"><p>{{menusError}}</p><button @click="loadMenus">重新加载</button></div><template v-else><SidebarMenus :nodes="sidebarMenus"/><span v-if="!sidebarMenus.length" class="menu-state">暂无可访问菜单</span></template></nav><div class="sidebar-bottom"><div class="workspace-note"><span class="note-symbol">✳</span><strong>权限清晰，管理从容。</strong><p>从账号到每一次操作，<br>让访问边界始终明确。</p></div><div class="sidebar-user"><div class="avatar">管</div><div><strong>{{displayName}}</strong><small>ADMINISTRATOR</small></div><button aria-label="退出登录" @click="logout"><el-icon><SwitchButton/></el-icon></button></div></div></aside>
  <div class="main-wrap"><header class="topbar"><button class="mobile-menu" aria-label="打开导航" @click="mobileNav=!mobileNav"><el-icon><MenuIcon/></el-icon></button><div class="breadcrumbs">管理控制台<el-icon><ArrowRight/></el-icon><strong>{{current.name}}</strong></div><div class="topbar-right"><span class="mode-pill">{{demoMode?'演示工作空间':'后台账号登录'}}</span><span class="topbar-divider"></span><span class="avatar small">管</span></div></header>
   <main><div class="page-heading"><div><span class="eyebrow dark">{{route.path==='/overview'?'YOUR WORKSPACE':'SYSTEM MANAGEMENT'}}</span><h1>{{current.name}}<span v-if="route.path==='/overview'" class="heading-dot">.</span></h1><p>{{route.path==='/overview'?'欢迎回来，'+displayName+'。让今天的工作从清晰的全局开始。':current.caption+'，让每一次协作都有明确边界。'}}</p></div><span class="date-label">{{today}}</span></div>
   <div class="demo-notice"><el-icon><Monitor/></el-icon><span v-if="demoMode">本地演示环境：列表与操作使用浏览器演示数据，不代表后台实际数据。</span><span v-else>接口联调环境：登录、左侧菜单和管理员列表连接后台；其他列表仍为演示，写入操作暂未开放。</span><span class="notice-tag">{{demoMode?'DEMO':'PREVIEW'}}</span></div>

   <template v-if="route.path==='/overview'">
    <div class="stats-grid"><article v-for="stat in stats" :key="stat.name" class="stat-card"><div class="stat-top"><span>{{stat.name}}</span><span class="stat-icon" :class="stat.tone"><el-icon><component :is="stat.icon"/></el-icon></span></div><div class="stat-value">{{String(stat.value).padStart(2,'0')}}<span>个</span></div><div class="stat-note">{{stat.note}}</div></article></div>
    <div class="overview-grid"><section class="panel access-panel"><div class="panel-head"><div><h2>访问与权限概览</h2><p>以角色连接成员与资源</p></div><span class="subtle-pill">RBAC</span></div><div class="access-visual"><div class="ring" :style="{background: 'conic-gradient(#2d7c67 0% '+(db.users.length?enabledCount/db.users.length*100:0)+'%, #e9eee7 0% 100%)'}"><div><strong>{{db.users.length?Math.round(enabledCount/db.users.length*100):0}}<span>%</span></strong><small>账号启用比例</small></div></div><div class="access-legend"><div><span class="legend-dot green-dot"></span><span>正常账号</span><strong>{{enabledCount}}</strong></div><div><span class="legend-dot muted-dot"></span><span>停用账号</span><strong>{{db.users.length-enabledCount}}</strong></div><div class="legend-foot">权限分配遵循最小必要原则，<br>请定期检查成员的访问资格。</div></div></div><div class="role-distribution"><span>角色成员分布</span><div v-for="role in db.roles" :key="role.id" class="role-bar-row"><span>{{role.name}}</span><div class="bar-track"><i :style="{width:(db.users.length?db.users.filter(u=>u.roleIds.includes(role.id)).length/db.users.length*100:0)+'%'}"></i></div><strong>{{db.users.filter(u=>u.roleIds.includes(role.id)).length}}</strong></div><small>一个管理员可拥有多个角色。</small></div></section>
    <section class="panel quick-panel"><div class="panel-head"><div><h2>开始管理</h2><p>常用入口，触手可及</p></div></div><button v-for="item in nav" :key="item.path" class="quick-link" @click="router.push(item.path)"><span class="quick-icon"><el-icon><component :is="item.icon"/></el-icon></span><span><strong>{{item.name}}</strong><small>{{item.caption}}</small></span><el-icon><ArrowRight/></el-icon></button><div class="permission-note"><el-icon><Lock/></el-icon><div><strong>从角色出发管理访问</strong><p>先定义职责，再分配菜单与操作权限。</p></div></div></section></div>
    <section class="panel"><div class="panel-head"><div><h2>最近操作</h2><p>当前浏览器内的演示操作记录</p></div><span class="subtle-pill">最近 {{Math.min(db.activities.length,5)}} 条</span></div><div class="activity-list"><div v-for="activity in db.activities.slice(0,5)" :key="activity.id" class="activity-row"><span class="activity-icon"><el-icon><Check/></el-icon></span><span><strong>{{activity.action}}</strong><small>{{activity.target}}</small></span><time>{{activity.time}}</time></div></div></section>
   </template>

   <template v-else-if="route.path==='/users'">
    <section class="panel"><div class="panel-head"><div><h2>管理员列表 <span class="count-badge">{{adminTotal}}</span></h2><p>管理后台账号，并为成员分配合适的角色。</p></div><el-button type="primary" :icon="Plus" @click="openForm('users')">新增管理员</el-button></div><div class="filter-row"><span class="filter-count">共 {{adminTotal}} 位管理员</span><el-button :icon="Refresh" :loading="adminLoading" @click="loadAdmins">刷新</el-button><span class="filter-count">当前接口仅支持分页，搜索与状态筛选暂未开放。</span></div><el-alert v-if="adminError" :title="adminError" type="error" :closable="false" show-icon/>
    <el-table :data="adminRecords" v-loading="adminLoading" row-key="id" class="data-table" empty-text="暂无管理员数据"><el-table-column label="管理员" min-width="210"><template #default="{row}"><div class="person-cell"><span class="table-avatar" :class="{alternate:row.id%2===0}">{{initials(row.nickName||row.userName||'管')}}</span><div><strong>{{row.nickName||row.userName}}</strong><small>{{row.userName}}</small></div></div></template></el-table-column><el-table-column prop="phoneNumber" label="手机号" min-width="145"><template #default="{row}">{{row.phoneNumber||'未设置'}}</template></el-table-column><el-table-column label="角色" min-width="190"><template #default="{row}"><div class="tag-list"><el-tag v-for="role in row.roles || []" :key="role.id" effect="plain" type="info">{{role.roleName}}</el-tag></div></template></el-table-column><el-table-column label="状态" width="100"><template #default="{row}"><span class="status-text" :class="{disabled:Number(row.status)!==0}"><i></i>{{Number(row.status)===0?'正常':'停用'}}</span></template></el-table-column><el-table-column label="创建时间" width="170"><template #default="{row}">{{row.createTime?.replace('T',' ')||'—'}}</template></el-table-column><el-table-column label="操作" width="130" fixed="right"><template #default="{row}"><el-button link type="primary" disabled title="编辑接口尚未对接">编辑</el-button><el-button link type="danger" disabled title="删除接口尚未对接">删除</el-button></template></el-table-column></el-table><div class="table-footer"><span>账号状态为停用时，不应允许登录。</span><el-pagination v-model:current-page="page" :page-size="pageSize" :total="adminTotal" layout="prev, pager, next" background/></div></section>
   </template>

   <template v-else-if="route.path==='/roles'">
    <section class="panel"><div class="panel-head"><div><h2>角色分组 <span class="count-badge">{{db.roles.length}}</span></h2><p>相同职责使用同一角色，减少重复授权。</p></div><el-button type="primary" :icon="Plus" @click="openForm('roles')">新增角色</el-button></div><div class="filter-row"><el-input v-model="query" clearable :prefix-icon="Search" placeholder="搜索角色名称或代码" class="search-input"/><span class="filter-count">{{filteredRoles.length}} 个角色</span></div><div class="role-cards"><article v-for="role in filteredRoles" :key="role.id" class="role-card"><div class="role-card-top"><span class="role-emblem"><el-icon><Key/></el-icon></span><span class="status-text" :class="{disabled:role.status!==1}"><i></i>{{role.status===1?'启用':'停用'}}</span></div><h3>{{role.name}}</h3><code>{{role.code}}</code><p>{{role.description||'暂无角色说明'}}</p><div class="role-card-metrics"><span><strong>{{db.users.filter(u=>u.roleIds.includes(role.id)).length}}</strong>关联成员</span><span><strong>{{role.menuIds.length}}</strong>授权节点</span></div><el-button class="permission-button" @click="openPermissions(role)"><el-icon><Lock/></el-icon>配置菜单权限</el-button><div class="role-card-actions"><el-button link type="primary" @click="openForm('roles',role)">编辑角色</el-button><el-button link type="danger" @click="removeItem('roles',role)">删除</el-button></div></article><el-empty v-if="!filteredRoles.length" description="没有匹配的角色"/></div></section>
   </template>

   <template v-else>
    <section class="panel"><div class="panel-head"><div><h2>菜单与操作权限</h2><p>目录组织导航，菜单承载页面，按钮标识具体操作。</p></div><el-button type="primary" :icon="Plus" @click="openForm('menus')">新增节点</el-button></div><div class="menu-type-guide"><span><i class="type-symbol directory">M</i>目录</span><span><i class="type-symbol page">C</i>菜单</span><span><i class="type-symbol button">F</i>按钮</span><small>菜单显隐不是后端权限校验的替代。</small></div><el-table :data="menuTree" row-key="id" default-expand-all class="data-table" :tree-props="{children:'children'}"><el-table-column prop="name" label="菜单名称" min-width="220"/><el-table-column label="类型" width="95"><template #default="{row}"><el-tag effect="plain" :type="row.type==='M'?'warning':row.type==='F'?'info':'success'">{{typeLabels[row.type as Menu['type']]}}</el-tag></template></el-table-column><el-table-column label="权限标识" min-width="180"><template #default="{row}"><code class="permission-code">{{row.perms||'—'}}</code></template></el-table-column><el-table-column prop="path" label="路由地址" min-width="145"/><el-table-column prop="order" label="排序" width="70"/><el-table-column label="状态" width="95"><template #default="{row}"><span class="status-text" :class="{disabled:row.status!==0}"><i></i>{{row.status===0?'正常':'停用'}}</span></template></el-table-column><el-table-column label="操作" width="130" fixed="right"><template #default="{row}"><el-button link type="primary" @click="openForm('menus',row)">编辑</el-button><el-button link type="danger" @click="removeItem('menus',row)">删除</el-button></template></el-table-column></el-table></section>
   </template>
   <footer class="page-footer"><span>序章 · 管理控制台</span><span>让每一次管理，都有章可循。</span></footer>
   </main>
  </div>
 </div>

 <el-dialog :close-on-click-modal="!saving" :close-on-press-escape="!saving" :show-close="!saving" @closed="form.password=''" v-model="dialog" :title="dialogTitle" width="520px">
  <div class="dialog-note">此操作仅更新当前浏览器的演示数据。</div><el-form label-position="top" @submit.prevent="saveForm">
  <template v-if="route.path==='/users'"><div class="form-grid"><el-form-item label="管理员账号" required><el-input v-model="form.userName" maxlength="30" placeholder="例如 zhang.san"/></el-form-item><el-form-item label="昵称"><el-input v-model="form.nickName" maxlength="30" placeholder="选填，留空使用后端默认昵称"/></el-form-item></div><el-form-item label="手机号"><el-input v-model="form.phone" maxlength="11" placeholder="选填，11 位手机号"/></el-form-item><el-form-item v-if="!editingId" label="初始密码" required><el-input v-model="form.password" type="password" show-password autocomplete="new-password" placeholder="至少 8 个字符"/><small class="field-note">密码由后端进行 BCrypt 哈希后保存。</small></el-form-item><el-form-item label="分配角色" required><el-select v-model="form.roleIds" :loading="rolesLoading" :disabled="rolesLoading||!!rolesError" multiple placeholder="请选择角色" style="width:100%"><el-option v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id"/></el-select></el-form-item><div v-if="rolesError"><el-alert :title="rolesError" type="error" :closable="false"/><el-button @click="loadRoleOptions">重试加载角色</el-button></div><p v-else-if="!rolesLoading&&!roleOptions.length">暂无可分配角色</p></template>
  <template v-else-if="route.path==='/roles'"><el-form-item label="角色名称" required><el-input v-model="form.name" maxlength="50" placeholder="例如内容运营"/></el-form-item><el-form-item label="角色代码" required><el-input v-model="form.code" maxlength="50" placeholder="例如 CONTENT_OPERATOR" :disabled="editingId===1"/></el-form-item><el-form-item label="角色说明"><el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" show-word-limit/></el-form-item><el-form-item label="角色状态"><el-radio-group v-model="form.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">停用</el-radio></el-radio-group></el-form-item></template>
  <template v-else><el-form-item label="父级节点"><el-select v-model="form.parentId" style="width:100%"><el-option label="顶级节点" :value="0"/><el-option v-for="menu in parentOptions" :key="menu.id" :label="menu.name" :value="menu.id"/></el-select></el-form-item><div class="form-grid"><el-form-item label="节点名称" required><el-input v-model="form.name" maxlength="60"/></el-form-item><el-form-item label="类型"><el-select v-model="form.type"><el-option label="目录" value="M"/><el-option label="菜单" value="C"/><el-option label="按钮" value="F"/></el-select></el-form-item></div><el-form-item v-if="form.type!=='F'" label="路由地址" :required="form.type==='C'"><el-input v-model="form.path" placeholder="例如 /users"/></el-form-item><el-form-item label="权限标识" :required="form.type==='F'"><el-input v-model="form.perms" placeholder="例如 user:add" maxlength="100"/></el-form-item><div class="form-grid"><el-form-item label="显示顺序"><el-input-number v-model="form.order" :min="0" :max="999"/></el-form-item><el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="0">正常</el-radio><el-radio :value="1">停用</el-radio></el-radio-group></el-form-item></div></template>
  <div class="dialog-actions"><el-button :disabled="saving" @click="dialog=false">取消</el-button><el-button type="primary" native-type="submit" :loading="saving" :disabled="saving||(route.path==='/users'&&(rolesLoading||!!rolesError))">保存{{demoMode?'演示数据':''}}</el-button></div></el-form>
 </el-dialog>
 <el-dialog v-model="permissionDialog" title="配置菜单权限" width="540px" :close-on-click-modal="false"><div class="permission-role"><span class="role-emblem"><el-icon><Key/></el-icon></span><div><strong>{{selectedRole?.name}}</strong><small>{{selectedRole?.code}}</small></div></div><p class="permission-help">分别选择页面与操作权限；勾选菜单不会自动授予全部按钮权限。</p><el-tree ref="treeRef" :data="menuTree" node-key="id" show-checkbox check-strictly default-expand-all :props="{label:'name',children:'children'}" class="permission-tree"/><div class="dialog-note">这里只维护演示授权关系，真实访问控制仍由后端执行。</div><template #footer><el-button @click="permissionDialog=false">取消</el-button><el-button type="primary" @click="savePermissions">保存权限</el-button></template></el-dialog>
</template>





<style scoped>
.menu-state{display:block;padding:12px 16px;font-size:13px;line-height:1.6}.menu-state button{cursor:pointer;padding:6px 12px}
</style>

