<script setup lang="ts">
import OssConfig from '@/views/manage/oss-config/index.vue';

defineOptions({ name: 'FileSettingTab' });
</script>

<template>
  <div class="file-setting-tab">
    <AAlert
      class="mb-16px"
      type="info"
      show-icon
      message="文件存储配置"
      description="支持本地存储、MinIO、阿里云 OSS、腾讯云 COS。可同时维护多套配置，上传时按启用策略选择。"
    />
    <OssConfig />
  </div>
</template>

<style scoped>
.file-setting-tab :deep(.flex-col-stretch) {
  min-height: auto;
}
</style>
