<script setup lang="ts">
// 特性列表
const features = [
  { title: '现代化技术栈', desc: '基于 Vue 3 + Spring Boot 3.5 构建', icon: 'mdi:rocket-launch' },
  { title: '完整权限系统', desc: 'RBAC 权限控制，安全可靠', icon: 'mdi:shield-check' },
  { title: '响应式设计', desc: '完美适配各种设备屏幕', icon: 'mdi:responsive' },
  { title: '开箱即用', desc: '丰富的功能模块，快速开发', icon: 'mdi:package-variant' }
];
</script>

<template>
  <ACard :bordered="false" class="card-wrapper overflow-hidden">
    <div class="relative">
      <!-- 背景装饰 -->
      <div class="absolute inset-0 bg-gradient-to-br from-purple-500/5 via-blue-500/5 to-cyan-500/5"></div>
      <div class="absolute top-0 right-0 w-64 h-64 bg-gradient-to-bl from-purple-400/10 to-transparent rounded-full blur-3xl"></div>
      <div class="absolute bottom-0 left-0 w-48 h-48 bg-gradient-to-tr from-blue-400/10 to-transparent rounded-full blur-2xl"></div>

      <div class="relative z-10 p-24px">
        <!-- 标题区域（简介单行） -->
        <div class="text-center mb-24px">
          <h2 class="text-24px font-bold text-gray-800 dark:text-gray-100">
            AriesAdmin 管理系统
          </h2>
          <p class="text-14px text-gray-600 dark:text-gray-400 mt-8px">
            基于现代化技术栈构建的企业级后台管理系统，助力您的项目快速开发
          </p>
        </div>

        <!-- 特性展示 -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-20px">
          <div
            v-for="feature in features"
            :key="feature.title"
            class="group text-center p-20px rounded-16px border border-gray-100 dark:border-gray-700 hover:border-blue-200 dark:hover:border-blue-600 transition-all duration-300 hover:shadow-lg hover:-translate-y-1"
          >
            <div class="w-48px h-48px rounded-12px bg-blue-50 dark:bg-blue-900/30 flex-center mx-auto mb-12px group-hover:scale-110 transition-transform duration-300">
              <SvgIcon :icon="feature.icon" class="text-24px text-blue-500" />
            </div>
            <h4 class="text-14px font-semibold text-gray-800 dark:text-gray-200 mb-6px">
              {{ feature.title }}
            </h4>
            <p class="text-12px text-gray-600 dark:text-gray-400 leading-relaxed">
              {{ feature.desc }}
            </p>
          </div>
        </div>

        <!-- 版本信息 -->
        <div class="text-center mt-24px">
          <div class="inline-flex items-center gap-8px px-12px py-4px rounded-full bg-gray-100 dark:bg-gray-800 text-12px text-gray-600 dark:text-gray-400">
            <SvgIcon icon="mdi:tag" class="text-green-500" />
            <span>Version 1.0.0</span>
            <span class="mx-4px">•</span>
            <span>MIT License</span>
          </div>
        </div>
      </div>
    </div>
  </ACard>
</template>
