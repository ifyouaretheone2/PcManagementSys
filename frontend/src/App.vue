<script setup>
import { ref } from 'vue'
import PartsPage from './components/PartsPage.vue'
import TransactionsPage from './components/TransactionsPage.vue'

const activeTab = ref('parts')
</script>

<template>
  <div class="app">
    <div class="nav-tabs">
      <div class="tab-item" :class="{ active: activeTab === 'parts' }" @click="activeTab = 'parts'">
        配件管理
      </div>
      <div class="tab-item" :class="{ active: activeTab === 'transactions' }" @click="activeTab = 'transactions'">
        出入库流水
      </div>
    </div>

    <PartsPage v-if="activeTab === 'parts'" />
    <TransactionsPage v-else />
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: #f5f7fa;
  min-height: 100vh;
}

.app {
  min-height: 100vh;
}

.nav-tabs {
  display: flex;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 16px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.tab-item {
  padding: 14px 24px;
  font-size: 15px;
  color: #606266;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  transition: all 0.2s;
}

.tab-item:hover {
  color: #409eff;
}

.tab-item.active {
  color: #409eff;
  border-bottom-color: #409eff;
  font-weight: 600;
}
</style>
