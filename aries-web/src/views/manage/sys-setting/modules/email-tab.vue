<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'EmailSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  emailEnabled: false,
  emailHost: '',
  emailPort: 465,
  emailSsl: true,
  emailUsername: '',
  emailPassword: '',
  emailFrom: '',
  emailFromName: 'AriesAdmin'
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        emailEnabled: !!data.emailEnabled,
        emailHost: data.emailHost || '',
        emailPort: data.emailPort ?? 465,
        emailSsl: data.emailSsl !== false,
        emailUsername: data.emailUsername || '',
        emailPassword: data.emailPassword || '',
        emailFrom: data.emailFrom || '',
        emailFromName: data.emailFromName || 'AriesAdmin'
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  if (form.emailEnabled && (!form.emailHost || !form.emailUsername)) {
    window.$message?.warning('启用邮件时请填写 SMTP 主机和发件账号');
    return;
  }
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('email', {
      enabled: boolStr(form.emailEnabled),
      host: form.emailHost || '',
      port: String(form.emailPort ?? 465),
      ssl: boolStr(form.emailSsl),
      username: form.emailUsername || '',
      password: form.emailPassword || '',
      from: form.emailFrom || '',
      fromName: form.emailFromName || ''
    });
    if (!error) window.$message?.success('邮件配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="启用邮件">
        <ASwitch v-model:checked="form.emailEnabled" checked-children="开" un-checked-children="关" />
      </AFormItem>
      <AFormItem label="SMTP主机">
        <AInput v-model:value="form.emailHost" class="w-360px!" :disabled="!form.emailEnabled" placeholder="smtp.qq.com" />
      </AFormItem>
      <AFormItem label="SMTP端口">
        <AInputNumber v-model:value="form.emailPort" class="w-180px!" :disabled="!form.emailEnabled" :min="1" :max="65535" />
      </AFormItem>
      <AFormItem label="启用SSL">
        <ASwitch v-model:checked="form.emailSsl" :disabled="!form.emailEnabled" />
      </AFormItem>
      <AFormItem label="发件账号">
        <AInput v-model:value="form.emailUsername" class="w-360px!" :disabled="!form.emailEnabled" />
      </AFormItem>
      <AFormItem label="授权码/密码">
        <AInput v-model:value="form.emailPassword" class="w-360px!" type="password" :disabled="!form.emailEnabled" />
      </AFormItem>
      <AFormItem label="发件人地址">
        <AInput v-model:value="form.emailFrom" class="w-360px!" :disabled="!form.emailEnabled" placeholder="留空则使用发件账号" />
      </AFormItem>
      <AFormItem label="发件人名称">
        <AInput v-model:value="form.emailFromName" class="w-360px!" :disabled="!form.emailEnabled" />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
