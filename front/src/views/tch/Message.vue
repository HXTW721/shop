<template>
  <div class="message-container">
    <div class="header-section">
      <h1 class="page-title">留言管理</h1>
      <div class="glow-effect"></div>
    </div>

    <div class="message-panel">
      <div class="students-list" :class="{'mobile-hidden': isMobileAndSelected}">
        <h3>学生列表</h3>
        <div class="search-box">
          <el-input
            v-model="searchText"
            placeholder="搜索学生姓名/学号"
            prefix-icon="el-icon-search"
            clearable
          ></el-input>
        </div>
        <div class="students-container" v-if="filteredStudents.length > 0">
          <div 
            v-for="student in filteredStudents" 
            :key="student.uid"
            :class="['student-item', selectedStudent && selectedStudent.uid === student.uid ? 'active' : '']"
            @click="selectStudent(student)"
          >
            <div class="student-info">
              <div class="student-name">{{ student.name }}</div>
              <div class="student-id">{{ student.uid }}</div>
            </div>
            <div class="unread-badge" v-if="getUnreadCount(student.uid) > 0">{{ getUnreadCount(student.uid) }}</div>
          </div>
        </div>
        <div class="no-students" v-else>
          <p>暂无学生信息</p>
        </div>
      </div>

      <div class="message-content" :class="{'mobile-full': isMobileAndSelected}">
        <div class="student-header" v-if="selectedStudent">
          <div class="selected-student-info">
            <template v-if="isMobile">
              <button class="back-button" @click="goBackToList">
                <i class="el-icon-arrow-left"></i>
              </button>
            </template>
            <h4>{{ selectedStudent.name }}</h4>
            <span>{{ selectedStudent.uid }}</span>
          </div>
        </div>

        <div class="message-window" v-if="selectedStudent">
          <div class="messages-container" ref="messagesContainer">
            <div v-if="messages.length === 0" class="no-messages">
              <p>暂无留言记录</p>
            </div>
            <div 
              v-for="(message, index) in messages" 
              :key="index" 
              :class="['message', message.senderType === 'teacher' ? 'sent' : 'received']"
            >
              <div class="message-content">
                {{ message.content }}
              </div>
              <div class="message-time">{{ formatTime(message.createTime) }}</div>
            </div>
          </div>

          <div class="message-input">
            <el-input
              type="textarea"
              :rows="3"
              placeholder="请输入回复内容..."
              v-model="messageContent"
              @keyup.enter.native="sendMessage"
            ></el-input>
            <el-button 
              type="primary" 
              @click="sendMessage" 
              :disabled="!messageContent.trim()"
              class="send-button"
            >
              发送
            </el-button>
          </div>
        </div>

        <div class="select-prompt" v-else>
          <div class="prompt-icon">
            <i class="el-icon-message"></i>
          </div>
          <p>请选择一位学生查看留言</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getStudents, getMessages, sendMessage, getUnreadCount } from '@/request/api'

export default {
  name: 'TeacherMessage',
  data() {
    return {
      students: [],
      selectedStudent: null,
      messages: [],
      messageContent: '',
      searchText: '',
      unreadCounts: {},
      teacher: null,
      refreshInterval: null,
      loadingStudents: false,
      loadingMessages: false,
      isMobile: false,
      isMobileAndSelected: false
    }
  },
  computed: {
    filteredStudents() {
      if (!this.searchText) {
        return this.students
      }
      
      const search = this.searchText.toLowerCase()
      return this.students.filter(student => 
        student.name.toLowerCase().includes(search) || 
        student.uid.toLowerCase().includes(search)
      )
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadStudents()
    this.loadUnreadCounts()
    
    // 设置定时刷新
    this.refreshInterval = setInterval(() => {
      this.loadUnreadCounts()
      if (this.selectedStudent) {
        this.loadMessages()
      }
    }, 10000)

    this.checkMobile()
    window.addEventListener('resize', this.checkMobile)
  },
  beforeDestroy() {
    // 清除定时器
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval)
    }
    
    window.removeEventListener('resize', this.checkMobile)
  },
  methods: {
    loadUserInfo() {
      const token = JSON.parse(window.sessionStorage.getItem('token'))
      if (token && token.length > 0) {
        this.teacher = {
          uid: token[0].uid,
          name: token[0].name
        }
      }
    },
    async loadStudents() {
      if (this.loadingStudents) return;
      this.loadingStudents = true;
      
      try {
        console.log('开始获取学生列表');
        const response = await getStudents();
        console.log('获取学生列表响应:', response);
        
        if (Array.isArray(response)) {
          this.students = response.map(student => ({
            uid: student.uid,
            name: student.name
          }));
          console.log('处理后的学生列表:', this.students);
        } else {
          console.error('获取学生列表响应不是数组:', response);
          this.errorMessage('获取学生列表失败');
        }
      } catch (error) {
        console.error('获取学生列表出错:', error);
        this.errorMessage('获取学生列表失败');
      } finally {
        this.loadingStudents = false;
      }
    },
    async loadUnreadCounts() {
      if (!this.teacher) return
      
      try {
        const params = {
          userId: this.teacher.uid
        }
        
        const response = await getUnreadCount(params)
        if (response && typeof response === 'object') {
          this.unreadCounts = response
        }
      } catch (error) {
        console.error('获取未读消息数量出错:', error)
      }
    },
    getUnreadCount(studentId) {
      return this.unreadCounts[studentId] || 0
    },
    checkMobile() {
      this.isMobile = window.innerWidth <= 768
      // 更新界面状态
      this.updateMobileLayout()
    },
    updateMobileLayout() {
      // 如果是移动端且已选择学生，则隐藏学生列表
      this.isMobileAndSelected = this.isMobile && this.selectedStudent !== null
    },
    selectStudent(student) {
      this.selectedStudent = student
      this.loadMessages()
      
      // 移动端视图更新
      if (this.isMobile) {
        this.isMobileAndSelected = true
      }
    },
    async loadMessages() {
      if (!this.selectedStudent || !this.teacher) {
        console.log('未选择学生或未获取教师信息，无法加载消息', {
          selectedStudent: this.selectedStudent,
          teacher: this.teacher
        });
        return;
      }
      
      if (this.loadingMessages) return;
      this.loadingMessages = true;
      
      try {
        console.log('准备获取消息，参数:', {
          userId: this.teacher.uid,
          userType: 'teacher',
          studentId: this.selectedStudent.uid
        });
        
        const params = {
          userId: this.teacher.uid,
          userType: 'teacher',
          studentId: this.selectedStudent.uid
        };
        
        const response = await getMessages(params);
        console.log('获取消息响应:', response);
        
        if (Array.isArray(response)) {
          this.messages = response;
          console.log('设置消息数组，长度:', this.messages.length);
          
          // 即使没有消息，也需要清空之前的消息显示
          if (this.messages.length === 0) {
            console.log('该学生没有留言记录');
          }
          
          this.$nextTick(() => {
            this.scrollToBottom();
          });
          
          // 更新未读消息数量（标记为已读后）
          await this.loadUnreadCounts();
        } else if (response && response.code === 500) {
          console.error('服务器返回错误:', response.msg);
          this.errorMessage(response.msg || '获取留言记录失败');
        } else {
          console.error('获取消息响应格式异常:', response);
          this.errorMessage('获取留言记录失败');
        }
      } catch (error) {
        console.error('获取留言记录出错:', error);
        this.errorMessage('获取留言记录失败');
      } finally {
        this.loadingMessages = false;
      }
    },
    async sendMessage() {
      if (!this.messageContent.trim() || !this.selectedStudent || !this.teacher) return
      
      try {
        const params = {
          senderId: this.teacher.uid,
          senderName: this.teacher.name,
          receiverId: this.selectedStudent.uid,
          content: this.messageContent.trim(),
          senderType: 'teacher'
        }
        
        const response = await sendMessage(params)
        if (response.code === 200) {
          this.successMessage('回复发送成功')
          this.messageContent = ''
          await this.loadMessages()
        } else {
          this.errorMessage(response.msg || '回复发送失败')
        }
      } catch (error) {
        console.error('发送回复出错:', error)
        this.errorMessage('回复发送失败')
      }
    },
    formatTime(time) {
      if (!time) return ''
      
      const date = new Date(time)
      if (isNaN(date.getTime())) {
        return time
      }
      
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    scrollToBottom() {
      const container = this.$refs.messagesContainer
      if (container) {
        container.scrollTop = container.scrollHeight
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
    goBackToList() {
      this.selectedStudent = null
      this.isMobileAndSelected = false
    }
  }
}
</script>

<style lang="scss" scoped>
.message-container {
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

.message-panel {
  position: relative;
  z-index: 1;
  background: rgba(26, 42, 58, 0.8);
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 8px 32px 0 rgba(0, 0, 0, 0.3);
  display: flex;
  height: calc(100vh - 200px);
}

.students-list {
  width: 260px;
  background: rgba(16, 28, 40, 0.8);
  border-radius: 8px;
  padding: 15px;
  margin-right: 20px;
  display: flex;
  flex-direction: column;
  
  h3 {
    color: #4db6ac;
    margin-top: 0;
    margin-bottom: 15px;
    font-size: 18px;
  }
  
  .search-box {
    margin-bottom: 15px;
    
    ::v-deep .el-input__inner {
      background: rgba(255, 255, 255, 0.1);
      border-color: rgba(76, 182, 172, 0.3);
      color: #fff;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
}

.students-container {
  flex: 1;
  overflow-y: auto;
  
  /* 统一滚动条样式 */
  &::-webkit-scrollbar {
    width: 8px;
    height: 8px;
    background-color: rgba(16, 28, 40, 0.8);
  }

  &::-webkit-scrollbar-thumb {
    background: linear-gradient(45deg, #4db6ac, #357f8a);
    border-radius: 4px;
    border: 1px solid rgba(76, 182, 172, 0.3);
  }

  &::-webkit-scrollbar-track {
    background: rgba(16, 28, 40, 0.8);
    border-radius: 4px;
  }
}

.student-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 8px;
  background: rgba(255, 255, 255, 0.05);
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  
  &:hover {
    background: rgba(76, 182, 172, 0.1);
    transform: translateX(5px);
  }
  
  &.active {
    background: linear-gradient(135deg, rgba(76, 182, 172, 0.3), rgba(53, 127, 138, 0.3));
    border-left: 3px solid #4db6ac;
  }
  
  .student-info {
    overflow: hidden;
    
    .student-name {
      color: #eee;
      font-weight: 500;
      margin-bottom: 4px;
    }
    
    .student-id {
      color: rgba(255, 255, 255, 0.5);
      font-size: 12px;
    }
  }
  
  .unread-badge {
    background: #f56c6c;
    color: white;
    border-radius: 50%;
    min-width: 20px;
    height: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    padding: 0 4px;
    font-weight: bold;
  }
}

.no-students {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100px;
  color: rgba(255, 255, 255, 0.5);
  font-style: italic;
}

.message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(16, 28, 40, 0.5);
  border-radius: 8px;
  overflow: hidden;
}

.student-header {
  padding: 15px;
  background: rgba(16, 28, 40, 0.8);
  border-bottom: 1px solid rgba(76, 182, 172, 0.2);
  
  .selected-student-info {
    h4 {
      color: #4db6ac;
      margin: 0;
      margin-bottom: 5px;
      font-size: 16px;
    }
    
    span {
      color: rgba(255, 255, 255, 0.5);
      font-size: 13px;
    }
  }
}

.message-window {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.messages-container {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  
  /* 统一滚动条样式 */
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
  }

  &::-webkit-scrollbar-track {
    background: rgba(16, 28, 40, 0.8);
    border-radius: 5px;
    box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.2);
  }
}

.no-messages {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: rgba(255, 255, 255, 0.5);
  font-style: italic;
}

.message {
  margin-bottom: 15px;
  max-width: 80%;
  
  &.sent {
    margin-left: auto;
    
    .message-content {
      background: linear-gradient(135deg, rgba(76, 182, 172, 0.6), rgba(53, 127, 138, 0.6));
      border-radius: 18px 18px 0 18px;
    }
  }
  
  &.received {
    margin-right: auto;
    
    .message-content {
      background: rgba(255, 255, 255, 0.1);
      border-radius: 18px 18px 18px 0;
    }
  }
  
  .message-content {
    padding: 12px 16px;
    color: #eee;
    word-break: break-word;
    line-height: 1.5;
  }
  
  .message-time {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.5);
    margin-top: 5px;
    text-align: right;
  }
}

.message-input {
  padding: 15px;
  border-top: 1px solid rgba(76, 182, 172, 0.2);
  display: flex;
  
  .el-input {
    flex: 1;
    margin-right: 15px;
    
    ::v-deep .el-textarea__inner {
      background: rgba(255, 255, 255, 0.1);
      border-color: rgba(76, 182, 172, 0.3);
      color: #fff;
      resize: none;
      
      &::placeholder {
        color: rgba(255, 255, 255, 0.5);
      }
    }
  }
  
  .send-button {
    align-self: flex-end;
    background: linear-gradient(135deg, #4db6ac, #357f8a);
    border: none;
    transition: all 0.3s;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 15px rgba(76, 182, 172, 0.4);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
}

.select-prompt {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.5);
  
  .prompt-icon {
    font-size: 64px;
    margin-bottom: 20px;
    color: rgba(76, 182, 172, 0.3);
    
    i {
      animation: pulse 2s infinite;
    }
  }
  
  p {
    font-size: 18px;
  }
}

@keyframes pulse {
  0% { opacity: 0.6; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.05); }
  100% { opacity: 0.6; transform: scale(1); }
}

/* 响应式调整 */
@media screen and (max-width: 992px) {
  .message-panel {
    flex-direction: column;
    padding: 10px;
  }
  
  .students-list {
    width: 100%;
    margin-right: 0;
    margin-bottom: 20px;
    max-height: 300px;
  }
}

/* 移动端样式适配 */
@media screen and (max-width: 768px) {
  .message-container {
    padding: 10px;
  }
  
  .header-section {
    margin-bottom: 20px;
    
    .page-title {
      font-size: 24px;
    }
  }
  
  .message-panel {
    flex-direction: column;
    height: calc(100vh - 150px);
    padding: 10px;
  }
  
  .students-list {
    width: 100%;
    margin-right: 0;
    margin-bottom: 10px;
    transition: all 0.3s ease;
    
    &.mobile-hidden {
      display: none;
    }
  }
  
  .message-content {
    height: calc(100% - 60px);
    transition: all 0.3s ease;
    
    &.mobile-full {
      height: 100%;
    }
  }
  
  .back-button {
    background: none;
    border: none;
    color: #4db6ac;
    font-size: 20px;
    margin-right: 10px;
    cursor: pointer;
    padding: 5px;
    
    &:focus {
      outline: none;
    }
  }
  
  .student-header {
    padding: 10px;
    
    .selected-student-info {
      display: flex;
      align-items: center;
      
      h4 {
        margin: 0;
      }
    }
  }
  
  .message-input {
    padding: 10px;
  }
}
</style> 