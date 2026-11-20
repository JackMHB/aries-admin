<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { Button as AButton } from 'ant-design-vue';
import { fetchGetMyUnreadNotices, fetchViewNotice } from '@/service/api/notice';

defineOptions({
  name: 'HomeNoticeBar'
});

const visible = ref(false);
const latest = ref<Api.NoticeManage.Notice | null>(null);

async function loadLatestUnread() {
  const { data, error } = await fetchGetMyUnreadNotices();
  if (!error && data && data.length > 0) {
    latest.value = data[0];
    visible.value = true;
  } else {
    visible.value = false;
  }
}

async function markRead() {
  if (!latest.value) return;
  const { error } = await fetchViewNotice(latest.value.id);
  if (!error) {
    visible.value = false;
    window.$message?.success('已读');
  }
}

onMounted(loadLatestUnread);
</script>

<template>
  <div
    v-if="visible && latest"
    class="flex items-center gap-10px rounded-10px border border-blue-200 bg-blue-50 px-16px py-10px dark:border-blue-800 dark:bg-blue-900/30"
  >
    <span class="i-mdi-megaphone text-18px text-primary"></span>
    <span class="flex-1 truncate text-13px">
      <b class="mr-6px">系统公告</b>{{ latest.title }}
    </span>
    <AButton type="link" size="small" @click="markRead">已读</AButton>
  </div>
</template>
