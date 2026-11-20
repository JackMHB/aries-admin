<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { fetchGetSysSetting, fetchSaveSysSettingGroup, type SysSetting } from '@/service/api/system-setting';
import { initCryptoSession } from '@/utils/api-encrypt';
import { applyDisableDevtoolGuard, cacheDisableDevtoolConfig } from '@/utils/disable-devtool-guard';

defineOptions({ name: 'SecuritySettingTab' });

const loading = ref(false);
const saving = ref(false);
const form = reactive<SysSetting>({
  signEnabled: false,
  signSecret: '',
  signExpireSeconds: 300,
  encryptEnabled: false,
  sm4Key: '',
  disableDevtoolEnabled: false
});

function syncLocalSecurityCache() {
  // 签名/SM4 机制已移除（规范 10.4.2：RSA/AES-GCM，密钥只写不读）
  // 加密开关变化后重新协商密钥
  initCryptoSession();
  cacheDisableDevtoolConfig(!!form.disableDevtoolEnabled);
  applyDisableDevtoolGuard(!!form.disableDevtoolEnabled);
}

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      Object.assign(form, {
        signEnabled: !!data.signEnabled,
        signSecret: data.signSecret || '',
        signExpireSeconds: data.signExpireSeconds || 300,
        encryptEnabled: !!data.encryptEnabled,
        sm4Key: data.sm4Key || '',
        disableDevtoolEnabled: !!data.disableDevtoolEnabled
      });
      syncLocalSecurityCache();
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  if (form.signEnabled && !form.signSecret) {
    window.$message?.warning('开启签名校验时必须填写签名密钥');
    return;
  }
  if (form.encryptEnabled && !form.sm4Key) {
    window.$message?.warning('开启响应加密时必须填写 SM4 密钥');
    return;
  }
  syncLocalSecurityCache();
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('security', {
      signEnabled: form.signEnabled ? '1' : '0',
      signSecret: form.signSecret || '',
      signExpireSeconds: String(form.signExpireSeconds || 300),
      encryptEnabled: form.encryptEnabled ? '1' : '0',
      sm4Key: form.sm4Key || '',
      disableDevtoolEnabled: form.disableDevtoolEnabled ? '1' : '0'
    });
    if (!error) {
      window.$message?.success('安全配置已保存，签名/加密/反调试已生效');
    } else {
      await loadData();
    }
  } finally {
    saving.value = false;
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '140px' } }">
      <ADivider orientation="left">接口签名校验</ADivider>
      <AFormItem label="开启签名校验">
        <ASwitch v-model:checked="form.signEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">
          开启后所有业务接口强制校验签名（错误签名将 401）。管理端会自动附带
          X-Timestamp、X-Nonce、X-Sign；第三方需按 MD5(timestamp+nonce+secret+METHOD+uri+body) 计算。
          登录与系统配置接口除外。
        </div>
      </AFormItem>
      <AFormItem label="签名密钥">
        <AInput
          v-model:value="form.signSecret"
          class="w-360px!"
          type="password"
          placeholder="请输入签名密钥"
          :disabled="!form.signEnabled"
          allow-clear
        />
      </AFormItem>
      <AFormItem label="有效期(秒)">
        <AInputNumber
          v-model:value="form.signExpireSeconds"
          class="w-180px!"
          :min="30"
          :max="3600"
          :disabled="!form.signEnabled"
        />
      </AFormItem>

      <ADivider orientation="left">响应 SM4 加密</ADivider>
      <AFormItem label="开启响应加密">
        <ASwitch v-model:checked="form.encryptEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">
          开启后业务接口 data 以 SM4(ECB) 密文返回，响应头带 X-Encrypted: SM4，且 encrypted=true。
          管理端自动解密；登录与系统配置接口除外。
        </div>
      </AFormItem>
      <AFormItem label="SM4密钥">
        <AInput
          v-model:value="form.sm4Key"
          class="w-360px!"
          type="password"
          placeholder="16位明文或32位hex"
          :disabled="!form.encryptEnabled"
          allow-clear
        />
      </AFormItem>

      <ADivider orientation="left">前端反调试</ADivider>
      <AFormItem label="禁止调试">
        <ASwitch v-model:checked="form.disableDevtoolEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">
          开启后禁止打开 F12 开发者工具、禁用右键菜单等（基于 disable-devtool）。关闭后需刷新页面恢复调试。
        </div>
      </AFormItem>

      <AFormItem :wrapper-col="{ style: { marginLeft: '140px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
