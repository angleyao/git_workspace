<template>
  <el-dialog
    :visible.sync="dialogVisible"
    :title="isEdit ? '编辑资源' : '新增资源'"
    width="640px"
    append-to-body
    :close-on-click-modal="false"
    :close-on-press-escape="!submitting">
    <div class="dialog-intro">
      <span class="intro-icon"><i :class="isEdit ? 'el-icon-edit-outline' : 'el-icon-plus'"></i></span>
      <p>{{ isEdit ? '更新资源信息，保存后立即生效。' : '登记新资源，带 * 的字段为必填项。' }}</p>
    </div>

    <el-form ref="form" :model="form" :rules="rules" label-position="top" @submit.native.prevent>
      <div class="form-grid">
        <el-form-item label="资源编号" prop="code">
          <el-input
            v-model="form.code"
            maxlength="32"
            placeholder="例如：DEV-001"
            @blur="normalizeCode" />
        </el-form-item>
        <el-form-item label="资源名称" prop="name">
          <el-input v-model="form.name" maxlength="80" placeholder="请输入资源名称" />
        </el-form-item>
        <el-form-item label="资源分类" prop="category">
          <el-select
            v-model="form.category"
            filterable
            allow-create
            default-first-option
            placeholder="选择或输入新分类"
            class="full-width">
            <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="资源数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :max="999999" controls-position="right" class="full-width" />
        </el-form-item>
        <el-form-item label="资源状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" class="full-width">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="owner">
          <el-input v-model="form.owner" maxlength="40" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="存放位置" prop="location" class="form-grid-full">
          <el-input v-model="form.location" maxlength="100" placeholder="例如：A 座 3 层设备间" />
        </el-form-item>
        <el-form-item label="备注" prop="description" class="form-grid-full">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="补充资源规格、用途或注意事项（选填）" />
        </el-form-item>
      </div>
    </el-form>

    <div slot="footer">
      <el-button :disabled="submitting" @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">
        {{ isEdit ? '保存修改' : '确认新增' }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import { createResource, updateResource } from '../api/resource';
import { STATUS_OPTIONS } from '../constants/resource';

const DEFAULT_CATEGORIES = ['办公设备', 'IT 基础设施', '会议资源', '软件资源', '测试设备'];

function emptyForm() {
  return {
    code: '',
    name: '',
    category: '',
    quantity: 1,
    status: 'AVAILABLE',
    owner: '',
    location: '',
    description: ''
  };
}

export default {
  name: 'ResourceFormDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    resource: {
      type: Object,
      default: null
    },
    categories: {
      type: Array,
      default: () => []
    }
  },
  data() {
    return {
      form: emptyForm(),
      submitting: false,
      statusOptions: STATUS_OPTIONS,
      rules: {
        code: [
          { required: true, message: '请输入资源编号', trigger: 'blur' },
          { max: 32, message: '资源编号不能超过 32 个字符', trigger: 'blur' }
        ],
        name: [
          { required: true, message: '请输入资源名称', trigger: 'blur' },
          { max: 80, message: '资源名称不能超过 80 个字符', trigger: 'blur' }
        ],
        category: [{ required: true, message: '请选择或输入资源分类', trigger: 'change' }],
        quantity: [{ required: true, message: '请输入资源数量', trigger: 'change' }],
        status: [{ required: true, message: '请选择资源状态', trigger: 'change' }],
        owner: [{ required: true, message: '请输入负责人', trigger: 'blur' }],
        location: [{ required: true, message: '请输入存放位置', trigger: 'blur' }]
      }
    };
  },
  computed: {
    dialogVisible: {
      get() {
        return this.visible;
      },
      set(value) {
        this.$emit('input', value);
      }
    },
    isEdit() {
      return Boolean(this.resource && this.resource.id);
    },
    categoryOptions() {
      return Array.from(new Set([...this.categories, ...DEFAULT_CATEGORIES]));
    }
  },
  watch: {
    visible(value) {
      if (value) this.resetForm();
    }
  },
  methods: {
    resetForm() {
      this.form = this.isEdit ? {
        code: this.resource.code,
        name: this.resource.name,
        category: this.resource.category,
        quantity: this.resource.quantity,
        status: this.resource.status,
        owner: this.resource.owner,
        location: this.resource.location,
        description: this.resource.description || ''
      } : emptyForm();
      this.$nextTick(() => {
        if (this.$refs.form) this.$refs.form.clearValidate();
      });
    },
    normalizeCode() {
      this.form.code = this.form.code.trim().toUpperCase();
    },
    async submit() {
      try {
        await this.$refs.form.validate();
      } catch (error) {
        return;
      }

      this.submitting = true;
      try {
        if (this.isEdit) {
          await updateResource(this.resource.id, this.form);
        } else {
          await createResource(this.form);
        }
        this.$message.success(this.isEdit ? '资源更新成功' : '资源新增成功');
        this.dialogVisible = false;
        this.$emit('success');
      } catch (error) {
        this.$message.error(error.friendlyMessage);
      } finally {
        this.submitting = false;
      }
    }
  }
};
</script>

<style scoped>
.dialog-intro {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: -4px 0 20px;
  padding: 11px 13px;
  border-radius: 8px;
  background: #f2f7f4;
}

.intro-icon {
  display: grid;
  place-items: center;
  width: 25px;
  height: 25px;
  flex-shrink: 0;
  border-radius: 7px;
  color: #247b6d;
  background: #dceee7;
}

.dialog-intro p {
  margin: 0;
  color: #6c817a;
  font-size: 11px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18px;
}

.form-grid-full {
  grid-column: 1 / -1;
}

.full-width {
  width: 100%;
}

@media (max-width: 560px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-grid-full {
    grid-column: auto;
  }
}
</style>
