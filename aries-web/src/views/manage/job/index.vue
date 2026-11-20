<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue';
import { Button, Modal, Popconfirm, Switch } from 'ant-design-vue';
import { useTable, useTableOperate } from '@/hooks/common/table';
import {
  fetchChangeJobStatus,
  fetchDeleteJob,
  fetchDeleteJobs,
  fetchGetJobList,
  fetchRunJob
} from '@/service/api/system-job';
import { $t } from '@/locales';
import JobOperateDrawer from './modules/job-operate-drawer.vue';
import JobLogDrawer from './modules/job-log-drawer.vue';
import { getCronLabel } from './modules/cron-presets';

defineOptions({
  name: 'ManageJob'
});

const {
  columns,
  data,
  getData,
  loading,
  mobilePagination,
  updatePagination,
  searchParams
} = useTable({
  apiFn: fetchGetJobList,
  apiParams: {
    current: 1,
    size: 10,
    jobName: '',
    jobGroup: '',
    status: null
  },
  columns: () => [
    {
      key: 'selection',
      title: '',
      align: 'center',
      type: 'selection',
      width: 48,
      fixed: 'left'
    },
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
      key: 'cronExpression',
      dataIndex: 'cronExpression',
      title: 'Cron表达式',
      align: 'center',
      width: 220,
      customRender: ({ record }) => {
        const label = getCronLabel(record.cronExpression);
        return (
          <div class="flex-col-center gap-2px">
            <span>{record.cronExpression || '-'}</span>
            {label ? <span class="text-12px text-gray-400">{label}</span> : null}
          </div>
        );
      }
    },
    {
      key: 'status',
      dataIndex: 'status',
      title: '状态',
      align: 'center',
      customRender: ({ record }) => (
        <Switch
          checked={record.status === '0'}
          checked-children="正常"
          un-checked-children="暂停"
          onChange={(checked: boolean) => handleStatusChange(record, checked)}
        />
      )
    },
    {
      key: 'createTime',
      dataIndex: 'createTime',
      title: '创建时间',
      align: 'center',
      ellipsis: true
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      fixed: 'right',
      width: 280,
      customRender: ({ record }) => (
        <div class="flex-center flex-wrap gap-8px">
          <Button type="primary" ghost size="small" onClick={() => edit(record.id)}>
            修改
          </Button>
          <Button type="primary" ghost size="small" onClick={() => handleRun(record)}>
            执行一次
          </Button>
          <Button size="small" onClick={() => openLog(record)}>
            日志
          </Button>
          <Popconfirm title={$t('common.confirmDelete')} onConfirm={() => handleDelete(record.id)}>
            <Button danger size="small">
              删除
            </Button>
          </Popconfirm>
        </div>
      )
    }
  ]
});

const {
  drawerVisible,
  operateType,
  editingData,
  handleAdd,
  handleEdit,
  checkedRowKeys,
  onBatchDeleted,
  onDeleted,
  rowSelection
} = useTableOperate(data, getData);

const searchForm = reactive({
  jobName: '',
  jobGroup: '',
  status: null as string | null
});

const collapsed = ref(false);
const logVisible = ref(false);
const logFilter = reactive({
  jobName: '',
  jobGroup: ''
});

const groupOptions = [
  { label: '默认', value: 'DEFAULT' },
  { label: '系统', value: 'SYSTEM' }
];

const statusOptions = [
  { label: '正常', value: '0' },
  { label: '暂停', value: '1' }
];

function edit(id: number) {
  handleEdit(id);
}

async function handleStatusChange(record: Api.SystemManage.Job, checked: boolean) {
  const status = checked ? '0' : '1';
  const text = checked ? '启用' : '暂停';
  Modal.confirm({
    title: '确认操作',
    content: `确认要${text}任务「${record.jobName}」吗？`,
    async onOk() {
      const { error } = await fetchChangeJobStatus({ id: record.id!, status });
      if (!error) {
        window.$message?.success(`${text}成功`);
        getData();
      } else {
        getData();
      }
    },
    onCancel() {
      getData();
    }
  });
}

async function handleRun(record: Api.SystemManage.Job) {
  Modal.confirm({
    title: '确认执行',
    content: `确认要立即执行一次任务「${record.jobName}」吗？`,
    async onOk() {
      const { error } = await fetchRunJob({ id: record.id!, jobGroup: record.jobGroup });
      if (!error) {
        window.$message?.success('执行指令已下发');
      }
    }
  });
}

function openLog(record?: Api.SystemManage.Job) {
  logFilter.jobName = record?.jobName || '';
  logFilter.jobGroup = record?.jobGroup || '';
  logVisible.value = true;
}

async function handleBatchDelete() {
  if (checkedRowKeys.value.length === 0) {
    window.$message?.warning('请选择要删除的任务');
    return;
  }
  Modal.confirm({
    title: '批量删除',
    content: `确定删除选中的 ${checkedRowKeys.value.length} 个任务吗？`,
    async onOk() {
      const { error } = await fetchDeleteJobs(checkedRowKeys.value);
      if (!error) {
        window.$message?.success('批量删除成功');
        onBatchDeleted();
      }
    }
  });
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteJob(id);
  if (!error) {
    window.$message?.success('删除成功');
    onDeleted();
  }
}

function handleSearch() {
  Object.assign(searchParams, searchForm);
  searchParams.current = 1;
  getData();
}

function handleReset() {
  Object.assign(searchForm, { jobName: '', jobGroup: '', status: null });
  Object.assign(searchParams, {
    current: 1,
    size: 10,
    jobName: '',
    jobGroup: '',
    status: null
  });
  getData();
}

function toggleCollapsed() {
  collapsed.value = !collapsed.value;
}

function handleTableChange(paginationInfo: any) {
  if (paginationInfo) {
    const { current, pageSize } = paginationInfo;
    updatePagination({
      current: current || 1,
      pageSize: pageSize || mobilePagination.value.pageSize
    });
    searchParams.current = current || 1;
    searchParams.size = pageSize || mobilePagination.value.pageSize;
    getData();
  }
}

onMounted(() => {
  getData();
});
</script>

<template>
  <div class="flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <ACard
      :title="$t('common.search')"
      :bordered="false"
      class="card-wrapper"
      :body-style="collapsed ? { padding: '0', display: 'none' } : {}"
      :data-collapsed="collapsed"
    >
      <template #extra>
        <AButton type="text" @click="toggleCollapsed">
          <template #icon>
            <icon-mdi:chevron-down v-if="collapsed" class="text-icon" />
            <icon-mdi:chevron-up v-else class="text-icon" />
          </template>
          {{ collapsed ? '展开' : '收起' }}
        </AButton>
      </template>

      <div v-show="!collapsed">
        <AForm class="search-form" layout="inline" :model="searchForm">
          <AFormItem label="任务名称">
            <AInput
              v-model:value="searchForm.jobName"
              class="search-control"
              placeholder="请输入任务名称"
              allow-clear
              @press-enter="handleSearch"
            />
          </AFormItem>
          <AFormItem label="任务组名">
            <ASelect
              v-model:value="searchForm.jobGroup"
              class="search-control"
              placeholder="请选择"
              allow-clear
              :options="groupOptions"
            />
          </AFormItem>
          <AFormItem label="任务状态">
            <ASelect
              v-model:value="searchForm.status"
              class="search-control"
              placeholder="请选择"
              allow-clear
              :options="statusOptions"
            />
          </AFormItem>
          <AFormItem class="search-actions">
            <AButton @click="handleReset">重置</AButton>
            <AButton type="primary" ghost @click="handleSearch">搜索</AButton>
          </AFormItem>
        </AForm>
      </div>
    </ACard>

    <ACard :bordered="false" :body-style="{ padding: '0' }">
      <template #title>
        <div class="w-full flex items-center justify-between">
          <span class="text-base font-medium">定时任务</span>
          <div class="flex flex-wrap gap-12px">
            <AButton type="primary" @click="handleAdd">新增</AButton>
            <AButton danger ghost :disabled="checkedRowKeys.length === 0" @click="handleBatchDelete">批量删除</AButton>
            <AButton ghost @click="openLog()">调度日志</AButton>
          </div>
        </div>
      </template>

      <ATable
        :columns="columns"
        :data-source="data"
        size="small"
        :scroll="{ x: 'max-content' }"
        :loading="loading"
        :row-selection="rowSelection"
        row-key="id"
        :pagination="mobilePagination"
        class="h-full"
        @change="handleTableChange"
      />
    </ACard>

    <JobOperateDrawer v-model:visible="drawerVisible" :operate-type="operateType" :row-data="editingData" @submitted="getData" />
    <JobLogDrawer v-model:visible="logVisible" :job-name="logFilter.jobName" :job-group="logFilter.jobGroup" />
  </div>
</template>

<style scoped>
.card-wrapper[data-collapsed='true'] :deep(.ant-card-body) {
  display: none !important;
  height: 0 !important;
  padding: 0 !important;
}
</style>
