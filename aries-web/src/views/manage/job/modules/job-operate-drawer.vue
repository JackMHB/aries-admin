<script setup lang="ts">
import { computed, reactive, watch } from 'vue';
import { useAntdForm } from '@/hooks/common/form';
import { fetchAddJob, fetchCheckCron, fetchGetJobById, fetchUpdateJob } from '@/service/api/system-job';
import { CRON_PRESETS, CRON_PRESET_OPTIONS, getCronLabel } from './cron-presets';

defineOptions({
  name: 'JobOperateDrawer'
});

export type OperateType = 'add' | 'edit';

interface Props {
  operateType: OperateType;
  rowData?: Api.SystemManage.Job | null;
}

const props = defineProps<Props>();

interface Emits {
  (e: 'submitted'): void;
}

const emit = defineEmits<Emits>();

const visible = defineModel<boolean>('visible', {
  default: false
});

const { formRef, validate, resetFields } = useAntdForm();

const title = computed(() => (props.operateType === 'add' ? '新增定时任务' : '编辑定时任务'));

type Model = Pick<
  Api.SystemManage.Job,
  'jobName' | 'jobGroup' | 'invokeTarget' | 'cronExpression' | 'misfirePolicy' | 'concurrent' | 'status' | 'remark'
>;

const model: Model = reactive(createDefaultModel());

function createDefaultModel(): Model {
  return {
    jobName: '',
    jobGroup: 'DEFAULT',
    invokeTarget: '',
    cronExpression: '',
    misfirePolicy: '3',
    concurrent: '1',
    status: '1',
    remark: ''
  };
}

const groupOptions = [
  { label: '默认', value: 'DEFAULT' },
  { label: '系统', value: 'SYSTEM' }
];

const misfireOptions = [
  { label: '默认策略', value: '0' },
  { label: '立即执行', value: '1' },
  { label: '执行一次', value: '2' },
  { label: '放弃执行', value: '3' }
];

const concurrentOptions = [
  { label: '允许', value: '0' },
  { label: '禁止', value: '1' }
];

const cronHint = computed(() => getCronLabel(model.cronExpression));

const rules = computed(() => ({
  jobName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  jobGroup: [{ required: true, message: '请选择任务分组', trigger: 'change' }],
  invokeTarget: [
    { required: true, message: '请输入调用目标', trigger: 'blur' },
    { max: 500, message: '调用目标长度不能超过500', trigger: 'blur' }
  ],
  cronExpression: [
    { required: true, message: '请输入Cron表达式', trigger: 'blur' },
    {
      validator: async (_: unknown, value: string) => {
        if (!value) return Promise.resolve();
        const { data } = await fetchCheckCron(value);
        if (!data) {
          return Promise.reject(new Error('Cron表达式不正确'));
        }
        return Promise.resolve();
      },
      trigger: 'blur'
    }
  ]
}));

function applyCronPreset(cron: string) {
  model.cronExpression = cron;
}

function handleInitModel() {
  Object.assign(model, createDefaultModel());
  if (props.operateType === 'edit' && props.rowData?.id) {
    fetchGetJobById(props.rowData.id).then(({ data }) => {
      if (data) {
        Object.assign(model, {
          jobName: data.jobName,
          jobGroup: data.jobGroup,
          invokeTarget: data.invokeTarget,
          cronExpression: data.cronExpression,
          misfirePolicy: data.misfirePolicy,
          concurrent: data.concurrent,
          status: data.status,
          remark: data.remark
        });
      }
    });
  }
}

function closeDrawer() {
  visible.value = false;
}

async function handleSubmit() {
  await validate();
  const isAdd = props.operateType === 'add';
  const request = isAdd
    ? fetchAddJob(model)
    : fetchUpdateJob({ ...model, id: props.rowData?.id });
  const { error } = await request;
  if (!error) {
    window.$message?.success(isAdd ? '新增成功' : '修改成功');
    closeDrawer();
    emit('submitted');
  }
}

watch(visible, val => {
  if (val) {
    handleInitModel();
    resetFields();
  }
});
</script>

<template>
  <ADrawer
    v-model:open="visible"
    :title="title"
    :width="560"
    :body-style="{ paddingRight: '20px' }"
    :footer-style="{ textAlign: 'right' }"
  >
    <AForm ref="formRef" :model="model" :rules="rules" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
      <AFormItem label="任务名称" name="jobName">
        <AInput v-model:value="model.jobName" placeholder="请输入任务名称" />
      </AFormItem>
      <AFormItem label="任务分组" name="jobGroup">
        <ASelect v-model:value="model.jobGroup" :options="groupOptions" placeholder="请选择任务分组" />
      </AFormItem>
      <AFormItem label="调用目标" name="invokeTarget">
        <AInput v-model:value="model.invokeTarget" placeholder="例: ariesTask.ryNoParams" />
        <div class="mt-4px text-12px text-gray-400">
          Bean调用：ariesTask.ryParams('hello') / ariesTask.ryNoParams
        </div>
      </AFormItem>
      <AFormItem label="Cron表达式" name="cronExpression">
        <div class="w-full flex flex-col gap-8px">
          <div class="flex gap-8px">
            <AInput
              v-model:value="model.cronExpression"
              class="flex-1"
              placeholder="例: 0/30 * * * * ?"
              allow-clear
            />
            <ASelect
              class="w-180px!"
              placeholder="常用表达式"
              :options="CRON_PRESET_OPTIONS"
              :value="CRON_PRESETS.some(i => i.cron === model.cronExpression) ? model.cronExpression : undefined"
              allow-clear
              @change="(val: string) => val && applyCronPreset(val)"
            />
          </div>
          <div v-if="cronHint" class="text-12px text-#1677ff">当前：{{ cronHint }}</div>
          <div class="cron-preset-list">
            <div class="mb-6px text-12px text-gray-500">常用 Cron 列表（点击填入）</div>
            <div class="flex flex-wrap gap-6px">
              <ATag
                v-for="item in CRON_PRESETS"
                :key="item.cron"
                class="cursor-pointer!"
                :color="model.cronExpression === item.cron ? 'processing' : 'default'"
                @click="applyCronPreset(item.cron)"
              >
                {{ item.label }}
              </ATag>
            </div>
          </div>
        </div>
      </AFormItem>
      <AFormItem label="错误策略" name="misfirePolicy">
        <ASelect v-model:value="model.misfirePolicy" :options="misfireOptions" />
      </AFormItem>
      <AFormItem label="是否并发" name="concurrent">
        <ARadioGroup v-model:value="model.concurrent" :options="concurrentOptions" />
      </AFormItem>
      <AFormItem label="备注" name="remark">
        <ATextarea v-model:value="model.remark" placeholder="请输入备注" :rows="3" />
      </AFormItem>
    </AForm>
    <template #footer>
      <ASpace>
        <AButton @click="closeDrawer">取消</AButton>
        <AButton type="primary" @click="handleSubmit">确定</AButton>
      </ASpace>
    </template>
  </ADrawer>
</template>

<style scoped>
.cron-preset-list {
  border: 1px dashed rgba(5, 5, 5, 0.12);
  border-radius: 6px;
  padding: 10px;
  background: rgba(0, 0, 0, 0.02);
}
</style>
