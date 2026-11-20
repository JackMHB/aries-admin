<script setup lang="ts">
import { nextTick, onMounted, reactive, ref, watch } from 'vue';
import { fetchGetApiLogStats } from '@/service/api/log-manage';
import { useEcharts } from '@/hooks/common/echarts';

defineOptions({ name: 'ApiLogCharts' });

const props = withDefaults(
  defineProps<{
    refreshKey?: number;
  }>(),
  { refreshKey: 0 }
);

const hours = ref(24);
const loading = ref(false);
const summary = reactive({
  total: 0,
  successCount: 0,
  errorCount: 0,
  avgCostTime: 0
});

const latestStats = ref<Api.LogManage.ApiLogStats | null>(null);

const chartHooks = {
  onRender: () => {
    // 不展示永久 loading，数据就绪后再渲染
  },
  onUpdated: () => {
    // no-op
  }
};

const { domRef: trendRef, updateOptions: updateTrend } = useEcharts(
  () => ({
    tooltip: { trigger: 'axis' },
    legend: { data: ['请求量', '异常量', '平均耗时'] },
    grid: { left: 40, right: 48, top: 40, bottom: 28, containLabel: true },
    xAxis: {
      type: 'category' as const,
      boundaryGap: false,
      data: [] as string[],
      axisLabel: { hideOverlap: true }
    },
    yAxis: [
      { type: 'value' as const, name: '次数', minInterval: 1 },
      { type: 'value' as const, name: 'ms', minInterval: 1, splitLine: { show: false } }
    ],
    series: [
      {
        name: '请求量',
        type: 'line' as const,
        smooth: true,
        showSymbol: false,
        color: '#5B8FF9',
        areaStyle: { opacity: 0.12 },
        data: [] as number[]
      },
      {
        name: '异常量',
        type: 'line' as const,
        smooth: true,
        showSymbol: false,
        color: '#F4664A',
        data: [] as number[]
      },
      {
        name: '平均耗时',
        type: 'line' as const,
        smooth: true,
        showSymbol: false,
        yAxisIndex: 1,
        color: '#5AD8A6',
        data: [] as number[]
      }
    ]
  }),
  chartHooks
);

const { domRef: methodRef, updateOptions: updateMethod } = useEcharts(
  () => ({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, left: 'center' },
    series: [
      {
        name: '请求方式',
        type: 'pie' as const,
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b}\n{d}%' },
        data: [] as { name: string; value: number }[]
      }
    ]
  }),
  chartHooks
);

const { domRef: statusRef, updateOptions: updateStatus } = useEcharts(
  () => ({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, left: 'center' },
    color: ['#52c41a', '#ff4d4f', '#faad14'],
    series: [
      {
        name: '请求状态',
        type: 'pie' as const,
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b}\n{d}%' },
        data: [] as { name: string; value: number }[]
      }
    ]
  }),
  chartHooks
);

const { domRef: topUrlRef, updateOptions: updateTopUrl } = useEcharts(
  () => ({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 12, right: 24, top: 16, bottom: 8, containLabel: true },
    xAxis: { type: 'value' as const, minInterval: 1 },
    yAxis: {
      type: 'category' as const,
      data: [] as string[],
      axisLabel: { width: 160, overflow: 'truncate' as const }
    },
    series: [
      {
        name: '请求次数',
        type: 'bar' as const,
        barMaxWidth: 18,
        itemStyle: {
          borderRadius: [0, 4, 4, 0],
          color: {
            type: 'linear' as const,
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#69c0ff' },
              { offset: 1, color: '#5B8FF9' }
            ]
          }
        },
        data: [] as number[]
      }
    ]
  }),
  chartHooks
);

function shortTime(label: string) {
  const m = label.match(/(\d{2})-(\d{2})\s+(\d{2}:\d{2})/);
  if (m) return `${m[2]}日 ${m[3]}`;
  return label;
}

function shortUrl(url: string) {
  if (!url) return '-';
  return url.length > 36 ? `${url.slice(0, 36)}…` : url;
}

async function applyCharts(data: Api.LogManage.ApiLogStats) {
  const trend = data.trend || [];
  const methodStats = data.methodStats || [];
  const statusStats = data.statusStats || [];
  const topUrls = [...(data.topUrls || [])].reverse();

  // 图表可能尚未完成初始化，短时重试
  for (let i = 0; i < 12; i += 1) {
    await nextTick();
    await updateTrend(opts => {
      const xAxis = opts.xAxis as { data: string[] };
      xAxis.data = trend.map(item => shortTime(item.time));
      opts.series![0].data = trend.map(item => item.total || 0);
      opts.series![1].data = trend.map(item => item.error || 0);
      opts.series![2].data = trend.map(item => Number(item.avgCost || 0));
      return opts;
    });
    await updateMethod(opts => {
      opts.series![0].data = methodStats.map(item => ({ name: item.name, value: item.value }));
      return opts;
    });
    await updateStatus(opts => {
      opts.series![0].data = statusStats.map(item => ({ name: item.name, value: item.value }));
      return opts;
    });
    await updateTopUrl(opts => {
      const yAxis = opts.yAxis as { data: string[] };
      yAxis.data = topUrls.map(item => shortUrl(item.name));
      opts.series![0].data = topUrls.map(item => item.value);
      return opts;
    });
    await new Promise(resolve => {
      setTimeout(resolve, 40);
    });
  }
}

async function loadStats() {
  loading.value = true;
  try {
    const { data, error } = await fetchGetApiLogStats(hours.value);
    if (error || !data) {
      latestStats.value = {
        total: 0,
        successCount: 0,
        errorCount: 0,
        avgCostTime: 0,
        methodStats: [],
        statusStats: [],
        trend: [],
        topUrls: []
      };
    } else {
      latestStats.value = data;
    }

    const stats = latestStats.value!;
    summary.total = stats.total || 0;
    summary.successCount = stats.successCount || 0;
    summary.errorCount = stats.errorCount || 0;
    summary.avgCostTime = Number(stats.avgCostTime || 0);

    // 先结束卡片 loading，再等 DOM 有尺寸后渲染图表
    loading.value = false;
    await nextTick();
    await applyCharts(stats);
  } catch {
    loading.value = false;
  }
}

watch(
  () => props.refreshKey,
  () => {
    if (props.refreshKey > 0) loadStats();
  }
);

watch(hours, () => loadStats());

onMounted(loadStats);

defineExpose({ reload: loadStats });
</script>

<template>
  <ACard :bordered="false" class="card-wrapper" title="接口访问概览">
    <template #extra>
      <div class="flex items-center gap-12px">
        <ASpin v-if="loading" size="small" />
        <ARadioGroup v-model:value="hours" size="small" button-style="solid">
          <ARadioButton :value="24">近24小时</ARadioButton>
          <ARadioButton :value="72">近3天</ARadioButton>
          <ARadioButton :value="168">近7天</ARadioButton>
        </ARadioGroup>
      </div>
    </template>

    <div class="mb-16px grid grid-cols-2 gap-12px lg:grid-cols-4">
      <div class="stat-item">
        <div class="stat-label">总请求</div>
        <div class="stat-value text-#1677ff">{{ summary.total }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">成功</div>
        <div class="stat-value text-#52c41a">{{ summary.successCount }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">异常</div>
        <div class="stat-value text-#ff4d4f">{{ summary.errorCount }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">平均耗时</div>
        <div class="stat-value text-#fa8c16">
          {{ summary.avgCostTime }}<span class="text-12px font-normal"> ms</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-16px xl:grid-cols-3">
      <div class="xl:col-span-2">
        <div class="mb-8px text-13px text-gray-500">请求趋势</div>
        <div ref="trendRef" class="h-280px w-full"></div>
      </div>
      <div>
        <div class="mb-8px text-13px text-gray-500">请求状态</div>
        <div ref="statusRef" class="h-280px w-full"></div>
      </div>
      <div>
        <div class="mb-8px text-13px text-gray-500">请求方式</div>
        <div ref="methodRef" class="h-260px w-full"></div>
      </div>
      <div class="xl:col-span-2">
        <div class="mb-8px text-13px text-gray-500">热门接口 Top8</div>
        <div ref="topUrlRef" class="h-260px w-full"></div>
      </div>
    </div>
  </ACard>
</template>

<style scoped>
.stat-item {
  border-radius: 8px;
  background: linear-gradient(180deg, rgba(22, 119, 255, 0.04), transparent);
  border: 1px solid rgba(5, 5, 5, 0.06);
  padding: 12px 14px;
}

.stat-label {
  font-size: 12px;
  color: rgba(0, 0, 0, 0.45);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  line-height: 1.2;
}
</style>
