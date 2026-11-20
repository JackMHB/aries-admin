<script setup lang="tsx">
import { ref, watch } from 'vue';
import { Button, Modal, Popconfirm, Tag } from 'ant-design-vue';
import { useTable } from '@/hooks/common/table';
import { fetchCleanJobLog, fetchDeleteJobLog, fetchGetJobLogList } from '@/service/api/system-job';
import { $t } from '@/locales';

defineOptions({
  name: 'JobLogDrawer'
});

interface Props {
  jobName?: string;
  jobGroup?: string;
}

const props = defineProps<Props>();

const visible = defineModel<boolean>('visible', {
  default: false
});

const { columns, data, getData, loading, mobilePagination, updatePagination, searchParams } = useTable({
  apiFn: fetchGetJobLogList,
  immediate: false,
  apiParams: {
    current: 1,
    size: 10,
    jobName: '',
    jobGroup: '',
    status: ''
  },
  columns: () => [
    {
      key: 'index',
      title: $t('common.index'),
      align: 'center',
      customRender: ({ index }) => index + 1
    },
    {
      key: 'jobName',
      dataIndex: 'jobName',
      title: '任务名称',
      align: 'center',
      ellipsis: true
    },
    {
      key: 'jobGroup',
      dataIndex: 'jobGroup',
      title: '任务组名',
      align: 'center'
    },
    {
      key: 'invokeTarget',
      dataIndex: 'invokeTarget',
      title: '调用目标',
      align: 'center',
      ellipsis: true
    },
    {
      key: 'jobMessage',
      dataIndex: 'jobMessage',
      title: '日志信息',
      align: 'center',
      ellipsis: true
    },
    {
      key: 'status',
      dataIndex: 'status',
      title: '状态',
      align: 'center',
      customRender: ({ record }) => (
        <Tag color={record.status === '0' ? 'success' : 'error'}>{record.status === '0' ? '成功' : '失败'}</Tag>
      )
    },
    {
      key: 'createTime',
      dataIndex: 'createTime',
      title: '执行时间',
      align: 'center'
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      customRender: ({ record }) => (
        <div class="flex-center gap-8px">
          <Button type="link" size="small" onClick={() => showDetail(record)}>
            详情
          </Button>
          <Popconfirm title="确认删除？" onConfirm={() => handleDelete(record.id)}>
            <Button danger type="link" size="small">
              删除
            </Button>
          </Popconfirm>
        </div>
      )
    }
  ]
});

const detailVisible = ref(false);
const detailData = ref<Api.SystemManage.JobLog | null>(null);

function showDetail(record: Api.SystemManage.JobLog) {
  detailData.value = record;
  detailVisible.value = true;
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteJobLog(id);
  if (!error) {
    window.$message?.success('删除成功');
    getData();
  }
}

async function handleClean() {
  Modal.confirm({
    title: '清空日志',
    content: '确定清空全部调度日志吗？',
    async onOk() {
      const { error } = await fetchCleanJobLog();
      if (!error) {
        window.$message?.success('清空成功');
        getData();
      }
    }
  });
}

function handleTableChange(pagination: any) {
  if (pagination) {
    updatePagination({
      current: pagination.current || 1,
      pageSize: pagination.pageSize || 10
    });
    searchParams.current = pagination.current || 1;
    searchParams.size = pagination.pageSize || 10;
    getData();
  }
}

watch(visible, val => {
  if (val) {
    searchParams.jobName = props.jobName || '';
    searchParams.jobGroup = props.jobGroup || '';
    searchParams.current = 1;
    getData();
  }
});
</script>

<template>
  <ADrawer v-model:open="visible" title="调度日志" width="900" :destroy-on-close="true">
    <div class="mb-12px flex justify-end">
      <AButton danger ghost @click="handleClean">清空日志</AButton>
    </div>
    <ATable
      :columns="columns"
      :data-source="data"
      size="small"
      :loading="loading"
      row-key="id"
      :pagination="mobilePagination"
      :scroll="{ x: 'max-content' }"
      @change="handleTableChange"
    />

    <AModal v-model:open="detailVisible" title="日志详情" :footer="null" width="640">
      <div v-if="detailData" class="space-y-12px">
        <div><span class="text-gray-500">任务名称：</span>{{ detailData.jobName }}</div>
        <div><span class="text-gray-500">任务组名：</span>{{ detailData.jobGroup }}</div>
        <div><span class="text-gray-500">调用目标：</span>{{ detailData.invokeTarget }}</div>
        <div><span class="text-gray-500">日志信息：</span>{{ detailData.jobMessage }}</div>
        <div>
          <span class="text-gray-500">执行状态：</span>
          {{ detailData.status === '0' ? '成功' : '失败' }}
        </div>
        <div><span class="text-gray-500">执行时间：</span>{{ detailData.createTime }}</div>
        <div v-if="detailData.exceptionInfo">
          <div class="mb-4px text-gray-500">异常信息：</div>
          <pre class="max-h-240px overflow-auto rounded bg-gray-50 p-8px text-12px">{{ detailData.exceptionInfo }}</pre>
        </div>
      </div>
    </AModal>
  </ADrawer>
</template>
