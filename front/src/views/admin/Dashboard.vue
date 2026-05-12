<template>
  <div class="fade-in">
    <!-- Stats -->
    <div class="stats-grid mb-6">
      <div class="stat-card blue">
        <div class="stat-label">员工总数</div>
        <div class="stat-value">{{ stats.totalEmployees }}<span class="stat-unit"> 人</span></div>
      </div>
      <div class="stat-card green">
        <div class="stat-label">今日出勤</div>
        <div class="stat-value">{{ stats.todayPresent }}<span class="stat-unit"> 人</span></div>
      </div>
      <div class="stat-card amber">
        <div class="stat-label">今日迟到</div>
        <div class="stat-value">{{ stats.todayLate }}<span class="stat-unit"> 人</span></div>
      </div>
      <div class="stat-card red">
        <div class="stat-label">今日缺勤</div>
        <div class="stat-value">{{ stats.todayAbsent }}<span class="stat-unit"> 人</span></div>
      </div>
      <div class="stat-card purple">
        <div class="stat-label">待审批请假</div>
        <div class="stat-value">{{ stats.pendingLeave }}<span class="stat-unit"> 件</span></div>
      </div>
    </div>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:24px">
      <!-- Pending leave -->
      <div class="card">
        <div class="card-header">
          <span class="card-title">待审批请假</span>
          <el-button text type="primary" @click="$router.push('/admin/leave')">全部查看 →</el-button>
        </div>

        <div v-if="pendingLeave.length === 0" class="empty-state">
          <el-icon size="40" color="#d1d5db"><DocumentChecked /></el-icon>
          <p>暂无待审批的请假</p>
        </div>

        <div v-else class="pending-list">
          <div v-for="item in pendingLeave.slice(0,5)" :key="item.id" class="pending-item">
            <div class="emp-avatar">{{ item.employeeName?.charAt(0) }}</div>
            <div class="pending-info">
              <div class="pending-name">{{ item.employeeName }}
                <span class="text-sm text-gray">· {{ item.department }}</span>
              </div>
              <div class="pending-meta text-sm text-gray">
                {{ typeLabel(item.type) }} · {{ item.startDate }}~{{ item.endDate }} · {{ item.days }}天
              </div>
            </div>
            <div class="pending-actions">
              <el-button size="small" type="success" @click="quickApprove(item)">批准</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- Today attendance summary -->
      <div class="card">
        <div class="card-header">
          <span class="card-title">今日出勤概况</span>
          <el-button text type="primary" @click="$router.push('/admin/attendance')">详细查看 →</el-button>
        </div>

        <div class="attendance-pie">
          <div class="pie-item" v-for="item in todayPie" :key="item.label">
            <div class="pie-color" :style="{ background: item.color }"></div>
            <div class="pie-label">{{ item.label }}</div>
            <div class="pie-value">{{ item.value }} 人</div>
            <div class="pie-bar">
              <div class="pie-bar-fill" :style="{ width: `${item.pct}%`, background: item.color }"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminLeaveApi, adminAttendanceApi, adminEmployeeApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const stats = ref({ totalEmployees: 0, todayPresent: 0, todayLate: 0, todayAbsent: 0, pendingLeave: 0 })
const pendingLeave = ref([])
const todayRecords = ref([])

const TYPE_LABELS = {
  annual: '年假', sick: '病假', personal: '事假',
  marriage: '婚假', bereavement: '丧假', compensatory: '调休', other: '其他'
}
function typeLabel(t) { return TYPE_LABELS[t] || t }

const todayPie = computed(() => {
  const total = stats.value.totalEmployees || 1
  const present = stats.value.todayPresent - stats.value.todayLate
  const late = stats.value.todayLate
  const absent = stats.value.todayAbsent
  const leave = total - present - late - absent
  return [
    { label: '正常出勤', value: present, color: '#10b981', pct: (present / total) * 100 },
    { label: '迟到', value: late, color: '#f59e0b', pct: (late / total) * 100 },
    { label: '缺勤', value: absent, color: '#ef4444', pct: (absent / total) * 100 },
    { label: '请假', value: Math.max(0, leave), color: '#3b82f6', pct: (Math.max(0, leave) / total) * 100 }
  ]
})

async function loadData() {
  try {
    const [employees, pending, today] = await Promise.all([
      adminEmployeeApi.getList(),
      adminLeaveApi.getList({ status: 'pending' }),
      adminAttendanceApi.getAll({ year: dayjs().year(), month: dayjs().month() + 1 })
    ])

    pendingLeave.value = pending

    const todayStr = dayjs().format('YYYY-MM-DD')
    let present = 0, late = 0, absent = 0

    today.forEach(emp => {
      const rec = emp.records?.find(r => r.date === todayStr)
      if (!rec || rec.status === 'absent') absent++
      else if (rec.status === 'late' || rec.status === 'late-early') { present++; late++ }
      else if (rec.checkInTime) present++
    })

    stats.value = {
      totalEmployees: employees.length,
      todayPresent: present,
      todayLate: late,
      todayAbsent: absent,
      pendingLeave: pending.length
    }
  } catch {}
}

async function quickApprove(item) {
  try {
    await adminLeaveApi.approve(item.id)
    ElMessage.success(`已批准 ${item.employeeName} 的请假申请`)
    loadData()
  } catch (err) {
    ElMessage.error(err?.message || '操作失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.empty-state {
  padding: 32px 0;
  text-align: center;
  color: #9ca3af;
}
.empty-state p { margin-top: 10px; font-size: 14px; }

.pending-list { display: flex; flex-direction: column; gap: 12px; }

.pending-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 10px;
}

.emp-avatar {
  width: 38px; height: 38px;
  border-radius: 50%;
  background: #dbeafe;
  color: #2563eb;
  display: flex; align-items: center; justify-content: center;
  font-size: 15px; font-weight: 600;
  flex-shrink: 0;
}

.pending-info { flex: 1; min-width: 0; }
.pending-name { font-size: 14px; font-weight: 600; color: #1a1a2e; margin-bottom: 3px; }
.pending-meta { line-height: 1.4; }

.attendance-pie { display: flex; flex-direction: column; gap: 16px; }

.pie-item {
  display: grid;
  grid-template-columns: 12px 80px 50px 1fr;
  align-items: center;
  gap: 10px;
}

.pie-color { width: 12px; height: 12px; border-radius: 50%; }
.pie-label { font-size: 13px; color: #374151; }
.pie-value { font-size: 13px; font-weight: 600; color: #1a1a2e; text-align: right; }

.pie-bar {
  height: 6px;
  background: #f3f4f6;
  border-radius: 3px;
  overflow: hidden;
}

.pie-bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.5s ease;
}
</style>
