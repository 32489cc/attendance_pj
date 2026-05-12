<template>
  <div class="fade-in">
    <div class="card">
      <div class="card-header">
        <span class="card-title">消息通知</span>
        <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99">
          <span class="text-sm text-gray">共 {{ messages.length }} 条消息</span>
        </el-badge>
      </div>

      <div v-if="loading">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="messages.length === 0" class="empty-state">
        <el-icon size="60" color="#d1d5db"><Message /></el-icon>
        <p>暂无消息</p>
      </div>

      <div v-else class="message-list">
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="message-item"
          :class="{ unread: !msg.read }"
          @click="markRead(msg)"
        >
          <div class="msg-avatar" :class="msg.isBroadcast ? 'broadcast' : 'direct'">
            <el-icon><ChatDotRound v-if="msg.isBroadcast" /><User v-else /></el-icon>
          </div>
          <div class="msg-body">
            <div class="msg-header">
              <span class="msg-from">{{ msg.isBroadcast ? '全体通知' : msg.fromName }}</span>
              <span class="msg-time">{{ formatTime(msg.createdAt) }}</span>
            </div>
            <div class="msg-content">{{ msg.content }}</div>
          </div>
          <div v-if="!msg.read" class="unread-dot"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { messageApi } from '@/api'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const messages = ref([])
const loading = ref(false)
const unreadCount = computed(() => messages.value.filter(m => !m.read).length)

function formatTime(t) {
  if (!t) return ''
  const d = dayjs(t)
  const now = dayjs()
  if (now.diff(d, 'day') < 1) return d.fromNow()
  if (now.diff(d, 'day') < 7) return d.format('MM月DD日 HH:mm')
  return d.format('YYYY-MM-DD HH:mm')
}

async function loadMessages() {
  loading.value = true
  try {
    messages.value = await messageApi.getList()
  } catch {
    messages.value = []
  } finally {
    loading.value = false
  }
}

async function markRead(msg) {
  if (msg.read) return
  try {
    await messageApi.markRead(msg.id)
    msg.read = true
  } catch {}
}

onMounted(loadMessages)
</script>

<style scoped>
.empty-state {
  padding: 60px 0;
  text-align: center;
  color: #9ca3af;
}
.empty-state p { margin-top: 12px; font-size: 15px; }

.message-list {
  display: flex;
  flex-direction: column;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px 0;
  border-bottom: 1px solid #f3f4f6;
  cursor: pointer;
  transition: background 0.15s;
  position: relative;
  border-radius: 8px;
  padding: 16px 12px;
}

.message-item:hover { background: #f8fafc; }
.message-item.unread { background: #eff6ff; }
.message-item.unread:hover { background: #dbeafe; }

.msg-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
}

.msg-avatar.broadcast { background: #ede9fe; color: #7c3aed; }
.msg-avatar.direct { background: #dbeafe; color: #2563eb; }

.msg-body { flex: 1; min-width: 0; }

.msg-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.msg-from {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a2e;
}

.msg-time {
  font-size: 12px;
  color: #9ca3af;
}

.msg-content {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.6;
  word-break: break-word;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #2563eb;
  flex-shrink: 0;
  margin-top: 6px;
}
</style>
