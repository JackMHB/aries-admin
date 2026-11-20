<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'OauthSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  oauthWechatEnabled: false,
  oauthWechatAppId: '',
  oauthWechatAppSecret: '',
  oauthQqEnabled: false,
  oauthQqAppId: '',
  oauthQqAppSecret: '',
  oauthGithubEnabled: false,
  oauthGithubClientId: '',
  oauthGithubClientSecret: ''
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        oauthWechatEnabled: !!data.oauthWechatEnabled,
        oauthWechatAppId: data.oauthWechatAppId || '',
        oauthWechatAppSecret: data.oauthWechatAppSecret || '',
        oauthQqEnabled: !!data.oauthQqEnabled,
        oauthQqAppId: data.oauthQqAppId || '',
        oauthQqAppSecret: data.oauthQqAppSecret || '',
        oauthGithubEnabled: !!data.oauthGithubEnabled,
        oauthGithubClientId: data.oauthGithubClientId || '',
        oauthGithubClientSecret: data.oauthGithubClientSecret || ''
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('oauth', {
      wechatEnabled: boolStr(form.oauthWechatEnabled),
      wechatAppId: form.oauthWechatAppId || '',
      wechatAppSecret: form.oauthWechatAppSecret || '',
      qqEnabled: boolStr(form.oauthQqEnabled),
      qqAppId: form.oauthQqAppId || '',
      qqAppSecret: form.oauthQqAppSecret || '',
      githubEnabled: boolStr(form.oauthGithubEnabled),
      githubClientId: form.oauthGithubClientId || '',
      githubClientSecret: form.oauthGithubClientSecret || ''
    });
    if (!error) window.$message?.success('第三方配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-780px" :label-col="{ style: { width: '150px' } }">
      <ADivider orientation="left">微信开放平台</ADivider>
      <AFormItem label="启用微信登录">
        <ASwitch v-model:checked="form.oauthWechatEnabled" />
      </AFormItem>
      <AFormItem label="AppId">
        <AInput v-model:value="form.oauthWechatAppId" class="w-360px!" :disabled="!form.oauthWechatEnabled" />
      </AFormItem>
      <AFormItem label="AppSecret">
        <AInput v-model:value="form.oauthWechatAppSecret" class="w-360px!" type="password" :disabled="!form.oauthWechatEnabled" />
      </AFormItem>

      <ADivider orientation="left">QQ互联</ADivider>
      <AFormItem label="启用QQ登录">
        <ASwitch v-model:checked="form.oauthQqEnabled" />
      </AFormItem>
      <AFormItem label="AppId">
        <AInput v-model:value="form.oauthQqAppId" class="w-360px!" :disabled="!form.oauthQqEnabled" />
      </AFormItem>
      <AFormItem label="AppSecret">
        <AInput v-model:value="form.oauthQqAppSecret" class="w-360px!" type="password" :disabled="!form.oauthQqEnabled" />
      </AFormItem>

      <ADivider orientation="left">GitHub</ADivider>
      <AFormItem label="启用GitHub登录">
        <ASwitch v-model:checked="form.oauthGithubEnabled" />
      </AFormItem>
      <AFormItem label="Client ID">
        <AInput v-model:value="form.oauthGithubClientId" class="w-360px!" :disabled="!form.oauthGithubEnabled" />
      </AFormItem>
      <AFormItem label="Client Secret">
        <AInput
          v-model:value="form.oauthGithubClientSecret"
          class="w-360px!"
          type="password"
          :disabled="!form.oauthGithubEnabled"
        />
      </AFormItem>

      <AFormItem :wrapper-col="{ style: { marginLeft: '150px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
