<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'PasswordSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  passwordMinLength: 6,
  passwordMaxLength: 20,
  passwordRequireUpper: false,
  passwordRequireLower: false,
  passwordRequireDigit: true,
  passwordRequireSpecial: false,
  passwordExpireDays: 0,
  passwordInitPassword: '123456',
  passwordForceChange: false
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        passwordMinLength: data.passwordMinLength ?? 6,
        passwordMaxLength: data.passwordMaxLength ?? 20,
        passwordRequireUpper: !!data.passwordRequireUpper,
        passwordRequireLower: !!data.passwordRequireLower,
        passwordRequireDigit: data.passwordRequireDigit !== false,
        passwordRequireSpecial: !!data.passwordRequireSpecial,
        passwordExpireDays: data.passwordExpireDays ?? 0,
        passwordInitPassword: data.passwordInitPassword || '123456',
        passwordForceChange: !!data.passwordForceChange
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  if ((form.passwordMinLength || 0) > (form.passwordMaxLength || 0)) {
    window.$message?.warning('最小长度不能大于最大长度');
    return;
  }
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('password', {
      minLength: String(form.passwordMinLength ?? 6),
      maxLength: String(form.passwordMaxLength ?? 20),
      requireUpper: boolStr(form.passwordRequireUpper),
      requireLower: boolStr(form.passwordRequireLower),
      requireDigit: boolStr(form.passwordRequireDigit),
      requireSpecial: boolStr(form.passwordRequireSpecial),
      expireDays: String(form.passwordExpireDays ?? 0),
      initPassword: form.passwordInitPassword || '123456',
      forceChange: boolStr(form.passwordForceChange)
    });
    if (!error) window.$message?.success('密码配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '160px' } }">
      <AFormItem label="密码最小长度">
        <AInputNumber v-model:value="form.passwordMinLength" class="w-180px!" :min="4" :max="32" />
      </AFormItem>
      <AFormItem label="密码最大长度">
        <AInputNumber v-model:value="form.passwordMaxLength" class="w-180px!" :min="6" :max="64" />
      </AFormItem>
      <AFormItem label="包含大写字母">
        <ASwitch v-model:checked="form.passwordRequireUpper" />
      </AFormItem>
      <AFormItem label="包含小写字母">
        <ASwitch v-model:checked="form.passwordRequireLower" />
      </AFormItem>
      <AFormItem label="包含数字">
        <ASwitch v-model:checked="form.passwordRequireDigit" />
      </AFormItem>
      <AFormItem label="包含特殊字符">
        <ASwitch v-model:checked="form.passwordRequireSpecial" />
      </AFormItem>
      <AFormItem label="密码过期天数">
        <AInputNumber v-model:value="form.passwordExpireDays" class="w-180px!" :min="0" :max="3650" />
        <span class="ml-8px text-12px text-gray-400">0 表示不过期</span>
      </AFormItem>
      <AFormItem label="初始密码">
        <AInput v-model:value="form.passwordInitPassword" class="w-280px!" type="password" allow-clear />
      </AFormItem>
      <AFormItem label="首次登录强制改密">
        <ASwitch v-model:checked="form.passwordForceChange" />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '160px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
