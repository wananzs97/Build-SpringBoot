export interface MenuNode {
 id: number; parentId?: number; menuName: string; menuType: string;
 path?: string; component?: string; orderNum?: number; visible?: number | string;
 perms?: string; children?: MenuNode[];
}
export interface NavigationNode { id: number; name: string; path: string | null; children: NavigationNode[] }
const routes: Record<string,string> = { user:'/users', users:'/users', role:'/roles', roles:'/roles', menu:'/menus', menus:'/menus', overview:'/overview' }
export function navigationTree(menus: MenuNode[]): NavigationNode[] {
 return [...menus].sort((a,b)=>(a.orderNum??0)-(b.orderNum??0)||a.id-b.id)
  .filter(m=>['M','C'].includes(m.menuType)&&String(m.visible??0)!=='1')
  .map(m=>{
   const raw=(m.path??'').replace(/^\/+|\/+$/g,'');
   return {id:m.id,name:m.menuName,path:m.menuType==='C'?(routes[raw]??null):null,children:navigationTree(m.children??[])}
  })
}
export function navigationPages(nodes: NavigationNode[]): (NavigationNode & {path:string})[] {
 return nodes.flatMap(n=>[...(n.path?[{...n,path:n.path}]:[]),...navigationPages(n.children)])
}

