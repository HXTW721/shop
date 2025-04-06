<template>
    <div class="ai-assistant-container">
        <div class="header">
            <h1>AI体育助手</h1>
        </div>
        
        <div class="chat-container">
            <div class="messages-container" ref="messagesContainer">
                <div v-for="(message, index) in messages" :key="index" :class="['message', message.sender]">
                    <div class="avatar" v-if="message.sender === 'ai'">AI</div>
                    <div class="avatar" v-else>我</div>
                    <div class="content">
                        <div class="text" v-html="formatMessage(message.content)"></div>
                        <div class="time">{{ message.time }}</div>
                    </div>
                </div>
                <div class="typing-indicator" v-if="isTyping">
                    <span></span>
                    <span></span>
                    <span></span>
                </div>
            </div>
            
            <div class="input-container">
                <el-input
                    type="textarea"
                    :rows="3"
                    placeholder="请输入您的问题（有关体育训练、健康建议等）..."
                    v-model="userInput"
                    @keyup.enter.native="sendMessage"
                    :disabled="isTyping"
                ></el-input>
                <el-button type="primary" @click="sendMessage" :disabled="isTyping || !userInput.trim()">
                    发送
                </el-button>
            </div>
        </div>
    </div>
</template>

<script>
import { getAIStreamResponse } from '@/request/api'

export default {
    name: 'AIAssistant',
    data() {
        return {
            userInput: '',
            messages: [
                {
                    content: '您好！我是您的AI体育助手。我可以回答关于体育锻炼、训练技巧、健康建议等问题。请问有什么可以帮助您的？',
                    sender: 'ai',
                    time: this.getCurrentTime()
                }
            ],
            isTyping: false,
            currentAnswer: ''
        }
    },
    mounted() {
        this.scrollToBottom()
    },
    updated() {
        this.scrollToBottom()
    },
    methods: {
        formatMessage(message) {
            if (!message) return '';
            
            // 1. 保持连续的换行符（创建段落）
            const formattedText = message
                // 先把连续的换行替换为特殊标记
                .replace(/\n\s*\n/g, '<br><br>')
                // 单个换行符替换为<br>
                .replace(/\n/g, '<br>')
                // 处理空格保持格式
                .replace(/ {2,}/g, function(match) {
                    return '&nbsp;'.repeat(match.length);
                });
                
            return formattedText;
        },
        getCurrentTime() {
            const now = new Date()
            const hours = now.getHours().toString().padStart(2, '0')
            const minutes = now.getMinutes().toString().padStart(2, '0')
            return `${hours}:${minutes}`
        },
        sendMessage() {
            const userMessage = this.userInput.trim()
            if (!userMessage) return
            
            // 添加用户消息
            this.messages.push({
                content: userMessage,
                sender: 'user',
                time: this.getCurrentTime()
            })
            
            // 清空输入框
            this.userInput = ''
            
            // 显示AI正在输入的状态
            this.isTyping = true
            this.currentAnswer = ''
            
            // 添加一个空的AI消息占位
            const aiMessageIndex = this.messages.length
            this.messages.push({
                content: '',
                sender: 'ai',
                time: this.getCurrentTime()
            })
            
            // 用于控制UI更新
            let lastUpdateTime = Date.now()
            
            // 保存前一块文本的结尾，用于检测段落边界
            let lastChunkEndsWithNewline = false
            
            // 调用API获取AI回答（流式响应）
            getAIStreamResponse(
                { question: userMessage },
                (chunk) => {
                    // 收到新的文本块，更新AI消息
                    if (chunk) {
                        // 检查是否需要添加额外的换行来保持段落
                        if (lastChunkEndsWithNewline && chunk.startsWith('\n')) {
                            // 如果前一块以换行结尾，而当前块以换行开始，保留这种格式
                            this.currentAnswer += chunk;
                        } else if (lastChunkEndsWithNewline && !chunk.startsWith('\n') && !chunk.startsWith(' ')) {
                            // 如果前一块以换行结尾，而当前块不以换行或空格开始，保留段落分隔
                            this.currentAnswer += chunk;
                        } else {
                            // 正常追加文本
                            this.currentAnswer += chunk;
                        }
                        
                        // 记录当前块是否以换行结尾
                        lastChunkEndsWithNewline = chunk.endsWith('\n');
                        
                        // 使用Vue的响应式机制更新消息
                        const now = Date.now()
                        // 至少每50ms更新一次UI（限制频率避免性能问题）
                        if (now - lastUpdateTime > 50) {
                            this.$set(this.messages[aiMessageIndex], 'content', this.currentAnswer)
                            lastUpdateTime = now
                            // 强制DOM更新
                            this.$forceUpdate()
                            // 保持滚动到底部
                            this.scrollToBottom()
                        }
                    }
                }
            )
            .then(() => {
                // 确保最后一个块被更新到UI
                this.$set(this.messages[aiMessageIndex], 'content', this.currentAnswer)
                this.$forceUpdate()
                this.scrollToBottom()
                
                console.log('流式响应完成')
                this.isTyping = false
            })
            .catch(error => {
                console.error('获取AI回答时出错:', error)
                this.$set(this.messages[aiMessageIndex], 'content', '抱歉，出现了一些问题，请稍后再试。')
                this.$forceUpdate()
                this.isTyping = false
            })
        },
        scrollToBottom() {
            this.$nextTick(() => {
                const container = this.$refs.messagesContainer
                if (container) {
                    container.scrollTop = container.scrollHeight
                }
            })
        }
    }
}
</script>

<style scoped>
.ai-assistant-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 80px); /* 增大屏占比 */
  padding: 20px;
  background: linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%);
}

.header {
  margin-bottom: 20px;
  text-align: center;
}

.header h1 {
  color: #4db6ac;
  font-size: 28px;
  text-shadow: 0 0 10px rgba(76, 182, 172, 0.5);
}

.chat-container {
  display: flex;
  flex-direction: column;
  flex: 1;
  background-color: rgba(26, 42, 58, 0.8);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: rgba(26, 42, 58, 0.8);
}

/* 统一滚动条样式 */
.messages-container::-webkit-scrollbar {
  width: 10px;
  height: 10px;
  background-color: rgba(16, 28, 40, 0.8);
}

.messages-container::-webkit-scrollbar-thumb {
  background: linear-gradient(45deg, #4db6ac, #357f8a);
  border-radius: 5px;
  border: 2px solid rgba(76, 182, 172, 0.3);
  box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.3), 0 0 10px rgba(76, 182, 172, 0.2);
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(45deg, #5dc6bc, #458f9a);
  box-shadow: 0 0 12px rgba(76, 182, 172, 0.4);
}

.messages-container::-webkit-scrollbar-track {
  background: rgba(16, 28, 40, 0.8);
  border-radius: 5px;
  box-shadow: inset 0 0 6px rgba(0, 0, 0, 0.2);
}

.message {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;
}

.message.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin: 0 10px;
}

.message.ai .avatar {
  background-color: #409EFF;
  color: white;
}

.message.user .avatar {
  background-color: #67C23A;
  color: white;
}

.content {
  max-width: 70%;
  padding: 12px 15px;
  border-radius: 10px;
  position: relative;
}

.message.ai .content {
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(76, 182, 172, 0.3);
  color: #aeb4b9;
}

.message.user .content {
  background-color: rgba(76, 182, 172, 0.1);
  border: 1px solid rgba(76, 182, 172, 0.3);
  color: #aeb4b9;
}

.text {
  word-break: break-word;
  line-height: 1.6;
  text-align: left;
  white-space: pre-wrap;
  font-size: 14px;
}

.time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.input-container {
  display: flex;
  padding: 15px;
  background-color: rgba(26, 42, 58, 0.8);
  border-top: 1px solid rgba(76, 182, 172, 0.3);
}

.input-container .el-textarea {
  margin-right: 15px;
  flex: 1;
}

/* 调整输入框的样式 */
.input-container .el-textarea textarea {
  background-color: rgba(255, 255, 255, 0.1);
  border-color: rgba(76, 182, 172, 0.3);
  color: #aeb4b9;
  border-radius: 6px;
  padding: 10px;
}

.input-container .el-textarea textarea::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.input-container .el-button {
  background: linear-gradient(135deg, #4db6ac, #357f8a);
  border: none;
  color: white;
  padding: 10px 20px;
  border-radius: 6px;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 15px rgba(76, 182, 172, 0.4);
  }
}

.typing-indicator {
  padding: 15px;
  display: flex;
  align-items: center;
}

.typing-indicator span {
  width: 10px;
  height: 10px;
  background-color: #409EFF;
  border-radius: 50%;
  display: inline-block;
  margin: 0 3px;
  opacity: 0.7;
  animation: typing 1s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}
</style>
