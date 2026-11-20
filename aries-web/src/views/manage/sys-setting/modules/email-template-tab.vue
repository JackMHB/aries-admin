<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'EmailTemplateSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  emailTemplateRegister: '',
  emailTemplateResetPwd: '',
  emailTemplateCaptcha: ''
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      form.emailTemplateRegister = data.emailTemplateRegister || '';
      form.emailTemplateResetPwd = data.emailTemplateResetPwd || '';
      form.emailTemplateCaptcha = data.emailTemplateCaptcha || '';
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('email', {
      templateRegister: form.emailTemplateRegister || '',
      templateResetPwd: form.emailTemplateResetPwd || '',
      templateCaptcha: form.emailTemplateCaptcha || ''
    });
    if (!error) window.$message?.success('邮件模板已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AAlert
      class="mb-16px max-w-720px"
      type="info"
      show-icon
      message="模板变量"
      description="支持 ${siteName} ${username} ${code} ${expire} 等占位符，发送时由后端替换。"
    />
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="注册通知">
        <ATextarea v-model:value="form.emailTemplateRegister" class="w-520px!" :rows="4" />
      </AFormItem>
      <AFormItem label="重置密码">
        <ATextarea v-model:value="form.emailTemplateResetPwd" class="w-520px!" :rows="4" />
      </AFormItem>
      <AFormItem label="验证码">
        <ATextarea v-model:value="form.emailTemplateCaptcha" class="w-520px!" :rows="4" />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
