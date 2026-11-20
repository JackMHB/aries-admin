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
  name: 'LoginLogSearch'
});

interface SearchModel {
  current?: number;
  size?: number;
  userName?: string;
  ipaddr?: string;
  status?: string;
  loginLocation?: string;
  logType?: string;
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

// 折叠状态
const collapsed = ref(false);
const formRef = ref();

// 登录状态选项
const statusOptions = [
  { label: '成功', value: '0' },
  { label: '失败', value: '1' }
];

// 日志类型选项
const logTypeOptions = [
  { label: '登录日志', value: 'login' },
  { label: '登出日志', value: 'logout' }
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
      <AForm ref="formRef" class="search-form" layout="inline" :model="model">
        <AFormItem label="用户账号" name="userName">
          <AInput
            v-model:value="model.userName"
            class="search-control"
            placeholder="请输入用户账号"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="登录IP" name="ipaddr">
          <AInput
            v-model:value="model.ipaddr"
            class="search-control"
            placeholder="请输入登录IP"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="日志类型" name="logType">
          <ASelect
            :value="model.logType || undefined"
            class="search-control"
            placeholder="请选择日志类型"
            :options="logTypeOptions"
            allow-clear
            @update:value="(val: any) => (model.logType = val ?? '')"
          />
        </AFormItem>
        <AFormItem label="登录状态" name="status">
          <ASelect
            :value="model.status || undefined"
            class="search-control"
            placeholder="请选择登录状态"
            :options="statusOptions"
            allow-clear
            @update:value="(val: any) => (model.status = val ?? '')"
          />
        </AFormItem>
        <AFormItem label="登录地点" name="loginLocation">
          <AInput
            v-model:value="model.loginLocation"
            class="search-control"
            placeholder="请输入登录地点"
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

/* 折叠状态下的卡片样式优化 */
.card-wrapper {
  transition: all 0.3s ease;
}

/* 折叠时隐藏卡片主体，只保留标题栏 */
.card-wrapper :deep(.ant-card-body) {
  transition: all 0.3s ease;
}

/* 当折叠时，强制隐藏卡片主体 */
.card-wrapper[data-collapsed='true'] :deep(.ant-card-body) {
  display: none !important;
  height: 0 !important;
  padding: 0 !important;
  margin: 0 !important;
}

/* 优化折叠后的卡片头部样式 */
.card-wrapper[data-collapsed='true'] :deep(.ant-card-head) {
  margin-bottom: 0 !important;
  border-bottom: none !important;
}
</style>
