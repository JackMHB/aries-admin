import { ref } from 'vue';
import { defineStore } from 'pinia';
import { SetupStoreId } from '@/enum';

const DEFAULT_SITE_NAME = import.meta.env.VITE_APP_TITLE || 'Aries Admin';

export const useSiteStore = defineStore(SetupStoreId.Site, () => {
  const siteName = ref(DEFAULT_SITE_NAME);
  const siteDescription = ref('现代化企业级管理系统');
  const siteLogo = ref('');
  const copyright = ref('');
  const siteIcp = ref('');

  function applyPublicConfig(data?: Record<string, unknown> | null) {
    if (!data) return;
    if (typeof data.siteName === 'string' && data.siteName) {
      siteName.value = data.siteName;
      document.title = data.siteName;
    }
    if (typeof data.siteDescription === 'string') {
      siteDescription.value = data.siteDescription;
    }
    if (typeof data.siteLogo === 'string') {
      siteLogo.value = data.siteLogo;
    }
    if (typeof data.copyright === 'string') {
      copyright.value = data.copyright;
    }
    if (typeof data.siteIcp === 'string') {
      siteIcp.value = data.siteIcp;
    }
  }

  return {
    siteName,
    siteDescription,
    siteLogo,
    copyright,
    siteIcp,
    applyPublicConfig
  };
});
