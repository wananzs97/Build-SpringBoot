import {test} from 'node:test'
import assert from 'node:assert/strict'
import {navigationTree,navigationPages} from '../src/navigation.ts'
test('保留目录层级、排序、路径映射并排除按钮与隐藏节点',()=>{
 const tree=navigationTree([{id:1,menuName:'系统',menuType:'M',children:[
 {id:3,menuName:'角色',menuType:'C',path:'role',orderNum:2},
 {id:2,menuName:'用户',menuType:'C',path:'user',orderNum:1,children:[{id:5,menuName:'新增',menuType:'F'}]},
 {id:4,menuName:'隐藏菜单',menuType:'C',path:'menu',visible:'1'}]}])
 assert.equal(tree[0].name,'系统')
 assert.deepEqual(navigationPages(tree).map(n=>n.path),['/users','/roles'])
 assert.equal(tree[0].children[0].children.length,0)
})
test('未知地址不生成错误链接，空菜单不回退固定菜单',()=>{
 assert.equal(navigationTree([{id:1,menuName:'待接入',menuType:'C',path:'unknown'}])[0].path,null)
 assert.deepEqual(navigationTree([]),[])
})
