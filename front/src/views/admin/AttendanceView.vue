<template>
  <div class="fade-in">
    <!-- Controls -->
    <div class="card mb-6">
      <div class="controls-row">
        <div class="flex items-center gap-3 flex-wrap">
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
          <el-select v-model="selectedEmployee" placeholder="选择员工" clearable style="width:160px" @change="loadData">
            <el-option label="全部员工" value="" />
            <el-option v-for="e in employees" :key="e.id" :label="e.name" :value="e.id" />
          </el-select>
          <el-select v-model="selectedDept" placeholder="部门筛选" clearable style="width:140px" @change="loadData">
            <el-option label="全部部门" value="" />
            <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
          </el-select>
        </div>
        <div class="flex gap-2">
          <el-button :icon="Printer" @click="exportPDFAll" :disabled="!filteredData.length">导出PDF</el-button>
          <el-button :icon="Download" type="primary" @click="exportCSVAll" :disabled="!filteredData.length">导出CSV</el-button>
        </div>
      </div>
    </div>

    <!-- Stats summary -->
    <div class="stats-grid mb-6">
      <div class="stat-card blue">
        <div class="stat-label">统计员工数</div>
        <div class="stat-value">{{ filteredData.length }}<span class="stat-unit"> 人</span></div>
      </div>
      <div class="stat-card green">
        <div class="stat-label">平均出勤天数</div>
        <div class="stat-value">{{ avgDays }}<span class="stat-unit"> 天</span></div>
      </div>
      <div class="stat-card amber">
        <div class="stat-label">迟到人次</div>
        <div class="stat-value">{{ totalLate }}<span class="stat-unit"> 次</span></div>
      </div>
      <div class="stat-card red">
        <div class="stat-label">缺勤人次</div>
        <div class="stat-value">{{ totalAbsent }}<span class="stat-unit"> 次</span></div>
      </div>
    </div>

    <!-- Employee attendance table -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">{{ selectedMonth?.replace('-', '年') }}月 · 员工考勤汇总</span>
      </div>

      <el-table
        :data="filteredData"
        v-loading="loading"
        stripe
        border
        empty-text="暂无数据"
        style="width:100%"
      >
        <el-table-column prop="employeeName" label="姓名" width="90" fixed />
        <el-table-column prop="department" label="部门" width="100" />
        <el-table-column label="出勤天数" width="90" align="center">
          <template #default="{ row }">
            <span style="font-weight:600;color:#1a56db">{{ attendDays(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="总工时" width="80" align="center">
          <template #default="{ row }">{{ totalHours(row) }}h</template>
        </el-table-column>
        <el-table-column label="迟到" width="70" align="center">
          <template #default="{ row }">
            <span :style="{ color: countStatus(row, 'late') > 0 ? '#d97706' : '#9ca3af' }">
              {{ countStatus(row, 'late') }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="缺勤" width="70" align="center">
          <template #default="{ row }">
            <span :style="{ color: countStatus(row, 'absent') > 0 ? '#ef4444' : '#9ca3af' }">
              {{ countStatus(row, 'absent') }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="请假" width="70" align="center">
          <template #default="{ row }">
            <span style="color:#3b82f6">{{ countStatus(row, 'leave') }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Detail Dialog -->
    <el-dialog v-model="detailVisible" :title="`${detailEmployee?.employeeName} - ${selectedMonth?.replace('-', '年')}月考勤详情`" width="780px">
      <el-table :data="detailRecords" stripe size="small" border empty-text="暂无数据">
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="weekday" label="星期" width="75" />
        <el-table-column label="上班时间" width="100">
          <template #default="{ row }">{{ row.checkInTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="下班时间" width="100">
          <template #default="{ row }">{{ row.checkOutTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="工时" width="80">
          <template #default="{ row }">{{ row.workHours != null ? row.workHours.toFixed(1) + 'h' : '-' }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <span :class="`badge badge-${row.status}`">{{ statusLabel(row.status) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="exportDetailPDF">导出PDF</el-button>
        <el-button @click="exportDetailCSV">导出CSV</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminAttendanceApi, adminEmployeeApi } from '@/api'
import { exportCSV, exportPDF, statusText } from '@/utils/export'
import { Printer, Download } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const selectedMonth = ref(dayjs().format('YYYY-MM'))
const selectedEmployee = ref('')
const selectedDept = ref('')
const loading = ref(false)
const allData = ref([])
const employees = ref([])

const detailVisible = ref(false)
const detailEmployee = ref(null)
const detailRecords = computed(() => detailEmployee.value?.records || [])

const departments = computed(() => [...new Set(employees.value.map(e => e.department).filter(Boolean))])

const filteredData = computed(() => {
  let data = allData.value
  if (selectedEmployee.value) data = data.filter(d => d.employeeId === selectedEmployee.value)
  if (selectedDept.value) data = data.filter(d => d.department === selectedDept.value)
  return data
})

const STATUS_LABELS = {
  normal: '正常', late: '迟到', early: '早退', absent: '缺勤',
  leave: '请假', holiday: '节假日', weekend: '休息日', 'late-early': '迟到早退'
}
function statusLabel(s) { return STATUS_LABELS[s] || '-' }

function attendDays(row) {
  return (row.records || []).filter(r => r.checkInTime).length
}
function totalHours(row) {
  return ((row.records || []).reduce((s, r) => s + (r.workHours || 0), 0)).toFixed(1)
}
function countStatus(row, status) {
  return (row.records || []).filter(r =>
    status === 'late' ? ['late', 'late-early'].includes(r.status) : r.status === status
  ).length
}

const avgDays = computed(() => {
  if (!filteredData.value.length) return 0
  return (filteredData.value.reduce((s, r) => s + attendDays(r), 0) / filteredData.value.length).toFixed(1)
})
const totalLate = computed(() => filteredData.value.reduce((s, r) => s + countStatus(r, 'late'), 0))
const totalAbsent = computed(() => filteredData.value.reduce((s, r) => s + countStatus(r, 'absent'), 0))

function viewDetail(row) {
  detailEmployee.value = row
  detailVisible.value = true
}

function exportDetailPDF() {
  const [year, month] = selectedMonth.value.split('-').map(Number)
  const recs = detailEmployee.value?.records || []
  const sum = {
    totalDays: recs.filter(r => r.checkInTime).length,
    totalHours: recs.reduce((s, r) => s + (r.workHours || 0), 0),
    lateDays: countStatus(detailEmployee.value, 'late'),
    absentDays: countStatus(detailEmployee.value, 'absent'),
    leaveDays: countStatus(detailEmployee.value, 'leave')
  }
  exportPDF(recs, year, month, detailEmployee.value?.employeeName, sum)
}

function exportDetailCSV() {
  const [year, month] = selectedMonth.value.split('-').map(Number)
  exportCSV(detailEmployee.value?.records || [], year, month, detailEmployee.value?.employeeName)
}

function exportCSVAll() {
  const [year, month] = selectedMonth.value.split('-').map(Number)
  const allRecords = filteredData.value.flatMap(emp =>
    (emp.records || []).map(r => ({ ...r, employeeName: emp.employeeName, department: emp.department }))
  )
  exportCSV(allRecords, year, month, '全员')
}

function exportPDFAll() {
  // Open a combined print view
  const [year, month] = selectedMonth.value.split('-').map(Number)
  const sum = {
    totalDays: '-',
    totalHours: filteredData.value.reduce((s, r) => s + Number(totalHours(r)), 0).toFixed(1),
    lateDays: totalLate.value,
    absentDays: totalAbsent.value,
    leaveDays: '-'
  }
  const allRecords = filteredData.value.flatMap(emp =>
    (emp.records || []).map(r => ({ ...r }))
  )
  exportPDF(allRecords, year, month, '全员汇总', sum)
}

async function loadData() {
  if (!selectedMonth.value) return
  loading.value = true
  try {
    const [y, m] = selectedMonth.value.split('-').map(Number)
    allData.value = await adminAttendanceApi.getAll({ year: y, month: m })
  } catch {
    allData.value = []
  } finally {
    loading.value = false
  }
}

async function loadEmployees() {
  try {
    employees.value = await adminEmployeeApi.getList()
  } catch {
    employees.value = []
  }
}

onMounted(() => {
  loadEmployees()
  loadData()
})
</script>

<style scoped>
.controls-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
</style>
