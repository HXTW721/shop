<template>
  <div class="report-center-container">
    <div class="header-section">
      <h1 class="page-title">体质检测报告中心</h1>
      <div class="glow-line"></div>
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
        :data="filteredData"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column
          label="学号"
          prop="uid"
          width="175"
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
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">姓名</span>
          </template>
        </el-table-column>

        <el-table-column
          label="性别"
          prop="gender"
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">性别</span>
          </template>
          <template #default="{row}">
            <el-tag
              :type="row.gender === '男' ? 'primary' : 'danger'"
              effect="dark"
              class="gender-tag"
            >
              {{ row.gender }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="年龄"
          prop="age"
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">年龄</span>
          </template>
          <template #default="{row}">
            <el-tag effect="dark">
              {{ row.age }}岁
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="200"
          align="center"
          header-align="center"
          
        >
          <template #default="{row}">
            <div class="action-buttons">
              <el-button
                size="small"
                type="primary"
                class="action-btn generate-btn"
                @click.stop="report(row)"
                :loading="row.uid === generatingId"
              >
                <i class="el-icon-document-add"></i> 生成报告
              </el-button>
              <el-button
                size="small"
                type="success"
                class="action-btn view-btn"
                @click.stop="cat(row)"
                :disabled="!hasReport(row)"
              >
                <i class="el-icon-view"></i> 查看
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 报告查看对话框 -->
    <el-dialog
      :title="`${currentStudent.name} - 体质检测报告`"
      :visible.sync="dialogReport"
      width="90%"
      top="5vh"
      custom-class="report-dialog"
      @closed="reportName = ''"
    >
      <div class="report-viewer">
        <iframe
          v-if="reportName"
          :src="baseUrl + '/' + reportName"
          frameborder="0"
          class="report-iframe"
        ></iframe>
        <div v-else class="no-report">
          <i class="el-icon-warning"></i>
          <p>暂无报告数据</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudents, getStudent, getHistory, getCurrent, report } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
      student: [],
      last_results: [],
      current_results: [],
      dialogReport: false,
      baseUrl: window.location.origin,
      reportName: '',
      generatingId: '',
      currentStudent: {}
    }
  },
  computed: {
    filteredData() {
      return this.tableData.filter(
        data => !this.search ||
          data.uid.toLowerCase().includes(this.search.toLowerCase()) ||
          data.name.toLowerCase().includes(this.search.toLowerCase())
      )
    }
  },
  mounted() {
    this.getStudents()
  },
  methods: {
    async getStudents() {
      try {
        this.tableData = await getStudents()
      } catch (error) {
        this.errorMessage('获取学生数据失败')
        console.error(error)
      }
    },
    hasReport(row) {
      // 根据实际情况实现报告存在检查逻辑
      return true
    },
    async report(row) {
      try {
        this.generatingId = row.uid
        this.currentStudent = row

        const form = { uid: row.uid }
        let data = await getStudent(form)
        const height = data[0].height
        const weight = data[0].weight
        this.student = [[data[0].name, data[0].gender, data[0].age, row.uid]]

        data = await getHistory(form)
        this.last_results = [
          [
            height,
            weight,
            data[0].count,
            data[1].count,
            data[2].count,
            data[3].count,
            data[4].count,
            data[5].count,
          ],
        ]

        data = await getCurrent(form)
        this.current_results = [
          [
            height,
            weight,
            data[0].count,
            data[1].count,
            data[2].count,
            data[3].count,
            data[4].count,
            data[5].count,
          ],
        ]
        const scores = [[data[0].score, data[1].score, data[2].score, data[3].score, data[4].score, data[5].score]]

        const physical_items = [['height', 'weight', 'pull-up', 'push-up', 'sit-up', 'walk', 'squat', 'jump']]
        const scoreReference = [[[175, 70, 12, 25, 60, 10, 25, 140]], [[160, 48, 6, 12, 30, 10, 12, 100]]]

        const reportData = [this.student, this.last_results, this.current_results, physical_items, scores, scoreReference]

        await report(reportData)
        this.successMessage('报告生成成功')
        this.generatingId = ''
      } catch (error) {
        this.errorMessage('报告生成失败')
        console.error(error)
        this.generatingId = ''
      }
    },
    cat(row) {
      this.dialogReport = true
      this.currentStudent = row
      this.reportName = `${row.uid}.html`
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
.report-center-container {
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

  .glow-line {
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
  padding: 20px 88px;
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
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

.gender-tag {
  border: none;
  min-width: 40px;
  text-align: center;
  font-weight: bold;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
}

.action-btn {
  border: none;
  border-radius: 4px;
  font-weight: bold;
  transition: all 0.3s;
  padding: 8px 12px;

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

.generate-btn {
  background: linear-gradient(135deg, #409EFF, #3375b9);

  &:hover {
    background: linear-gradient(135deg, #50aeff, #4385c9);
  }
}

.view-btn {
  background: linear-gradient(135deg, #67C23A, #529b2e);

  &:hover {
    background: linear-gradient(135deg, #77d24a, #62ab3e);
  }

  &.is-disabled {
    background: rgba(255, 255, 255, 0.1);
    color: rgba(255, 255, 255, 0.5);
    cursor: not-allowed;

    &:hover {
      transform: none;
      box-shadow: none;
    }
  }
}

.report-dialog {
  background: rgba(26, 42, 58, 0.95);
  border: 1px solid rgba(76, 182, 172, 0.5);
  border-radius: 8px;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.5);

  ::v-deep .el-dialog__header {
    border-bottom: 1px solid rgba(76, 182, 172, 0.3);

    .el-dialog__title {
      color: #4db6ac;
      font-weight: bold;
    }

    .el-dialog__headerbtn {
      color: #aeb4b9;

      &:hover {
        color: #4db6ac;
      }
    }
  }

  ::v-deep .el-dialog__body {
    padding: 0;
    height: calc(100vh - 110px);
  }
}

.report-viewer {
  position: relative;
  width: 100%;
  height: 100%;
}

.report-iframe {
  width: 100%;
  height: 100%;
  min-height: 600px;
  background: #fff;
}

.no-report {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #f56c6c;
  font-size: 18px;

  i {
    font-size: 50px;
    margin-bottom: 20px;
  }
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .table-controls {
    justify-content: center;
  }

  .search-input {
    width: 100%;
  }

  .action-buttons {
    flex-direction: column;
    gap: 5px;
  }

  .report-dialog {
    width: 95% !important;
  }
}
</style>