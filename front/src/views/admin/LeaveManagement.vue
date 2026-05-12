<template>
  <div class="fade-in">
    <!-- Tabs & filter -->
    <div class="card mb-6">
      <div class="controls-row">
        <el-tabs v-model="activeTab" @tab-change="loadData" class="leave-tabs">
          <el-tab-pane name="pending">
            <template #label>
              <span>待审批
                <el-badge :value="pendingCount" :hidden="!pendingCount" :max="99" />
              </span>
            </template>
          </el-tab-pane>
          <el-tab-pane label="全部记录" name="all" />
          <el-tab-pane label="已批准" name="approved" />
          <el-tab-pane label="已拒绝" name="rejected" />
        </el-tabs>
        <el-input
          v-model="searchKey"
          placeholder="搜索员工姓名..."
          :prefix-icon="Search"
          clearable
          style="width:200px"
        />
      </div>
    </div>

    <!-- Leave cards -->
    <div v-if="loading">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="filtered.length === 0" class="card">
      <div class="empty-state">
        <el-icon size="60" color="#d1d5db"><DocumentChecked /></el-icon>
        <p>{{ activeTab === 'pending' ? '暂无待审批的请假申请' : '暂无记录' }}</p>
      </div>
    </div>

    <div v-else class="leave-grid">
      <div v-for="item in filtered" :key="item.id" class="leave-card">
        <div class="leave-card-header">
          <div class="employee-info">
            <div class="emp-avatar">{{ item.employeeName?.charAt(0) }}</div>
            <div>
              <div class="emp-name">{{ item.employeeName }}</div>
              <div class="emp-dept text-sm text-gray">{{ item.department }}</div>
            </div>
          </div>
          <span :class="`badge badge-${item.status}`">{{ statusLabel(item.status) }}</span>
        </div>

        <div class="leave-card-body">
          <div class="info-row">
            <el-icon><Tickets /></el-icon>
            <span>请假类型：<strong>{{ typeLabel(item.type) }}</strong></span>
          </div>
          <div class="info-row">
            <el-icon><Calendar /></el-icon>
            <span>{{ item.startDate }} ~ {{ item.endDate }}（共 <strong>{{ item.days }}</strong> 天）</span>
          </div>
          <div class="info-row reason">
            <el-icon><ChatSquare /></el-icon>
            <span>{{ item.reason }}</span>
          </div>
          <div class="info-row text-sm text-gray">
            <el-icon><Clock /></el-icon>
            <span>提交时间：{{ item.createdAt }}</span>
          </div>
        </div>

        <!-- Approve/reject actions -->
        <div v-if="item.status === 'pending'" class="leave-card-actions">
          <el-button type="success" @click="handleApprove(item)">
            <el-icon><Check /></el-icon> 批准
          </el-button>
          <el-button type="danger" plain @click="openReject(item)">
            <el-icon><Close /></el-icon> 拒绝
          </el-button>
        </div>

        <div v-else-if="item.approverComment" class="approver-comment">
          <el-icon><InfoFilled /></el-icon>
          审批意见：{{ item.approverComment }}
        </div>
      </div>
    </div>

    <!-- Reject dialog -->
    <el-dialog v-model="rejectVisible" title="拒绝请假申请" width="440px">
      <div class="mb-4">
        <p class="text-sm text-gray mb-4">
          请填写拒绝原因，该信息将通知给员工
          <strong>{{ rejectTarget?.employeeName }}</strong>。
        </p>
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="4"
          placeholder="请输入拒绝原因..."
          maxlength="200"
          show-word-limit
        />
      </div>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="actionLoading" @click="handleReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminLeaveApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const activeTab = ref('pending')
const loading = ref(false)
const actionLoading = ref(false)
const leaveList = ref([])
const searchKey = ref('')
const rejectVisible = ref(false)
const rejectTarget = ref(null)
const rejectReason = ref('')

const pendingCount = computed(() => leaveList.value.filter(l => l.status === 'pending').length)

const filtered = computed(() => {
  let data = leaveList.value
  if (activeTab.value !== 'all') data = data.filter(l => l.status === activeTab.value)
  if (searchKey.value) data = data.filter(l => l.employeeName?.includes(searchKey.value))
  return data
})

const TYPE_LABELS = {
  annual: '年假', sick: '病假', personal: '事假',
  marriage: '婚假', bereavement: '丧假', compensatory: '调休', other: '其他'
}
const STATUS_LABELS = { pending: '审批中', approved: '已批准', rejected: '已拒绝' }
function typeLabel(t) { return TYPE_LABELS[t] || t }
function statusLabel(s) { return STATUS_LABELS[s] || s }

async function loadData() {
  loading.value = true
  try {
    leaveList.value = await adminLeaveApi.getList({ status: 'all' })
  } catch {
    leaveList.value = []
  } finally {
    loading.value = false
  }
}

async function handleApprove(item) {
  try {
    await adminLeaveApi.approve(item.id)
    item.status = 'approved'
    ElMessage.success(`已批准 ${item.employeeName} 的请假申请`)
  } catch (err) {
    ElMessage.error(err?.message || '操作失败')
  }
}

function openReject(item) {
  rejectTarget.value = item
  rejectReason.value = ''
  rejectVisible.value = true
}

async function handleReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写拒绝原因')
    return
  }
  actionLoading.value = true
  try {
    await adminLeaveApi.reject(rejectTarget.value.id, { reason: rejectReason.value })
    rejectTarget.value.status = 'rejected'
    rejectTarget.value.approverComment = rejectReason.value
    rejectVisible.value = false
    ElMessage.success('已拒绝该请假申请')
  } catch (err) {
    ElMessage.error(err?.message || '操作失败')
  } finally {
    actionLoading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.controls-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.leave-tabs { margin-bottom: 0; }
:deep(.el-tabs__header) { margin: 0; }

.empty-state {
  padding: 60px 0;
  text-align: center;
  color: #9ca3af;
}
.empty-state p { margin-top: 12px; font-size: 15px; }

.leave-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
}

.leave-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  border: 1px solid #e4e7ed;
  transition: box-shadow 0.15s;
}

.leave-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }

.leave-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.employee-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.emp-avatar {
  width: 40px; height: 40px;
  border-radius: 50%;
  background: #dbeafe;
  color: #2563eb;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 600;
}

.emp-name { font-size: 15px; font-weight: 600; color: #1a1a2e; }

.leave-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f3f4f6;
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #374151;
}

.info-row .el-icon { margin-top: 1px; flex-shrink: 0; }
.info-row.reason { color: #6b7280; line-height: 1.5; }

.leave-card-actions {
  display: flex;
  gap: 8px;
}

.leave-card-actions .el-button { flex: 1; }

.approver-comment {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12px;
  color: #6b7280;
  background: #f8fafc;
  border-radius: 6px;
  padding: 8px 10px;
}
</style>
