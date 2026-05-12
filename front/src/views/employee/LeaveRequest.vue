<template>
  <div class="fade-in">
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:24px;align-items:start">
      <!-- Apply form -->
      <div class="card">
        <div class="card-header">
          <span class="card-title">申请请假</span>
        </div>

        <el-form :model="form" :rules="rules" ref="formRef" label-position="top">
          <el-form-item label="请假类型" prop="type">
            <el-select v-model="form.type" placeholder="选择请假类型" style="width:100%">
              <el-option label="年假" value="annual" />
              <el-option label="病假" value="sick" />
              <el-option label="事假" value="personal" />
              <el-option label="婚假" value="marriage" />
              <el-option label="丧假" value="bereavement" />
              <el-option label="调休" value="compensatory" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-form-item>

          <el-form-item label="请假日期" prop="dateRange">
            <el-date-picker
              v-model="form.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width:100%"
              @change="calcDays"
            />
          </el-form-item>

          <el-form-item label="请假天数">
            <el-input :model-value="form.days ? `${form.days} 天` : ''" readonly placeholder="自动计算" />
          </el-form-item>

          <el-form-item label="请假原因" prop="reason">
            <el-input
              v-model="form.reason"
              type="textarea"
              :rows="4"
              placeholder="请详细说明请假原因..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-button type="primary" size="large" style="width:100%" :loading="submitting" @click="handleSubmit">
            提交申请
          </el-button>
        </el-form>
      </div>

      <!-- Leave history -->
      <div class="card">
        <div class="card-header">
          <span class="card-title">请假记录</span>
          <el-button text @click="loadHistory">
            <el-icon><Refresh /></el-icon>
          </el-button>
        </div>

        <div v-if="historyLoading" class="loading-placeholder">
          <el-skeleton :rows="4" animated />
        </div>

        <div v-else-if="history.length === 0" class="empty-state">
          <el-icon size="48" color="#d1d5db"><Document /></el-icon>
          <p>暂无请假记录</p>
        </div>

        <div v-else class="leave-list">
          <div v-for="item in history" :key="item.id" class="leave-item">
            <div class="leave-item-header">
              <div class="flex items-center gap-2">
                <span class="leave-type-tag" :class="item.type">{{ typeLabel(item.type) }}</span>
                <span class="text-sm text-gray">{{ item.days }} 天</span>
              </div>
              <span :class="`badge badge-${item.status}`">{{ statusLabel(item.status) }}</span>
            </div>
            <div class="leave-dates">
              <el-icon><Calendar /></el-icon>
              {{ item.startDate }} ~ {{ item.endDate }}
            </div>
            <div class="leave-reason">{{ item.reason }}</div>
            <div v-if="item.approverComment" class="leave-comment">
              <el-icon><ChatSquare /></el-icon>
              审批意见：{{ item.approverComment }}
            </div>
            <div class="leave-meta text-sm text-gray">提交于 {{ item.createdAt }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { leaveApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const formRef = ref()
const submitting = ref(false)
const historyLoading = ref(false)
const history = ref([])

const form = ref({
  type: '',
  dateRange: null,
  days: 0,
  reason: ''
})

const rules = {
  type: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择请假日期', trigger: 'change' }],
  reason: [
    { required: true, message: '请填写请假原因', trigger: 'blur' },
    { min: 5, message: '请假原因至少5个字', trigger: 'blur' }
  ]
}

const TYPE_LABELS = {
  annual: '年假', sick: '病假', personal: '事假',
  marriage: '婚假', bereavement: '丧假', compensatory: '调休', other: '其他'
}
const STATUS_LABELS = { pending: '审批中', approved: '已批准', rejected: '已拒绝' }

function typeLabel(t) { return TYPE_LABELS[t] || t }
function statusLabel(s) { return STATUS_LABELS[s] || s }

function calcDays() {
  if (!form.value.dateRange?.[0] || !form.value.dateRange?.[1]) {
    form.value.days = 0
    return
  }
  const start = dayjs(form.value.dateRange[0])
  const end = dayjs(form.value.dateRange[1])
  // Count working days (Mon-Fri)
  let days = 0
  let cur = start
  while (!cur.isAfter(end)) {
    if (cur.day() !== 0 && cur.day() !== 6) days++
    cur = cur.add(1, 'day')
  }
  form.value.days = days
}

async function handleSubmit() {
  await formRef.value.validate(async valid => {
    if (!valid) return
    if (!form.value.days) {
      ElMessage.warning('请假天数不能为0，请检查所选日期')
      return
    }
    submitting.value = true
    try {
      await leaveApi.apply({
        type: form.value.type,
        startDate: form.value.dateRange[0],
        endDate: form.value.dateRange[1],
        days: form.value.days,
        reason: form.value.reason
      })
      ElMessage.success('请假申请已提交，等待审批')
      formRef.value.resetFields()
      form.value.days = 0
      form.value.dateRange = null
      loadHistory()
    } catch (err) {
      ElMessage.error(err?.message || '提交失败，请重试')
    } finally {
      submitting.value = false
    }
  })
}

async function loadHistory() {
  historyLoading.value = true
  try {
    history.value = await leaveApi.getList()
  } catch {
    history.value = []
  } finally {
    historyLoading.value = false
  }
}

onMounted(loadHistory)
</script>

<style scoped>
.loading-placeholder, .empty-state {
  padding: 32px 0;
  text-align: center;
  color: #9ca3af;
}

.empty-state p { margin-top: 12px; font-size: 14px; }

.leave-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 600px;
  overflow-y: auto;
}

.leave-item {
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
  transition: box-shadow 0.15s;
}

.leave-item:hover { box-shadow: 0 2px 8px rgba(0,0,0,0.08); }

.leave-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.leave-type-tag {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
}

.leave-type-tag.annual { background: #ecfdf5; color: #059669; }
.leave-type-tag.sick { background: #fff7ed; color: #d97706; }
.leave-type-tag.personal { background: #eff6ff; color: #2563eb; }
.leave-type-tag.marriage { background: #fdf2f8; color: #db2777; }
.leave-type-tag.bereavement { background: #f3f4f6; color: #374151; }
.leave-type-tag.compensatory { background: #f0fdf4; color: #16a34a; }
.leave-type-tag.other { background: #f3f4f6; color: #6b7280; }

.leave-dates {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #374151;
  margin-bottom: 6px;
}

.leave-reason {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 6px;
  line-height: 1.5;
}

.leave-comment {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 12px;
  color: #374151;
  background: #fef9c3;
  border-radius: 6px;
  padding: 8px;
  margin-bottom: 6px;
}

.leave-meta { font-size: 11px; }
</style>
