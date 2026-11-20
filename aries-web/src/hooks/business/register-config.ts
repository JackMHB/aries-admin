import { ref } from 'vue';
import { fetchRegisterConfig } from '@/service/api/auth';
import { fetchGetPublicSysSetting } from '@/service/api/system-setting';
import { fetchCaptcha } from '@/service/api/auth';

export interface RegisterPageConfig {
  registerEnabled: boolean;
  needCaptcha: boolean;
  needEmail: boolean;
  agreement: string;
}

const defaultConfig: RegisterPageConfig = {
  registerEnabled: false,
  needCaptcha: true,
  needEmail: false,
  agreement: ''
};

export function useRegisterConfig() {
  const config = ref<RegisterPageConfig>({ ...defaultConfig });
  const loading = ref(false);

  async function loadConfig() {
    loading.value = true;
    try {
      const { data: registerData } = await fetchRegisterConfig();
      if (registerData) {
        config.value = {
          registerEnabled: !!registerData.registerEnabled,
          needCaptcha: registerData.needCaptcha !== false,
          needEmail: !!registerData.needEmail,
          agreement: registerData.agreement || ''
        };
        return;
      }
      const { data: publicData } = await fetchGetPublicSysSetting();
      if (publicData) {
        config.value = {
          registerEnabled: !!publicData.registerEnabled,
          needCaptcha: publicData.registerNeedCaptcha !== false,
          needEmail: !!publicData.registerNeedEmail,
          agreement: (publicData.registerAgreement as string) || ''
        };
      }
    } finally {
      loading.value = false;
    }
  }

  return { config, loading, loadConfig };
}

export function useRegisterCaptcha() {
  const captchaUuid = ref('');
  const captchaImg = ref('');
  const captchaLoading = ref(false);

  async function refreshCaptcha() {
    captchaLoading.value = true;
    try {
      const { data, error } = await fetchCaptcha();
      if (!error && data) {
        captchaUuid.value = data.uuid;
        captchaImg.value = data.img;
      }
    } finally {
      captchaLoading.value = false;
    }
  }

  return { captchaUuid, captchaImg, captchaLoading, refreshCaptcha };
}
