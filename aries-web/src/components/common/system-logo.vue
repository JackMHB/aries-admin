<script lang="ts" setup>
defineOptions({ name: 'SystemLogo' });
</script>

<template>
  <!-- inline SVG + currentColor，随主题主色变化 -->
  <svg
    class="system-logo"
    viewBox="0 0 512 512"
    fill="none"
    xmlns="http://www.w3.org/2000/svg"
    aria-hidden="true"
  >
    <path
      d="M352.874 201.758L433 151.818V398.308L395.733 420.17V218.953L352.874 245.666V386.969L315.606 408.831V268.894L257.803 304.922L257.305 305.723L256.912 305.478L256.52 305.723L256.021 304.922L200.079 270.055V408.831L162.812 386.969V246.827L118.091 218.953V420.17L80.8242 398.308V151.818L162.812 202.918V71.1406L257.843 126.007L352.874 71.1406V201.758ZM257.844 169.039H257.843V169.04L257.842 169.039L200.079 135.688V226.145L256.912 261.567L315.606 224.985V135.688L257.844 169.039Z"
      fill="currentColor"
    />
  </svg>
</template>

<style scoped>
.system-logo {
  width: 1em;
  height: 1em;
  display: block;
}
</style>
