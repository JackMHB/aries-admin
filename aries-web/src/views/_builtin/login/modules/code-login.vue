<script setup lang="ts">
import { computed, reactive } from 'vue';
import { $t } from '@/locales';
import { useRouterPush } from '@/hooks/common/router';
import { useAntdForm, useFormRules } from '@/hooks/common/form';
import { useCaptcha } from '@/hooks/business/captcha';

defineOptions({
  name: 'CodeLogin'
});

const { toggleLoginModule } = useRouterPush();
const { formRef, validate } = useAntdForm();
const { label, isCounting, loading, getCaptcha } = useCaptcha();

interface FormModel {
  phone: string;
  code: string;
}

const model: FormModel = reactive({
  phone: '',
  code: ''
});

const rules = computed<Record<keyof FormModel, App.Global.FormRule[]>>(() => {
  const { formRules } = useFormRules();

  return {
    phone: formRules.phone,
    code: formRules.code
  };
});

async function handleSubmit() {
  await validate();
  // request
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
        name="aries-code-phone"
        autocomplete="off"
        :placeholder="$t('page.login.common.phonePlaceholder')"
      />
    </AFormItem>
    <AFormItem name="code">
      <div class="w-full flex-y-center gap-16px">
        <AInput
          v-model:value="model.code"
          size="large"
          name="aries-code-sms"
          autocomplete="off"
          :placeholder="$t('page.login.common.codePlaceholder')"
        />
        <AButton size="large" :disabled="isCounting" :loading="loading" @click="getCaptcha(model.phone)">
          {{ label }}
        </AButton>
      </div>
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
