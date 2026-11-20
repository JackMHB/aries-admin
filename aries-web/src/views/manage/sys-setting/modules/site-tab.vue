<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import type { UploadChangeParam, UploadProps } from 'ant-design-vue';
import { boolStr, fetchGetSysSetting, fetchSaveSysSettingGroup } from '@/service/api/system-setting';
import { getAuthorization } from '@/service/request/shared';
import { useSiteStore } from '@/store/modules/site';
import { useThemeStore } from '@/store/modules/theme';

defineOptions({ name: 'SiteSettingTab' });

const themeStore = useThemeStore();
const siteStore = useSiteStore();
const loading = ref(false);
const saving = ref(false);
const form = reactive({
  siteName: 'Aries-Admin',
  siteDescription: '现代化企业级管理系统',
  siteLogo: '',
  copyright: '',
  siteIcp: '',
  watermarkEnabled: false,
  watermarkContentType: 'username',
  watermarkText: 'AriesAdmin',
  watermarkOpacity: 5
});

const uploadHeaders = { Authorization: getAuthorization() || '' };

const showCustomText = computed(() => form.watermarkContentType === 'custom');

async function loadData() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetSysSetting();
    if (!error && data) {
      form.siteName = data.siteName || '';
      form.siteDescription = data.siteDescription || '';
      form.siteLogo = data.siteLogo || '';
      form.copyright = data.copyright || '';
      form.siteIcp = data.siteIcp || '';
      form.watermarkEnabled = !!data.watermarkEnabled;
      form.watermarkContentType = data.watermarkContentType || 'username';
      form.watermarkText = data.watermarkText || 'AriesAdmin';
      form.watermarkOpacity = data.watermarkOpacity ?? 5;
    }
  } finally {
    loading.value = false;
  }
}

async function handleSave() {
  saving.value = true;
  try {
    const { error } = await fetchSaveSysSettingGroup('site', {
      name: form.siteName || '',
      description: form.siteDescription || '',
      logo: form.siteLogo || '',
      copyright: form.copyright || '',
      icp: form.siteIcp || '',
      watermarkEnabled: boolStr(form.watermarkEnabled),
      watermarkContentType: form.watermarkContentType || 'username',
      watermarkText: form.watermarkText || '',
      watermarkOpacity: String(form.watermarkOpacity ?? 5)
    });
    if (!error) {
      siteStore.applyPublicConfig({
        siteName: form.siteName,
        siteDescription: form.siteDescription,
        siteLogo: form.siteLogo,
        copyright: form.copyright,
        siteIcp: form.siteIcp
      });
      themeStore.watermark.visible = form.watermarkEnabled;
      if (form.watermarkContentType === 'custom') {
        themeStore.watermark.text = form.watermarkText || 'AriesAdmin';
      }
      window.$message?.success('系统配置已保存');
    }
  } finally {
    saving.value = false;
  }
}

const beforeUpload: UploadProps['beforeUpload'] = file => {
  if (!file.type.startsWith('image/')) {
    window.$message?.error('只能上传图片文件');
    return false;
  }
  if (file.size / 1024 / 1024 >= 2) {
    window.$message?.error('图片大小不能超过 2MB');
    return false;
  }
  return true;
};

function handleUploadChange(info: UploadChangeParam) {
  if (info.file.status === 'done') {
    const url = (info.file.response as any)?.data?.url;
    if (url) {
      form.siteLogo = url;
      window.$message?.success('Logo 上传成功');
    } else {
      window.$message?.error('上传失败：未返回文件地址');
    }
  } else if (info.file.status === 'error') {
    window.$message?.error('Logo 上传失败');
  }
}

onMounted(loadData);
</script>

<template>
  <ASpin :spinning="loading">
    <AForm class="max-w-720px" :label-col="{ style: { width: '120px' } }">
      <AFormItem label="站点名称">
        <AInput v-model:value="form.siteName" class="w-420px!" placeholder="请输入站点名称" allow-clear />
      </AFormItem>
      <AFormItem label="站点描述">
        <ATextarea
          v-model:value="form.siteDescription"
          class="w-420px!"
          :rows="3"
          placeholder="请输入站点描述"
        />
      </AFormItem>
      <AFormItem label="站点Logo">
        <div class="flex flex-col gap-8px">
          <AUpload
            name="file"
            list-type="picture-card"
            action="/proxy-default/api/v1/files/upload"
            :headers="uploadHeaders"
            :show-upload-list="false"
            :before-upload="beforeUpload"
            @change="handleUploadChange"
          >
            <img v-if="form.siteLogo" :src="form.siteLogo" alt="logo" class="h-80px w-80px object-contain" />
            <div v-else class="flex-col-center gap-4px text-12px text-gray-400">
              <span>点击上传Logo</span>
            </div>
          </AUpload>
          <AInput v-model:value="form.siteLogo" class="w-420px!" placeholder="或输入Logo地址" allow-clear />
        </div>
      </AFormItem>
      <AFormItem label="版权信息">
        <AInput v-model:value="form.copyright" class="w-420px!" placeholder="请输入版权信息" allow-clear />
      </AFormItem>
      <AFormItem label="ICP备案号">
        <AInput v-model:value="form.siteIcp" class="w-420px!" placeholder="请输入ICP备案号" allow-clear />
      </AFormItem>
      <AFormItem label="启用水印">
        <ASwitch v-model:checked="form.watermarkEnabled" checked-children="开" un-checked-children="关" />
        <div class="mt-4px text-12px text-gray-400">开启后页面将显示用户名水印</div>
      </AFormItem>
      <AFormItem label="水印内容">
        <ASelect
          v-model:value="form.watermarkContentType"
          class="w-220px!"
          :disabled="!form.watermarkEnabled"
          :options="[
            { label: '用户名', value: 'username' },
            { label: '昵称', value: 'nickname' },
            { label: '自定义', value: 'custom' }
          ]"
        />
      </AFormItem>
      <AFormItem v-if="showCustomText" label="自定义水印">
        <AInput
          v-model:value="form.watermarkText"
          class="w-420px!"
          :disabled="!form.watermarkEnabled"
          placeholder="请输入水印文字"
        />
      </AFormItem>
      <AFormItem label="水印透明度">
        <div class="flex items-center gap-12px w-420px">
          <ASlider v-model:value="form.watermarkOpacity" class="flex-1" :min="1" :max="40" :disabled="!form.watermarkEnabled" />
          <span class="w-40px text-gray-500">{{ form.watermarkOpacity }}%</span>
        </div>
      </AFormItem>
      <AFormItem :wrapper-col="{ style: { marginLeft: '120px' } }">
        <AButton type="primary" :loading="saving" @click="handleSave">保存</AButton>
      </AFormItem>
    </AForm>
  </ASpin>
</template>
