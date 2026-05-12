<template>
  <div class="fade-in">
    <!-- Check-in card -->
    <div class="checkin-card mb-6">
      <div class="clock-display">{{ currentTime }}</div>
      <div class="date-display">{{ dateLabel }}</div>

      <div v-if="!todayData">
        <div style="height:140px;display:flex;align-items:center;justify-content:center">
          <el-icon class="is-loading" size="40" color="rgba(255,255,255,0.5)"><Loading /></el-icon>
        </div>
      </div>
      <div v-else>
        <!-- Not checked in -->
        <button v-if="!todayData.checkedIn" class="checkin-btn" @click="handleCheckIn" :disabled="checkInLoading">
          <el-icon size="32"><VideoPause /></el-icon>
          <span>上班打卡</span>
        </button>
        <!-- Checked in, not checked out -->
        <button v-else-if="!todayData.checkOutTime" class="checkin-btn checked-in" @click="handleCheckOut" :disabled="checkOutLoading">
          <el-icon size="32"><VideoPlay /></el-icon>
          <span>下班打卡</span>
        </button>
        <!-- Both done -->
        <button v-else class="checkin-btn completed" disabled>
          <el-icon size="32"><CircleCheck /></el-icon>
          <span>已完成</span>
        </button>
      </div>

      <div class="time-info" v-if="todayData">
        <div class="time-info-item">
          <div class="time-info-label">上班时间</div>
          <div class="time-info-value">{{ todayData.checkInTime || '--:--' }}</div>
        </div>
        <div class="time-info-item">
          <div class="time-info-label">工作时长</div>
          <div class="time-info-value">{{ workingHours }}</div>
        </div>
        <div class="time-info-item">
          <div class="time-info-label">下班时间</div>
          <div class="time-info-value">{{ todayData.checkOutTime || '--:--' }}</div>
        </div>
      </div>
    </div>

    <!-- Stats -->
    <div class="stats-grid">
      <div class="stat-card blue">
        <div class="stat-label">本月出勤天数</div>
        <div class="stat-value">{{ stats.totalDays }}<span class="stat-unit"> 天</span></div>
      </div>
      <div class="stat-card green">
        <div class="stat-label">本月总工时</div>
        <div class="stat-value">{{ stats.totalHours }}<span class="stat-unit"> h</span></div>
      </div>
      <div class="stat-card amber">
        <div class="stat-label">迟到次数</div>
        <div class="stat-value">{{ stats.lateDays }}<span class="stat-unit"> 次</span></div>
      </div>
      <div class="stat-card purple">
        <div class="stat-label">请假天数</div>
        <div class="stat-value">{{ stats.leaveDays }}<span class="stat-unit"> 天</span></div>
      </div>
    </div>

    <!-- Recent records -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">近期考勤记录</span>
        <el-button text type="primary" @click="$router.push('/employee/monthly')">查看全部 →</el-button>
      </div>
      <el-table :data="recentRecords" stripe v-loading="tableLoading" empty-text="暂无考勤记录">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="weekday" label="星期" width="80" />
        <el-table-column label="上班时间" width="100">
          <template #default="{ row }">{{ row.checkInTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="下班时间" width="100">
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
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { attendanceApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
dayjs.locale('zh-cn')

const currentTime = ref(dayjs().format('HH:mm:ss'))
const dateLabel = computed(() => dayjs().format('YYYY年MM月DD日 dddd'))

const todayData = ref(null)
const tableLoading = ref(false)
const checkInLoading = ref(false)
const checkOutLoading = ref(false)
const recentRecords = ref([])
const stats = ref({ totalDays: 0, totalHours: 0, lateDays: 0, leaveDays: 0 })

const workingHours = computed(() => {
  if (!todayData.value?.checkInTime) return '--:--'
  if (todayData.value?.checkOutTime) {
    return todayData.value.workHours ? todayData.value.workHours.toFixed(1) + 'h' : '-'
  }
  // Live calculation
  const start = dayjs(`${dayjs().format('YYYY-MM-DD')} ${todayData.value.checkInTime}`)
  const diff = dayjs().diff(start, 'minute')
  const h = Math.floor(diff / 60)
  const m = diff % 60
  return `${h}h${m}m`
})

const STATUS_LABELS = {
  normal: '正常', late: '迟到', early: '早退', absent: '缺勤',
  leave: '请假', holiday: '节假日', weekend: '休息日', 'late-early': '迟到早退'
}
function statusLabel(s) { return STATUS_LABELS[s] || '-' }

let timer = null

async function loadToday() {
  try {
    const data = await attendanceApi.getToday()
    console.log('todayAttendance:', data)
    todayData.value = data
  } catch {
    todayData.value = { checkedIn: false, checkInTime: null, checkOutTime: null }
  }
}

async function loadMonthly() {
  tableLoading.value = true
  try {
    const now = dayjs()
    const records = await attendanceApi.getMonthly(now.year(), now.month() + 1)
    recentRecords.value = [...records].reverse().slice(0, 7)
    console.log(recentRecords.value)

    const workDays = records.filter(r => !['weekend', 'holiday'].includes(r.status))
    stats.value = {
      totalDays: records.filter(r => r.checkInTime).length,
      totalHours: parseFloat(records.reduce((s, r) => s + (r.workHours || 0), 0).toFixed(1)),
      lateDays: records.filter(r => r.status === 'late' || r.status === 'late-early').length,
      leaveDays: records.filter(r => r.status === 'leave').length
    }
  } catch {
    recentRecords.value = []
  } finally {
    tableLoading.value = false
  }
}

async function handleCheckIn() {
  checkInLoading.value = true
  try {
    const res = await attendanceApi.checkIn()
    todayData.value = res
    ElMessage.success(`打卡成功！上班时间：${res.checkInTime}`)
  } catch (err) {
    ElMessage.error(err?.message || '打卡失败，请重试')
  } finally {
    checkInLoading.value = false
  }
}

async function handleCheckOut() {
  await ElMessageBox.confirm('确认下班打卡？', '下班打卡', {
    confirmButtonText: '确认', cancelButtonText: '取消', type: 'info'
  })
  checkOutLoading.value = true
  try {
    const res = await attendanceApi.checkOut()
    todayData.value = res
    ElMessage.success(`下班打卡成功！工作时长：${res.workHours?.toFixed(1)}h`)
    loadMonthly()
  } catch (err) {
    ElMessage.error(err?.message || '打卡失败，请重试')
  } finally {
    checkOutLoading.value = false
  }
}

onMounted(() => {
  loadToday()
  loadMonthly()
  timer = setInterval(() => {
    currentTime.value = dayjs().format('HH:mm:ss')
  }, 1000)
})

onUnmounted(() => clearInterval(timer))
</script>
