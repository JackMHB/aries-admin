<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { initTableHScrollbar } from './utils/table-hscrollbar';
import { ConfigProvider } from 'ant-design-vue';
import type { WatermarkProps } from 'ant-design-vue';
import { useAppStore } from './store/modules/app';
import { useAuthStore } from './store/modules/auth';
import { useThemeStore } from './store/modules/theme';
import { antdLocales } from './locales/antd';
import { syncPublicSiteConfig } from './utils/sync-site-config';

defineOptions({
  name: 'App'
});

const appStore = useAppStore();
const authStore = useAuthStore();
const themeStore = useThemeStore();

const watermarkContentType = ref('custom');
const watermarkOpacity = ref(5);

const antdLocale = computed(() => {
  return antdLocales[appStore.locale];
});

const watermarkContent = computed(() => {
  if (watermarkContentType.value === 'username') {
    return authStore.userInfo.userName || authStore.userInfo.nickName || themeStore.watermark.text;
  }
  if (watermarkContentType.value === 'nickname') {
    return authStore.userInfo.nickName || authStore.userInfo.userName || themeStore.watermark.text;
  }
  return themeStore.watermark.text;
});

const watermarkProps = computed(() => {
  const alpha = Math.max(0.01, Math.min(0.5, (watermarkOpacity.value || 5) / 100));
  const props: WatermarkProps = {
    content: watermarkContent.value,
    width: 120,
    height: 120,
    font: {
      fontSize: 16,
      color: `rgba(0, 0, 0, ${alpha})`
    },
    offset: [12, 60],
    rotate: -15,
    zIndex: 9999
  };

  return props;
});

onMounted(async () => {
  // 表格常驻横向滚动条（Chromium Fluent overlay 下原生滚动条不可见）
  initTableHScrollbar();
  try {
    const data = await syncPublicSiteConfig();
    if (data && typeof data.watermarkContentType === 'string' && data.watermarkContentType) {
      watermarkContentType.value = data.watermarkContentType;
    }
    if (data && typeof data.watermarkOpacity === 'number') {
      watermarkOpacity.value = data.watermarkOpacity;
    }
  } catch {
    // ignore
  }
});
</script>

<template>
  <ConfigProvider :theme="themeStore.antdTheme" :locale="antdLocale">
    <AppProvider>
      <RouterView class="bg-layout" />
      <AWatermark
        v-if="themeStore.watermark.visible"
        v-bind="watermarkProps"
        class="pointer-events-none absolute-lt! size-full"
      />
    </AppProvider>
  </ConfigProvider>
</template>

<style>
/* 菜单选中：浅底 + 左侧指示条 + 主色文字（不用黑实心底） */
.ant-menu .ant-menu-item-selected,
.ant-menu .ant-menu-item-selected:hover,
.ant-menu-inline .ant-menu-item-selected,
.ant-menu-inline .ant-menu-item-selected:hover,
.ant-menu-vertical .ant-menu-item-selected,
.ant-menu-light .ant-menu-item-selected,
.ant-menu-dark .ant-menu-item-selected {
  background: rgba(0, 0, 0, 0.06) !important;
  background-color: rgba(0, 0, 0, 0.06) !important;
  background-image: none !important;
  box-shadow: inset 3px 0 0 0 var(--ant-color-primary) !important;
  font-weight: 400 !important;
}

.ant-menu-light .ant-menu-item-selected,
.ant-menu-light .ant-menu-item-selected .ant-menu-title-content,
.ant-menu-light .ant-menu-item-selected .ant-menu-item-icon,
.ant-menu-light .ant-menu-item-selected .anticon,
.ant-menu-inline .ant-menu-item-selected .ant-menu-title-content,
.ant-menu-inline .ant-menu-item-selected .ant-menu-item-icon,
.ant-menu-inline .ant-menu-item-selected .anticon {
  color: var(--ant-color-primary) !important;
  font-weight: 400 !important;
}

.ant-menu-dark .ant-menu-item-selected,
.ant-menu-dark .ant-menu-item-selected:hover {
  background: rgba(255, 255, 255, 0.1) !important;
  background-color: rgba(255, 255, 255, 0.1) !important;
  box-shadow: inset 3px 0 0 0 #fff !important;
}

.ant-menu-dark .ant-menu-item-selected,
.ant-menu-dark .ant-menu-item-selected .ant-menu-title-content,
.ant-menu-dark .ant-menu-item-selected .ant-menu-item-icon,
.ant-menu-dark .ant-menu-item-selected .anticon {
  color: #fff !important;
  font-weight: 400 !important;
}

/* Alert info：主色为黑时不要深色底 */
.ant-alert-info {
  background: #f5f5f5 !important;
  border: 1px solid #e8e8e8 !important;
}

.ant-alert-info .ant-alert-message,
.ant-alert-info .ant-alert-icon {
  color: rgba(0, 0, 0, 0.88) !important;
}

.ant-alert-info .ant-alert-description {
  color: rgba(0, 0, 0, 0.65) !important;
}
</style>
