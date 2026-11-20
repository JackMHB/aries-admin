<script setup lang="tsx">
import { computed, onMounted, onUnmounted, ref } from 'vue';
import { Badge as ABadge, Button as AButton, Dropdown as ADropdown, Empty as AEmpty, Tag as ATag } from 'ant-design-vue';
import { fetchGetMyUnreadNotices, fetchReadAllNotices, fetchViewNotice } from '@/service/api/notice';
import { connectNoticeWebSocket, onNoticeMessage, stopNoticeWebSocket } from '@/utils/notice-websocket';

defineOptions({
  name: 'NoticeBell'
});

const emits = defineEmits<{
  (e: 'viewed'): void;
}>();

const unread = ref<Api.NoticeManage.Notice[]>([]);

async function loadUnread() {
  const { data, error } = await fetchGetMyUnreadNotices();
  if (!error) unread.value = data || [];
}

const unreadCount = computed(() => unread.value.length);

async function openNotice(notice: Api.NoticeManage.Notice) {
  const { error, data } = await fetchViewNotice(notice.id);
  if (!error && data) {
    // 弹出详情（简单实现：新窗口不友好，改为 message + 从列表移除）
    window.$message?.info(data.title);
    await loadUnread();
    emits('viewed');
  }
}

async function readAll() {
  const { data, error } = await fetchReadAllNotices();
  if (!error) {
    window.$message?.success(`已全部标记已读（${data} 条）`);
    await loadUnread();
    emits('viewed');
  }
}

onMounted(() => {
  loadUnread();
  // 实时推送：登录后连接通知 WS，收到发布消息 → 刷新未读 + 右上角通知卡片提醒
  connectNoticeWebSocket();
  const off = onNoticeMessage(({ noticeType, title }) => {
    loadUnread();
    window.$notification?.info({
      message: `收到新${noticeType}`,
      description: title,
      duration: 5,
      placement: 'bottomRight'
    });
  });
  offHandlers = off;
});

let offHandlers: (() => void) | null = null;
onUnmounted(() => {
  offHandlers?.();
  stopNoticeWebSocket();
});

defineExpose({ loadUnread });
</script>

<template>
  <ADropdown trigger="click" placement="bottomRight">
    <span class="cursor-pointer px-8px leading-[inherit]">
      <ABadge :count="unreadCount" size="small" :offset="[2, -2]">
        <icon-mdi-bell-outline class="text-icon text-18px" />
      </ABadge>
    </span>
    <template #overlay>
      <div class="w-320px rounded-8px bg-white p-12px shadow-lg dark:bg-#1f1f1f">
        <div class="mb-8px flex items-center justify-between px-4px">
          <span class="font-medium">未读通知（{{ unreadCount }}）</span>
          <AButton v-if="unreadCount > 0" type="link" size="small" @click="readAll">全部已读</AButton>
        </div>
        <div v-if="unread.length" class="max-h-320px flex flex-col gap-6px overflow-auto">
          <div
            v-for="item in unread"
            :key="item.id"
            class="cursor-pointer rounded-6px border border-gray-100 px-10px py-8px dark:border-gray-700"
            @click="openNotice(item)"
          >
            <div class="flex items-center gap-6px">
              <ATag color="processing" class="!mr-0">{{ item.noticeType }}</ATag>
              <span class="flex-1 truncate text-13px">{{ item.title }}</span>
            </div>
            <div class="mt-2px text-12px text-gray-400">{{ item.publishTime }}</div>
          </div>
        </div>
        <AEmpty v-else description="暂无未读通知" />
      </div>
    </template>
  </ADropdown>
</template>
