<template>
  <div class="video-management-container">
    <div class="header-section">
      <h1 class="page-title">学生信息</h1>
      <div class="glow-effect"></div>
    </div>

    <div class="table-wrapper">
      <el-table
        class="sci-fi-table"
        :data="filteredData"
        style="width: 100%"
      >
        <el-table-column
          label="学号"
          prop="uid"
          width="200"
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
          width="200"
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
          width="200"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">性别</span>
          </template>
        </el-table-column>

        <el-table-column
          label="年龄"
          prop="age"
          width="200"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">年龄</span>
          </template>
        </el-table-column>

        <el-table-column
          label="操作"
          width="235"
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
            <el-button
              size="small"
              type="success"
              class="action-btn view-btn"
              @click="cat(row)"
            >
              <i class="el-icon-document"></i> 查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      title="学生报告"
      :visible.sync="dialogReport"
      width="80%"
      top="5vh"
      custom-class="report-dialog"
      @closed="reportName = ''"
    >
      <div class="report-container">
        <iframe
          :src="baseUrl + '/' + reportName"
          frameborder="0"
          class="report-frame"
        ></iframe>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudent } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
      dialogReport: false,
      baseUrl: '',
      reportName: '',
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
    this.getStudent()
  },
  methods: {
    async getStudent() {
      try {
        const token = JSON.parse(window.sessionStorage.getItem('token'))
        const form = {
          uid: token[0].uid,
        }
        this.tableData = await getStudent(form)
      } catch (error) {
        this.errorMessage('获取学生信息失败')
        console.error(error)
      }
    },
    cat(row) {
      this.dialogReport = true
      this.baseUrl = window.location.origin
      this.reportName = row.uid + '.html'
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

.action-btn {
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

.view-btn {
  background: linear-gradient(135deg, #67c23a, #5a9e3a);

  &:hover {
    background: linear-gradient(135deg, #77d24a, #6aae4a);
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
    background: rgba(16, 28, 40, 0.9);
  }
}

.report-container {
  position: relative;
  height: 80vh;
}

.report-frame {
  width: 100%;
  height: 100%;
  border: none;
  background: #fff;
  border-radius: 6px;
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .table-wrapper {
    padding: 10px;
  }

  .report-dialog {
    width: 95% !important;
  }
}
</style>