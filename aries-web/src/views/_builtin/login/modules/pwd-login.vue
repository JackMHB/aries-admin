<script setup lang="ts">
import { computed, onMounted, reactive, watch } from 'vue';
import { $t } from '@/locales';
import { loginModuleRecord } from '@/constants/app';
import { useRouterPush } from '@/hooks/common/router';
import { useAntdForm, useFormRules } from '@/hooks/common/form';
import { useAuthStore } from '@/store/modules/auth';
import { useImageCaptcha, useLoginConfig } from '@/hooks/business/login-config';
import { localStg } from '@/utils/storage';

defineOptions({
  name: 'PwdLogin'
});

const REMEMBER_USERNAME_KEY = 'remember-login-username';

const authStore = useAuthStore();
const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useAntdForm();
const { config, loadConfig } = useLoginConfig();
const { captchaUuid, captchaImg, captchaLoading, refreshCaptcha } = useImageCaptcha();

interface FormModel {
  username: string;
  password: string;
  captcha: string;
  rememberMe: boolean;
}

const model: FormModel = reactive({
  username: '',
  password: '',
  captcha: '',
  rememberMe: false
});

const rules = computed(() => {
  const { formRules, createRequiredRule } = useFormRules();
  const base: Record<string, App.Global.FormRule[]> = {
    username: formRules.userName,
    password: formRules.pwd
  };
  if (config.value.captchaEnabled) {
    base.captcha = [createRequiredRule('请输入验证码')];
  }
  return base;
});

async function initPage() {
  await loadConfig();
  const remembered = localStg.get(REMEMBER_USERNAME_KEY);
  if (remembered) {
    model.username = remembered;
    model.rememberMe = true;
  }
  if (config.value.captchaEnabled) {
    await refreshCaptcha();
  }
}

watch(
  () => config.value.captchaEnabled,
  async enabled => {
    if (enabled) {
      model.captcha = '';
      await refreshCaptcha();
    }
  }
);

async function handleSubmit() {
  await validate();
  const success = await authStore.login({
    username: model.username,
    password: model.password,
    captcha: config.value.captchaEnabled ? model.captcha : undefined,
    captchaUuid: config.value.captchaEnabled ? captchaUuid.value : undefined,
    rememberMe: config.value.rememberMeEnabled ? model.rememberMe : false
  });

  if (success) {
    if (model.rememberMe && config.value.rememberMeEnabled) {
      localStg.set(REMEMBER_USERNAME_KEY, model.username);
    } else {
      localStg.remove(REMEMBER_USERNAME_KEY);
    }
    return;
  }

  model.captcha = '';
  if (config.value.captchaEnabled) {
    await refreshCaptcha();
  }
}

onMounted(initPage);

defineExpose({
  registerEnabled: computed(() => config.value.registerEnabled)
});
</script>

<template>
  <AForm
    ref="formRef"
    class="login-form"
    autocomplete="off"
    :model="model"
    :rules="rules"
    @keyup.enter="handleSubmit"
  >
    <!-- 隐藏诱饵字段，吸收浏览器自动填充 -->
    <input type="text" tabindex="-1" autocomplete="username" class="autofill-trap" aria-hidden="true" />
    <input type="password" tabindex="-1" autocomplete="current-password" class="autofill-trap" aria-hidden="true" />
    <AFormItem name="username">
      <AInput
        v-model:value="model.username"
        size="large"
        name="aries-login-user"
        autocomplete="off"
        :placeholder="$t('page.login.common.userNamePlaceholder')"
      />
    </AFormItem>
    <AFormItem name="password">
      <AInputPassword
        v-model:value="model.password"
        size="large"
        name="aries-login-pass"
        autocomplete="new-password"
        :placeholder="$t('page.login.common.passwordPlaceholder')"
      />
    </AFormItem>
    <AFormItem v-if="config.captchaEnabled" name="captcha">
      <div class="flex gap-12px">
        <AInput
          v-model:value="model.captcha"
          size="large"
          class="flex-1"
          placeholder="请输入验证码"
          autocomplete="off"
        />
        <div
          class="h-40px w-120px flex-center cursor-pointer overflow-hidden border border-gray-200 rounded-6px bg-white"
          title="点击刷新验证码"
          @click="refreshCaptcha"
        >
          <ASpin v-if="captchaLoading" size="small" />
          <img v-else-if="captchaImg" :src="captchaImg" alt="captcha" class="h-full w-full object-cover" />
          <span v-else class="text-12px text-gray-400">加载中</span>
        </div>
      </div>
    </AFormItem>
    <ASpace direction="vertical" size="large" class="w-full">
      <div class="flex-y-center justify-between">
        <ACheckbox v-if="config.rememberMeEnabled" v-model:checked="model.rememberMe">
          {{ $t('page.login.pwdLogin.rememberMe') }}
        </ACheckbox>
        <span v-else />
        <AButton type="text" @click="toggleLoginModule('reset-pwd')">
          {{ $t('page.login.pwdLogin.forgetPassword') }}
        </AButton>
      </div>
      <AButton type="primary" block size="large" shape="round" :loading="authStore.loginLoading" @click="handleSubmit">
        {{ $t('common.confirm') }}
      </AButton>
      <div class="flex-y-center justify-between">
        <AButton class="h-34px flex-1" block @click="toggleLoginModule('code-login')">
          {{ $t(loginModuleRecord['code-login']) }}
        </AButton>
        <div class="w-12px" />
        <AButton v-if="config.registerEnabled" class="h-34px flex-1" block @click="toggleLoginModule('register')">
          {{ $t(loginModuleRecord.register) }}
        </AButton>
      </div>
    </ASpace>
  </AForm>
</template>

<style scoped>
.login-form {
  position: relative;
}

.autofill-trap {
  position: absolute;
  width: 0;
  height: 0;
  opacity: 0;
  pointer-events: none;
  overflow: hidden;
}
</style>
