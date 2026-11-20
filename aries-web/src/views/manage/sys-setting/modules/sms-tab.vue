<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'SmsSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  smsEnabled: false,
  smsProvider: 'aliyun',
  smsAccessKey: '',
  smsSecretKey: '',
  smsSignName: '',
  smsTemplateCode: '',
  smsRegion: 'cn-hangzhou'
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        smsEnabled: !!data.smsEnabled,
        smsProvider: data.smsProvider || 'aliyun',
        smsAccessKey: data.smsAccessKey || '',
        smsSecretKey: data.smsSecretKey || '',
        smsSignName: data.smsSignName || '',
        smsTemplateCode: data.smsTemplateCode || '',
        smsRegion: data.smsRegion || 'cn-hangzhou'
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  if (form.smsEnabled && (!form.smsAccessKey || !form.smsSignName)) {
    window.$message?.warning('启用短信时请填写 AccessKey 与签名');
    return;
  }
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('sms', {
      enabled: boolStr(form.smsEnabled),
      provider: form.smsProvider || 'aliyun',
      accessKey: form.smsAccessKey || '',
      secretKey: form.smsSecretKey || '',
      signName: form.smsSignName || '',
      templateCode: form.smsTemplateCode || '',
      region: form.smsRegion || ''
    });
    if (!error) window.$message?.success('短信配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="启用短信">
        <ASwitch v-model:checked="form.smsEnabled" checked-children="开" un-checked-children="关" />
      </AFormItem>
      <AFormItem label="短信厂商">
        <ASelect
          v-model:value="form.smsProvider"
          class="w-220px!"
          :disabled="!form.smsEnabled"
          :options="[
            { label: '阿里云', value: 'aliyun' },
            { label: '腾讯云', value: 'tencent' }
          ]"
        />
      </AFormItem>
      <AFormItem label="AccessKey">
        <AInput v-model:value="form.smsAccessKey" class="w-360px!" :disabled="!form.smsEnabled" />
      </AFormItem>
      <AFormItem label="SecretKey">
        <AInput v-model:value="form.smsSecretKey" class="w-360px!" type="password" :disabled="!form.smsEnabled" />
      </AFormItem>
      <AFormItem label="短信签名">
        <AInput v-model:value="form.smsSignName" class="w-360px!" :disabled="!form.smsEnabled" />
      </AFormItem>
      <AFormItem label="模板编码">
        <AInput v-model:value="form.smsTemplateCode" class="w-360px!" :disabled="!form.smsEnabled" />
      </AFormItem>
      <AFormItem label="地域">
        <AInput v-model:value="form.smsRegion" class="w-360px!" :disabled="!form.smsEnabled" placeholder="cn-hangzhou" />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
