<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'PushSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  pushEnabled: false,
  pushProvider: '',
  pushAppKey: '',
  pushAppSecret: ''
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        pushEnabled: !!data.pushEnabled,
        pushProvider: data.pushProvider || '',
        pushAppKey: data.pushAppKey || '',
        pushAppSecret: data.pushAppSecret || ''
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('push', {
      enabled: boolStr(form.pushEnabled),
      provider: form.pushProvider || '',
      appKey: form.pushAppKey || '',
      appSecret: form.pushAppSecret || ''
    });
    if (!error) window.$message?.success('推送配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="启用推送">
        <ASwitch v-model:checked="form.pushEnabled" checked-children="开" un-checked-children="关" />
      </AFormItem>
      <AFormItem label="推送厂商">
        <ASelect
          v-model:value="form.pushProvider"
          class="w-280px!"
          allow-clear
          :disabled="!form.pushEnabled"
          placeholder="请选择"
          :options="[
            { label: '个推', value: 'getui' },
            { label: '极光', value: 'jpush' },
            { label: '友盟', value: 'umeng' }
          ]"
        />
      </AFormItem>
      <AFormItem label="AppKey">
        <AInput v-model:value="form.pushAppKey" class="w-360px!" :disabled="!form.pushEnabled" />
      </AFormItem>
      <AFormItem label="AppSecret">
        <AInput v-model:value="form.pushAppSecret" class="w-360px!" type="password" :disabled="!form.pushEnabled" />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
