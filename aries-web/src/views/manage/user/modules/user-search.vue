<script setup lang="ts">
import { computed, ref } from 'vue';
import { $t } from '@/locales';
import { useAntdForm, useFormRules } from '@/hooks/common/form';
import { enableStatusOptions, userGenderOptions } from '@/constants/business';
import { translateOptions } from '@/utils/common';

defineOptions({
  name: 'BannerSearch'
});

interface Emits {
  (e: 'reset'): void;
  (e: 'search'): void;
}

const emit = defineEmits<Emits>();

const { formRef, validate, resetFields } = useAntdForm();

const model = defineModel<Api.SystemManage.UserSearchParams>('model', { required: true });

// 折叠状态
const collapsed = ref(false);

type RuleKey = Extract<keyof Api.SystemManage.UserSearchParams, 'email' | 'phone'>;

const rules = computed<Record<RuleKey, App.Global.FormRule>>(() => {
  const { patternRules } = useFormRules(); // inside computed to make locale reactive

  return {
    email: patternRules.email,
    phone: patternRules.phone
  };
});

async function reset() {
  await resetFields();
  emit('reset');
}

async function search() {
  await validate();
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
      <AForm ref="formRef" class="search-form" layout="inline" :model="model" :rules="rules">
        <AFormItem :label="$t('page.manage.user.userName')" name="username">
          <AInput
            v-model:value="model.username"
            class="search-control"
            :placeholder="$t('page.manage.user.form.userName')"
            @input="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.user.nickName')" name="nickname">
          <AInput
            v-model:value="model.nickname"
            class="search-control"
            :placeholder="$t('page.manage.user.form.nickName')"
            @pressEnter="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.user.userPhone')" name="phone">
          <AInput
            v-model:value="model.phone"
            class="search-control"
            :placeholder="$t('page.manage.user.form.userPhone')"
            @pressEnter="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.user.userEmail')" name="email">
          <AInput
            v-model:value="model.email"
            class="search-control"
            :placeholder="$t('page.manage.user.form.userEmail')"
            @pressEnter="search"
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.user.userStatus')" name="status">
          <ASelect
            v-model:value="model.status"
            class="search-control"
            :placeholder="$t('page.manage.user.form.userStatus')"
            :options="translateOptions(enableStatusOptions)"
            clearable
          />
        </AFormItem>
        <AFormItem :label="$t('page.manage.user.userGender')" name="gender">
          <ASelect
            v-model:value="model.gender"
            class="search-control"
            :placeholder="$t('page.manage.user.form.userGender')"
            :options="translateOptions(userGenderOptions)"
            clearable
          />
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
.card-wrapper[data-collapsed="true"] :deep(.ant-card-body) {
  display: none !important;
  height: 0 !important;
  padding: 0 !important;
  margin: 0 !important;
}

/* 优化折叠后的卡片头部样式 */
.card-wrapper[data-collapsed="true"] :deep(.ant-card-head) {
  margin-bottom: 0 !important;
  border-bottom: none !important;
}
</style>
