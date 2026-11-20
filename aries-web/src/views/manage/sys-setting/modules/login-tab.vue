<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'LoginSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  loginCaptchaEnabled: true,
  loginMaxRetry: 5,
  loginLockMinutes: 10,
  loginSingleDevice: false,
  loginRememberMe: true
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        loginCaptchaEnabled: data.loginCaptchaEnabled !== false,
        loginMaxRetry: data.loginMaxRetry ?? 5,
        loginLockMinutes: data.loginLockMinutes ?? 10,
        loginSingleDevice: !!data.loginSingleDevice,
        loginRememberMe: data.loginRememberMe !== false
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('login', {
      captchaEnabled: boolStr(form.loginCaptchaEnabled),
      captchaType: 'image',
      maxRetry: String(form.loginMaxRetry ?? 5),
      lockMinutes: String(form.loginLockMinutes ?? 10),
      singleDevice: boolStr(form.loginSingleDevice),
      rememberMe: boolStr(form.loginRememberMe)
    });
    if (!error) window.$message?.success('登录配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="登录验证码">
        <ASwitch v-model:checked="form.loginCaptchaEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">开启后登录页展示图形验证码</div>
      </AFormItem>
      <AFormItem label="验证码类型">
        <AInput class="w-220px!" value="图形验证码" disabled />
      </AFormItem>
      <AFormItem label="最大失败次数">
        <AInputNumber v-model:value="form.loginMaxRetry" class="w-180px!" :min="1" :max="20" />
        <span class="ml-8px text-12px text-gray-400">连续失败后锁定账号</span>
      </AFormItem>
      <AFormItem label="锁定时长(分钟)">
        <AInputNumber v-model:value="form.loginLockMinutes" class="w-180px!" :min="1" :max="1440" />
      </AFormItem>
      <AFormItem label="单设备登录">
        <ASwitch v-model:checked="form.loginSingleDevice" />
        <div class="mt-4px text-12px text-gray-400">开启后同一账号仅允许一处在线</div>
      </AFormItem>
      <AFormItem label="记住我">
        <ASwitch v-model:checked="form.loginRememberMe" />
        <div class="mt-4px text-12px text-gray-400">关闭后登录页不展示「记住我」</div>
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
