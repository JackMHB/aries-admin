<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';

defineOptions({ name: 'RegisterSettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive({
  registerEnabled: false,
  registerNeedCaptcha: true,
  registerNeedEmail: false,
  registerDefaultRole: 'user',
  registerAgreement: ''
});

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        registerEnabled: !!data.registerEnabled,
        registerNeedCaptcha: data.registerNeedCaptcha !== false,
        registerNeedEmail: !!data.registerNeedEmail,
        registerDefaultRole: data.registerDefaultRole || 'user',
        registerAgreement: data.registerAgreement || ''
      });
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('register', {
      enabled: boolStr(form.registerEnabled),
      needCaptcha: boolStr(form.registerNeedCaptcha),
      needEmail: boolStr(form.registerNeedEmail),
      defaultRole: form.registerDefaultRole || 'user',
      agreement: form.registerAgreement || ''
    });
    if (!error) window.$message?.success('注册配置已保存');
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <AFormItem label="开放注册">
        <ASwitch v-model:checked="form.registerEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">关闭后前台注册入口不可用</div>
      </AFormItem>
      <AFormItem label="注册验证码">
        <ASwitch v-model:checked="form.registerNeedCaptcha" :disabled="!form.registerEnabled" />
        <div class="mt-4px text-12px text-gray-400">开启后注册页展示图形验证码</div>
      </AFormItem>
      <AFormItem label="邮箱验证">
        <ASwitch v-model:checked="form.registerNeedEmail" :disabled="!form.registerEnabled" />
        <div class="mt-4px text-12px text-gray-400">开启后需完成邮箱验证才能激活账号</div>
      </AFormItem>
      <AFormItem label="默认角色编码">
        <AInput
          v-model:value="form.registerDefaultRole"
          class="w-280px!"
          :disabled="!form.registerEnabled"
          placeholder="如 common、SYSTEM_ADMIN"
        />
        <div class="mt-4px text-12px text-gray-400">匹配 sys_role 的 role_code 或 role_key</div>
      </AFormItem>
      <AFormItem label="用户协议">
        <ATextarea
          v-model:value="form.registerAgreement"
          class="w-480px!"
          :rows="6"
          :disabled="!form.registerEnabled"
          placeholder="注册页展示的用户协议内容"
        />
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
