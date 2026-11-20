<script setup lang="tsx">
import { ref } from 'vue';
import { Card as ACard, Table as ATable, Tag as ATag, Button as AButton } from 'ant-design-vue';
import { useTable } from '@/hooks/common/table';
import { fetchGetHeartbeatList } from '@/service/api/infra-manage';

defineOptions({
  name: 'HeartbeatMonitor'
});

const { columns, data, loading, mobilePagination, getData } = useTable({
  apiFn: fetchGetHeartbeatList,
  apiParams: { current: 1, size: 10 },
  columns: () => [
    { key: 'index', title: '序号', align: 'center', width: 64, customRender: ({ index }) => index + 1 },
    { key: 'projectPath', dataIndex: 'projectPath', title: '应用名称', align: 'center' },
    { key: 'serverIp', dataIndex: 'serverIp', title: '服务器IP', align: 'center' },
    { key: 'processNo', dataIndex: 'processNo', title: '进程号', align: 'center' },
    {
      key: 'processStartTime',
      dataIndex: 'processStartTime',
      title: '进程启动时间',
      align: 'center',
      width: 170
    },
    { key: 'heartBeatTime', dataIndex: 'heartBeatTime', title: '心跳时间', align: 'center', width: 170 },
    {
      key: 'status',
      title: '状态',
      align: 'center',
      width: 90,
      customRender: ({ record }) => {
        const diff = Date.now() - new Date(record.heartBeatTime.replace(/-/g, '/')).getTime();
        return diff < 90_000 ? (
          <ATag color="success">存活</ATag>
        ) : (
          <ATag color="error">超时</ATag>
        );
      }
    }
  ]
});

const latest = ref<Api.InfraManage.HeartbeatRecord | null>(null);

function refresh() {
  getData().then(() => {
    latest.value = (data.value?.[0] as Api.InfraManage.HeartbeatRecord) || null;
  });
}

refresh();
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px">
    <ACard :bordered="false" v-if="latest">
      <div class="flex flex-wrap items-center gap-x-48px gap-y-12px">
        <div class="flex items-center gap-10px">
          <span
            class="inline-block size-10px rounded-full bg-success shadow-[0_0_0_3px_rgba(34,192,141,0.18)]"
          ></span>
          <span class="text-base font-medium">服务存活</span>
        </div>
        <div class="text-13px text-gray-500">
          应用：<span class="font-medium text-gray-800">{{ latest.projectPath }}</span>
        </div>
        <div class="text-13px text-gray-500">
          服务器：<span class="font-medium text-gray-800">{{ latest.serverIp }}</span>
        </div>
        <div class="text-13px text-gray-500">
          最近心跳：<span class="font-medium text-gray-800">{{ latest.heartBeatTime }}</span>
        </div>
        <div class="text-13px text-gray-500">
          已运行：
          <span class="font-medium text-gray-800">
            {{
              Math.max(
                0,
                Math.floor(
                  (Date.now() - new Date(latest.processStartTime.replace(/-/g, '/')).getTime()) / 86_400_000
                )
              )
            }}
            天
          </span>
        </div>
        <AButton type="primary" ghost size="small" @click="refresh">刷新</AButton>
      </div>
    </ACard>

    <ACard :bordered="false" :body-style="{ padding: '0' }">
      <template #title>
        <span class="text-base font-medium">心跳记录</span>
      </template>
      <ATable
        :columns="columns"
        :data-source="data"
        :loading="loading"
        :pagination="mobilePagination"
        row-key="id"
      />
    </ACard>
  </div>
</template>
