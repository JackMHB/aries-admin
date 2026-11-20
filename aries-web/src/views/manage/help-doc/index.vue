<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue';
import {
  Button as AButton,
  Card as ACard,
  Drawer as ADrawer,
  Empty as AEmpty,
  Input as AInput,
  Modal as AModal,
  Popconfirm as APopconfirm,
  Tag as ATag,
  Tree as ATree,
  InputNumber as AInputNumber
} from 'ant-design-vue';
import { MdEditor } from 'md-editor-v3';
import type { ToolbarNames } from 'md-editor-v3';
import 'md-editor-v3/lib/style.css';
import {
  fetchAddHelpDoc,
  fetchDeleteCatalog,
  fetchDeleteHelpDoc,
  fetchGetCatalogTree,
  fetchGetHelpDocList,
  fetchSaveCatalog,
  fetchUpdateHelpDoc
} from '@/service/api/help-doc';

defineOptions({
  name: 'HelpDocManage'
});

// ==================== 目录 ====================
const catalogs = ref<Api.HelpDocManage.Catalog[]>([]);
const selectedCatalogId = ref<number | null>(null);
const catalogModalVisible = ref(false);
const catalogModel = reactive({ id: null as number | null, name: '', parentId: 0, sort: 0 });

async function loadCatalogs() {
  const { data, error } = await fetchGetCatalogTree();
  if (!error) catalogs.value = data || [];
}

function onCatalogSelect(keys: (number | string)[]) {
  selectedCatalogId.value = keys.length ? Number(keys[0]) : null;
  loadDocs();
}

function openCatalogModal(parentId: number, id?: number, name?: string, sort?: number) {
  Object.assign(catalogModel, { id: id ?? null, name: name ?? '', parentId, sort: sort ?? 0 });
  catalogModalVisible.value = true;
}

async function submitCatalog() {
  if (!catalogModel.name.trim()) {
    window.$message?.warning('请输入目录名称');
    return;
  }
  const { error } = await fetchSaveCatalog({ ...catalogModel });
  if (!error) {
    window.$message?.success('目录已保存');
    catalogModalVisible.value = false;
    loadCatalogs();
  }
}

async function removeCatalog(id: number) {
  const { error } = await fetchDeleteCatalog(id);
  if (!error) {
    window.$message?.success('目录已删除');
    loadCatalogs();
  }
}

// ==================== 文档 ====================
const docs = ref<Api.HelpDocManage.HelpDoc[]>([]);
const editorVisible = ref(false);
const saving = ref(false);
const docModel = reactive({
  id: null as number | null,
  catalogId: null as number | null,
  title: '',
  contentMd: '',
  sort: 0,
  contentHtml: ''
});

const toolbar: ToolbarNames[] = ['bold', 'italic', 'strikeThrough', '-', 'title', 'quote', 'unorderedList', 'orderedList', '-', 'code', 'link', 'image', 'table', '-', 'preview', 'catalog'];

async function loadDocs() {
  const { data, error } = await fetchGetHelpDocList(selectedCatalogId.value ?? undefined);
  if (!error) docs.value = data || [];
}

function openDocEditor(doc?: Api.HelpDocManage.HelpDoc) {
  if (!selectedCatalogId.value && !doc) {
    window.$message?.warning('请先在左侧选择目录');
    return;
  }
  Object.assign(docModel, {
    id: doc?.id ?? null,
    catalogId: doc?.catalogId ?? selectedCatalogId.value,
    title: doc?.title ?? '',
    contentMd: doc?.contentMd ?? '',
    sort: doc?.sort ?? 0,
    contentHtml: doc?.contentHtml ?? ''
  });
  editorVisible.value = true;
}

async function submitDoc() {
  if (!docModel.title.trim()) {
    window.$message?.warning('请输入标题');
    return;
  }
  saving.value = true;
  const { error } = docModel.id === null ? await fetchAddHelpDoc({ ...docModel }) : await fetchUpdateHelpDoc({ ...docModel });
  saving.value = false;
  if (!error) {
    window.$message?.success('文档已保存');
    editorVisible.value = false;
    loadDocs();
  }
}

async function removeDoc(id: number) {
  const { error } = await fetchDeleteHelpDoc(id);
  if (!error) {
    window.$message?.success('文档已删除');
    loadDocs();
  }
}

onMounted(loadCatalogs);
</script>

<template>
  <div class="flex gap-16px min-h-500px">
    <!-- 目录树 -->
    <ACard :bordered="false" class="w-280px shrink-0" title="目录">
      <template #extra>
        <AButton type="link" size="small" @click="openCatalogModal(0)">+顶级</AButton>
      </template>
      <ATree
        v-if="catalogs.length"
        :tree-data="catalogs"
        :field-names="{ children: 'children', title: 'name', key: 'id' }"
        block-node
        @select="onCatalogSelect"
      >
        <template #title="{ dataRef }">
          <span class="flex-1">{{ dataRef.name }}</span>
          <span class="ops" @click.stop>
            <AButton type="link" size="small" class="!px-4px" @click="openCatalogModal(dataRef.id)">+子</AButton>
            <AButton type="link" size="small" class="!px-4px" @click="openCatalogModal(dataRef.parentId, dataRef.id, dataRef.name, dataRef.sort)">改</AButton>
            <APopconfirm title="确认删除该目录？" @confirm="removeCatalog(dataRef.id)">
              <AButton danger type="link" size="small" class="!px-4px">删</AButton>
            </APopconfirm>
          </span>
        </template>
      </ATree>
      <AEmpty v-else description="暂无目录" />
    </ACard>

    <!-- 文档列表 -->
    <ACard :bordered="false" class="flex-1" :title="selectedCatalogId ? `目录 #${selectedCatalogId} 文档` : '全部文档'">
      <template #extra>
        <AButton type="primary" size="small" @click="openDocEditor()">+新建文档</AButton>
      </template>
      <div v-if="docs.length" class="flex-col gap-10px">
        <div
          v-for="doc in docs"
          :key="doc.id"
          class="flex items-center justify-between rounded-8px border border-gray-100 px-14px py-10px dark:border-gray-700"
        >
          <div>
            <div class="font-medium">{{ doc.title }}</div>
            <div class="mt-2px text-12px text-gray-400">PV {{ doc.pageViewCount }} · UV {{ doc.userViewCount }} · 排序 {{ doc.sort }}</div>
          </div>
          <div class="flex gap-8px">
            <AButton type="primary" ghost size="small" @click="openDocEditor(doc)">编辑</AButton>
            <APopconfirm title="确认删除该文档？" @confirm="removeDoc(doc.id)">
              <AButton danger size="small">删除</AButton>
            </APopconfirm>
          </div>
        </div>
      </div>
      <AEmpty v-else description="该目录暂无文档" />
    </ACard>

    <!-- 目录编辑弹窗 -->
    <AModal v-model:open="catalogModalVisible" title="目录" @ok="submitCatalog">
      <div class="flex flex-col gap-12px pt-8px">
        <AInput v-model:value="catalogModel.name" placeholder="目录名称" />
        <AInputNumber v-model:value="catalogModel.sort" :min="0" class="w-full" placeholder="排序" />
      </div>
    </AModal>

    <!-- 文档编辑抽屉 -->
    <ADrawer v-model:open="editorVisible" :title="docModel.id ? '编辑文档' : '新建文档'" :width="720" destroy-on-close>
      <div class="flex flex-col gap-12px">
        <AInput v-model:value="docModel.title" placeholder="文档标题" />
        <MdEditor v-model="docModel.contentMd" :toolbars="toolbar" style="height: 420px" @on-html-changed="html => (docModel.contentHtml = html)" />
        <div class="flex gap-12px">
          <AButton @click="editorVisible = false">取消</AButton>
          <AButton type="primary" :loading="saving" @click="submitDoc">保存</AButton>
        </div>
      </div>
    </ADrawer>
  </div>
</template>

<style scoped>
.ops {
  display: none;
}
:deep(.ant-tree-treenode:hover) .ops {
  display: inline;
}
</style>
