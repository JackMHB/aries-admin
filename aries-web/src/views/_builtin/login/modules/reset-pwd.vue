<script setup lang="ts">
import { computed, reactive } from 'vue';
import { $t } from '@/locales';
import { useRouterPush } from '@/hooks/common/router';
import { useAntdForm, useFormRules } from '@/hooks/common/form';

defineOptions({
  name: 'ResetPwd'
});

const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useAntdForm();

interface FormModel {
  phone: string;
  code: string;
  password: string;
  confirmPassword: string;
}

const model: FormModel = reactive({
  phone: '',
  code: '',
  password: '',
  confirmPassword: ''
});

type RuleRecord = Partial<Record<keyof FormModel, App.Global.FormRule[]>>;

const rules = computed<RuleRecord>(() => {
  const { formRules, createConfirmPwdRule } = useFormRules();

  return {
    phone: formRules.phone,
    password: formRules.pwd,
    confirmPassword: createConfirmPwdRule(model.password)
  };
});

async function handleSubmit() {
  await validate();
  // request to reset password
  window.$message?.success($t('page.login.common.validateSuccess'));
}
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
    <input type="text" tabindex="-1" autocomplete="username" class="autofill-trap" aria-hidden="true" />
    <input type="password" tabindex="-1" autocomplete="current-password" class="autofill-trap" aria-hidden="true" />
    <AFormItem name="phone">
      <AInput
        v-model:value="model.phone"
        size="large"
        name="aries-reset-phone"
        autocomplete="off"
        :placeholder="$t('page.login.common.phonePlaceholder')"
      />
    </AFormItem>
    <AFormItem name="code">
      <AInput
        v-model:value="model.code"
        size="large"
        name="aries-reset-code"
        autocomplete="off"
        :placeholder="$t('page.login.common.codePlaceholder')"
      />
    </AFormItem>
    <AFormItem name="password">
      <AInputPassword
        v-model:value="model.password"
        size="large"
        name="aries-reset-pass"
        autocomplete="new-password"
        :placeholder="$t('page.login.common.passwordPlaceholder')"
      />
    </AFormItem>
    <AFormItem name="confirmPassword">
      <AInputPassword
        v-model:value="model.confirmPassword"
        size="large"
        name="aries-reset-pass2"
        autocomplete="new-password"
        :placeholder="$t('page.login.common.confirmPasswordPlaceholder')"
      />
    </AFormItem>
    <ASpace direction="vertical" size="large" class="w-full">
      <AButton type="primary" block size="large" shape="round" @click="handleSubmit">
        {{ $t('common.confirm') }}
      </AButton>
      <AButton block size="large" shape="round" @click="toggleLoginModule('pwd-login')">
        {{ $t('page.login.common.back') }}
      </AButton>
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
