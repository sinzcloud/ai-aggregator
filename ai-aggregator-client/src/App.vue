<template>
  <div class="app-container">
    <header>
      <h1>🤖 AI 智能助手</h1>
      <p>支持 OpenAI / DeepSeek / Anthropic Claude</p>
    </header>

    <!-- 对话历史 -->
    <div class="chat-history" ref="chatContainer">
      <div v-for="(msg, idx) in messages" :key="idx" :class="['message', msg.role]">
        <div class="avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</div>
        <div class="content">
          <div class="role">{{ msg.role === 'user' ? '我' : msg.provider?.toUpperCase() || 'AI' }}</div>
          <div class="text" v-html="renderMarkdown(msg.content)"></div>
        </div>
      </div>
      <div v-if="streaming" class="message assistant streaming">
        <div class="avatar">🤖</div>
        <div class="content">
          <div class="role">{{ currentProviderLabel }} 正在输入</div>
          <div class="text">{{ streamingText || '▌' }}</div>
        </div>
      </div>
      <div v-if="loading && !streaming" class="loading-indicator">
        <span>⏳ 思考中...</span>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-area">
      <!-- 控制栏：平台选择 + 按钮 -->
      <div class="controls">
        <select v-model="selectedProvider" :disabled="loading || streaming" class="provider-select">
          <option value="openai">OpenAI (GPT-3.5)</option>
          <option value="deepseek">DeepSeek (DeepSeek-Chat)</option>
          <option value="anthropic">Anthropic Claude</option>
        </select>
        <button @click="sendSync" :disabled="loading || streaming" class="btn-primary">
          💬 同步发送
        </button>
        <button @click="sendStream" :disabled="loading || streaming" class="btn-secondary">
          🌊 流式发送
        </button>
        <button v-if="streaming" @click="stopStream" class="btn-danger">
          ⏹️ 停止
        </button>
        <button @click="clearChat" :disabled="loading || streaming" class="btn-outline">
          🗑️ 清空
        </button>
      </div>
      <textarea
        v-model="prompt"
        @keydown.ctrl.enter="sendSync"
        placeholder="输入你的问题... (Ctrl+Enter 同步发送)"
        rows="3"
        :disabled="loading || streaming"
      ></textarea>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onUnmounted } from 'vue'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github-dark.css'

// 配置 marked 支持代码高亮
marked.setOptions({
  highlight: function(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      return hljs.highlight(code, { language: lang }).value
    }
    return hljs.highlightAuto(code).value
  },
  breaks: true,
  gfm: true
})

// 后端 API 基础 URL（根据你的环境修改）
const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/chat'

// 平台映射
const providerLabels = {
  openai: 'OpenAI',
  deepseek: 'DeepSeek',
  anthropic: 'Claude'
}

// 响应式数据
const prompt = ref('')
const messages = ref([])
const loading = ref(false)
const streaming = ref(false)
const streamingText = ref('')
const selectedProvider = ref('openai')   // 默认平台
let abortController = null

// 当前平台显示名称
const currentProviderLabel = computed(() => providerLabels[selectedProvider.value] || selectedProvider.value)

// 渲染 Markdown
const renderMarkdown = (text) => {
  if (!text) return ''
  return marked.parse(text)
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  const container = document.querySelector('.chat-history')
  if (container) container.scrollTop = container.scrollHeight
}

// 添加用户消息
const addUserMessage = (text) => {
  messages.value.push({
    role: 'user',
    content: text
  })
  scrollToBottom()
}

// 添加 AI 消息
const addAssistantMessage = (text, provider = null) => {
  messages.value.push({
    role: 'assistant',
    content: text,
    provider: provider || selectedProvider.value
  })
  scrollToBottom()
}

// 同步发送
const sendSync = async () => {
  const question = prompt.value.trim()
  if (!question) return

  addUserMessage(question)
  prompt.value = ''
  loading.value = true

  try {
    const url = `${BASE_URL}/sync?message=${encodeURIComponent(question)}&provider=${selectedProvider.value}`
    const response = await fetch(url)
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    const text = await response.text()
    addAssistantMessage(text, selectedProvider.value)
  } catch (err) {
    addAssistantMessage(`❌ 请求失败: ${err.message}`, selectedProvider.value)
  } finally {
    loading.value = false
  }
}

// 流式发送
const sendStream = async () => {
  const question = prompt.value.trim()
  if (!question) return

  addUserMessage(question)
  prompt.value = ''
  streaming.value = true
  streamingText.value = ''

  abortController = new AbortController()

  try {
    const url = `${BASE_URL}/stream?message=${encodeURIComponent(question)}&provider=${selectedProvider.value}`
    const response = await fetch(url, {
      signal: abortController.signal
    })
    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      const chunk = decoder.decode(value)
      buffer += chunk
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      for (const line of lines) {
        if (line.startsWith('data:')) {
          const content = line.slice(5).trim()
          if (content && content !== '[DONE]') {
            streamingText.value += content
          }
        }
      }
    }
    // 流结束后，将完整内容保存到历史
    if (streamingText.value) {
      addAssistantMessage(streamingText.value, selectedProvider.value)
    }
  } catch (err) {
    if (err.name !== 'AbortError') {
      addAssistantMessage(`❌ 流式请求失败: ${err.message}`, selectedProvider.value)
    }
  } finally {
    streaming.value = false
    streamingText.value = ''
    abortController = null
  }
}

// 停止流式
const stopStream = () => {
  if (abortController) {
    abortController.abort()
    streaming.value = false
    streamingText.value = ''
  }
}

// 清空对话
const clearChat = () => {
  messages.value = []
  streamingText.value = ''
  streaming.value = false
  loading.value = false
  if (abortController) abortController.abort()
}

// 组件卸载时停止请求
onUnmounted(() => {
  if (abortController) abortController.abort()
})
</script>

<style scoped>
* {
  box-sizing: border-box;
}

.app-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
  background-color: #f7f9fc;
  color: #1e2a3a;
}

header {
  text-align: center;
  margin-bottom: 20px;
}

header h1 {
  font-size: 1.5rem;
  margin: 0;
  background: linear-gradient(135deg, #42b983, #2c3e50);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

header p {
  color: #5a6e7c;
  margin-top: 5px;
}

.chat-history {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 85%;
  animation: fadeIn 0.2s ease;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message.assistant {
  align-self: flex-start;
}

.avatar {
  width: 36px;
  height: 36px;
  background: #eef2f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message.user .avatar {
  background: #42b98320;
}

.content {
  background: #f0f2f5;
  padding: 10px 14px;
  border-radius: 18px;
  max-width: 100%;
  word-wrap: break-word;
}

.message.user .content {
  background: #42b983;
  color: white;
}

.role {
  font-size: 0.75rem;
  font-weight: bold;
  opacity: 0.7;
  margin-bottom: 4px;
}

.text {
  line-height: 1.5;
  white-space: pre-wrap;
}

/* Markdown 样式 */
.text :deep(pre) {
  background: #1e2a3a;
  color: #e2e8f0;
  padding: 12px;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 0.85rem;
}

.text :deep(code) {
  font-family: 'Fira Code', monospace;
}

.text :deep(p) {
  margin: 0 0 8px;
}

.text :deep(ul), .text :deep(ol) {
  margin: 4px 0;
  padding-left: 20px;
}

.loading-indicator {
  text-align: center;
  color: #5a6e7c;
  padding: 10px;
  font-style: italic;
}

.streaming .text {
  border-left: 3px solid #42b983;
  padding-left: 12px;
  background: #f9f9f9;
}

.input-area {
  margin-top: 20px;
  background: white;
  border-radius: 24px;
  padding: 16px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.03);
}

.controls {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.provider-select {
  padding: 8px 12px;
  border-radius: 40px;
  border: 1px solid #d0d7de;
  background: white;
  font-size: 0.9rem;
  cursor: pointer;
}

textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #d0d7de;
  border-radius: 20px;
  font-size: 1rem;
  font-family: inherit;
  resize: vertical;
  transition: border 0.2s;
}

textarea:focus {
  outline: none;
  border-color: #42b983;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  flex-wrap: wrap;
}

button {
  padding: 8px 18px;
  border: none;
  border-radius: 40px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background: #42b983;
  color: white;
}
.btn-primary:hover:not(:disabled) {
  background: #369f6e;
}

.btn-secondary {
  background: #2c3e50;
  color: white;
}
.btn-secondary:hover:not(:disabled) {
  background: #1e2a3a;
}

.btn-danger {
  background: #e74c3c;
  color: white;
}
.btn-danger:hover {
  background: #c0392b;
}

.btn-outline {
  background: transparent;
  border: 1px solid #d0d7de;
  color: #5a6e7c;
}
.btn-outline:hover:not(:disabled) {
  background: #f0f2f5;
}

button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>