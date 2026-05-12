<template>
  <div class="fade-in" style="display:grid;grid-template-columns:1fr 1fr;gap:24px;align-items:start">
    <!-- Send Message Panel -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">发送消息</span>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
        <el-form-item label="发送对象" prop="toType">
          <el-radio-group v-model="form.toType" @change="form.toId = null">
            <el-radio-button value="broadcast">
              <el-icon><Promotion /></el-icon> 全体员工
            </el-radio-button>
            <el-radio-button value="single">
              <el-icon><User /></el-icon> 指定员工
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="form.toType === 'single'" label="选择员工" prop="toId">
          <el-select
            v-model="form.toId"
            placeholder="搜索员工姓名或部门"
            filterable
            style="width:100%"
          >
            <el-option-group v-for="dept in groupedEmployees" :key="dept.name" :label="dept.name">
              <el-option
                v-for="emp in dept.employees"
                :key="emp.id"
                :label="emp.name"
                :value="emp.id"
              >
                <span>{{ emp.name }}</span>
                <span class="text-sm text-gray" style="margin-left:8px">{{ emp.position }}</span>
              </el-option>
            </el-option-group>
          </el-select>
        </el-form-item>

        <el-form-item label="消息内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入消息内容..."
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <!-- Quick templates -->
        <div class="templates">
          <span class="template-label">快速模板：</span>
          <el-button
            v-for="t in templates"
            :key="t.label"
            size="small"
            plain
            @click="form.content = t.content"
          >{{ t.label }}</el-button>
        </div>

        <el-button
          type="primary"
          size="large"
          style="width:100%;margin-top:16px"
          :loading="sending"
          :icon="Promotion"
          @click="handleSend"
        >
          {{ form.toType === 'broadcast' ? '群发消息' : '发送消息' }}
        </el-button>
      </el-form>
    </div>

    <!-- Sent history -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">发送记录</span>
        <el-button text @click="loadHistory">
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>

      <div v-if="historyLoading">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="history.length === 0" class="empty-state">
        <el-icon size="48" color="#d1d5db"><ChatDotRound /></el-icon>
        <p>暂无发送记录</p>
      </div>

      <div v-else class="history-list">
        <div v-for="msg in history" :key="msg.id" class="history-item">
          <div class="history-item-header">
            <div class="flex items-center gap-2">
              <div class="msg-type-icon" :class="msg.isBroadcast ? 'broadcast' : 'direct'">
                <el-icon><Promotion v-if="msg.isBroadcast" /><User v-else /></el-icon>
              </div>
              <div>
                <div class="history-to">
                  {{ msg.isBroadcast ? '📢 全体员工' : `→ ${msg.toName}` }}
                </div>
                <div class="history-time text-sm text-gray">{{ formatTime(msg.createdAt) }}</div>
              </div>
            </div>
          </div>
          <div class="history-content">{{ msg.content }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminMessageApi, adminEmployeeApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const formRef = ref()
const sending = ref(false)
const historyLoading = ref(false)
const history = ref([])
const employees = ref([])

const form = ref({
  toType: 'broadcast',
  toId: null,
  content: ''
})

const rules = {
  toType: [{ required: true }],
  toId: [{
    validator: (rule, val, cb) => {
      if (form.value.toType === 'single' && !val) cb(new Error('请选择员工'))
      else cb()
    },
    trigger: 'change'
  }],
  content: [
    { required: true, message: '请输入消息内容', trigger: 'blur' },
    { min: 2, message: '消息内容至少2个字', trigger: 'blur' }
  ]
}

const templates = [
  { label: '会议通知', content: '请注意！明天上午10:00在会议室召开全体员工会议，请准时参加。' },
  { label: '考勤提醒', content: '请各位同事注意考勤，按时打卡。迟到、早退将影响绩效考核。' },
  { label: '节日祝福', content: '祝全体员工节日快乐！愿工作顺心、生活美满！' },
  { label: '系统维护', content: '系统将于今晚22:00-次日2:00进行维护，请提前保存工作内容。' }
]

const groupedEmployees = computed(() => {
  const groups = {}
  employees.value.forEach(emp => {
    const dept = emp.department || '未分配'
    if (!groups[dept]) groups[dept] = []
    groups[dept].push(emp)
  })
  return Object.entries(groups).map(([name, emps]) => ({ name, employees: emps }))
})

function formatTime(t) {
  if (!t) return ''
  const d = dayjs(t)
  if (dayjs().diff(d, 'day') < 1) return d.fromNow()
  return d.format('MM-DD HH:mm')
}

async function handleSend() {
  await formRef.value.validate(async valid => {
    if (!valid) return
    sending.value = true
    try {
      if (form.value.toType === 'broadcast') {
        await adminMessageApi.broadcast({ content: form.value.content })
        ElMessage.success('群发消息成功！')
      } else {
        const emp = employees.value.find(e => e.id === form.value.toId)
        await adminMessageApi.send({ toId: form.value.toId, content: form.value.content })
        ElMessage.success(`消息已发送给 ${emp?.name}`)
      }
      form.value.content = ''
      form.value.toId = null
      loadHistory()
    } catch (err) {
      ElMessage.error(err?.message || '发送失败，请重试')
    } finally {
      sending.value = false
    }
  })
}

async function loadHistory() {
  historyLoading.value = true
  try {
    history.value = await adminMessageApi.getList()
  } catch {
    history.value = []
  } finally {
    historyLoading.value = false
  }
}

onMounted(async () => {
  try {
    employees.value = await adminEmployeeApi.getList()
  } catch {}
  loadHistory()
})
</script>

<style scoped>
.templates {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
}

.template-label {
  font-size: 12px;
  color: #6b7280;
  margin-right: 4px;
}

.empty-state {
  padding: 48px 0;
  text-align: center;
  color: #9ca3af;
}
.empty-state p { margin-top: 12px; font-size: 14px; }

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 600px;
  overflow-y: auto;
}

.history-item {
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  padding: 14px;
  transition: box-shadow 0.15s;
}

.history-item:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.08); }

.history-item-header { margin-bottom: 10px; }

.msg-type-icon {
  width: 36px; height: 36px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.msg-type-icon.broadcast { background: #ede9fe; color: #7c3aed; }
.msg-type-icon.direct { background: #dbeafe; color: #2563eb; }

.history-to { font-size: 13px; font-weight: 600; color: #1a1a2e; }
.history-time { margin-top: 1px; }

.history-content {
  font-size: 13px;
  color: #4b5563;
  line-height: 1.6;
  background: #f8fafc;
  border-radius: 6px;
  padding: 10px 12px;
  word-break: break-word;
}
</style>
