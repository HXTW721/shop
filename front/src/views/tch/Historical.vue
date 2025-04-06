<template>
  <div class="history-score-container">
    <div class="header-section">
      <h1 class="page-title">历史成绩</h1>
      <div class="glow-effect"></div>
    </div>

    <div class="table-controls">
      <el-input
        v-model="search"
        size="medium"
        placeholder="搜索学号/姓名"
        class="search-input"
        prefix-icon="el-icon-search"
        clearable
      />
    </div>

    <div class="table-wrapper">
      <el-table
        class="sci-fi-table"
        border
        :span-method="objectSpanMethod"
        :data="filteredData"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column
          label="学号"
          prop="uid"
          width="240"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">学号</span>
          </template>
        </el-table-column>

        <el-table-column
          label="姓名"
          prop="name"
          width="240"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">姓名</span>
          </template>
        </el-table-column>

        <el-table-column
          label="视频类型"
          prop="type"
          width="240"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">视频类型</span>
          </template>
          <template #default="{row}">
            <el-tag :type="getVideoTypeTag(row.type)" effect="dark">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="计数"
          prop="count"
          width="240"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">计数</span>
          </template>
          <template #default="{row}">
            <el-progress
              :percentage="(row.count / maxCount) * 100"
              :show-text="false"
              :color="getProgressColor(row.count)"
            />
            <span class="count-text">{{ row.count }}</span>
          </template>
        </el-table-column>

        <el-table-column
          label="分数"
          prop="score"
          width="240"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">分数</span>
          </template>
          <template #default="{row}">
            <div class="score-display">
              <el-rate
                v-model="row.score"
                disabled
                :max="5"
                :colors="['#F56C6C', '#F56C6C', '#E6A23C', '#67C23A', '#4db6ac']"
                disabled-void-color="#304156"
              />
              <span class="score-text">{{ row.score }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column
          label="创建时间"
          prop="createTime"
          width="238"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">创建时间</span>
          </template>
          <template #default="{row}">
            <el-tooltip :content="row.createTime" placement="top">
              <span class="time-text">{{ formatTime(row.createTime) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="stats-footer">
      <div class="stat-card">
        <div class="stat-title">平均分数</div>
        <div class="stat-value">{{ averageScore.toFixed(1) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">最高分数</div>
        <div class="stat-value">{{ maxScore }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-title">总记录数</div>
        <div class="stat-value">{{ tableData.length }}</div>
      </div>
    </div>
  </div>
</template>

<script>
import { getHistories } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
      maxCount: 0 // 用于计算进度条最大值
    }
  },
  computed: {
    filteredData() {
      return this.tableData.filter(
        data => !this.search ||
          data.name.toLowerCase().includes(this.search.toLowerCase()) ||
          data.uid.toLowerCase().includes(this.search.toLowerCase())
      )
    },
    averageScore() {
      if (this.tableData.length === 0) return 0
      const sum = this.tableData.reduce((acc, cur) => acc + parseFloat(cur.score), 0)
      return sum / this.tableData.length
    },
    maxScore() {
      if (this.tableData.length === 0) return 0
      return Math.max(...this.tableData.map(item => parseFloat(item.score)))
    }
  },
  mounted() {
    this.getHistories()
  },
  methods: {
    async getHistories() {
      try {
        this.tableData = await getHistories()
        // 计算最大计数用于进度条
        this.maxCount = Math.max(...this.tableData.map(item => item.count), 10)
      } catch (error) {
        this.errorMessage('获取历史成绩失败')
        console.error(error)
      }
    },
    objectSpanMethod({ row, column, rowIndex, columnIndex }) {
      if ([0, 1].includes(columnIndex)) {
        if (rowIndex % 6 === 0) {
          return { rowspan: 6, colspan: 1 }
        }
        return { rowspan: 0, colspan: 0 }
      }
    },
    getVideoTypeTag(type) {
      const typeMap = {
        '动作练习': 'primary',
        '理论测试': 'success',
        '综合评估': 'warning',
        '其他': 'info'
      }
      return typeMap[type] || 'info'
    },
    getProgressColor(count) {
      const percentage = (count / this.maxCount) * 100
      if (percentage >= 80) return '#4db6ac'
      if (percentage >= 50) return '#67C23A'
      if (percentage >= 30) return '#E6A23C'
      return '#F56C6C'
    },
    formatTime(time) {
      if (!time) return ''
      return time.split(' ')[0] // 只显示日期部分
    },
    handleRowClick(row) {
      // 行点击效果
    },
    successMessage(msg) {
      this.$message({
        message: msg,
        type: 'success',
        center: true,
        duration: 1500,
        customClass: 'sci-fi-message'
      })
    },
    errorMessage(msg) {
      this.$message({
        message: msg,
        type: 'error',
        center: true,
        duration: 1500,
        customClass: 'sci-fi-message'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.history-score-container {
  padding: 20px;
  background: linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%);
  min-height: 100%;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background:
      radial-gradient(circle at 20% 30%, rgba(76, 182, 172, 0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 70%, rgba(76, 182, 172, 0.1) 0%, transparent 50%);
    animation: float 15s ease-in-out infinite alternate;
    z-index: 0;
  }
}

@keyframes float {
  0% { transform: translate(0, 0); }
  50% { transform: translate(-50px, -30px); }
  100% { transform: translate(50px, 30px); }
}

.header-section {
  position: relative;
  margin-bottom: 30px;
  padding: 20px 0;
  text-align: center;

  .page-title {
    color: #4db6ac;
    font-size: 28px;
    margin: 0;
    position: relative;
    display: inline-block;
    text-shadow: 0 0 10px rgba(76, 182, 172, 0.5);
  }

  .glow-effect {
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 200px;
    height: 2px;
    background: linear-gradient(90deg, transparent, #4db6ac, transparent);
    animation: glow 3s infinite;
  }
}

@keyframes glow {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.table-controls {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.search-input {
  width: 300px;

  ::v-deep .el-input__inner {
    background: rgba(255, 255, 255, 0.1);
    border-color: rgba(76, 182, 172, 0.3);
    color: #fff;
    border-radius: 20px;

    &::placeholder {
      color: rgba(255, 255, 255, 0.5);
    }

    &:focus {
      border-color: #4db6ac;
      box-shadow: 0 0 8px rgba(76, 182, 172, 0.5);
    }
  }
}

.table-wrapper {
  position: relative;
  z-index: 1;
  background: rgba(26, 42, 58, 0.8);
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
  margin-bottom: 20px;
}

.sci-fi-table {
  background: transparent;
  border-color: rgba(76, 182, 172, 0.3);

  ::v-deep .el-table__header-wrapper {
    th {
      background: rgba(16, 28, 40, 0.8);
      border-color: rgba(76, 182, 172, 0.3);

      .cell {
        color: #4db6ac;
        font-weight: bold;
      }
    }
  }

  ::v-deep .el-table__body-wrapper {
    tr {
      background: rgba(255, 255, 255, 0.05);

      &:hover td {
        background: rgba(76, 182, 172, 0.1) !important;
      }

      td {
        border-color: rgba(76, 182, 172, 0.2);
        color: #aeb4b9;
        transition: all 0.3s;
      }
    }
  }
}

.column-header {
  display: inline-block;
  padding: 5px 10px;
  border-radius: 4px;
  background: rgba(76, 182, 172, 0.1);
}

.count-text {
  display: inline-block;
  margin-left: 10px;
  font-weight: bold;
}

.score-display {
  display: flex;
  align-items: center;
  justify-content: center;

  .score-text {
    margin-left: 10px;
    font-weight: bold;
    color: #4db6ac;
  }
}

.time-text {
  cursor: default;
  transition: all 0.3s;

  &:hover {
    color: #4db6ac;
  }
}

.stats-footer {
  display: flex;
  justify-content: space-around;
  position: relative;
  z-index: 1;
}

.stat-card {
  background: rgba(26, 42, 58, 0.8);
  border-radius: 8px;
  padding: 20px;
  width: 30%;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
  }
}

.stat-title {
  color: #aeb4b9;
  font-size: 14px;
  margin-bottom: 10px;
}

.stat-value {
  color: #4db6ac;
  font-size: 24px;
  font-weight: bold;
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .table-controls {
    justify-content: center;
  }

  .search-input {
    width: 100%;
  }

  .stats-footer {
    flex-direction: column;
    align-items: center;
    gap: 15px;
  }

  .stat-card {
    width: 80%;
  }
}
/* 在现有样式基础上添加以下内容 */
.table-wrapper {
  // 添加边缘发光效果
  box-shadow: 0 0 30px rgba(76, 182, 172, 0.2);

  // 自定义滚动条容器
  ::-webkit-scrollbar {
    width: 10px;
    height: 10px;
    background: transparent;
  }

  ::-webkit-scrollbar-track {
    background: rgba(16, 24, 39, 0.8);
    border-radius: 5px;
    box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.3);
  }

  ::-webkit-scrollbar-thumb {
    background: linear-gradient(
      45deg,
      rgba(76, 182, 172, 0.8),
      rgba(98, 114, 164, 0.8)
    );
    border-radius: 5px;
    border: 2px solid rgba(76, 182, 172, 0.3);
    position: relative;
    overflow: hidden;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

    &::after {
      content: '';
      position: absolute;
      top: -50%;
      left: -50%;
      width: 200%;
      height: 200%;
      background: linear-gradient(
        45deg,
        transparent 25%,
        rgba(255, 255, 255, 0.1) 50%,
        transparent 75%
      );
      animation: scrollGlow 2s linear infinite;
    }

    &:hover {
      transform: scale(1.1);
      box-shadow: 0 0 15px rgba(76, 182, 172, 0.5);
    }

    &:active {
      background: linear-gradient(
        45deg,
        rgba(76, 182, 172, 1),
        rgba(98, 114, 164, 1)
      );
    }
  }
}

@keyframes scrollGlow {
  0% { transform: translateX(-25%) rotate(45deg); }
  100% { transform: translateX(25%) rotate(45deg); }
}

// 针对Element表格的特殊处理
::v-deep .el-table__body-wrapper {
  &::-webkit-scrollbar {
    height: 12px;
  }

  &::-webkit-scrollbar-thumb {
    background: linear-gradient(
      90deg,
      rgba(76, 182, 172, 0.8) 30%,
      rgba(98, 114, 164, 0.8) 100%
    );
    border-radius: 6px 6px 0 0;
  }
}

// 横向滚动条容器样式
::v-deep .el-table__body-wrapper {
  &::-webkit-scrollbar-track {
    background: rgba(16, 24, 39, 0.9);
    border-radius: 6px 6px 0 0;
  }
}

// 滚动条角落样式
.table-wrapper ::-webkit-scrollbar-corner {
  background: rgba(16, 24, 39, 0.9);
  border-radius: 0 0 6px 0;
}
</style>