<template>
  <div>
    <div v-if="open" class="chat-overlay" @click="toggle"></div>
    <div
      ref="widgetRef"
      class="chat-widget"
      :class="{ open }"
      :style="widgetStyle"
    >
      <div v-if="!open" class="chat-button" @click.stop="toggle" @mousedown.stop="startDrag($event, 'closed')">
        <el-icon size="24"><ChatDotRound /></el-icon>
      </div>
      <Transition name="panel-zoom">
        <div v-if="open" class="chat-panel">
          <div class="panel-header" @mousedown.stop="startDrag($event, 'open')">
            <div class="title">
              <el-icon size="18"><ChatDotRound /></el-icon>
              <span>AI 智能助手</span>
            </div>
            <div class="header-btns">
              <el-tooltip content="清除聊天" placement="bottom">
                <el-button text @click="clearMessages" class="header-btn">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
              <el-button text @click="toggle" class="header-btn">
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
          </div>
          <div class="panel-body" ref="bodyRef">
            <TransitionGroup name="msg-list">
              <div class="message-row system" key="welcome">
                <el-avatar class="msg-avatar" :src="aiAvatar" :size="30" />
                <div class="message system">你好！我是 AI 智能助手，很高兴为你服务。你可以问我任何关于高校排名、专业对比或课程评价的问题。</div>
              </div>
              <div v-for="msg in messages" :key="msg.id" :class="['message-row', msg.role]">
                <el-avatar v-if="msg.role === 'user'" class="msg-avatar" :src="userAvatarUrl" :size="30">{{ userAvatarText }}</el-avatar>
                <el-avatar v-else class="msg-avatar" :src="aiAvatar" :size="30" />
                <div :class="['message', msg.role, { json: msg.format === 'json' }]">
                  <div v-if="msg.format === 'json'" class="json-wrapper">
                    <div class="json-header">
                      <span class="json-tag">JSON Data</span>
                      <el-button text size="small" @click="copyText(msg.text)" class="copy-btn">
                        <el-icon><DocumentCopy /></el-icon> 复制
                      </el-button>
                    </div>
                    <pre class="json-pre">{{ msg.text }}</pre>
                  </div>
                  <div v-else class="content-wrapper" v-html="formatContent(msg.text)"></div>
                  <div v-if="msg.pending" class="typing-dots">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>
                </div>
              </div>
            </TransitionGroup>
          </div>
          <div class="panel-input">
            <el-input 
              v-model="input" 
              type="textarea" 
              :autosize="{ minRows: 1, maxRows: 4 }"
              placeholder="输入问题 (Enter 发送)" 
              @keydown="handleInputKeydown" 
              class="chat-textarea"
            />
            <el-button 
              type="primary" 
              :disabled="!input.trim() || sending" 
              @click="send"
              class="send-btn-compact"
            >
              <el-icon v-if="!sending"><ChatDotRound /></el-icon>
              <span v-else class="loading-spinner-small"></span>
            </el-button>
          </div>
        </div>
      </Transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, reactive } from 'vue'
import { ChatDotRound, Close, Delete, DocumentCopy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { aiChat } from '@/api/user'
import { getAvatarUrl } from '@/utils/apiConfig'
// 导入图片资源，让 Vite 处理生产环境下的正确路径
import aiAvatar from '@/../public/images/n8n.svg'

const open = ref(false)
const input = ref('')
const messages = ref([])
const widgetRef = ref(null)
const bodyRef = ref(null)
const dragging = ref(false)
const pos = ref({ x: 0, y: 0 })
const dragOffset = ref({ x: 0, y: 0 })
const modeRef = ref('closed')
const dragStart = ref({ x: 0, y: 0 })
const movedDuringDrag = ref(false)
const suppressNextClick = ref(false)
const previousPos = ref(null)
const sending = ref(false)
const sessionId = ref(createSessionId())
const currentUserInfo = ref(readCurrentUserInfo())

const userAvatarUrl = computed(() => getAvatarUrl(currentUserInfo.value?.userAvatar))
const userAvatarText = computed(() => {
  const rawName = currentUserInfo.value?.userName || currentUserInfo.value?.userAccount || 'U'
  return String(rawName).trim().slice(0, 1).toUpperCase()
})

onMounted(() => {
  const w = 64
  const h = 64
  pos.value.x = Math.max(24, window.innerWidth - w - 24)
  pos.value.y = Math.max(24, window.innerHeight - h - 24)
  window.addEventListener('userAvatarUpdated', refreshUserInfo)
})

onBeforeUnmount(() => {
  window.removeEventListener('userAvatarUpdated', refreshUserInfo)
})

const widgetStyle = computed(() => ({
  left: pos.value.x + 'px',
  top: pos.value.y + 'px',
}))

const ensureVisibleForOpen = () => {
  const panelW = 380
  const panelH = 520
  const margin = 24
  const maxX = Math.max(margin, window.innerWidth - panelW - margin)
  const maxY = Math.max(margin, window.innerHeight - panelH - margin)
  pos.value.x = Math.min(Math.max(pos.value.x, margin), maxX)
  pos.value.y = Math.min(Math.max(pos.value.y, margin), maxY)
}

const toggle = async () => {
  if (suppressNextClick.value) {
    suppressNextClick.value = false
    return
  }
  if (!open.value) {
    previousPos.value = { x: pos.value.x, y: pos.value.y }
    ensureVisibleForOpen()
    open.value = true
  } else {
    open.value = false
    if (previousPos.value) {
      pos.value.x = previousPos.value.x
      pos.value.y = previousPos.value.y
      previousPos.value = null
    }
  }
  await nextTick()
  if (open.value) scrollToBottom()
}

const startDrag = (e, m) => {
  if (!widgetRef.value) return
  e.preventDefault()
  modeRef.value = m
  dragging.value = true
  dragOffset.value.x = e.clientX - pos.value.x
  dragOffset.value.y = e.clientY - pos.value.y
  dragStart.value.x = e.clientX
  dragStart.value.y = e.clientY
  movedDuringDrag.value = false
  document.body.classList.add('mcw-no-select')
  document.body.style.userSelect = 'none'
  document.body.style.webkitUserSelect = 'none'
  document.body.style.msUserSelect = 'none'
  document.body.style.cursor = 'grabbing'
  document.addEventListener('mousemove', onDrag)
  document.addEventListener('mouseup', stopDrag)
}

const onDrag = (e) => {
  if (!dragging.value) return
  const dx = Math.abs(e.clientX - dragStart.value.x)
  const dy = Math.abs(e.clientY - dragStart.value.y)
  if (dx + dy > 4) movedDuringDrag.value = true
  const w = widgetRef.value ? widgetRef.value.offsetWidth : 0
  const h = widgetRef.value ? widgetRef.value.offsetHeight : 0
  const maxX = Math.max(0, window.innerWidth - w)
  const maxY = Math.max(0, window.innerHeight - h)
  let x = e.clientX - dragOffset.value.x
  let y = e.clientY - dragOffset.value.y
  x = Math.min(Math.max(0, x), maxX)
  y = Math.min(Math.max(0, y), maxY)
  pos.value.x = x
  pos.value.y = y
}

const stopDrag = () => {
  dragging.value = false
  document.removeEventListener('mousemove', onDrag)
  document.removeEventListener('mouseup', stopDrag)
  document.body.classList.remove('mcw-no-select')
  document.body.style.userSelect = ''
  document.body.style.webkitUserSelect = ''
  document.body.style.msUserSelect = ''
  document.body.style.cursor = ''
  if (movedDuringDrag.value) {
    suppressNextClick.value = true
    setTimeout(() => (suppressNextClick.value = false), 150)
  }
}

const send = async () => {
  if (sending.value) return
  const text = input.value.trim()
  if (!text) return

  pushMessage('user', text)
  input.value = ''
  await nextTick()
  scrollToBottom()

  sending.value = true
  const pendingMessage = pushMessage('system', '正在思考中', 'text', true)
  await nextTick()
  scrollToBottom()
  try {
    const response = await aiChat({
      userId: getCurrentUserId(),
      userMessage: text,
      question: text,
      sessionId: sessionId.value
    })
    const data = response?.data || {}
    if (data.sessionId) {
      sessionId.value = data.sessionId
    }
    const messageContent = resolveAssistantContent(data)
    await streamMessage(pendingMessage, messageContent.text, messageContent.format)
  } catch (e) {
    pendingMessage.pending = false
    pendingMessage.format = 'text'
    pendingMessage.text = 'AI服务调用失败，请稍后重试'
  } finally {
    sending.value = false
    await nextTick()
    scrollToBottom()
  }
}

const handleInputKeydown = (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    send()
  }
}

const clearMessages = () => {
  messages.value = []
  sessionId.value = createSessionId()
}

const copyText = (text) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

function getCurrentUserId() {
  return currentUserInfo.value?.userId ?? null
}

function readCurrentUserInfo() {
  const sessionUserInfo = sessionStorage.getItem('userInfo')
  const localUserInfo = localStorage.getItem('userInfo')
  const raw = sessionUserInfo || localUserInfo
  if (!raw) return {}
  try {
    return JSON.parse(raw) || {}
  } catch (e) {
    return {}
  }
}

function refreshUserInfo() {
  currentUserInfo.value = readCurrentUserInfo()
}

function pushMessage(role, text, format = 'text', pending = false) {
  const message = reactive({
    id: `${Date.now()}_${Math.random().toString(36).slice(2, 9)}`,
    role,
    text,
    format,
    pending
  })
  messages.value.push(message)
  return message
}

function scrollToBottom() {
  if (bodyRef.value) {
    bodyRef.value.scrollTop = bodyRef.value.scrollHeight
  }
}

async function streamMessage(message, text, format) {
  message.pending = false
  message.format = format
  message.text = ''
  const raw = String(text || '')
  if (!raw) {
    message.text = 'AI服务已处理请求，但未返回文本内容'
    return
  }
  const chars = Array.from(raw)
  const chunk = format === 'json' ? 2 : 1
  const delay = format === 'json' ? 12 : 18
  for (let i = 0; i < chars.length; i += chunk) {
    message.text += chars.slice(i, i + chunk).join('')
    await nextTick()
    scrollToBottom()
    await wait(delay)
  }
}

function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

function createSessionId() {
  return `chat_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
}

function extractReplyText(data) {
  if (!data) return ''
  if (typeof data.reply === 'string' && data.reply.trim()) {
    return data.reply.trim()
  }
  if (typeof data.n8nResponse === 'string' && data.n8nResponse.trim()) {
    return data.n8nResponse.trim()
  }
  if (Array.isArray(data.n8nResponse)) {
    for (const item of data.n8nResponse) {
      const candidate = pickText(item)
      if (candidate) return candidate
    }
  }
  if (data.n8nResponse && typeof data.n8nResponse === 'object') {
    return pickText(data.n8nResponse)
  }
  return ''
}

function resolveAssistantContent(data) {
  const directReply = extractReplyText(data)
  if (directReply && directReply !== 'AI服务已处理请求') {
    return normalizeContent(directReply)
  }
  if (data && Object.prototype.hasOwnProperty.call(data, 'n8nResponse')) {
    return normalizeContent(data.n8nResponse)
  }
  if (directReply) {
    return normalizeContent(directReply)
  }
  return { text: 'AI服务已处理请求，但未返回文本内容', format: 'text' }
}

function normalizeContent(value) {
  if (value === null || value === undefined) {
    return { text: 'AI服务已处理请求，但未返回文本内容', format: 'text' }
  }
  if (typeof value === 'string') {
    const raw = value.trim()
    if (!raw) {
      return { text: 'AI服务已处理请求，但未返回文本内容', format: 'text' }
    }
    const jsonText = tryFormatJson(raw)
    if (jsonText) {
      return { text: jsonText, format: 'json' }
    }
    return { text: raw, format: 'text' }
  }
  if (typeof value === 'object') {
    return { text: JSON.stringify(value, null, 2), format: 'json' }
  }
  return { text: String(value), format: 'text' }
}

function tryFormatJson(raw) {
  try {
    const parsed = JSON.parse(raw)
    if (typeof parsed === 'object') {
      return JSON.stringify(parsed, null, 2)
    }
    return ''
  } catch (e) {
    return ''
  }
}

function pickText(obj) {
  if (!obj || typeof obj !== 'object') return ''
  const keys = ['reply', 'answer', 'message', 'output', 'text', 'content']
  for (const key of keys) {
    const value = obj[key]
    if (typeof value === 'string' && value.trim()) {
      return value.trim()
    }
  }
  if (obj.data && typeof obj.data === 'object') {
    return pickText(obj.data)
  }
  return ''
}

function formatContent(text) {
  if (!text) return ''
  let html = text
    // 替换加粗 **text**
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    // 替换列表项 * text 或 - text
    .replace(/^\s*[\*\-]\s+(.*)$/gm, '<div class="list-item"><span class="bullet">•</span>$1</div>')
    // 替换换行符
    .replace(/\n/g, '<br>')
  
  return html
}
</script>

<style scoped>
.chat-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  z-index: 1100;
}
.chat-widget {
  position: fixed;
  width: 64px;
  height: 64px;
  border-radius: 32px;
  right: 24px;
  bottom: 24px;
  z-index: 1101;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  transition: width 0.2s ease, height 0.2s ease, border-radius 0.2s ease, box-shadow 0.2s ease;
}
.chat-button {
  width: 64px;
  height: 64px;
  border-radius: 32px;
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  user-select: none;
}
.chat-widget.open {
  width: 380px;
  height: 520px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  color: #333;
  border: 1px solid rgba(255, 255, 255, 0.3);
}
.chat-panel {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}
.panel-header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
  color: #fff;
  cursor: move;
  user-select: none;
}
.panel-header .title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 16px;
}
.header-btns {
  display: flex;
  gap: 4px;
}
.header-btn {
  color: rgba(255, 255, 255, 0.8) !important;
  padding: 8px !important;
  transition: all 0.2s;
}
.header-btn:hover {
  color: #fff !important;
  background: rgba(255, 255, 255, 0.1) !important;
}
.panel-body {
  flex: 1;
  overflow: auto;
  padding: 16px 12px;
  background: #f8faff;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
/* 消息列表动画 */
.msg-list-enter-active,
.msg-list-leave-active {
  transition: all 0.3s ease;
}
.msg-list-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.msg-list-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  width: 100%;
}
.message-row.user {
  flex-direction: row-reverse;
}
.msg-avatar {
  flex-shrink: 0;
  margin-top: 2px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
.message {
  max-width: 80%;
  padding: 10px 14px;
  border-radius: 18px;
  line-height: 1.5;
  font-size: 14px;
  word-break: break-word;
  white-space: pre-wrap;
  position: relative;
  transition: all 0.2s;
}
.message.user {
  background: #1a73e8;
  color: #fff;
  border-bottom-right-radius: 4px;
  box-shadow: 0 4px 12px rgba(26, 115, 232, 0.2);
}
.message.system {
  background: #fff;
  color: #374151;
  border-bottom-left-radius: 4px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}
.message.json {
  background: #1e1e1e;
  color: #d4d4d4;
  max-width: 90%;
  padding: 0;
  border-radius: 12px;
  overflow: hidden;
}
.json-wrapper {
  display: flex;
  flex-direction: column;
}
.json-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 12px;
  background: #333;
  border-bottom: 1px solid #444;
}
.json-tag {
  font-size: 11px;
  color: #aaa;
  font-family: monospace;
}
.copy-btn {
  color: #ccc !important;
  font-size: 11px !important;
  height: 24px !important;
  padding: 0 8px !important;
}
.copy-btn:hover {
  color: #fff !important;
}
.json-pre {
  margin: 0;
  padding: 12px;
  font-size: 12px;
  line-height: 1.55;
  white-space: pre-wrap;
  font-family: 'Fira Code', 'Cascadia Code', ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}
.typing-dots {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 0;
}
.typing-dots span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #1a73e8;
  opacity: 0.6;
  animation: dotPulse 1.2s infinite ease-in-out;
}
.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotPulse {
  0%, 100% { transform: scale(0.8); opacity: 0.4; }
  50% { transform: scale(1.2); opacity: 1; }
}

.panel-input {
  padding: 12px;
  border-top: 1px solid #edf2f7;
  display: flex;
  flex-direction: row;
  align-items: flex-end;
  gap: 8px;
  background: #fff;
}
.chat-textarea {
  flex: 1;
}
.send-btn-compact {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.loading-spinner-small {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 面板缩放动画 */
.panel-zoom-enter-active,
.panel-zoom-leave-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  transform-origin: bottom right;
}
.panel-zoom-enter-from,
.panel-zoom-leave-to {
  opacity: 0;
  transform: scale(0.5) translateY(20px);
}

/* 内容格式化样式 */
.content-wrapper {
  word-break: break-word;
}
.list-item {
  display: flex;
  gap: 6px;
  margin: 4px 0;
}
.bullet {
  color: #1a73e8;
  font-weight: bold;
}
strong {
  color: #111;
  font-weight: 600;
}
.user .content-wrapper strong {
  color: #fff;
}

/* 消息列表动画 */
:deep(.el-textarea__inner) {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  resize: none;
  padding: 10px 12px;
  font-size: 14px;
  transition: all 0.2s;
  background: #f8fafc;
}
:deep(.el-textarea__inner:focus) {
  border-color: #1a73e8;
  background: #fff;
  box-shadow: 0 0 0 3px rgba(26, 115, 232, 0.1);
}
@media (max-width: 420px) {
  .chat-widget.open {
    width: 92vw;
    height: 70vh;
  }
}
/* 全局禁选中状态（拖动时） */
:global(body.mcw-no-select) {
  user-select: none;
  -webkit-user-select: none;
  -ms-user-select: none;
}
</style>

