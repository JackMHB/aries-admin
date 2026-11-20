<script setup lang="ts">
import { ref } from 'vue';
import {
  Button as AButton,
  Card as ACard,
  Form as AForm,
  FormItem as AFormItem,
  Input as AInput,
  Select as ASelect
} from 'ant-design-vue';

defineOptions({
  name: 'ApiLogSearch'
});

interface SearchModel {
  current?: number;
  size?: number;
  operName?: string;
  requestUrl?: string;
  requestMethod?: string;
  status?: number | null;
  operIp?: string;
}

interface Props {
  model: SearchModel;
}

defineProps<Props>();

interface Emits {
  (e: 'reset'): void;
  (e: 'search'): void;
}

const emit = defineEmits<Emits>();

const collapsed = ref(false);

const methodOptions = [
  { label: 'GET', value: 'GET' },
  { label: 'POST', value: 'POST' },
  { label: 'PUT', value: 'PUT' },
  { label: 'DELETE', value: 'DELETE' }
];

const statusOptions = [
  { label: '正常', value: 0 },
  { label: '异常', value: 1 }
];

function toggleCollapsed() {
  collapsed.value = !collapsed.value;
}

function handleSearch() {
  emit('search');
}

function handleReset() {
  emit('reset');
}
</script>

<template>
  <ACard
    title="搜索"
    :bordered="false"
    class="card-wrapper"
    :body-style="collapsed ? { padding: '0', display: 'none' } : {}"
    :data-collapsed="collapsed"
  >
    <template #extra>
      <AButton type="text" @click="toggleCollapsed">
        <template #icon>
          <icon-mdi:chevron-down v-if="collapsed" class="text-icon" />
          <icon-mdi:chevron-up v-else class="text-icon" />
        </template>
        {{ collapsed ? '展开' : '收起' }}
      </AButton>
    </template>

    <div v-show="!collapsed">
      <AForm class="search-form" layout="inline" :model="model">
        <AFormItem label="操作人员" name="operName">
          <AInput
            v-model:value="model.operName"
            class="search-control"
            placeholder="请输入操作人员"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="请求地址" name="requestUrl">
          <AInput
            v-model:value="model.requestUrl"
            class="search-control"
            placeholder="请输入请求地址"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="请求方式" name="requestMethod">
          <ASelect
            :value="model.requestMethod || undefined"
            class="search-control"
            placeholder="请选择请求方式"
            :options="methodOptions"
            allow-clear
            @update:value="(val: any) => (model.requestMethod = val ?? '')"
          />
        </AFormItem>
        <AFormItem label="请求状态" name="status">
          <ASelect
            v-model:value="model.status"
            class="search-control"
            placeholder="请选择状态"
            :options="statusOptions"
            allow-clear
          />
        </AFormItem>
        <AFormItem label="操作IP" name="operIp">
          <AInput
            v-model:value="model.operIp"
            class="search-control"
            placeholder="请输入操作IP"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem class="search-actions">
          <AButton @click="handleReset">
            <template #icon>
              <icon-ic-round-refresh class="align-sub text-icon" />
            </template>
            <span class="ml-8px">重置</span>
          </AButton>
          <AButton type="primary" ghost @click="handleSearch">
            <template #icon>
              <icon-ic-round-search class="align-sub text-icon" />
            </template>
            <span class="ml-8px">搜索</span>
          </AButton>
        </AFormItem>
      </AForm>
    </div>
  </ACard>
</template>

<style scoped>
.text-icon {
  font-size: 16px;
}

.card-wrapper {
  transition: all 0.3s ease;
}

.card-wrapper :deep(.ant-card-body) {
  transition: all 0.3s ease;
}

.card-wrapper[data-collapsed='true'] :deep(.ant-card-body) {
  display: none !important;
  height: 0 !important;
  padding: 0 !important;
  margin: 0 !important;
}

.card-wrapper[data-collapsed='true'] :deep(.ant-card-head) {
  margin-bottom: 0 !important;
  border-bottom: none !important;
}
</style>
