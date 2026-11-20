<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { $t } from '@/locales';
import { useRouterPush } from '@/hooks/common/router';
import { useAntdForm, useFormRules } from '@/hooks/common/form';
import { fetchRegister } from '@/service/api/auth';
import { useRegisterCaptcha, useRegisterConfig } from '@/hooks/business/register-config';

defineOptions({
  name: 'Register'
});

const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useAntdForm();
const { config, loadConfig } = useRegisterConfig();
const { captchaUuid, captchaImg, captchaLoading, refreshCaptcha } = useRegisterCaptcha();
const submitting = ref(false);

interface FormModel {
  username: string;
  email: string;
  password: string;
  confirmPassword: string;
  captcha: string;
  agreeAgreement: boolean;
}

const model: FormModel = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  captcha: '',
  agreeAgreement: false
});

const hasAgreement = computed(() => !!config.value.agreement?.trim());

const rules = computed(() => {
  const { formRules, createConfirmPwdRule, createRequiredRule } = useFormRules();
  const base: Record<string, App.Global.FormRule[]> = {
    username: formRules.userName,
    password: formRules.pwd,
    confirmPassword: createConfirmPwdRule(model.password)
  };
  if (config.value.needEmail) {
    base.email = formRules.email;
  }
  if (config.value.needCaptcha) {
    base.captcha = [createRequiredRule('请输入验证码')];
  }
  return base;
});

async function initPage() {
  await loadConfig();
  if (!config.value.registerEnabled) {
    window.$message?.warning('系统未开放注册');
    toggleLoginModule('pwd-login');
    return;
  }
  if (config.value.needCaptcha) {
    await refreshCaptcha();
  }
}

watch(
  () => config.value.needCaptcha,
  async enabled => {
    if (enabled) {
      model.captcha = '';
      await refreshCaptcha();
    }
  }
);

async function handleSubmit() {
  if (hasAgreement.value && !model.agreeAgreement) {
    window.$message?.warning('请先阅读并同意用户协议');
    return;
  }
  await validate();
  submitting.value = true;
  try {
    const { data, error } = await fetchRegister({
      username: model.username,
      password: model.password,
      confirmPassword: model.confirmPassword,
      email: config.value.needEmail ? model.email : undefined,
      captcha: config.value.needCaptcha ? model.captcha : undefined,
      captchaUuid: config.value.needCaptcha ? captchaUuid.value : undefined,
      agreeAgreement: hasAgreement.value ? model.agreeAgreement : undefined
    });
    if (!error && data) {
      window.$message?.success(data.message || '注册成功');
      toggleLoginModule('pwd-login');
    } else {
      model.captcha = '';
      if (config.value.needCaptcha) {
        await refreshCaptcha();
      }
    }
  } finally {
    submitting.value = false;
  }
}

onMounted(initPage);
</script>

<template>
  <AForm
    ref="formRef"
    autocomplete="off"
    class="register-form"
    :model="model"
    :rules="rules"
    @keyup.enter="handleSubmit"
  >
    <input type="text" tabindex="-1" autocomplete="username" class="autofill-trap" aria-hidden="true" />
    <input type="password" tabindex="-1" autocomplete="current-password" class="autofill-trap" aria-hidden="true" />

    <AFormItem name="username">
      <AInput
        v-model:value="model.username"
        size="large"
        name="aries-register-user"
        autocomplete="off"
        :placeholder="$t('page.login.common.userNamePlaceholder')"
      />
    </AFormItem>
    <AFormItem v-if="config.needEmail" name="email">
      <AInput
        v-model:value="model.email"
        size="large"
        autocomplete="off"
        placeholder="请输入邮箱"
      />
    </AFormItem>
    <AFormItem name="password">
      <AInputPassword
        v-model:value="model.password"
        size="large"
        name="aries-register-pass"
        autocomplete="new-password"
        :placeholder="$t('page.login.common.passwordPlaceholder')"
      />
    </AFormItem>
    <AFormItem name="confirmPassword">
      <AInputPassword
        v-model:value="model.confirmPassword"
        size="large"
        autocomplete="new-password"
        :placeholder="$t('page.login.common.confirmPasswordPlaceholder')"
      />
    </AFormItem>
    <AFormItem v-if="config.needCaptcha" name="captcha">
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
    <AFormItem v-if="hasAgreement">
      <ACheckbox v-model:checked="model.agreeAgreement">我已阅读并同意用户协议</ACheckbox>
      <div class="mt-8px max-h-120px overflow-auto rounded-6px bg-gray-50 p-10px text-12px text-gray-600 leading-5">
        {{ config.agreement }}
      </div>
    </AFormItem>
    <ASpace direction="vertical" size="large" class="w-full">
      <AButton type="primary" block size="large" shape="round" :loading="submitting" @click="handleSubmit">
        {{ $t('common.confirm') }}
      </AButton>
      <AButton block size="large" shape="round" @click="toggleLoginModule('pwd-login')">
        {{ $t('page.login.common.back') }}
      </AButton>
    </ASpace>
  </AForm>
</template>

<style scoped>
.register-form {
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
