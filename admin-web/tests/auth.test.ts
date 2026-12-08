import { beforeEach, test } from 'node:test'
import assert from 'node:assert/strict'
import { clearAuth, getToken, saveAuth } from '../src/auth.ts'

const values = new Map<string, string>()
Object.defineProperty(globalThis, 'sessionStorage', { value: {
 getItem: (key: string) => values.get(key) ?? null,
 setItem: (key: string, value: string) => values.set(key, value),
 removeItem: (key: string) => values.delete(key),
}, configurable: true })
beforeEach(() => values.clear())

test('旧演示登录不可继续访问', () => {
 values.set('admin-token', 'local-demo-session')
 assert.equal(getToken(), null)
 assert.equal(values.has('admin-token'), false)
})
test('旧版无来源标记登录需要重新认证', () => {
 values.set('admin-token', 'old-session')
 assert.equal(getToken(), null)
})
test('保存后台响应的账号信息和登录有效期', () => {
 saveAuth({ token: 'synthetic-test-token', username: 'actual.account', nickName: '测试昵称', expiresIn: 60 })
 assert.equal(getToken(), 'synthetic-test-token')
 assert.equal(values.get('admin-name'), 'actual.account')
 assert.equal(values.get('admin-nickname'), '测试昵称')
 assert.ok(Number(values.get('admin-expires-at')) > Date.now())
 assert.equal(values.has('password'), false)
})
test('登录过期后删除凭证和账号信息', () => {
 saveAuth({ token: 'synthetic-test-token', username: 'test', expiresIn: 60 })
 values.set('admin-expires-at', String(Date.now() - 1000))
 assert.equal(getToken(), null)
 assert.equal(values.size, 0)
})
test('退出时清理全部认证信息', () => {
 saveAuth({ token: 'synthetic-test-token', username: 'test', expiresIn: 60 })
 clearAuth()
 assert.equal(values.size, 0)
})
