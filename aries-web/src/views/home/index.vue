<script setup lang="ts">
import { request } from '@/service/request';
import { computed, onMounted, ref } from 'vue';
import { $t } from '@/locales';
import { useAuthStore } from '@/store/modules/auth';
import HeaderBanner from './modules/header-banner.vue';
import HomeNoticeBar from './modules/notice-bar.vue';
import LineChart from './modules/line-chart.vue';
import CreativityBanner from './modules/creativity-banner.vue';
import PieChart from './modules/pie-chart.vue';

defineOptions({
  name: 'HomePage'
});

const authStore = useAuthStore();

// 系统信息（真实数据：来自 /monitor/info，禁止写死）
const systemInfo = ref({
  version: "-",
  buildTime: "-",
  javaVersion: "-",
  springBootVersion: "-",
  database: "-"
});

async function loadMonitorInfo() {
  try {
    const { data } = await request<{ [key: string]: any }>({ url: "/api/v1/system/monitor/info", method: "get" });
    if (data) {
      systemInfo.value.version = data.version || systemInfo.value.version;
      systemInfo.value.buildTime = data.startupTime || systemInfo.value.buildTime;
      systemInfo.value.javaVersion = data.javaVersion || systemInfo.value.javaVersion;
      systemInfo.value.springBootVersion = data.springBootVersion || systemInfo.value.springBootVersion;
      systemInfo.value.database = data.dbVersion || systemInfo.value.database;
      todayData.value.visitors = data.cpu?.cpuNum ?? "-";
      todayData.value.orders = data.thread?.liveThreads ?? "-";
      todayData.value.sales = data.memory?.totalFormatted ?? "-";
      todayData.value.conversion = data.cpu?.usagePercent ?? "-";
    }
  } catch {
    // 静默降级
  }
}
loadMonitorInfo();



// 实时系统指标（真实数据：来自 /monitor/info）
const todayData = ref({
  visitors: "-",
  orders: "-",
  sales: "-",
  conversion: "-"
});


// 获取当前时间问候语
const greeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 9) return '早上好';
  if (hour < 12) return '上午好';
  if (hour < 18) return '下午好';
  return '晚上好';
});

// 打开码云项目地址
const openGiteeProject = () => {
  window.open('https://gitee.com/Ariesfactory/aries-admin', '_blank');
};

onMounted(() => {
  // 这里可以加载实际的系统数据
});
</script>

<template>
  <div class="flex-col-stretch gap-20px overflow-auto p-10px">
    <!-- 系统公告条 -->
    <HomeNoticeBar />

    <!-- 欢迎横幅 -->
    <div class="relative overflow-hidden">
      <!-- 背景装饰 -->
      <div class="absolute inset-0 bg-gradient-to-br from-blue-500/10 via-purple-500/10 to-pink-500/10"></div>
      <div class="absolute top-0 right-0 w-96 h-96 bg-gradient-to-bl from-blue-400/20 to-transparent rounded-full blur-3xl"></div>
      <div class="absolute bottom-0 left-0 w-80 h-80 bg-gradient-to-tr from-purple-400/20 to-transparent rounded-full blur-3xl"></div>

      <ACard :bordered="false" class="card-wrapper relative z-10">
        <div class="flex-y-center justify-between">
          <div class="flex-y-center gap-16px">
            <div class="relative">
              <div class="size-80px overflow-hidden rounded-full ring-4 ring-blue-100 dark:ring-blue-900/30">
                <img src="@/assets/imgs/soybean.jpg" class="size-full object-cover" />
              </div>
              <div class="absolute -bottom-1 -right-1 size-6 bg-green-500 rounded-full border-2 border-white dark:border-gray-800"></div>
            </div>
            <div>
              <h1 class="text-24px font-bold text-gray-800 dark:text-gray-100 mb-2">
                {{ greeting }}，{{ authStore.userInfo.userName }}！
              </h1>
              <p class="text-gray-600 dark:text-gray-400 text-16px">
                欢迎回到 AriesAdmin 管理系统，今天也要加油哦 🎉
              </p>
            </div>
          </div>

          <!-- 今日概览 -->
          <div class="hidden lg:flex gap-32px">
            <div class="text-center">
              <div class="text-20px font-bold text-blue-600">{{ todayData.visitors }}</div>
              <div class="text-12px text-gray-500">CPU 核数</div>
            </div>
            <div class="text-center">
              <div class="text-20px font-bold text-green-600">{{ todayData.orders }}</div>
              <div class="text-12px text-gray-500">JVM 线程</div>
            </div>
            <div class="text-center">
              <div class="text-20px font-bold text-purple-600">¥{{ todayData.sales.toLocaleString() }}</div>
              <div class="text-12px text-gray-500">内存总量</div>
            </div>
            <div class="text-center">
              <div class="text-20px font-bold text-orange-600">{{ todayData.conversion }}%</div>
              <div class="text-12px text-gray-500">CPU 使用率</div>
            </div>
          </div>
        </div>
      </ACard>


    </div>

    <!-- 数据概览仪表板 -->
    <ACard :bordered="false" class="card-wrapper">
      <template #title>
        <div class="flex-y-center gap-8px">
          <SvgIcon icon="mdi:chart-box" class="text-blue-500" />
          <span>数据概览</span>
        </div>

      </template>
      <template #extra>
        <div class="flex-y-center gap-8px text-12px text-gray-500">
          <SvgIcon icon="mdi:clock-outline" />
          <span>实时更新</span>
        </div>
      </template>

      <div class="grid grid-cols-2 md:grid-cols-4 gap-20px">
        <!-- 在线用户 -->
        <div class="group relative p-20px rounded-16px bg-gradient-to-br from-blue-50 to-blue-100 dark:from-blue-900/30 dark:to-blue-800/30 border border-blue-200/50 dark:border-blue-600/30 transition-all duration-300 hover:shadow-lg hover:-translate-y-1">
          <div class="flex-y-center justify-between mb-12px">
            <div class="w-40px h-40px rounded-12px bg-blue-500/20 flex-center">
              <SvgIcon icon="mdi:account-group" class="text-20px text-blue-600" />
            </div>
            <div class="px-6px py-2px rounded-full bg-green-100 dark:bg-green-900/30 text-10px text-green-600 font-medium">
              +12%
            </div>
          </div>
          <div class="text-24px font-bold text-gray-800 dark:text-gray-200 mb-2">
            {{ todayData.visitors.toLocaleString() }}
          </div>
          <div class="text-12px text-gray-600 dark:text-gray-400">在线用户</div>
        </div>

        <!-- 今日订单 -->
        <div class="group relative p-20px rounded-16px bg-gradient-to-br from-green-50 to-green-100 dark:from-green-900/30 dark:to-green-800/30 border border-green-200/50 dark:border-green-600/30 transition-all duration-300 hover:shadow-lg hover:-translate-y-1">
          <div class="flex-y-center justify-between mb-12px">
            <div class="w-40px h-40px rounded-12px bg-green-500/20 flex-center">
              <SvgIcon icon="mdi:shopping" class="text-20px text-green-600" />
            </div>
            <div class="px-6px py-2px rounded-full bg-green-100 dark:bg-green-900/30 text-10px text-green-600 font-medium">
              +8%
            </div>
          </div>
          <div class="text-24px font-bold text-gray-800 dark:text-gray-200 mb-2">
            {{ todayData.orders }}
          </div>
          <div class="text-12px text-gray-600 dark:text-gray-400">今日订单</div>
        </div>

        <!-- 销售额 -->
        <div class="group relative p-20px rounded-16px bg-gradient-to-br from-purple-50 to-purple-100 dark:from-purple-900/30 dark:to-purple-800/30 border border-purple-200/50 dark:border-purple-600/30 transition-all duration-300 hover:shadow-lg hover:-translate-y-1">
          <div class="flex-y-center justify-between mb-12px">
            <div class="w-40px h-40px rounded-12px bg-purple-500/20 flex-center">
              <SvgIcon icon="mdi:currency-usd" class="text-20px text-purple-600" />
            </div>
            <div class="px-6px py-2px rounded-full bg-red-100 dark:bg-red-900/30 text-10px text-red-600 font-medium">
              -2%
            </div>
          </div>
          <div class="text-24px font-bold text-gray-800 dark:text-gray-200 mb-2">
            ¥{{ todayData.sales.toLocaleString() }}
          </div>
          <div class="text-12px text-gray-600 dark:text-gray-400">内存总量</div>
        </div>

        <!-- CPU 使用率 -->
        <div class="group relative p-20px rounded-16px bg-gradient-to-br from-orange-50 to-orange-100 dark:from-orange-900/30 dark:to-orange-800/30 border border-orange-200/50 dark:border-orange-600/30 transition-all duration-300 hover:shadow-lg hover:-translate-y-1">
          <div class="flex-y-center justify-between mb-12px">
            <div class="w-40px h-40px rounded-12px bg-orange-500/20 flex-center">
              <SvgIcon icon="mdi:trending-up" class="text-20px text-orange-600" />
            </div>
            <div class="px-6px py-2px rounded-full bg-green-100 dark:bg-green-900/30 text-10px text-green-600 font-medium">
              +5%
            </div>
          </div>
          <div class="text-24px font-bold text-gray-800 dark:text-gray-200 mb-2">
            {{ todayData.conversion }}%
          </div>
          <div class="text-12px text-gray-600 dark:text-gray-400">CPU 使用率</div>
        </div>
      </div>
    </ACard>



    <!-- 图表区域 -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-20px">
      <!-- 趋势图表 -->
      <div class="lg:col-span-2">
        <ACard :bordered="false" class="card-wrapper h-full">
          <template #title>
            <div class="flex-y-center gap-8px">
              <SvgIcon icon="mdi:chart-line" class="text-blue-500" />
              <span>数据趋势</span>
            </div>
          </template>
          <template #extra>
            <div class="flex-y-center gap-8px">
              <ASelect size="small" :value="'week'" style="width: 80px">
                <ASelectOption value="week">本周</ASelectOption>
                <ASelectOption value="month">本月</ASelectOption>
                <ASelectOption value="year">本年</ASelectOption>
              </ASelect>
            </div>
          </template>
          <div class="h-360px chart-container">
            <LineChart />
          </div>
        </ACard>
      </div>

      <!-- 数据分布 -->
      <div class="lg:col-span-1">
        <ACard :bordered="false" class="card-wrapper h-full">
          <template #title>
            <div class="flex-y-center gap-8px">
              <SvgIcon icon="mdi:chart-donut" class="text-purple-500" />
              <span>数据分布</span>
            </div>
          </template>
          <template #extra>
            <div class="text-12px text-gray-500">今日</div>
          </template>
          <div class="h-360px flex-center chart-container">
            <PieChart />
          </div>
        </ACard>
      </div>
    </div>

    <!-- 底部信息区域：系统信息 -->
    <div class="card-wrapper mt-20px p-16px">
      <ACard :bordered="false">
          <template #title>
            <div class="flex-y-center gap-8px">
              <SvgIcon icon="mdi:information" class="text-blue-500" />
              <span>系统信息</span>
            </div>
          </template>
          <template #extra>
            <div class="flex-y-center gap-4px text-12px text-gray-500">
              <div class="w-2 h-2 bg-green-500 rounded-full animate-pulse"></div>
              <span>运行中</span>
            </div>
          </template>

          <div class="space-y-16px">
            <div class="flex justify-between items-center py-12px px-16px rounded-8px bg-gray-50 dark:bg-gray-800/50 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <div class="flex-y-center gap-8px">
                <SvgIcon icon="mdi:tag" class="text-blue-500 text-14px" />
                <span class="text-gray-600 dark:text-gray-400">系统版本</span>
              </div>
              <span class="font-medium text-blue-600">v{{ systemInfo.version }}</span>
            </div>

            <div class="flex justify-between items-center py-12px px-16px rounded-8px bg-gray-50 dark:bg-gray-800/50 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <div class="flex-y-center gap-8px">
                <SvgIcon icon="mdi:calendar" class="text-green-500 text-14px" />
                <span class="text-gray-600 dark:text-gray-400">构建时间</span>
              </div>
              <span class="font-medium">{{ systemInfo.buildTime }}</span>
            </div>

            <div class="flex justify-between items-center py-12px px-16px rounded-8px bg-gray-50 dark:bg-gray-800/50 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <div class="flex-y-center gap-8px">
                <SvgIcon icon="mdi:language-java" class="text-orange-500 text-14px" />
                <span class="text-gray-600 dark:text-gray-400">Java版本</span>
              </div>
              <span class="font-medium">{{ systemInfo.javaVersion }}</span>
            </div>

            <div class="flex justify-between items-center py-12px px-16px rounded-8px bg-gray-50 dark:bg-gray-800/50 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <div class="flex-y-center gap-8px">
                <SvgIcon icon="mdi:leaf" class="text-green-600 text-14px" />
                <span class="text-gray-600 dark:text-gray-400">Spring Boot</span>
              </div>
              <span class="font-medium">{{ systemInfo.springBootVersion }}</span>
            </div>

            <div class="flex justify-between items-center py-12px px-16px rounded-8px bg-gray-50 dark:bg-gray-800/50 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
              <div class="flex-y-center gap-8px">
                <SvgIcon icon="mdi:database" class="text-blue-600 text-14px" />
                <span class="text-gray-600 dark:text-gray-400">数据库</span>
              </div>
              <span class="font-medium">{{ systemInfo.database }}</span>
            </div>
          </div>
        </ACard>

    <!-- 创意横幅（页面末尾，滚动可见） -->
    <CreativityBanner />

    <!-- 项目介绍（页面末尾，滚动可见） -->
    <ACard :bordered="false" class="card-wrapper">
      <template #title>
        <div class="flex-y-center gap-8px">
          <SvgIcon icon="mdi:information" class="text-purple-500" />
          <span>项目介绍</span>
        </div>
      </template>
      <div class="flex flex-col sm:flex-row items-start sm:items-center gap-16px">
        <div class="flex-y-center gap-16px flex-1">
          <div class="w-56px h-56px rounded-16px bg-gradient-to-r from-blue-500 to-purple-500 flex-y-center justify-center text-white text-20px font-bold">A</div>
          <div>
            <div class="text-16px font-semibold text-gray-800 dark:text-gray-200">aries-admin</div>
            <div class="text-13px text-gray-500 dark:text-gray-400 mt-4px">基于 Spring Boot 3.5 + MyBatis-Plus + Vue 3 + Ant Design Vue 的通用管理系统脚手架</div>
          </div>
        </div>
        <div class="flex items-center gap-8px flex-wrap">
          <span v-for="skill in ['Spring Boot 3.5', 'MyBatis-Plus', 'Sa-Token', 'Vue 3', 'Ant Design Vue', 'Vite', 'TypeScript']"
                :key="skill"
                class="px-10px py-4px rounded-full bg-gradient-to-r from-blue-50 to-purple-50 dark:from-blue-900/30 dark:to-purple-900/30 text-12px text-blue-600 dark:text-blue-300 font-medium border border-blue-200/50 dark:border-blue-600/50 hover:shadow-sm transition-all duration-200">
            {{ skill }}
          </span>
        </div>
      </div>
    </ACard>
      </div>
    </div>



</template>

<style scoped>
.card-wrapper {
  @apply shadow-sm hover:shadow-md transition-shadow duration-300;
}

/* 自定义滚动条样式 */
:deep(.ant-card-body) {
  scrollbar-width: thin;
  scrollbar-color: rgba(156, 163, 175, 0.3) transparent;
}

:deep(.ant-card-body)::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

:deep(.ant-card-body)::-webkit-scrollbar-track {
  background: transparent;
}

:deep(.ant-card-body)::-webkit-scrollbar-thumb {
  background-color: rgba(156, 163, 175, 0.3);
  border-radius: 3px;
  transition: background-color 0.3s ease;
}

:deep(.ant-card-body)::-webkit-scrollbar-thumb:hover {
  background-color: rgba(156, 163, 175, 0.5);
}

/* 页面滚动条样式 */
.flex-col-stretch {
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.flex-col-stretch::-webkit-scrollbar {
  display: none; /* Chrome, Safari, Opera */
}

/* 响应式调整 */
@media (max-width: 640px) {
  .grid-cols-2 {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .lg\\:col-span-2,
  .lg\\:col-span-1 {
    grid-column: span 1;
  }
}

/* 图表容器样式 */
.chart-container {
  @apply relative overflow-hidden;
}

.chart-container::before {
  content: '';
  @apply absolute inset-0 bg-gradient-to-br from-blue-50/30 to-purple-50/30 dark:from-blue-900/10 dark:to-purple-900/10 pointer-events-none;
}
</style>
