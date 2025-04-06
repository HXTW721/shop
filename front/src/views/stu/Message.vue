<template>
  <div class="message-container">
    <div class="header-section">
      <h1 class="page-title">留言板</h1>
      <div class="glow-effect"></div>
    </div>

    <div class="message-panel">
      <div class="teacher-selector" :class="{'mobile-hidden': isMobileAndSelected}">
        <h3>选择教师</h3>
        <el-select 
          v-model="selectedTeacherId" 
          placeholder="请选择教师" 
          @change="handleTeacherSelect"
          class="teacher-select"
        >
          <el-option
            v-for="teacher in teachers"
            :key="teacher.uid"
            :label="teacher.name"
            :value="teacher.uid"
          ></el-option>
        </el-select>
      </div>

      <div class="message-content" :class="{'mobile-full': isMobileAndSelected}">
        <div class="teacher-header" v-if="selectedTeacherId">
          <div class="selected-teacher-info">
            <template v-if="isMobile">
              <button class="back-button" @click="goBackToList">
                <i class="el-icon-arrow-left"></i>
              </button>
            </template>
            <h4>{{ getSelectedTeacherName() }}</h4>
          </div>
        </div>

        <div class="message-window" v-if="selectedTeacherId">
          <div class="messages-container" ref="messagesContainer">
            <div v-if="messages.length === 0" class="no-messages">
              <p>暂无留言记录，发送一条消息开始对话吧！</p>
            </div>
            <div 
              v-for="(message, index) in messages" 
              :key="index" 
              :class="['message', message.senderType === 'student' ? 'sent' : 'received']"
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
              placeholder="请输入留言内容..."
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
          <p>请先选择一位教师开始对话</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getTeachers, getMessages, sendMessage } from '@/request/api'

export default {
  name: 'StudentMessage',
  data() {
    return {
      teachers: [],
      selectedTeacherId: '',
      messages: [],
      messageContent: '',
      student: null,
      refreshInterval: null,
      isMobile: false,
      isMobileAndSelected: false
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadTeachers()
    
    // 设置定时刷新消息
    this.refreshInterval = setInterval(() => {
      if (this.selectedTeacherId) {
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
        this.student = {
          uid: token[0].uid,
          name: token[0].name
        }
      }
    },
    async loadTeachers() {
      try {
        const response = await getTeachers()
        if (Array.isArray(response)) {
          this.teachers = response
        } else {
          this.errorMessage('获取教师列表失败')
        }
      } catch (error) {
        console.error('获取教师列表出错:', error)
        this.errorMessage('获取教师列表失败')
      }
    },
    async loadMessages() {
      if (!this.selectedTeacherId || !this.student) return
      
      try {
        const params = {
          userId: this.student.uid,
          userType: 'student',
          teacherId: this.selectedTeacherId
        }
        
        const response = await getMessages(params)
        if (Array.isArray(response)) {
          this.messages = response
          this.$nextTick(() => {
            this.scrollToBottom()
          })
        } else {
          this.errorMessage('获取留言记录失败')
        }
      } catch (error) {
        console.error('获取留言记录出错:', error)
        this.errorMessage('获取留言记录失败')
      }
    },
    async sendMessage() {
      if (!this.messageContent.trim() || !this.selectedTeacherId || !this.student) return
      
      try {
        const params = {
          senderId: this.student.uid,
          senderName: this.student.name,
          receiverId: this.selectedTeacherId,
          content: this.messageContent.trim(),
          senderType: 'student'
        }
        
        const response = await sendMessage(params)
        if (response.code === 200) {
          this.successMessage('留言发送成功')
          this.messageContent = ''
          await this.loadMessages()
        } else {
          this.errorMessage(response.msg || '留言发送失败')
        }
      } catch (error) {
        console.error('发送留言出错:', error)
        this.errorMessage('留言发送失败')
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
    checkMobile() {
      this.isMobile = window.innerWidth <= 768
      this.updateMobileLayout()
    },
    updateMobileLayout() {
      this.isMobileAndSelected = this.isMobile && this.selectedTeacherId !== null
    },
    handleTeacherSelect(teacherId) {
      this.loadMessages()
      
      // 移动端视图更新
      if (this.isMobile) {
        this.isMobileAndSelected = true
      }
    },
    getSelectedTeacherName() {
      if (!this.selectedTeacherId) return '';
      const teacher = this.teachers.find(t => t.uid === this.selectedTeacherId);
      return teacher ? teacher.name : '';
    },
    goBackToList() {
      this.selectedTeacherId = null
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
  flex-direction: column;
  height: calc(100vh - 200px);
}

.teacher-selector {
  margin-bottom: 20px;
  padding: 15px;
  background: rgba(16, 28, 40, 0.8);
  border-radius: 8px;
  
  h3 {
    color: #4db6ac;
    margin-top: 0;
    margin-bottom: 15px;
    font-size: 18px;
  }
  
  .el-select {
    width: 100%;
    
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

.message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(16, 28, 40, 0.5);
  border-radius: 8px;
  overflow: hidden;
}

.teacher-header {
  padding: 15px;
  border-bottom: 1px solid rgba(76, 182, 172, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  
  .selected-teacher-info {
    display: flex;
    align-items: center;
    
    h4 {
      margin: 0;
    }
  }
}

.message-window {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: rgba(16, 28, 40, 0.5);
  border-radius: 8px;
  overflow: hidden;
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

    &:hover {
      background: linear-gradient(45deg, #5dc6bc, #458f9a);
      box-shadow: 0 0 12px rgba(76, 182, 172, 0.4);
    }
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
    padding: 10px;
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
  
  .teachers-list {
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
  
  .teacher-header {
    padding: 10px;
    
    .selected-teacher-info {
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