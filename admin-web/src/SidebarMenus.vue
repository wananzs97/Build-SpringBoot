<script setup lang="ts">
import type { NavigationNode } from './navigation'
defineProps<{nodes:NavigationNode[]}>()
</script>
<template>
 <template v-for="node in nodes" :key="node.id">
  <details v-if="node.children.length" open class="menu-group">
   <summary>{{node.name}}</summary>
   <router-link v-if="node.path" :to="node.path">打开{{node.name}}</router-link>
   <div class="menu-children"><SidebarMenus :nodes="node.children"/></div>
  </details>
  <router-link v-else-if="node.path" :to="node.path" active-class="active"><span>{{node.name}}</span></router-link>
  <span v-else class="menu-unavailable" title="此菜单尚未对接前端页面">{{node.name}} · 未接入</span>
 </template>
</template>
<style scoped>
.menu-group summary{padding:12px 16px;cursor:pointer;color:inherit;font-size:14px}.menu-children{padding-left:14px}.menu-unavailable{display:block;padding:12px 16px;font-size:13px;opacity:.6}
</style>
