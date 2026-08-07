<template>
  <div class="chat-container">
    <el-card class="chat-card">
      <template #header>
        <div class="chat-header">
          <span class="chat-title">🤖 智能问答助手</span>
          <el-tag size="small" type="info">基于本地知识库</el-tag>
        </div>
      </template>

      <div class="chat-body" ref="chatBody">
        <div v-if="messages.length === 0" class="chat-empty">
          <div class="empty-icon">💬</div>
          <p>欢迎使用智能问答，您可以询问关于：</p>
          <div class="hint-tags">
            <el-tag v-for="h in hints" :key="h" @click="ask(h)" class="hint-tag">{{ h }}</el-tag>
          </div>
        </div>
        <div v-for="(msg, idx) in messages" :key="idx" :class="['msg-row', msg.role]">
          <div class="msg-avatar">
            <span v-if="msg.role === 'user'">👤</span>
            <span v-else>🤖</span>
          </div>
          <div class="msg-bubble">
            <div class="msg-text" v-html="msg.content"></div>
            <div v-if="msg.sources && msg.sources.length" class="msg-sources">
              <el-collapse>
                <el-collapse-item title="📚 参考资料 ({{ msg.sources.length }} 条)">
                  <div v-for="(s, i) in msg.sources" :key="i" class="source-item">
                    <el-tag size="small" type="success">{{ s.source }}</el-tag>
                    <span class="source-text">{{ s.text }}</span>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </div>
        </div>
        <div v-if="loading" class="msg-row assistant">
          <div class="msg-avatar"><span>🤖</span></div>
          <div class="msg-bubble"><el-icon class="is-loading"><Loading /></el-icon> 思考中...</div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="input"
          placeholder="输入您的问题，按 Enter 发送..."
          @keyup.enter="send"
          :disabled="loading"
          clearable
        >
          <template #append>
            <el-button type="primary" @click="send" :disabled="loading" :icon="Promotion">
              发送
            </el-button>
          </template>
        </el-input>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import request from '@/utils/request'
import { Promotion, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const messages = ref([])
const input = ref('')
const loading = ref(false)
const chatBody = ref(null)

const hints = [
  '系统有哪些医师？',
  '医保政策有哪些？',
  '介绍阿莫西林胶囊',
  '华润医药有哪些政策？',
  '当前有多少名患者？',
  '必备材料有哪些？'
]

const ask = (q) => { input.value = q; send() }

const send = async () => {
  const q = input.value.trim()
  if (!q || loading.value) return
  messages.value.push({ role: 'user', content: q })
  input.value = ''
  loading.value = true
  await scrollToBottom()

  try {
    const res = await request.post('/chat/ask', { question: q })
    const data = res.data
    messages.value.push({
      role: 'assistant',
      content: formatAnswer(data.answer),
      sources: data.sources || []
    })
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '抱歉，请求失败，请稍后重试。' })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

const formatAnswer = (text) => {
  return text
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.+?)\*\*/g, '<b>$1</b>')
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}
</script>

<style scoped>
.chat-container { height: calc(100vh - 140px); display: flex; flex-direction: column; }
.chat-card { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.chat-card :deep(.el-card__body) { flex: 1; display: flex; flex-direction: column; overflow: hidden; padding: 0; }
.chat-header { display: flex; justify-content: space-between; align-items: center; }
.chat-title { font-size: 16px; font-weight: 600; }

.chat-body { flex: 1; overflow-y: auto; padding: 20px 24px; display: flex; flex-direction: column; gap: 16px; }
.chat-empty { text-align: center; padding: 60px 0; color: #909399; }
.empty-icon { font-size: 48px; margin-bottom: 16px; }
.hint-tags { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; margin-top: 16px; }
.hint-tag { cursor: pointer; transition: all .2s; }
.hint-tag:hover { transform: translateY(-2px); box-shadow: 0 2px 8px rgba(0,0,0,.1); }

.msg-row { display: flex; gap: 12px; max-width: 85%; animation: fadeIn .3s; }
.msg-row.user { align-self: flex-end; flex-direction: row-reverse; }
.msg-row.assistant { align-self: flex-start; }
.msg-avatar { width: 36px; height: 36px; border-radius: 50%; background: #f0f0f0; display: flex; align-items: center; justify-content: center; font-size: 18px; flex-shrink: 0; }
.msg-bubble { background: #f5f7fa; border-radius: 12px; padding: 12px 16px; line-height: 1.7; font-size: 14px; }
.user .msg-bubble { background: linear-gradient(135deg, #6366f1, #8b5cf6); color: #fff; }
.msg-text { word-break: break-word; }
.msg-sources { margin-top: 10px; }
.msg-sources :deep(.el-collapse-item__header) { font-size: 12px; height: 32px; line-height: 32px; border: none; }
.msg-sources :deep(.el-collapse-item__wrap) { border: none; }
.source-item { display: flex; gap: 8px; align-items: flex-start; margin-bottom: 8px; font-size: 12px; color: #606266; }
.source-text { flex: 1; }

.chat-input { padding: 16px 24px; border-top: 1px solid #ebeef5; background: #fff; }

@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
</style>
