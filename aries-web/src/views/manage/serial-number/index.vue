<script setup lang="tsx">
import { h, reactive, ref } from 'vue';
import {
  Button as AButton,
  Card as ACard,
  Drawer as ADrawer,
  Form as AForm,
  FormItem as AFormItem,
  Input as AInput,
  InputNumber as AInputNumber,
  Select as ASelect,
  Table as ATable,
  Tag as ATag
} from 'ant-design-vue';
import type { FormInstance } from 'ant-design-vue';
import { useTable, useTableOperate } from '@/hooks/common/table';
import { fetchAddSerialNumber, fetchGetSerialNumberList, fetchGetSerialRecords, fetchPreviewSerialNumber, fetchUpdateSerialNumber } from '@/service/api/serial-number';

defineOptions({
  name: 'SerialNumberManage'
});

const ruleTypeOptions = [
  { label: '永不重置', value: 'none' },
  { label: '按年重置', value: 'year' },
  { label: '按月重置', value: 'month' },
  { label: '按日重置', value: 'day' }
];

const { columns, data, loading, mobilePagination, getData, searchParams } = useTable({
  apiFn: fetchGetSerialNumberList,
  apiParams: { current: 1, size: 10, businessName: '' },
  columns: () => [
    { key: 'index', title: '序号', align: 'center', width: 64, customRender: ({ index }) => index + 1 },
    { key: 'businessName', dataIndex: 'businessName', title: '业务名称', align: 'center' },
    { key: 'format', dataIndex: 'format', title: '格式', align: 'center', ellipsis: true },
    {
      key: 'ruleType',
      dataIndex: 'ruleType',
      title: '周期规则',
      align: 'center',
      width: 100,
      customRender: ({ record }) => {
        const map: Record<string, string> = { none: '永不', year: '按年', month: '按月', day: '按日' };
        return <ATag color="processing">{map[record.ruleType] || record.ruleType}</ATag>;
      }
    },
    { key: 'initNumber', dataIndex: 'initNumber', title: '初始值', align: 'center', width: 80 },
    {
      key: 'lastNumber',
      dataIndex: 'lastNumber',
      title: '当前序号',
      align: 'center',
      width: 90,
      customRender: ({ record }) => (record.lastNumber === null ? '-' : String(record.lastNumber))
    },
    {
      key: 'traceFlag',
      dataIndex: 'traceFlag',
      title: '取号留痕',
      align: 'center',
      width: 90,
      customRender: ({ record }) =>
        record.traceFlag === 1 ? <ATag color="success">留痕</ATag> : <ATag color="default">关闭</ATag>
    },
    {
      key: 'operate',
      title: '操作',
      align: 'center',
      width: 240,
      customRender: ({ record }) => (
        <div class="flex-center gap-8px">
          <AButton type="primary" ghost size="small" onClick={() => handlePreview(record)}>
            试生成
          </AButton>
          <AButton size="small" onClick={() => handleEdit(record)}>
            编辑
          </AButton>
          <AButton size="small" onClick={() => openRecords(record)}>
            留痕记录
          </AButton>
        </div>
      )
    }
  ]
});

const { drawerVisible, operateType, editingData } = useTableOperate(data, getData);

const formRef = ref<FormInstance>();
const model = reactive({
  id: null as number | null,
  businessName: '',
  format: 'SN[yyyy][mm][dd][nnnn]',
  ruleType: 'day',
  initNumber: 1,
  stepRandomRange: 0,
  traceFlag: 0,
  remark: ''
});

function handleEdit(record: Api.SerialNumberManage.SerialNumber) {
  operateType.value = 'edit';
  Object.assign(model, {
    id: record.id,
    businessName: record.businessName,
    format: record.format,
    ruleType: record.ruleType,
    initNumber: record.initNumber,
    stepRandomRange: record.stepRandomRange,
    traceFlag: record.traceFlag ?? 0,
    remark: record.remark || ''
  });
  drawerVisible.value = true;
}

function handleAdd() {
  operateType.value = 'add';
  Object.assign(model, {
    id: null,
    businessName: '',
    format: 'SN[yyyy][mm][dd][nnnn]',
    ruleType: 'day',
    initNumber: 1,
    stepRandomRange: 0,
    traceFlag: 0,
    remark: ''
  });
  drawerVisible.value = true;
}

async function handleSubmit() {
  await formRef.value?.validate();
  const payload = { ...model };
  const { error } = operateType.value === 'add' ? await fetchAddSerialNumber(payload) : await fetchUpdateSerialNumber(payload);
  if (!error) {
    window.$message?.success(operateType.value === 'add' ? '新增规则成功' : '更新规则成功');
    drawerVisible.value = false;
    getData();
  }
}

const previewText = ref('');

async function handlePreview(record: Api.SerialNumberManage.SerialNumber) {
  const { data: result, error } = await fetchPreviewSerialNumber(record.id);
  if (!error) {
    previewText.value = result || '';
    window.$message?.info(`下一个单号：${result}`);
  }
}

// ==================== 留痕记录 ====================
const recordsDrawerVisible = ref(false);
const recordsBusinessName = ref('');
const records = ref<Api.SerialNumberManage.SerialNumberRecord[]>([]);
const recordsLoading = ref(false);
const recordsPagination = reactive({ current: 1, size: 10, total: 0 });

function openRecords(record: Api.SerialNumberManage.SerialNumber) {
  recordsBusinessName.value = record.businessName;
  recordsDrawerVisible.value = true;
  recordsPagination.current = 1;
  loadRecords();
}

async function loadRecords() {
  recordsLoading.value = true;
  const { data, error } = await fetchGetSerialRecords(recordsBusinessName.value, {
    current: recordsPagination.current,
    size: recordsPagination.size
  });
  recordsLoading.value = false;
  if (!error && data) {
    records.value = data.records || [];
    recordsPagination.total = data.total;
  }
}

function onRecordsPageChange(page: { current: number; pageSize: number }) {
  recordsPagination.current = page.current;
  recordsPagination.size = page.pageSize;
  loadRecords();
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px">
    <ACard :bordered="false">
      <div class="flex flex-wrap items-center gap-12px">
        <AInput
          v-model:value="searchParams.businessName"
          placeholder="按业务名称搜索"
          class="w-200px"
          allow-clear
          @press-enter="getData"
        />
        <AButton type="primary" ghost @click="getData">搜索</AButton>
        <AButton type="primary" @click="handleAdd">新增规则</AButton>
        <span v-if="previewText" class="text-13px text-primary">下一单号预览：{{ previewText }}</span>
      </div>
    </ACard>

    <ACard :bordered="false" :body-style="{ padding: '0' }">
      <template #title>
        <span class="text-base font-medium">单号规则</span>
      </template>
      <ATable :columns="columns" :data-source="data" :loading="loading" :pagination="mobilePagination" row-key="id" />
    </ACard>

    <ADrawer v-model:open="drawerVisible" :title="operateType === 'add' ? '新增单号规则' : '编辑单号规则'" :width="460">
      <AForm ref="formRef" layout="vertical" :model="model">
        <AFormItem label="业务名称" name="businessName" :rules="[{ required: true, message: '请输入业务名称' }]">
          <AInput v-model:value="model.businessName" placeholder="如：工单单号" :disabled="operateType === 'edit'" />
        </AFormItem>
        <AFormItem label="格式" name="format" :rules="[{ required: true, message: '请输入格式' }]">
          <AInput v-model:value="model.format" placeholder="SN[yyyy][mm][dd][nnnn]" />
          <p class="mb-0 mt-4px text-12px text-gray-400">[yyyy][mm][dd] 为日期占位，[n..] 为数字位数</p>
        </AFormItem>
        <AFormItem label="周期规则" name="ruleType" :rules="[{ required: true, message: '请选择周期规则' }]">
          <ASelect v-model:value="model.ruleType" :options="ruleTypeOptions" />
        </AFormItem>
        <AFormItem label="初始值" name="initNumber">
          <AInputNumber v-model:value="model.initNumber" :min="1" class="w-full" />
        </AFormItem>
        <AFormItem label="步长随机增量上限" name="stepRandomRange">
          <AInputNumber v-model:value="model.stepRandomRange" :min="0" class="w-full" />
          <p class="mb-0 mt-4px text-12px text-gray-400">0 表示固定步长 1；N 表示步长在 1~N+1 间随机（防止单号可预测）</p>
        </AFormItem>
        <AFormItem label="取号留痕" name="traceFlag">
          <ARadioGroup v-model:value="model.traceFlag">
            <ARadio :value="0">不留痕</ARadio>
            <ARadio :value="1">留痕</ARadio>
          </ARadioGroup>
          <p class="mb-0 mt-4px text-12px text-gray-400">开启后每次取号写入留痕记录（同事务，与序号一致性有保障）；高频业务建议关闭以免表膨胀</p>
        </AFormItem>
        <AFormItem label="备注" name="remark">
          <AInput v-model:value="model.remark" placeholder="选填" />
        </AFormItem>
        <AFormItem>
          <div class="flex gap-12px">
            <AButton @click="drawerVisible = false">取消</AButton>
            <AButton type="primary" @click="handleSubmit">保存</AButton>
          </div>
        </AFormItem>
      </AForm>
    </ADrawer>

    <!-- 留痕记录抽屉 -->
    <ADrawer v-model:open="recordsDrawerVisible" :title="`留痕记录 — ${recordsBusinessName}`" :width="560">
      <ATable
        :data-source="records"
        :loading="recordsLoading"
        row-key="id"
        :pagination="{ current: recordsPagination.current, pageSize: recordsPagination.size, total: recordsPagination.total, showSizeChanger: false, onChange: onRecordsPageChange }"
      >
        <ATable.Column title="序号" align="center" width="70">
          <template #default="{ index }">{{ index + 1 }}</template>
        </ATable.Column>
        <ATable.Column title="业务名称" data-index="businessName" align="center" width="110" />
        <ATable.Column title="完整单号" data-index="serialNumber" align="center" />
        <ATable.Column title="取号人" data-index="userName" align="center" width="100">
          <template #default="{ record }">{{ record.userName ?? '-' }}</template>
        </ATable.Column>
        <ATable.Column title="取号时间" data-index="createTime" align="center" width="170" />
      </ATable>
    </ADrawer>
  </div>
</template>
