<script setup lang="ts">
import { computed } from 'vue';
import { useSiteStore } from '@/store/modules/site';
import { useThemeStore } from '@/store/modules/theme';

defineOptions({
  name: 'GlobalLogo'
});

interface Props {
  /** Whether to show the title */
  showTitle?: boolean;
}

withDefaults(defineProps<Props>(), {
  showTitle: true
});

const siteStore = useSiteStore();
const themeStore = useThemeStore();

/** logo / 标题颜色：跟随主题主色；深色侧边栏用白色 */
const logoColor = computed(() => {
  if (themeStore.sider.inverted && !themeStore.darkMode) {
    return '#ffffff';
  }
  return themeStore.themeColor || '#6366f1';
});
</script>

<template>
  <RouterLink to="/" class="w-full flex-center nowrap-hidden" :style="{ color: logoColor }">
    <img
      v-if="siteStore.siteLogo"
      :src="siteStore.siteLogo"
      alt="logo"
      class="h-40px w-40px object-contain"
    />
    <SystemLogo v-else class="text-32px" style="width: 40px; height: 40px" />
    <h2
      v-show="showTitle"
      class="pl-4px text-16px font-bold transition duration-300 ease-in-out title"
      :style="{ color: logoColor }"
    >
      {{ siteStore.siteName }}
    </h2>
  </RouterLink>
</template>

<style scoped>
.title {
  margin-right: 20px;
}
</style>
