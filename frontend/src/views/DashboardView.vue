<template>
  <div class="dashboard-view">
    <section class="overview-heading">
      <div>
        <span class="eyebrow">RESOURCE OVERVIEW</span>
        <h2>资源概览</h2>
        <p>集中查看资源储备、使用状态与分类分布。</p>
      </div>
      <div class="refresh-area">
        <span v-if="updatedAt">更新于 {{ updatedAt }}</span>
        <el-button icon="el-icon-refresh" :loading="loading" @click="loadDashboard">刷新数据</el-button>
      </div>
    </section>

    <section class="stat-grid" v-loading="loading && !loaded" aria-label="资源关键指标">
      <article v-for="card in statCards" :key="card.label" class="stat-card content-card">
        <div class="stat-card-top">
          <span class="stat-icon" :class="card.className"><i :class="card.icon"></i></span>
          <span class="stat-note">{{ card.note }}</span>
        </div>
        <div class="stat-value">{{ card.value }}<small>{{ card.unit }}</small></div>
        <h3>{{ card.label }}</h3>
      </article>
    </section>

    <section class="analysis-grid">
      <article class="content-card category-panel">
        <div class="section-title">
          <div>
            <h2>分类分布</h2>
            <p>按资源登记条目统计各分类占比</p>
          </div>
          <span class="panel-badge">{{ statistics.categories.length }} 个分类</span>
        </div>
        <div v-if="statistics.categories.length" class="category-list">
          <div v-for="item in statistics.categories" :key="item.category" class="category-item">
            <div class="category-meta">
              <span>{{ item.category }}</span>
              <strong>{{ item.count }} <small>条</small></strong>
            </div>
            <div class="progress-track" :aria-label="`${item.category}占比 ${categoryPercent(item.count)}%`">
              <span :style="{ width: `${categoryPercent(item.count)}%` }"></span>
            </div>
            <span class="category-percent">{{ categoryPercent(item.count) }}%</span>
          </div>
        </div>
        <el-empty v-else :image-size="90" description="暂无分类数据"></el-empty>
      </article>

      <article class="content-card status-panel">
        <div class="section-title">
          <div>
            <h2>状态一览</h2>
            <p>快速识别可调配与维护资源</p>
          </div>
        </div>
        <div class="status-summary">
          <div class="summary-ring" :style="ringStyle" role="img" :aria-label="`可用资源占比 ${availablePercent}%`">
            <div class="ring-center">
              <strong>{{ availablePercent }}%</strong>
              <span>当前可用</span>
            </div>
          </div>
          <div class="status-legend">
            <div v-for="item in statusItems" :key="item.value" class="legend-row">
              <span class="legend-label"><i :style="{ background: item.color }"></i>{{ item.label }}</span>
              <strong>{{ item.count }}</strong>
            </div>
          </div>
        </div>
        <router-link to="/resources" class="status-link">
          管理全部资源 <i class="el-icon-right"></i>
        </router-link>
      </article>
    </section>

    <section class="content-card recent-panel">
      <div class="section-title recent-heading">
        <div>
          <h2>最近更新</h2>
          <p>优先展示最近维护的资源记录</p>
        </div>
        <el-button type="text" @click="$router.push('/resources')">查看全部 <i class="el-icon-right"></i></el-button>
      </div>
      <el-table :data="recentResources" v-loading="loading" empty-text="暂无资源记录">
        <el-table-column prop="code" label="资源编号" min-width="120">
          <template slot-scope="{ row }"><span class="resource-code">{{ row.code }}</span></template>
        </el-table-column>
        <el-table-column prop="name" label="资源名称" min-width="190">
          <template slot-scope="{ row }"><strong class="recent-name">{{ row.name }}</strong></template>
        </el-table-column>
        <el-table-column prop="category" label="分类" min-width="120" />
        <el-table-column label="状态" width="100">
          <template slot-scope="{ row }"><status-tag :status="row.status" /></template>
        </el-table-column>
        <el-table-column prop="owner" label="负责人" width="100" />
        <el-table-column label="更新时间" min-width="140">
          <template slot-scope="{ row }">{{ formatDateTime(row.updatedAt) }}</template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script>
import { getResources, getStatistics } from '../api/resource';
import StatusTag from '../components/StatusTag.vue';
import { formatDateTime } from '../constants/resource';

export default {
  name: 'DashboardView',
  components: { StatusTag },
  data() {
    return {
      loading: false,
      loaded: false,
      updatedAt: '',
      statistics: {
        totalResources: 0,
        totalQuantity: 0,
        availableCount: 0,
        inUseCount: 0,
        maintenanceCount: 0,
        categories: []
      },
      recentResources: []
    };
  },
  computed: {
    statCards() {
      return [
        {
          label: '资源条目',
          value: this.statistics.totalResources,
          unit: '条',
          note: '登记在册',
          icon: 'el-icon-files',
          className: 'icon-teal'
        },
        {
          label: '资源总量',
          value: this.statistics.totalQuantity,
          unit: '件',
          note: '库存合计',
          icon: 'el-icon-box',
          className: 'icon-blue'
        },
        {
          label: '可用资源',
          value: this.statistics.availableCount,
          unit: '条',
          note: '可立即调配',
          icon: 'el-icon-circle-check',
          className: 'icon-green'
        },
        {
          label: '维护中',
          value: this.statistics.maintenanceCount,
          unit: '条',
          note: '需要关注',
          icon: 'el-icon-setting',
          className: 'icon-amber'
        }
      ];
    },
    statusItems() {
      const stats = this.statistics;
      const retiredCount = Math.max(
        stats.totalResources - stats.availableCount - stats.inUseCount - stats.maintenanceCount,
        0
      );
      return [
        { value: 'AVAILABLE', label: '可用', count: stats.availableCount, color: '#54ac88' },
        { value: 'IN_USE', label: '使用中', count: stats.inUseCount, color: '#5b85aa' },
        { value: 'MAINTENANCE', label: '维护中', count: stats.maintenanceCount, color: '#d59a52' },
        { value: 'RETIRED', label: '已报废', count: retiredCount, color: '#b1bbb7' }
      ];
    },
    availablePercent() {
      if (!this.statistics.totalResources) return 0;
      return Math.round((this.statistics.availableCount / this.statistics.totalResources) * 100);
    },
    ringStyle() {
      const available = this.availablePercent;
      return {
        background: `conic-gradient(#54ac88 0 ${available}%, #e8efeb ${available}% 100%)`
      };
    }
  },
  created() {
    this.loadDashboard();
  },
  methods: {
    formatDateTime,
    async loadDashboard() {
      this.loading = true;
      try {
        const [statistics, resourcePage] = await Promise.all([
          getStatistics(),
          getResources({ page: 0, size: 5 })
        ]);
        this.statistics = statistics;
        this.recentResources = resourcePage.content;
        this.updatedAt = new Intl.DateTimeFormat('zh-CN', {
          hour: '2-digit',
          minute: '2-digit',
          hour12: false
        }).format(new Date());
        this.loaded = true;
      } catch (error) {
        this.$message.error(error.friendlyMessage);
      } finally {
        this.loading = false;
      }
    },
    categoryPercent(count) {
      if (!this.statistics.totalResources) return 0;
      return Math.round((count / this.statistics.totalResources) * 100);
    }
  }
};
</script>

<style scoped>
.overview-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.eyebrow {
  display: block;
  margin-bottom: 7px;
  color: #76928a;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.7px;
}

.overview-heading h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 650;
  letter-spacing: -0.5px;
}

.overview-heading p {
  margin: 7px 0 0;
  color: var(--muted);
  font-size: 13px;
}

.refresh-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.refresh-area > span {
  color: #899994;
  font-size: 11px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  min-height: 152px;
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  padding: 20px;
  overflow: hidden;
}

.stat-card::after {
  content: '';
  position: absolute;
  right: -18px;
  bottom: -34px;
  width: 94px;
  height: 94px;
  border: 1px solid #edf2ef;
  border-radius: 50%;
}

.stat-card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 35px;
  height: 35px;
  border-radius: 10px;
  font-size: 17px;
}

.icon-teal {
  color: #277c6d;
  background: #e5f3ee;
}

.icon-blue {
  color: #5b7f9e;
  background: #eaf0f5;
}

.icon-green {
  color: #4c946f;
  background: #e9f4eb;
}

.icon-amber {
  color: #bc853f;
  background: #faf0df;
}

.stat-note {
  color: #92a19c;
  font-size: 10px;
}

.stat-value {
  margin-top: 17px;
  color: #1d3632;
  font-size: 29px;
  font-weight: 700;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.stat-value small {
  margin-left: 5px;
  color: #8b9b96;
  font-size: 11px;
  font-weight: 400;
}

.stat-card h3 {
  margin: 9px 0 0;
  color: #647873;
  font-size: 12px;
  font-weight: 500;
}

.analysis-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(300px, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.category-panel,
.status-panel {
  min-height: 320px;
  padding: 22px;
}

.panel-badge {
  padding: 4px 8px;
  color: #68817a;
  background: #f0f5f2;
  border-radius: 5px;
  font-size: 10px;
}

.category-list {
  margin-top: 24px;
}

.category-item {
  position: relative;
  padding-right: 44px;
  margin-bottom: 19px;
}

.category-item:last-child {
  margin-bottom: 0;
}

.category-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #415852;
  font-size: 12px;
}

.category-meta strong {
  color: #536a64;
  font-size: 12px;
  font-weight: 600;
}

.category-meta small {
  color: #94a39f;
  font-size: 10px;
  font-weight: 400;
}

.progress-track {
  height: 6px;
  overflow: hidden;
  border-radius: 10px;
  background: #edf2ef;
}

.progress-track span {
  display: block;
  height: 100%;
  min-width: 3px;
  border-radius: inherit;
  background: #6cac99;
}

.category-percent {
  position: absolute;
  right: 0;
  bottom: -4px;
  color: #82958f;
  font-size: 11px;
  font-variant-numeric: tabular-nums;
}

.status-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 34px;
  min-height: 205px;
}

.summary-ring {
  display: grid;
  place-items: center;
  width: 126px;
  height: 126px;
  flex-shrink: 0;
  border-radius: 50%;
  transform: rotate(-30deg);
}

.ring-center {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 92px;
  height: 92px;
  border-radius: 50%;
  background: #fff;
  transform: rotate(30deg);
}

.ring-center strong {
  color: #284a42;
  font-size: 24px;
  font-weight: 700;
}

.ring-center span {
  margin-top: 4px;
  color: #82958f;
  font-size: 10px;
}

.status-legend {
  min-width: 112px;
}

.legend-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 13px;
  color: #4d635d;
  font-size: 12px;
}

.legend-row:last-child {
  margin-bottom: 0;
}

.legend-row strong {
  color: #344d47;
  font-variant-numeric: tabular-nums;
}

.legend-label {
  display: flex;
  align-items: center;
  gap: 7px;
}

.legend-label i {
  width: 7px;
  height: 7px;
  border-radius: 2px;
}

.status-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  padding-top: 14px;
  border-top: 1px solid #edf1ef;
  font-size: 11px;
  text-decoration: none;
}

.recent-panel {
  overflow: hidden;
}

.recent-heading {
  padding: 20px 22px 14px;
}

.resource-code {
  color: #58716a;
  font-family: "SFMono-Regular", Consolas, monospace;
  font-size: 12px;
}

.recent-name {
  color: #2b433d;
  font-size: 12px;
  font-weight: 600;
}

@media (max-width: 1200px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .analysis-grid {
    grid-template-columns: 1fr;
  }

  .status-summary {
    min-height: 190px;
  }
}

@media (max-width: 620px) {
  .overview-heading {
    align-items: flex-start;
  }

  .overview-heading h2 {
    font-size: 21px;
  }

  .overview-heading p,
  .refresh-area > span {
    display: none;
  }

  .stat-grid {
    gap: 12px;
  }

  .stat-card {
    padding: 16px;
  }

  .stat-note {
    display: none;
  }

  .stat-value {
    font-size: 25px;
  }

  .category-panel,
  .status-panel {
    padding: 18px;
  }
}
</style>
