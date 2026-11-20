<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue';
import {
  Button as AButton,
  Card as ACard,
  DatePicker as ADatePicker,
  Drawer as ADrawer,
  Form as AForm,
  FormItem as AFormItem,
  Input as AInput,
  Popconfirm as APopconfirm,
  RadioGroup as ARadioGroup,
  Radio as ARadio,
  Select as ASelect,
  Switch as ASwitch,
  Table as ATable,
  Tag as ATag
} from 'ant-design-vue';
import type { FormInstance } from 'ant-design-vue';
import dayjs from 'dayjs';
import { MdEditor } from 'md-editor-v3';
import type { ToolbarNames } from 'md-editor-v3';
import 'md-editor-v3/lib/style.css';
import { fetchDeleteNotice, fetchGetNoticeList, fetchSaveNotice, fetchUpdateNotice } from '@/service/api/notice';
import { request } from '@/service/request';

defineOptions({
  name: 'NoticeManage'
});

const notices = ref<Api.NoticeManage.Notice[]>([]);
const loading = ref(false);
const noticeTypeOptions = ref<{ label: string; value: string }[]>([]);

async function loadNotices() {
  loading.value = true;
  const { data, error } = await fetchGetNoticeList();
  loading.value = false;
  if (!error) notices.value = data || [];
}

async function loadNoticeTypes() {
  const { data, error } = await request<Api.SystemManage.DictData[]>({
    url: '/api/v1/system/dicts/data/type/sys_notice_type',
    method: 'get'
  });
  if (!error && data) {
    noticeTypeOptions.value = (data as Api.SystemManage.DictData[]).map(d => ({ label: d.dictLabel, value: d.dictValue }));
  }
}

const editorVisible = ref(false);
const saving = ref(false);
const formRef = ref<FormInstance>();
const model = reactive({
  id: null as number | null,
  title: '',
  noticeType: '公告',
  contentMd: '',
  contentHtml: '',
  allVisibleFlag: true,
  publishTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  status: 0,
  visibleRanges: [] as Api.NoticeManage.VisibleRange[]
});

const toolbar: ToolbarNames[] = ['bold', 'italic', 'strikeThrough', '-', 'title', 'quote', 'unorderedList', 'orderedList', '-', 'link', 'table', '-', 'preview'];

function openEditor(notice?: Api.NoticeManage.Notice) {
  Object.assign(model, {
    id: notice?.id ?? null,
    title: notice?.title ?? '',
    noticeType: notice?.noticeType ?? '公告',
    contentMd: notice?.contentMd ?? '',
    contentHtml: notice?.contentHtml ?? '',
    allVisibleFlag: notice ? Boolean(notice.allVisibleFlag) : true,
    publishTime: notice?.publishTime ?? dayjs().format('YYYY-MM-DD HH:mm:ss'),
    status: notice?.status ?? 0,
    visibleRanges: notice?.visibleRanges ? notice.visibleRanges.map(r => ({ ...r })) : []
  });
  editorVisible.value = true;
}

async function submitNotice() {
  await formRef.value?.validate();
  if (!model.title.trim()) {
    window.$message?.warning('请输入标题');
    return;
  }
  if (!model.allVisibleFlag && model.visibleRanges.length === 0) {
    window.$message?.warning('按范围可见时请至少选择一个用户/部门');
    return;
  }
  saving.value = true;
  const { error } = model.id === null ? await fetchSaveNotice({ ...model }) : await fetchUpdateNotice({ ...model });
  saving.value = false;
  if (!error) {
    window.$message?.success(model.status === 0 ? '通知已发布' : '草稿已保存');
    editorVisible.value = false;
    loadNotices();
  }
}

async function removeNotice(id: number) {
  const { error } = await fetchDeleteNotice(id);
  if (!error) {
    window.$message?.success('通知已删除');
    loadNotices();
  }
}

onMounted(() => {
  loadNotices();
  loadNoticeTypes();
});
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px">
    <ACard :bordered="false">
      <div class="flex flex-wrap items-center gap-12px">
        <AButton type="primary" @click="openEditor()">发布通知</AButton>
        <span class="text-13px text-gray-500">发布后全员或按范围可见，用户端铃铛与首页公告条即时联动</span>
      </div>
    </ACard>

    <ACard :bordered="false" :body-style="{ padding: '0' }">
      <template #title>
        <span class="text-base font-medium">通知列表</span>
      </template>
      <ATable :data-source="notices" :loading="loading" :pagination="false" row-key="id">
        <ATable.Column title="标题" data-index="title" ellipsis />
        <ATable.Column title="类型" data-index="noticeType" align="center" width="90">
          <template #default="{ record }">
            <ATag color="processing">{{ record.noticeType }}</ATag>
          </template>
        </ATable.Column>
        <ATable.Column title="可见性" align="center" width="110">
          <template #default="{ record }">
            <ATag v-if="record.allVisibleFlag" color="success">全员</ATag>
            <ATag v-else color="warning">按范围({{ record.visibleRanges?.length || 0 }})</ATag>
          </template>
        </ATable.Column>
        <ATable.Column title="状态" align="center" width="80">
          <template #default="{ record }">
            <ATag :color="record.status === 0 ? 'success' : 'default'">{{ record.status === 0 ? '已发布' : '草稿' }}</ATag>
          </template>
        </ATable.Column>
        <ATable.Column title="发布时间" data-index="publishTime" align="center" width="170" />
        <ATable.Column title="PV" data-index="pageViewCount" align="center" width="70" />
        <ATable.Column title="操作" align="center" width="150">
          <template #default="{ record }">
            <div class="flex justify-center gap-8px">
              <AButton size="small" @click="openEditor(record)">编辑</AButton>
              <APopconfirm title="确认删除该通知？" @confirm="removeNotice(record.id)">
                <AButton danger size="small">删除</AButton>
              </APopconfirm>
            </div>
          </template>
        </ATable.Column>
      </ATable>
    </ACard>

    <ADrawer v-model:open="editorVisible" :title="model.id ? '编辑通知' : '发布通知'" :width="680" destroy-on-close>
      <AForm ref="formRef" layout="vertical" :model="model">
        <AFormItem label="标题" name="title" :rules="[{ required: true, message: '请输入标题' }]">
          <AInput v-model:value="model.title" placeholder="通知标题" />
        </AFormItem>
        <AFormItem label="类型" name="noticeType">
          <ASelect v-model:value="model.noticeType" :options="noticeTypeOptions" />
        </AFormItem>
        <AFormItem label="可见性" name="allVisibleFlag">
          <ARadioGroup v-model:value="model.allVisibleFlag">
            <ARadio :value="true">全员可见</ARadio>
            <ARadio :value="false">按范围可见</ARadio>
          </ARadioGroup>
        </AFormItem>
        <AFormItem v-if="!model.allVisibleFlag" label="可见范围" name="visibleRanges">
          <div class="flex flex-col gap-8px">
            <div v-for="(range, idx) in model.visibleRanges" :key="idx" class="flex items-center gap-8px">
              <ASelect v-model:value="range.dataType" class="w-110px" :options="[{ label: '用户', value: 1 }, { label: '部门', value: 2 }]" />
              <AInputNumber v-model:value="range.dataId" :min="1" class="flex-1" placeholder="ID" />
              <AButton danger size="small" @click="model.visibleRanges.splice(idx, 1)">移除</AButton>
            </div>
            <AButton type="dashed" @click="model.visibleRanges.push({ dataType: 1, dataId: 1 })">+ 添加范围</AButton>
            <p class="mb-0 text-12px text-gray-400">输入用户ID（类型=用户）或部门ID（类型=部门）</p>
          </div>
        </AFormItem>
        <AFormItem label="发布时间" name="publishTime" :rules="[{ required: true, message: '请选择发布时间' }]">
          <ADatePicker v-model:value="model.publishTime" show-time value-format="YYYY-MM-DD HH:mm:ss" class="w-full" />
        </AFormItem>
        <AFormItem label="内容" name="contentMd">
          <MdEditor v-model="model.contentMd" :toolbars="toolbar" style="height: 300px" @on-html-changed="html => (model.contentHtml = html)" />
        </AFormItem>
        <AFormItem label="保存为" name="status">
          <ARadioGroup v-model:value="model.status">
            <ARadio :value="0">发布</ARadio>
            <ARadio :value="1">草稿</ARadio>
          </ARadioGroup>
        </AFormItem>
        <div class="flex gap-12px">
          <AButton @click="editorVisible = false">取消</AButton>
          <AButton type="primary" :loading="saving" @click="submitNotice">保存</AButton>
        </div>
      </AForm>
    </ADrawer>
  </div>
</template>
