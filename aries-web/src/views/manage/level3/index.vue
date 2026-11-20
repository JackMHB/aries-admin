<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import {
  Alert as AAlert,
  Button as AButton,
  Card as ACard,
  Form as AForm,
  FormItem as AFormItem,
  InputNumber as AInputNumber,
  Modal as AModal,
  Radio as ARadio,
  RadioGroup as ARadioGroup
} from 'ant-design-vue';
import { fetchGetLevel3Config, fetchSaveLevel3Config } from '@/service/api/level3-protect';

defineOptions({
  name: 'Level3Protect'
});

const form = reactive({
  loginFailMaxTimes: 5,
  loginFailLockMinutes: 30,
  activeTimeoutMinutes: -1,
  twoFactorEnabled: false,
  passwordMinLength: 6,
  regularChangePasswordMonths: 3,
  notAllowRepeatTimes: 3
});

const saving = ref(false);

const defaultValues = {
  loginFailMaxTimes: 5,
  loginFailLockMinutes: 30,
  activeTimeoutMinutes: -1,
  twoFactorEnabled: false,
  passwordMinLength: 6,
  regularChangePasswordMonths: 3,
  notAllowRepeatTimes: 3
};

const closedValues = {
  loginFailMaxTimes: 0,
  loginFailLockMinutes: 0,
  activeTimeoutMinutes: -1,
  twoFactorEnabled: false,
  passwordMinLength: 6,
  regularChangePasswordMonths: 0,
  notAllowRepeatTimes: 0
};

async function load() {
  const { data, error } = await fetchGetLevel3Config();
  if (!error && data) {
    Object.assign(form, {
      loginFailMaxTimes: data.loginFailMaxTimes ?? 5,
      loginFailLockMinutes: data.loginFailLockMinutes ?? 30,
      activeTimeoutMinutes: data.activeTimeoutMinutes ?? -1,
      twoFactorEnabled: Boolean(data.twoFactorEnabled),
      passwordMinLength: data.passwordMinLength ?? 6,
      regularChangePasswordMonths: data.regularChangePasswordMonths ?? 0,
      notAllowRepeatTimes: data.notAllowRepeatTimes ?? 3
    });
  }
}

async function save() {
  saving.value = true;
  const { error } = await fetchSaveLevel3Config({ ...form });
  saving.value = false;
  if (!error) {
    window.$message?.success('保存成功，相关策略已即时生效');
  }
}

function applyPreset(values: typeof defaultValues, label: string) {
  AModal.confirm({
    title: label,
    content: '将覆盖当前全部等保参数，确认继续？',
    okText: '确认',
    cancelText: '取消',
    onOk: () => {
      Object.assign(form, values);
      save();
    }
  });
}

onMounted(load);
</script>

<template>
  <div class="flex-col-stretch gap-16px">
    <AAlert
      type="info"
      show-icon
      message="三级等保安全配置"
      description="集中管理登录锁定、会话超时、密码策略等安全参数；保存后即时生效（无需重启）。复杂度组成由「密码最小长度 + 字符类型要求」共同决定，可在参数设置-密码组调整字符类型要求。"
    />

    <ACard :bordered="false" title="三级等保配置">
      <AForm :label-col="{ style: { width: '200px' } }">
        <AFormItem label="连续登录失败次数">
          <AInputNumber v-model:value="form.loginFailMaxTimes" :min="0" :max="10" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">次（0 表示不限制），超过后锁定账号</span>
        </AFormItem>
        <AFormItem label="失败锁定时长">
          <AInputNumber v-model:value="form.loginFailLockMinutes" :min="0" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">分钟</span>
        </AFormItem>
        <AFormItem label="会话无操作冻结">
          <AInputNumber v-model:value="form.activeTimeoutMinutes" :min="-1" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">分钟（-1 表示不限制），登录后无操作超时自动退出</span>
        </AFormItem>
        <AFormItem label="双因子登录">
          <ARadioGroup v-model:value="form.twoFactorEnabled">
            <ARadio :value="false">关闭</ARadio>
            <ARadio :value="true">开启</ARadio>
          </ARadioGroup>
          <p class="mb-0 mt-4px text-12px text-gray-400">预留项：需邮件/短信验证通道支持，当前版本开启后不生效</p>
        </AFormItem>
        <AFormItem label="密码最小长度">
          <AInputNumber v-model:value="form.passwordMinLength" :min="6" :max="20" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">位（字符类型要求见 参数设置-密码组）</span>
        </AFormItem>
        <AFormItem label="定期改密间隔">
          <AInputNumber v-model:value="form.regularChangePasswordMonths" :min="0" :max="12" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">月（0 表示不启用；超期登录时引导修改密码）</span>
        </AFormItem>
        <AFormItem label="近 N 次密码不可重复">
          <AInputNumber v-model:value="form.notAllowRepeatTimes" :min="0" :max="6" class="!w-200px" />
          <span class="ml-8px text-12px text-gray-400">次（0 表示不校验；改密时与最近 N 条历史哈希比对）</span>
        </AFormItem>
        <AFormItem>
          <div class="flex gap-12px">
            <AButton type="primary" :loading="saving" @click="save">保存配置</AButton>
            <AButton @click="applyPreset(defaultValues, '恢复三级等保默认配置')">恢复默认配置</AButton>
            <AButton danger @click="applyPreset(closedValues, '关闭全部等保策略')">关闭所有策略</AButton>
          </div>
        </AFormItem>
      </AForm>
    </ACard>
  </div>
</template>
