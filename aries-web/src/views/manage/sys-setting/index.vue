<script setup lang="ts">
import { ref } from 'vue';
import SiteTab from './modules/site-tab.vue';
import RegisterTab from './modules/register-tab.vue';
import LoginTab from './modules/login-tab.vue';
import PasswordTab from './modules/password-tab.vue';
import EmailTab from './modules/email-tab.vue';
import EmailTemplateTab from './modules/email-template-tab.vue';
import SmsTab from './modules/sms-tab.vue';
import PushTab from './modules/push-tab.vue';
import OauthTab from './modules/oauth-tab.vue';
import SecurityTab from './modules/security-tab.vue';

defineOptions({
  name: 'ManageSysSetting'
});

const activeKey = ref('site');
</script>

<template>
  <div class="h-full flex-col-stretch overflow-hidden">
    <ACard :bordered="false" class="sys-setting-card flex-1-hidden card-wrapper" title="系统配置">
      <ATabs v-model:active-key="activeKey" type="card" class="sys-setting-tabs">
        <ATabPane key="site" tab="系统配置">
          <SiteTab />
        </ATabPane>
        <ATabPane key="register" tab="注册配置">
          <RegisterTab />
        </ATabPane>
        <ATabPane key="login" tab="登录配置">
          <LoginTab />
        </ATabPane>
        <ATabPane key="password" tab="密码配置">
          <PasswordTab />
        </ATabPane>
        <ATabPane key="email" tab="邮件配置">
          <EmailTab />
        </ATabPane>
        <ATabPane key="emailTemplate" tab="邮件模板">
          <EmailTemplateTab />
        </ATabPane>
        <ATabPane key="sms" tab="短信配置">
          <SmsTab />
        </ATabPane>
        <ATabPane key="push" tab="推送配置">
          <PushTab />
        </ATabPane>
        <ATabPane key="oauth" tab="第三方配置">
          <OauthTab />
        </ATabPane>
        <ATabPane key="security" tab="安全配置">
          <SecurityTab />
        </ATabPane>
      </ATabs>
    </ACard>
  </div>
</template>

<style scoped>
.sys-setting-card {
  display: flex;
  flex-direction: column;
}

.sys-setting-card :deep(.ant-card-body) {
  flex: 1;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding-top: 12px;
}

.sys-setting-tabs {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.sys-setting-tabs :deep(.ant-tabs-nav) {
  margin-bottom: 12px;
  flex-shrink: 0;
}

.sys-setting-tabs :deep(.ant-tabs-content-holder) {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.sys-setting-tabs :deep(.ant-tabs-content),
.sys-setting-tabs :deep(.ant-tabs-tabpane) {
  height: 100%;
}
</style>
