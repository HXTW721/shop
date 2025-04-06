<template>
  <div class="video-management-container">
    <div class="header-section">
      <h1 class="page-title">历史成绩</h1>
      <div class="glow-effect"></div>
    </div>

    <div class="table-wrapper">
      <el-table
        class="sci-fi-table"
        border
        :span-method="objectSpanMethod"
        :data="filteredData"
        style="width: 100%"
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
            <el-tag
              :type="getScoreTagType(row.score)"
              effect="dark"
              class="score-tag"
            >
              {{ row.score }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="252"
          align="center"
          header-align="center"
        >
          <template #header>
            <el-input
              v-model="search"
              size="small"
              placeholder="搜索学号/姓名"
              class="search-input"
              prefix-icon="el-icon-search"
              clearable
            />
          </template>
          <template #default="{row}">
            <div class="action-buttons">
              <el-button
                size="small"
                type="info"
                class="action-btn time-btn"
              >
                <i class="el-icon-time"></i> {{ row.createTime }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import { getHistory } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
    }
  },
  computed: {
    filteredData() {
      return this.tableData.filter(
        data => !this.search ||
          data.name.toLowerCase().includes(this.search.toLowerCase()) ||
          data.uid.toLowerCase().includes(this.search.toLowerCase())
      )
    }
  },
  mounted() {
    this.getHistory()
  },
  methods: {
    async getHistory() {
      try {
        const token = JSON.parse(window.sessionStorage.getItem('token'))
        const form = {
          uid: token[0].uid,
        }
        this.tableData = await getHistory(form)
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
    getScoreTagType(score) {
      if (score >= 4) return 'success'
      if (score >= 2) return 'warning'
      return 'danger'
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
.video-management-container {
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

  /* 滚动条样式 */
  &::-webkit-scrollbar {
    width: 10px;
    height: 10px;
    background-color: rgba(16, 28, 40, 0.8);
  }

  &::-webkit-scrollbar-thumb {
    background: linear-gradient(45deg, #4db6ac, #357f8a);
    border-radius: 5px;
    border: 2px solid rgba(76, 182, 172, 0.3);
    box-shadow:
      inset 0 0 6px rgba(0, 0, 0, 0.3),
      0 0 10px rgba(76, 182, 172, 0.2);

    &:hover {
      background: linear-gradient(45deg, #5dc6bc, #458f9a);
      box-shadow: 0 0 12px rgba(76, 182, 172, 0.4);
    }

    &:active {
      background: linear-gradient(45deg, #3da69c, #256f7a);
    }
  }

  &::-webkit-scrollbar-track {
    background: rgba(16, 28, 40, 0.8);
    border-radius: 5px;
    box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.2);
  }

  &::-webkit-scrollbar-corner {
    background: rgba(16, 28, 40, 0.8);
  }

  scrollbar-width: thin;
  scrollbar-color: #4db6ac rgba(16, 28, 40, 0.8);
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

.table-wrapper {
  position: relative;
  z-index: 1;
  background: rgba(26, 42, 58, 0.8);
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
}

.sci-fi-table {
  background: transparent;
  border-color: rgba(76, 182, 172, 0.3);

  /* 统一滚动条样式 */
  ::v-deep .el-table__body-wrapper {
    &::-webkit-scrollbar {
      width: 10px;
      height: 10px;
      background-color: rgba(16, 28, 40, 0.8);
    }

    &::-webkit-scrollbar-thumb {
      background: linear-gradient(45deg, #4db6ac, #357f8a);
      border-radius: 5px;
      border: 2px solid rgba(76, 182, 172, 0.3);
      box-shadow:
        inset 0 0 6px rgba(0, 0, 0, 0.3),
        0 0 10px rgba(76, 182, 172, 0.2);

      &:hover {
        background: linear-gradient(45deg, #5dc6bc, #458f9a);
        box-shadow: 0 0 12px rgba(76, 182, 172, 0.4);
      }

      &:active {
        background: linear-gradient(45deg, #3da69c, #256f7a);
      }
    }

    &::-webkit-scrollbar-track {
      background: rgba(16, 28, 40, 0.8);
      border-radius: 5px;
      box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.2);
    }

    &::-webkit-scrollbar-corner {
      background: rgba(16, 28, 40, 0.8);
    }

    scrollbar-width: thin;
    scrollbar-color: #4db6ac rgba(16, 28, 40, 0.8);
  }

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

.search-input {
  ::v-deep .el-input__inner {
    background: rgba(255, 255, 255, 0.1);
    border-color: rgba(76, 182, 172, 0.3);
    color: #fff;

    &::placeholder {
      color: rgba(255, 255, 255, 0.5);
    }

    &:focus {
      border-color: #4db6ac;
      box-shadow: 0 0 8px rgba(76, 182, 172, 0.5);
    }
  }
}

.score-tag {
  border: none;
  min-width: 40px;
  text-align: center;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  justify-content: center;
}

.time-btn {
  background: linear-gradient(135deg, #909399, #6b6d70);
  border: none;
  border-radius: 4px;
  font-weight: bold;
  transition: all 0.3s;
  padding: 8px 15px;

  i {
    margin-right: 5px;
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  }

  &:active {
    transform: translateY(0);
  }
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .table-wrapper {
    padding: 10px;
  }
}
</style>