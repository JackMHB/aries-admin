<script setup lang="tsx">
import { Button as AButton, Card as ACard, Table as ATable, Tag as ATag, Popconfirm as APopconfirm } from 'ant-design-vue';
import { useTable } from '@/hooks/common/table';
import { fetchExecReload, fetchGetReloadList } from '@/service/api/infra-manage';

defineOptions({
  name: 'ReloadManage'
});

const { columns, data, loading, mobilePagination, getData } = useTable({
  apiFn: fetchGetReloadList,
  apiParams: { current: 1, size: 10 },
  columns: () => [
    { key: 'index', title: '序号', align: 'center', width: 64, customRender: ({ index }) => index + 1 },
    { key: 'itemName', dataIndex: 'itemName', title: '热更新项', align: 'center' },
    { key: 'tag', dataIndex: 'tag', title: '标识（tag）', align: 'center' },
    {
      key: 'registered',
      dataIndex: 'registered',
      title: '命令状态',
      align: 'center',
      width: 100,
      customRender: ({ record }) =>
        record.registered ? <ATag color="success">在线</ATag> : <ATag color="default">未注册</ATag>
    },
    { key: 'identification', dataIndex: 'identification', title: '触发标识', align: 'center', width: 160 },
    {
      key: 'lastResult',
      dataIndex: 'lastResult',
      title: '最近执行结果',
      align: 'center',
      ellipsis: true,
      customRender: ({ record }) => record.lastResult || '-'
    },
    {
      key: 'operate',
      title: '操作',
      align: 'center',
      width: 100,
      customRender: ({ record }) => (
        <APopconfirm title={`确认执行热更新项「${record.itemName}」？`} onConfirm={() => handleExec(record.tag)}>
          <AButton type="primary" ghost size="small">
            执行重载
          </AButton>
        </APopconfirm>
      )
    }
  ]
});

async function handleExec(tag: string) {
  const { error } = await fetchExecReload(tag);
  if (!error) {
    window.$message?.success('重载执行成功');
    getData();
  }
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px">
    <ACard :bordered="false" class="mt-16px mx-16px">
      <p class="text-13px text-gray-500 m-0">
        热更新项由后端组件启动时注册（内存命令 + 落库记录）。修改相关配置（如系统配置页的加密密钥/算法参数）后，
        在此点击「执行重载」即时生效，无需重启服务。
      </p>
    </ACard>
    <ACard :bordered="false" :body-style="{ padding: '0' }">
      <template #title>
        <span class="text-base font-medium">热更新项</span>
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
