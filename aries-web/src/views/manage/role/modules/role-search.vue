<script setup lang="ts">
import { ref } from 'vue';
import { $t } from '@/locales';
import { enableStatusOptions } from '@/constants/business';

defineOptions({
  name: 'RoleSearch'
});

interface Emits {
  (e: 'reset'): void;
  (e: 'search'): void;
}

const emit = defineEmits<Emits>();

const model = defineModel<Api.SystemManage.RoleSearchParams>('model', { required: true });

// 折叠状态
const collapsed = ref(false);

function reset() {
  emit('reset');
}

function search() {
  emit('search');
}

function toggleCollapsed() {
  collapsed.value = !collapsed.value;
}
</script>

<template>
  <ACard
    :title="$t('common.search')"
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
        <AFormItem :label="$t('page.manage.role.roleName')" name="roleName">
          <AInput
            v-model:value="model.roleName"
            class="search-control"
            :placeholder="$t('page.manage.role.form.roleName')"
            @input="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.role.roleCode')" name="roleCode">
          <AInput
            v-model:value="model.roleCode"
            class="search-control"
            :placeholder="$t('page.manage.role.form.roleCode')"
            @press-enter="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.role.roleKey')" name="roleKey">
          <AInput
            v-model:value="model.roleKey"
            class="search-control"
            :placeholder="$t('page.manage.role.form.roleKey')"
            @press-enter="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.role.roleStatus')" name="status">
          <ASelect
            v-model:value="model.status"
            class="search-control"
            :placeholder="$t('page.manage.role.form.roleStatus')"
            clearable
            @change="search"
          >
            <ASelectOption v-for="option in enableStatusOptions" :key="option.value" :value="option.value">
              {{ $t(option.label) }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem class="search-actions">
          <AButton @click="reset">
            <template #icon>
              <icon-ic-round-refresh class="align-sub text-icon" />
            </template>
            <span class="ml-8px">{{ $t('common.reset') }}</span>
          </AButton>
          <AButton type="primary" ghost @click="search">
            <template #icon>
              <icon-ic-round-search class="align-sub text-icon" />
            </template>
            <span class="ml-8px">{{ $t('common.search') }}</span>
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
