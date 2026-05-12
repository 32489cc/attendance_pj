<template>
  <div class="fade-in">
    <!-- Controls -->
    <div class="card mb-6 no-print">
      <div class="controls-row">
        <div class="flex items-center gap-3">
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            :clearable="false"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            @change="loadData"
            style="width:160px"
          />
          <span class="text-sm text-gray">共 {{ records.length }} 条记录</span>
        </div>
        <div class="flex gap-2">
          <el-button :icon="Printer" @click="exportPDF" :disabled="!records.length">导出PDF</el-button>
          <el-button :icon="Download" type="primary" @click="exportCSVData" :disabled="!records.length">导出CSV</el-button>
        </div>
      </div>
    </div>

    <!-- Summary stats -->
    <div class="stats-grid mb-6">
      <div class="stat-card blue">
        <div class="stat-label">出勤天数</div>
        <div class="stat-value">{{ summary.totalDays }}<span class="stat-unit"> 天</span></div>
      </div>
      <div class="stat-card green">
        <div class="stat-label">总工时</div>
        <div class="stat-value">{{ summary.totalHours.toFixed(1) }}<span class="stat-unit"> h</span></div>
      </div>
      <div class="stat-card amber">
        <div class="stat-label">迟到次数</div>
        <div class="stat-value">{{ summary.lateDays }}<span class="stat-unit"> 次</span></div>
      </div>
      <div class="stat-card red">
        <div class="stat-label">缺勤天数</div>
        <div class="stat-value">{{ summary.absentDays }}<span class="stat-unit"> 天</span></div>
      </div>
      <div class="stat-card purple">
        <div class="stat-label">请假天数</div>
        <div class="stat-value">{{ summary.leaveDays }}<span class="stat-unit"> 天</span></div>
      </div>
    </div>

    <!-- Calendar view -->
    <div class="card mb-6" id="print-area">
      <div class="card-header">
        <span class="card-title">{{ selectedMonth?.replace('-', '年') }}月 · 考勤日历</span>
      </div>

      <div class="calendar-grid">
        <div class="calendar-header" v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</div>
        <div
          v-for="(day, idx) in calendarDays"
          :key="idx"
          :class="['calendar-day', day.status, { today: day.isToday, empty: !day.date }]"
          :title="day.date ? `${day.date} ${statusLabel(day.status)}` : ''"
        >
          <span v-if="day.date">{{ day.dayNum }}</span>
          <div v-if="day.status && !['weekend','holiday','empty'].includes(day.status)" class="day-dot" :style="{ background: dotColor(day.status) }"></div>
        </div>
      </div>

      <!-- Legend -->
      <div class="legend">
        <span v-for="item in legendItems" :key="item.status" class="legend-item">
          <span class="legend-dot" :style="{ background: item.color }"></span>
          {{ item.label }}
        </span>
      </div>
    </div>

    <!-- Detail table -->
    <div class="card" id="table-area">
      <div class="card-header">
        <span class="card-title">考勤明细</span>
      </div>
      <el-table :data="workdayRecords" stripe v-loading="loading" empty-text="暂无数据">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="weekday" label="星期" width="80" />
        <el-table-column label="上班打卡" width="110">
          <template #default="{ row }">{{ row.checkInTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="下班打卡" width="110">
          <template #default="{ row }">{{ row.checkOutTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="工作时长" width="100">
          <template #default="{ row }">
            {{ row.workHours != null ? row.workHours.toFixed(1) + 'h' : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <span :class="`badge badge-${row.status}`">{{ statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注">
          <template #default="{ row }">
            <span class="text-sm text-gray">{{ row.remark || '' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { attendanceApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { exportCSV, exportPDF as doPDF, statusText } from '@/utils/export'
import { Printer, Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const auth = useAuthStore()
const selectedMonth = ref(dayjs().format('YYYY-MM'))
const records = ref([])
const loading = ref(false)

const STATUS_LABELS = {
  normal: '正常', late: '迟到', early: '早退', absent: '缺勤',
  leave: '请假', holiday: '节假日', weekend: '休息日', 'late-early': '迟到早退'
}
function statusLabel(s) { return STATUS_LABELS[s] || '-' }

const dotColor = s => ({
  normal: '#10b981', late: '#f59e0b', early: '#f59e0b', absent: '#ef4444',
  leave: '#3b82f6', holiday: '#8b5cf6', 'late-early': '#f97316'
}[s] || '#d1d5db')

const legendItems = [
  { status: 'normal', color: '#10b981', label: '正常' },
  { status: 'late', color: '#f59e0b', label: '迟到/早退' },
  { status: 'absent', color: '#ef4444', label: '缺勤' },
  { status: 'leave', color: '#3b82f6', label: '请假' },
  { status: 'holiday', color: '#8b5cf6', label: '节假日' }
]

const workdayRecords = computed(() =>
  records.value.filter(r => !['weekend'].includes(r.status))
)

const summary = computed(() => {
  const r = records.value
  return {
    totalDays: r.filter(d => d.checkInTime).length,
    totalHours: r.reduce((s, d) => s + (d.workHours || 0), 0),
    lateDays: r.filter(d => ['late', 'late-early'].includes(d.status)).length,
    absentDays: r.filter(d => d.status === 'absent').length,
    leaveDays: r.filter(d => d.status === 'leave').length
  }
})

const calendarDays = computed(() => {
  if (!selectedMonth.value) return []
  const [year, month] = selectedMonth.value.split('-').map(Number)
  const firstDay = dayjs(`${year}-${month}-01`)
  const daysInMonth = firstDay.daysInMonth()
  const startWeekday = firstDay.day()
  const today = dayjs().format('YYYY-MM-DD')

  const days = []
  for (let i = 0; i < startWeekday; i++) days.push({ date: null, status: 'empty' })

  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const record = records.value.find(r => r.date === dateStr)
    days.push({
      date: dateStr,
      dayNum: d,
      status: record?.status || (dayjs(dateStr).day() === 0 || dayjs(dateStr).day() === 6 ? 'weekend' : 'absent'),
      isToday: dateStr === today
    })
  }
  return days
})

async function loadData() {
  if (!selectedMonth.value) return
  loading.value = true
  try {
    const [year, month] = selectedMonth.value.split('-').map(Number)
    records.value = await attendanceApi.getMonthly(year, month)
  } catch {
    records.value = []
  } finally {
    loading.value = false
  }
}

function exportCSVData() {
  const [year, month] = selectedMonth.value.split('-').map(Number)
  exportCSV(records.value, year, month, auth.user?.name)
}

function exportPDF() {
  const [year, month] = selectedMonth.value.split('-').map(Number)
  doPDF(records.value, year, month, auth.user?.name, summary.value)
}

onMounted(loadData)
</script>

<style scoped>
.controls-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.legend {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #6b7280;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
</style>
