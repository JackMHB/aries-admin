<script setup lang="ts">
import { ref, watch } from 'vue';
import {
  Button as AButton,
  Drawer as ADrawer,
  Empty as AEmpty,
  Modal as AModal,
  Timeline as ATimeline,
  TimelineItem as ATimelineItem
} from 'ant-design-vue';
import { html as diff2HtmlHtml } from 'diff2html';
import 'diff2html/bundles/css/diff2html.min.css';
import { createTwoFilesPatch } from 'diff';
import { fetchGetDataTracerList } from '@/service/api/data-tracer';

defineOptions({
  name: 'UserTracerDrawer'
});

const props = defineProps<{
  userId: number | null;
}>();

const visible = defineModel<boolean>('visible', { default: false });

const records = ref<Api.DataTracerManage.Tracer[]>([]);
const loading = ref(false);
const pagination = ref({ current: 1, size: 10, total: 0 });

const diffVisible = ref(false);
const diffHtml = ref('');

async function load() {
  if (!props.userId) return;
  loading.value = true;
  const { data, error } = await fetchGetDataTracerList({
    dataId: props.userId,
    type: 1,
    current: pagination.value.current,
    size: pagination.value.size
  });
  loading.value = false;
  if (!error && data) {
    records.value = data.records || [];
    pagination.value.total = data.total;
  }
}

function onPageChange(page: { current: number; pageSize: number }) {
  pagination.value.current = page.current;
  pagination.value.size = page.pageSize;
  load();
}

/** diff 对照：旧/新快照 → jsdiff patch → diff2html side-by-side */
function showDiff(record: Api.DataTracerManage.Tracer) {
  const oldText = (record.diffOld || '').replace(/<br\/>/g, '\n');
  const newText = (record.diffNew || '').replace(/<br\/>/g, '\n');
  const patch = createTwoFilesPatch('变更前', '变更后', oldText, newText, '', '', { context: 3 });
  diffHtml.value = diff2HtmlHtml(patch, {
    drawFileList: false,
    matching: 'words',
    outputFormat: 'side-by-side',
    synchronisedScroll: true
  });
  diffVisible.value = true;
}

watch(visible, v => {
  if (v) {
    pagination.value.current = 1;
    load();
  }
});
</script>

<template>
  <ADrawer v-model:open="visible" title="字段级变更记录" :width="560">
    <ATimeline v-if="records.length" class="pt-4px">
      <ATimelineItem v-for="item in records" :key="item.id" :color="item.content === '删除' ? 'red' : 'green'">
        <template #dot v-if="false"></template>
        <div class="pb-8px">
          <div class="text-13px leading-relaxed" v-html="item.content || item.content"></div>
          <div class="mt-4px flex items-center gap-8px text-12px text-gray-400">
            <span>{{ item.createTime }}</span>
            <span>{{ item.userName || '-' }}</span>
            <span>{{ item.ip || '-' }}</span>
            <AButton
              v-if="(item.diffOld || item.diffNew)"
              type="link"
              size="small"
              class="!px-0"
              @click="showDiff(item)"
            >
              查看修改对照
            </AButton>
          </div>
        </div>
      </ATimelineItem>
    </ATimeline>
    <AEmpty v-else-if="!loading" description="暂无变更记录（编辑用户后自动留痕）" />
    <div v-if="records.length" class="flex justify-end">
      <AButton size="small" :disabled="pagination.current <= 1" @click="onPageChange({ current: pagination.current - 1, pageSize: pagination.size })">
        上一页
      </AButton>
      <span class="mx-12px text-12px text-gray-400 leading-6">
        {{ pagination.current }} / {{ Math.max(1, Math.ceil(pagination.total / pagination.size)) }} 页（共 {{ pagination.total }} 条）
      </span>
      <AButton
        size="small"
        :disabled="pagination.current >= Math.ceil(pagination.total / pagination.size)"
        @click="onPageChange({ current: pagination.current + 1, pageSize: pagination.size })"
      >
        下一页
      </AButton>
    </div>

    <AModal v-model:open="diffVisible" title="数据变更对照" :width="900" :footer="null" destroy-on-close>
      <div class="diff2html-layout" v-html="diffHtml"></div>
    </AModal>
  </ADrawer>
</template>

<style scoped>
.diff2html-layout :deep(.d2h-file-header) {
  display: none;
}
</style>
