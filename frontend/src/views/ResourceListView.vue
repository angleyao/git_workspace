<template>
  <div class="resource-list-view">
    <section class="content-card filter-card" aria-label="资源筛选">
      <div class="filter-row">
        <el-input
          v-model.trim="filters.keyword"
          class="keyword-input"
          clearable
          prefix-icon="el-icon-search"
          placeholder="搜索名称、编号、负责人或位置"
          aria-label="搜索资源"
          @keyup.enter.native="handleSearch"
          @clear="handleSearch" />
        <el-select v-model="filters.category" clearable placeholder="全部分类" aria-label="按分类筛选" @change="handleSearch">
          <el-option v-for="item in categories" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="filters.status" clearable placeholder="全部状态" aria-label="按状态筛选" @change="handleSearch">
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value" />
        </el-select>
        <div class="filter-actions">
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh-left" @click="resetFilters">重置</el-button>
        </div>
        <el-button class="create-button" type="primary" icon="el-icon-plus" @click="openCreate">新增资源</el-button>
      </div>
    </section>

    <section class="content-card table-card">
      <div class="table-heading">
        <div class="section-title">
          <div>
            <h2>资源清单</h2>
            <p>共 {{ total }} 条记录，所有变更将保存至本地资源库</p>
          </div>
        </div>
        <el-button
          circle
          icon="el-icon-refresh"
          title="刷新列表"
          aria-label="刷新列表"
          :loading="loading"
          @click="refresh" />
      </div>

      <el-table
        v-loading="loading"
        :data="resources"
        row-key="id"
        class="resource-table"
        tooltip-effect="dark">
        <el-table-column prop="code" label="资源编号" min-width="125" fixed>
          <template slot-scope="{ row }"><span class="resource-code">{{ row.code }}</span></template>
        </el-table-column>
        <el-table-column label="资源名称" min-width="220">
          <template slot-scope="{ row }">
            <div class="resource-name">
              <span class="name-avatar">{{ row.name.slice(0, 1) }}</span>
              <div>
                <strong>{{ row.name }}</strong>
                <small>{{ row.description || '暂无备注' }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" min-width="120">
          <template slot-scope="{ row }"><span class="category-label">{{ row.category }}</span></template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="75" align="center">
          <template slot-scope="{ row }"><strong class="quantity">{{ row.quantity }}</strong></template>
        </el-table-column>
        <el-table-column label="状态" width="105">
          <template slot-scope="{ row }"><status-tag :status="row.status" /></template>
        </el-table-column>
        <el-table-column prop="owner" label="负责人" width="95" />
        <el-table-column prop="location" label="存放位置" min-width="155" show-overflow-tooltip />
        <el-table-column label="更新时间" min-width="145">
          <template slot-scope="{ row }"><span class="update-time">{{ formatDateTime(row.updatedAt) }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="125" align="center" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" icon="el-icon-edit-outline" @click="openEdit(row)">编辑</el-button>
            <el-button type="text" class="danger-text" icon="el-icon-delete" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
        <template slot="empty">
          <el-empty :image-size="100" :description="hasFilters ? '未找到匹配的资源' : '暂无资源，请先新增资源'">
            <el-button v-if="hasFilters" size="small" @click="resetFilters">清除筛选</el-button>
            <el-button v-else size="small" type="primary" @click="openCreate">新增资源</el-button>
          </el-empty>
        </template>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          :current-page="page + 1"
          :page-size="size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange" />
      </div>
    </section>

    <resource-form-dialog
      :visible.sync="dialogVisible"
      :resource="selectedResource"
      :categories="categories"
      @success="handleSaved" />
  </div>
</template>

<script>
import { deleteResource, getResources, getStatistics } from '../api/resource';
import ResourceFormDialog from '../components/ResourceFormDialog.vue';
import StatusTag from '../components/StatusTag.vue';
import { formatDateTime, STATUS_OPTIONS } from '../constants/resource';

export default {
  name: 'ResourceListView',
  components: { ResourceFormDialog, StatusTag },
  data() {
    return {
      filters: {
        keyword: '',
        category: '',
        status: ''
      },
      statusOptions: STATUS_OPTIONS,
      categories: [],
      resources: [],
      loading: false,
      page: 0,
      size: 10,
      total: 0,
      dialogVisible: false,
      selectedResource: null
    };
  },
  computed: {
    hasFilters() {
      return Boolean(this.filters.keyword || this.filters.category || this.filters.status);
    }
  },
  created() {
    this.loadResources();
    this.loadCategories();
  },
  methods: {
    formatDateTime,
    async loadResources() {
      this.loading = true;
      try {
        const data = await getResources({
          keyword: this.filters.keyword || undefined,
          category: this.filters.category || undefined,
          status: this.filters.status || undefined,
          page: this.page,
          size: this.size
        });
        this.resources = data.content;
        this.total = data.totalElements;
      } catch (error) {
        this.$message.error(error.friendlyMessage);
      } finally {
        this.loading = false;
      }
    },
    async loadCategories() {
      try {
        const statistics = await getStatistics();
        this.categories = statistics.categories.map(item => item.category);
      } catch (error) {
        this.categories = [];
      }
    },
    handleSearch() {
      this.page = 0;
      this.loadResources();
    },
    resetFilters() {
      this.filters = { keyword: '', category: '', status: '' };
      this.handleSearch();
    },
    refresh() {
      this.loadResources();
      this.loadCategories();
    },
    openCreate() {
      this.selectedResource = null;
      this.dialogVisible = true;
    },
    openEdit(resource) {
      this.selectedResource = { ...resource };
      this.dialogVisible = true;
    },
    handleSaved() {
      this.loadResources();
      this.loadCategories();
    },
    handleSizeChange(size) {
      this.size = size;
      this.page = 0;
      this.loadResources();
    },
    handleCurrentChange(page) {
      this.page = page - 1;
      this.loadResources();
    },
    async handleDelete(resource) {
      try {
        await this.$confirm(
          `确定删除资源“${resource.name}”吗？删除后无法恢复。`,
          '删除资源',
          {
            confirmButtonText: '确认删除',
            cancelButtonText: '取消',
            type: 'warning',
            closeOnClickModal: false
          }
        );
      } catch (error) {
        return;
      }

      try {
        await deleteResource(resource.id);
        this.$message.success('资源已删除');
        if (this.resources.length === 1 && this.page > 0) this.page -= 1;
        this.refresh();
      } catch (error) {
        this.$message.error(error.friendlyMessage);
      }
    }
  }
};
</script>

<style scoped>
.filter-card {
  margin-bottom: 18px;
  padding: 18px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.keyword-input {
  width: 300px;
  flex: 1;
  min-width: 190px;
}

.filter-row > .el-select {
  width: 150px;
  flex-shrink: 0;
}

.filter-actions {
  display: flex;
  flex-shrink: 0;
}

.create-button {
  margin-left: auto;
  flex-shrink: 0;
}

.table-card {
  overflow: hidden;
}

.table-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px 15px;
}

.resource-table {
  width: 100%;
}

.resource-code {
  color: #4b6d64;
  font-family: "SFMono-Regular", Consolas, monospace;
  font-size: 12px;
  font-weight: 600;
}

.resource-name {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.name-avatar {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  border-radius: 8px;
  color: #3b7568;
  background: #e8f2ee;
  font-size: 12px;
  font-weight: 650;
}

.resource-name > div {
  min-width: 0;
}

.resource-name strong,
.resource-name small {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-name strong {
  color: #2b433d;
  font-size: 12px;
  font-weight: 600;
}

.resource-name small {
  max-width: 230px;
  margin-top: 3px;
  color: #94a29e;
  font-size: 10px;
}

.category-label {
  padding: 3px 7px;
  color: #60736d;
  background: #f1f5f3;
  border-radius: 4px;
  font-size: 11px;
  white-space: nowrap;
}

.quantity {
  color: #3b524c;
  font-variant-numeric: tabular-nums;
}

.update-time {
  color: #82938e;
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 18px 22px;
  border-top: 1px solid #edf1ef;
  overflow-x: auto;
}

@media (max-width: 1180px) {
  .filter-row {
    flex-wrap: wrap;
  }

  .keyword-input {
    width: calc(100% - 320px);
  }

  .create-button {
    margin-left: 0;
  }
}

@media (max-width: 760px) {
  .filter-card {
    padding: 14px;
  }

  .keyword-input {
    width: 100%;
    flex-basis: 100%;
  }

  .filter-row > .el-select {
    flex: 1;
    min-width: 130px;
  }

  .table-heading {
    padding: 17px 16px 12px;
  }

  .pagination-wrap {
    justify-content: flex-start;
    padding: 16px;
  }
}

@media (max-width: 520px) {
  .filter-row > .el-select {
    width: calc(50% - 5px);
  }

  .filter-actions {
    flex: 1;
  }

  .create-button {
    flex: 1;
  }
}
</style>
