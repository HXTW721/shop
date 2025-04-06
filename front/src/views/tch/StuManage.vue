<template>
  <div class="student-management-container">
    <div class="header-section">
      <h1 class="page-title">学生管理</h1>
      <div class="glow-line"></div>
    </div>

    <div class="action-bar">
      <el-button
        size="medium"
        type="primary"
        class="add-btn"
        @click="open"
      >
        <i class="el-icon-plus"></i> 添加学生
      </el-button>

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
        :class="['sci-fi-table', 'custom-dark-table', isMobile ? 'mobile-card-view' : '']"
        border
        :data="filteredData"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column
          label="学号"
          prop="uid"
          :width="isMobile ? null : '175'"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">学号</span>
          </template>
          <template #default="{row}">
            <span :data-label="isMobile ? '学号:' : ''" :class="isMobile ? 'mobile-cell-content' : ''">{{row.uid}}</span>
          </template>
        </el-table-column>

        <el-table-column
          label="创建时间"
          prop="createTime"
          :width="isMobile ? null : '204'"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">创建时间</span>
          </template>
          <template #default="{row}">
            <span :data-label="isMobile ? '创建时间:' : ''" :class="isMobile ? 'mobile-cell-content' : ''">{{row.createTime}}</span>
          </template>
        </el-table-column>

        <el-table-column
          label="姓名"
          prop="name"
          :width="isMobile ? null : '175'"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">姓名</span>
          </template>
          <template #default="{row}">
            <span :data-label="isMobile ? '姓名:' : ''" :class="isMobile ? 'mobile-cell-content' : ''">{{row.name}}</span>
          </template>
        </el-table-column>

        <el-table-column
          label="性别"
          prop="gender"
          :width="isMobile ? null : '175'"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">性别</span>
          </template>
          <template #default="{row}">
            <span :data-label="isMobile ? '性别:' : ''" :class="isMobile ? 'mobile-cell-content' : ''">
              <el-tag
                :type="row.gender === '男' ? 'primary' : 'danger'"
                effect="dark"
                class="gender-tag"
              >
                {{ row.gender }}
              </el-tag>
            </span>
          </template>
        </el-table-column>
        
        <el-table-column
          v-if="!isMobile"
          label="年龄"
          prop="age"
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">年龄</span>
          </template>
        </el-table-column>

        <el-table-column
          v-if="!isMobile"
          label="身高(cm)"
          prop="height"
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">身高</span>
          </template>
        </el-table-column>

        <el-table-column
          v-if="!isMobile"
          label="体重(kg)"
          prop="weight"
          width="175"
          align="center"
          header-align="center"
        >
          <template #header>
            <span class="column-header">体重</span>
          </template>
        </el-table-column>
        
        <!-- 移动端显示详情按钮 -->
        <el-table-column 
          v-if="isMobile"
          label="操作"
          align="center"
          header-align="center"
        >
          <template #default="{row}">
            <span :data-label="isMobile ? '操作:' : ''" :class="isMobile ? 'mobile-cell-content' : ''">
              <el-button type="primary" size="mini" @click.stop="handleRowClick(row)">
                查看详情
              </el-button>
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>


    <!-- 学生信息对话框 -->
    <el-dialog
      :title="method === 'add' ? '添加学生' : '编辑学生'"
      :visible.sync="dialogFormVisible"
      width="650px"
      custom-class="student-dialog"
      :modal-append-to-body="true"
      :append-to-body="true"
      :close-on-click-modal="false"
      @closed="form = {}"
      @opened="handleDialogOpened"
    >
      <el-form :model="form" label-position="top">
        <!-- 操作按钮区域 -->
        <div class="form-action-buttons" v-if="method === 'update'">
          <div class="action-header">
            <span class="action-title">学生操作</span>
          </div>
          <el-button
            size="small"
            type="danger"
            class="action-btn delete-btn"
            @click="del(form)"
          >
            <i class="el-icon-delete"></i> 删除该学生
          </el-button>
        </div>
        
        <el-divider v-if="method === 'update'" content-position="left">学生信息</el-divider>
      
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号" required>
              <el-input
                v-model="form.uid"
                placeholder="请输入学号"
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" required>
              <el-input
                v-model="form.name"
                placeholder="请输入姓名"
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" required>
              <el-select
                v-model="form.gender"
                placeholder="请选择性别"
                class="form-input"
              >
                <el-option label="男" value="男"></el-option>
                <el-option label="女" value="女"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年龄" required>
              <el-input-number
                v-model="form.age"
                :min="1"
                :max="100"
                controls-position="right"
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身高(cm)" required>
              <el-input-number
                v-model="form.height"
                :min="50"
                :max="250"
                :step="1"
                controls-position="right"
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)" required>
              <el-input-number
                v-model="form.weight"
                :min="20"
                :max="200"
                :step="0.5"
                :precision="1"
                controls-position="right"
                class="form-input"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" required>
              <el-input
                v-model="form.password"
                placeholder="请输入密码"
                type="password"
                show-password
                class="form-input"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button
          class="cancel-btn"
          @click="dialogFormVisible = false"
        >
          取 消
        </el-button>
        <el-button
          type="primary"
          class="confirm-btn"
          @click="commit(form)"
        >
          确 定
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudents, addStudent, updateStudent, deleteStudent } from '@/request/api'

export default {
  data() {
    return {
      tableData: [],
      search: '',
      dialogFormVisible: false,
      form: {
        uid: '',
        name: '',
        gender: '',
        age: null,
        password: '',
        height: null,
        weight: null,
      },
      method: '',
      isMobile: false,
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
    this.getStudents()
    this.checkMobile()
    window.addEventListener('resize', this.checkMobile)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.checkMobile)
  },
  methods: {
    checkMobile() {
      this.isMobile = window.innerWidth <= 768
    },
    async getStudents() {
      try {
        this.tableData = await getStudents()
      } catch (error) {
        this.errorMessage('获取学生数据失败')
        console.error(error)
      }
    },
    handleRowClick(row) {
      // 点击行时打开编辑对话框
      this.cat(row);
    },
    open() {
      this.dialogFormVisible = true
      this.method = 'add'
      this.form = {
        uid: '',
        name: '',
        gender: '',
        age: null,
        password: '',
        height: null,
        weight: null,
      }
    },
    cat(row) {
      this.dialogFormVisible = true
      this.method = 'update'
      this.form = {
        uid: row.uid,
        name: row.name,
        gender: row.gender,
        age: row.age,
        password: row.password,
        height: row.height,
        weight: row.weight,
      }
    },
    async add(form) {
      try {
        const data = await addStudent(form)
        this.dialogFormVisible = false
        this.successMessage(data.msg)
        this.getStudents()
      } catch (error) {
        this.errorMessage('添加学生失败')
        console.error(error)
      }
    },
    async update(form) {
      try {
        const data = await updateStudent(form)
        this.dialogFormVisible = false
        this.successMessage(data.msg)
        this.getStudents()
      } catch (error) {
        this.errorMessage('更新学生信息失败')
        console.error(error)
      }
    },
    commit(data) {
      if (!data.uid || !data.name || !data.gender || !data.password) {
        this.errorMessage('请填写完整信息')
        return
      }

      if (this.method === 'add') {
        this.add(data)
      } else if (this.method === 'update') {
        this.update(data)
      }
    },
    async del(row) {
      try {
        await this.$confirm('确定删除该学生吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          customClass: 'sci-fi-message-box'
        })

        const uid = { uid: row.uid }
        const data = await deleteStudent(uid)
        this.successMessage(data.msg)
        this.getStudents()
        
        // 如果是从表单中删除，关闭对话框
        if (this.dialogFormVisible) {
          this.dialogFormVisible = false
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.errorMessage('删除学生失败')
          console.error(error)
        }
      }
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
    handleDialogOpened() {
      // 对话框打开后，设置一个短暂的延时，确保DOM已经渲染完毕
      this.$nextTick(() => {
        // 找到第一个输入框并聚焦
        const firstInput = this.$el.querySelector('.el-form-item input');
        if (firstInput) {
          firstInput.focus();
        }
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.student-management-container {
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

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.add-btn {
  background: linear-gradient(135deg, #4db6ac, #357f8a);
  border: none;
  border-radius: 6px;
  padding: 10px 20px;
  font-weight: bold;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 15px rgba(76, 182, 172, 0.4);
  }

  i {
    margin-right: 5px;
  }
}

.search-input {
  width: 250px;

  ::v-deep .el-input__inner {
    background: rgba(255, 255, 255, 0.1);
    border-color: rgba(76, 182, 172, 0.3);
    color: #fff;
    border-radius: 6px;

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

.delete-btn {
  background: linear-gradient(135deg, #f56c6c, #c45656);
  color: white;

  &:hover {
    background: linear-gradient(135deg, #ff7c7c, #d46666);
  }
}

/* 统一滚动条样式 */
::v-deep * {
  &::-webkit-scrollbar {
    width: 10px;  /* 垂直滚动条宽度 */
    height: 10px; /* 水平滚动条高度 */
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

  /* 火狐浏览器样式 */
  scrollbar-width: thin;
  scrollbar-color: #4db6ac rgba(16, 28, 40, 0.8);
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

/* 添加全局对话框蒙层样式 */
::v-deep .el-dialog__wrapper {
  z-index: 2000 !important;
}

::v-deep .v-modal {
  z-index: 1999 !important;
}

.student-dialog {
  background: rgba(26, 42, 58, 0.95);
  border: 1px solid rgba(76, 182, 172, 0.5);
  border-radius: 10px;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.5);
  overflow: hidden;

  ::v-deep .el-dialog__header {
    background: rgba(16, 28, 40, 0.8);
    padding: 15px 20px;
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
    padding: 25px;
  }

  ::v-deep .el-form-item__label {
    color: #aeb4b9;
    font-weight: bold;
  }

  ::v-deep .el-input__inner,
  ::v-deep .el-select .el-input__inner,
  ::v-deep .el-input-number__decrease,
  ::v-deep .el-input-number__increase {
    background: rgba(255, 255, 255, 0.1);
    border-color: rgba(76, 182, 172, 0.3);
    color: #fff;

    &:focus {
      border-color: #4db6ac;
      box-shadow: 0 0 8px rgba(76, 182, 172, 0.5);
    }
  }

  ::v-deep .el-select-dropdown {
    background: rgba(26, 42, 58, 0.95);
    border: 1px solid rgba(76, 182, 172, 0.3);
  }

  ::v-deep .el-select-dropdown__item {
    color: #aeb4b9;

    &.selected {
      color: #4db6ac;
      background: rgba(76, 182, 172, 0.1);
    }

    &:hover {
      background: rgba(76, 182, 172, 0.1);
    }
  }
}

.dialog-footer {
  margin-top: 20px;
  text-align: right;
}

.cancel-btn {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: #aeb4b9;
  transition: all 0.3s;

  &:hover {
    background: rgba(255, 255, 255, 0.15);
    color: #fff;
  }
}

.confirm-btn {
  background: linear-gradient(135deg, #4db6ac, #357f8a);
  border: none;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 15px rgba(76, 182, 172, 0.4);
  }
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .action-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .search-input {
    width: 100%;
  }

  .table-wrapper {
    padding: 10px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 5px;
  }

  .student-dialog {
    width: 95% !important;
  }
}

.el-divider__text {
  color: #4db6ac;
  font-weight: bold;
  background-color: transparent;
}

.form-action-buttons {
  margin-bottom: 20px;
  padding: 15px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  border: 1px solid rgba(76, 182, 172, 0.3);
}

.action-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.action-title {
  font-size: 16px;
  font-weight: bold;
  color: #4db6ac;
}

.action-description {
  font-size: 14px;
  color: #aeb4b9;
}

.action-description strong {
  color: #fff;
}

/* 恢复表单输入宽度控制 */
.form-input {
  width: 100%;
}

/* 移动端适配样式 */
@media screen and (max-width: 768px) {
  .student-management-container {
    padding: 10px;
  }
  
  .action-bar {
    flex-direction: column;
    
    .add-btn {
      margin-bottom: 10px;
      width: 100%;
    }
    
    .search-input {
      width: 100%;
    }
  }
  
  .header-section {
    margin-bottom: 20px;
    
    .page-title {
      font-size: 24px;
    }
  }
  
  .table-wrapper {
    padding: 10px;
    overflow-x: auto;
  }
  
  .mobile-cell-content {
    display: flex;
    flex: 1;
    justify-content: flex-end;
  }
  
  /* 表单字段在移动端占据整行 */
  .el-form {
    .el-row .el-col {
      width: 100% !important;
    }
  }
}
</style>
