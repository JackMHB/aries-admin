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
  name: 'OperLogSearch'
});

interface Props {
  model: Api.LogManage.OperLogSearchParams;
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

// 业务类型选项
const businessTypeOptions = [
  { label: '其它', value: 0 },
  { label: '新增', value: 1 },
  { label: '修改', value: 2 },
  { label: '删除', value: 3 }
];

// 状态选项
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
      <AForm ref="formRef" class="search-form" layout="inline" :model="model">
        <AFormItem label="模块标题" name="title">
          <AInput
            v-model:value="model.title"
            class="search-control"
            placeholder="请输入模块标题"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="操作人员" name="operName">
          <AInput
            v-model:value="model.operName"
            class="search-control"
            placeholder="请输入操作人员"
            allow-clear
            @press-enter="handleSearch"
          />
        </AFormItem>
        <AFormItem label="业务类型" name="businessType">
          <ASelect
            v-model:value="model.businessType"
            class="search-control"
            placeholder="请选择业务类型"
            :options="businessTypeOptions"
            allow-clear
          />
        </AFormItem>
        <AFormItem label="操作状态" name="status">
          <ASelect
            v-model:value="model.status"
            class="search-control"
            placeholder="请选择操作状态"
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
