<template>
  <div class="admin-dashboard">
    <div class="page-header">
      <div>
        <h2>系统首页</h2>

      </div>
      <div class="header-meta">
        <div class="page-header__badge">实时统计</div>
        <div class="page-header__time">更新时间：{{ lastUpdated }}</div>
      </div>
    </div>

    <div class="card-grid">
      <el-card v-for="item in cards" :key="item.label" class="stat-card" shadow="hover">
        <div class="card-chip">{{ item.label }}</div>
        <div class="card-value">{{ item.value }}</div>
        <div class="card-label">平台概览</div>
      </el-card>
    </div>

    <div class="chart-grid">
      <el-card class="chart-card" shadow="hover">
        <div slot="header" class="chart-header">歌曲类别分布（柱状图）</div>
        <div v-if="!songCategoryData.length" class="empty-state">暂无歌曲类别数据</div>
        <div v-else class="bar-list">
          <div v-for="(item, index) in songCategoryData" :key="item.label + index" class="bar-item">
            <div class="bar-value">{{ item.value }}</div>
            <div class="bar-track">
              <div
                class="bar-fill"
                :style="{ height: barHeight(item.value, songCategoryMax) + '%', background: barColor(index) }"
              />
            </div>
            <div class="bar-label" :title="item.label">{{ item.label }}</div>
          </div>
        </div>
      </el-card>

      <el-card class="chart-card" shadow="hover">
        <div slot="header" class="chart-header">歌手性别比例（饼状图）</div>
        <div v-if="singerTotal <= 0" class="empty-state">暂无歌手数据</div>
        <div v-else class="pie-layout">
          <div class="pie-chart" :style="pieStyle" />
          <div class="pie-legend">
            <div
              v-for="(item, index) in singerGenderData"
              :key="item.label + index"
              class="legend-item"
            >
              <span class="legend-dot" :style="{ background: pieColor(index) }" />
              <span class="legend-name">{{ item.label }}</span>
              <span class="legend-value">{{ item.value }}（{{ piePercent(item.value) }}%）</span>
            </div>
          </div>
        </div>
      </el-card>

      <el-card class="chart-card chart-card--pie" shadow="hover">
        <div slot="header" class="chart-header">频谱选择数量（柱状图）</div>
        <div v-if="!spectrumData.length" class="empty-state">暂无频谱选择数据</div>
        <div v-else class="bar-list">
          <div v-for="(item, index) in spectrumData" :key="item.type" class="bar-item">
            <div class="bar-value">{{ item.value }}</div>
            <div class="bar-track">
              <div
                class="bar-fill"
                :style="{ height: barHeight(item.value, spectrumMax) + '%', background: barColor(index + 2) }"
              />
            </div>
            <div class="bar-label" :title="item.label">{{ item.label }}</div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { getAdminDashboardDistribution } from '@/api/index';

export default {
  name: 'AdminInfoPage',
  data() {
    return {
      cards: [
        { key: 'consumerCount', label: '用户总数', value: 0 },
        { key: 'songCount', label: '歌曲总数', value: 0 },
        { key: 'singerCount', label: '歌手总数', value: 0 },
        { key: 'songListCount', label: '歌单总数', value: 0 }
      ],
      songCategoryData: [],
      spectrumData: [],
      singerGenderData: [],
      spectrumNameList: ['无频谱', '霓虹竖条', '圆形辐射', '粒子音场', '频谱隧道', '频谱瀑布', '心跳波形', '螺旋星系'],
      lastUpdated: '--',
      refreshTimer: null
    };
  },
  computed: {
    songCategoryMax() {
      return this.maxValue(this.songCategoryData);
    },
    spectrumMax() {
      return this.maxValue(this.spectrumData);
    },
    singerTotal() {
      return this.singerGenderData.reduce((total, item) => total + item.value, 0);
    },
    pieStyle() {
      if (this.singerTotal <= 0) {
        return { background: '#e2e8f0' };
      }
      let currentValue = 0;
      const parts = this.singerGenderData.map((item, index) => {
        const startDeg = (currentValue / this.singerTotal) * 360;
        currentValue += item.value;
        const endDeg = (currentValue / this.singerTotal) * 360;
        return `${this.pieColor(index)} ${startDeg}deg ${endDeg}deg`;
      });
      return { background: `conic-gradient(${parts.join(',')})` };
    }
  },
  methods: {
    fetchDashboardData() {
      getAdminDashboardDistribution()
        .then((res) => {
          const payload = (res && res.data) || {};
          const overview = payload.overview || {};

          this.cards = this.cards.map((item) => ({
            ...item,
            value: Number(overview[item.key] || 0)
          }));

          this.songCategoryData = this.normalizeDistribution(payload.songCategoryDistribution);
          this.singerGenderData = this.normalizeDistribution(payload.singerGenderDistribution);
          this.spectrumData = this.normalizeSpectrumDistribution(payload.spectrumSelectionDistribution);
          this.lastUpdated = payload.generatedAt || this.formatNow();
        })
        .catch(() => {
          this.lastUpdated = this.formatNow();
        });
    },
    normalizeDistribution(list) {
      if (!Array.isArray(list)) {
        return [];
      }
      return list
        .map((item) => ({
          label: this.displayLabel(item && item.label),
          value: Number((item && item.value) || 0)
        }))
        .filter((item) => item.value >= 0);
    },
    displayLabel(label) {
      if (!label) {
        return '未分类';
      }
      const labelMap = {
        Uncategorized: '未分类',
        Female: '女',
        Male: '男',
        Group: '组合',
        Unknown: '未知'
      };
      return labelMap[label] || label;
    },
    normalizeSpectrumDistribution(list) {
      const valueMap = {};

      if (Array.isArray(list)) {
        list.forEach((item) => {
          const type = Number(item && item.type);
          if (Number.isNaN(type)) {
            return;
          }
          valueMap[type] = Number((item && item.value) || 0);
        });
      }

      return this.spectrumNameList.map((defaultLabel, type) => ({
        type,
        label: defaultLabel,
        value: Number(valueMap[type] || 0)
      }));
    },
    maxValue(list) {
      return list.reduce((max, item) => Math.max(max, item.value), 0);
    },
    barHeight(value, max) {
      if (!max || value <= 0) {
        return 0;
      }
      const ratio = Math.round((value / max) * 100);
      return Math.max(8, ratio);
    },
    barColor(index) {
      const colors = ['#2563eb', '#14b8a6', '#f97316', '#ec4899', '#8b5cf6', '#10b981', '#f43f5e', '#0ea5e9'];
      return colors[index % colors.length];
    },
    pieColor(index) {
      const colors = ['#2563eb', '#f97316', '#10b981', '#8b5cf6', '#ec4899'];
      return colors[index % colors.length];
    },
    piePercent(value) {
      if (this.singerTotal <= 0) {
        return '0.0';
      }
      return ((value / this.singerTotal) * 100).toFixed(1);
    },
    formatNow() {
      const date = new Date();
      const pad = (value) => String(value).padStart(2, '0');
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
    }
  },
  mounted() {
    this.fetchDashboardData();
    this.refreshTimer = setInterval(() => {
      this.fetchDashboardData();
    }, 10000);
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
      this.refreshTimer = null;
    }
  }
};
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 24px 28px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.92), rgba(239, 246, 255, 0.9));
}

.page-header h2 {
  margin: 0;
  font-size: 30px;
  color: #0f172a;
}

.page-header p {
  margin: 10px 0 0;
  color: #64748b;
}

.header-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.page-header__badge {
  padding: 10px 14px;
  border-radius: 999px;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 13px;
  font-weight: 700;
}

.page-header__time {
  font-size: 12px;
  color: #64748b;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.stat-card {
  border-radius: 24px;
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.card-chip {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
}

.card-value {
  margin-top: 18px;
  font-size: 42px;
  font-weight: 700;
  color: #0f172a;
}

.card-label {
  margin-top: 8px;
  color: #64748b;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
}

.chart-card {
  border-radius: 24px;
  border: 1px solid rgba(148, 163, 184, 0.16);
  min-height: 340px;
}

.chart-card--pie {
  grid-column: span 2;
}

.chart-header {
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.empty-state {
  min-height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

.bar-list {
  height: 250px;
  display: flex;
  align-items: flex-end;
  gap: 12px;
  overflow-x: auto;
  padding: 6px 2px 0;
}

.bar-item {
  width: 64px;
  flex-shrink: 0;
  text-align: center;
}

.bar-value {
  margin-bottom: 8px;
  font-size: 12px;
  color: #334155;
}

.bar-track {
  height: 180px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  background: transparent;
}

.bar-fill {
  width: 28px;
  border-radius: 10px 10px 0 0;
  transition: height 0.4s ease;
}

.bar-label {
  margin-top: 10px;
  font-size: 12px;
  color: #475569;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pie-layout {
  min-height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 42px;
}

.pie-chart {
  width: 220px;
  height: 220px;
  border-radius: 50%;
  box-shadow: inset 0 0 0 1px rgba(148, 163, 184, 0.18);
}

.pie-legend {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-name {
  min-width: 54px;
  font-size: 13px;
  color: #334155;
}

.legend-value {
  font-size: 13px;
  color: #64748b;
}

@media (max-width: 1200px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }

  .chart-card--pie {
    grid-column: span 1;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
  }

  .header-meta {
    align-items: flex-start;
  }

  .pie-layout {
    flex-direction: column;
    gap: 24px;
  }
}
</style>
