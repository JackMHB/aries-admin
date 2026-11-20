<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { Card as ACard, Empty as AEmpty, Tree as ATree } from 'ant-design-vue';
import { MdPreview } from 'md-editor-v3';
import 'md-editor-v3/lib/preview.css';
import { fetchGetViewCatalogTree, fetchGetViewDocList, fetchViewHelpDoc } from '@/service/api/help-doc';

defineOptions({
  name: 'HelpDocView'
});

const catalogs = ref<Api.HelpDocManage.Catalog[]>([]);
const docs = ref<Api.HelpDocManage.HelpDoc[]>([]);
const currentDoc = ref<Api.HelpDocManage.HelpDoc | null>(null);

async function loadCatalogs() {
  const { data, error } = await fetchGetViewCatalogTree();
  if (!error) catalogs.value = data || [];
}

async function loadDocs(catalogId?: number) {
  const { data, error } = await fetchGetViewDocList(catalogId);
  if (!error) docs.value = data || [];
}

function onCatalogSelect(keys: (number | string)[]) {
  loadDocs(keys.length ? Number(keys[0]) : undefined);
}

async function openDoc(id: number) {
  const { data, error } = await fetchViewHelpDoc(id);
  if (!error && data) {
    currentDoc.value = data;
  }
}

onMounted(() => {
  loadCatalogs();
  loadDocs();
});
</script>

<template>
  <div class="flex gap-16px min-h-500px">
    <ACard :bordered="false" class="w-280px shrink-0" title="目录">
      <ATree
        v-if="catalogs.length"
        :tree-data="catalogs"
        :field-names="{ children: 'children', title: 'name', key: 'id' }"
        block-node
        default-expand-all
        @select="onCatalogSelect"
      />
      <AEmpty v-else description="暂无目录" />
      <div v-if="docs.length" class="mt-12px flex flex-col gap-4px border-t border-gray-100 pt-12px dark:border-gray-700">
        <AButton
          v-for="doc in docs"
          :key="doc.id"
          type="text"
          class="!text-left"
          @click="openDoc(doc.id)"
        >
          {{ doc.title }}
        </AButton>
      </div>
    </ACard>

    <ACard :bordered="false" class="flex-1">
      <template v-if="currentDoc">
        <h2 class="text-xl font-medium">{{ currentDoc.title }}</h2>
        <div class="mt-6px text-12px text-gray-400">
          PV {{ currentDoc.pageViewCount }} · UV {{ currentDoc.userViewCount }}
        </div>
        <div class="mt-16px border-t border-gray-100 pt-16px dark:border-gray-700">
          <MdPreview :model-value="currentDoc.contentMd || ''" theme="light" />
        </div>
      </template>
      <AEmpty v-else description="从左侧选择文档查看" class="mt-80px" />
    </ACard>
  </div>
</template>
