<template>
  <div class="video-management-container">
    <div class="header-section">
      <h1 class="page-title">视频列表</h1>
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
          label="视频类型"
          prop="type"
          width="200"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">视频类型</span>
          </template>
        </el-table-column>

        <el-table-column
          label="视频"
          prop="video"
          width="200"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">视频</span>
          </template>
          <template #default="{row}">
            <span :class="{'no-video': row.video === '未上传'}">
              {{ row.video }}
            </span>
          </template>
        </el-table-column>

        <el-table-column
          label="计数"
          prop="count"
          width="200"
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
          width="200"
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
          width="238"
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
                type="primary"
                class="action-btn view-btn"
                @click="cat(row)"
                :disabled="row.video === '未上传'"
              >
                <i class="el-icon-video-play"></i> 查看
              </el-button>
              <el-button
                size="small"
                type="success"
                class="action-btn upload-btn"
                @click="openUploadDialog(row)"
              >
                <i class="el-icon-upload"></i> 上传
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 上传对话框 -->
    <el-dialog
      title="上传视频"
      :visible.sync="dialogUpload"
      width="400px"
      custom-class="upload-dialog"
      :modal-append-to-body="true"
      :append-to-body="true"
      :close-on-click-modal="false"
      @opened="handleUploadDialogOpened"
    >
      <div class="upload-form">
        <input
          type="file"
          id="fileInput"
          class="file-input"
          @change="handleFileChange"
        />
        <el-button
          type="primary"
          class="confirm-btn"
          @click="uploadFile"
          :loading="uploading"
        >
          上传文件
        </el-button>
        <p class="upload-tip">
          <i class="el-icon-info"></i> 请选择要上传的视频文件
        </p>
      </div>
    </el-dialog>

    <!-- 视频查看对话框 -->
    <el-dialog
      title="视频预览"
      :visible.sync="dialogVisible"
      width="80%"
      top="5vh"
      custom-class="video-dialog"
      :modal-append-to-body="true"
      :append-to-body="true"
      :close-on-click-modal="false"
      @closed="path = null"
    >
      <div class="video-container">
        <video
          v-if="path"
          controls
          autoplay
          class="preview-video"
          :src="path"
        ></video>
        <div v-else class="no-video-message">
          <i class="el-icon-warning"></i>
          <p>没有可播放的视频</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getCurrent, uploadVideoRow, uploadVideo } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
      dialogUpload: false,
      dialogVisible: false,
      path: null,
      baseUrl: '',
      uploading: false,
      selectedFile: null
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
    this.getCurrent()
  },
  methods: {
    async getCurrent() {
      try {
        const token = JSON.parse(window.sessionStorage.getItem('token'))
        const form = {
          uid: token[0].uid,
        }
        this.tableData = await getCurrent(form)
      } catch (error) {
        this.errorMessage('获取视频数据失败')
        console.error(error)
      }
    },
    openUploadDialog(row) {
      this.dialogUpload = true
      this.selectedRow = row
    },
    handleFileChange(event) {
      this.selectedFile = event.target.files[0]
    },
    async uploadFile() {
      if (!this.selectedFile) {
        this.errorMessage('请先选择文件')
        return
      }

      this.uploading = true

      try {
        const form = {
          id: this.selectedRow.id,
          name: this.selectedRow.name,
          type: this.selectedRow.type,
        }
        await uploadVideoRow(form)

        const formData = new FormData()
        formData.append('file', this.selectedFile)

        const data = await uploadVideo(formData)
        this.successMessage(data.msg)
        this.dialogUpload = false
        this.getCurrent()
      } catch (error) {
        this.errorMessage('上传失败')
        console.error(error)
      } finally {
        this.uploading = false
      }
    },
    cat(row) {
      if (row.video !== '未上传') {
        this.baseUrl = window.location.origin
        this.path = `${this.baseUrl}/videos/${row.video}`
        this.dialogVisible = true
      } else {
        this.errorMessage('该学生未上传视频')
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
    },
    handleUploadDialogOpened() {
      // 对话框打开后，设置一个短暂的延时，确保DOM已经渲染完毕
      this.$nextTick(() => {
        // 找到文件上传输入框并聚焦
        const fileInput = this.$el.querySelector('#fileInput');
        if (fileInput) {
          fileInput.focus();
        }
      });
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

.no-video {
  color: rgba(255, 255, 255, 0.5);
  font-style: italic;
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
  gap: 10px;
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
  background: linear-gradient(135deg, #4db6ac, #357f8a);

  &:hover {
    background: linear-gradient(135deg, #5dc6bc, #458f9a);
  }
}

.upload-btn {
  background: linear-gradient(135deg, #67c23a, #5a9e3a);

  &:hover {
    background: linear-gradient(135deg, #77d24a, #6aae4a);
  }
}

.upload-dialog {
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
    padding: 20px;
  }
}

.upload-form {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.file-input {
  display: block;
  width: 100%;
  margin-bottom: 20px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px dashed rgba(76, 182, 172, 0.5);
  border-radius: 6px;
  color: #aeb4b9;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    border-color: #4db6ac;
    background: rgba(76, 182, 172, 0.1);
  }
}

.confirm-btn {
  width: 100%;
  background: linear-gradient(135deg, #4db6ac, #357f8a);
  border: none;
  font-weight: bold;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  }
}

.upload-tip {
  margin-top: 15px;
  color: #aeb4b9;
  font-size: 14px;

  i {
    color: #4db6ac;
    margin-right: 5px;
  }
}

.video-dialog {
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
  }
}

.video-container {
  position: relative;
  padding-bottom: 56.25%;
  height: 0;
  overflow: hidden;
}

.preview-video {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: #000;
}

.no-video-message {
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
  .table-wrapper {
    padding: 10px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 5px;
  }

  .video-dialog {
    width: 95% !important;
  }
}

/* 添加全局对话框蒙层样式 */
::v-deep .el-dialog__wrapper {
  z-index: 2000 !important;
}

::v-deep .v-modal {
  z-index: 1999 !important;
}
</style>