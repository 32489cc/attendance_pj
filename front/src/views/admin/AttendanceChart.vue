<template>
  <div class="fade-in">
    <!-- 演示数据提示 -->
    <div v-if="isMockData" class="demo-banner mb-6">
      <el-icon><InfoFilled /></el-icon>
      当前展示的是演示数据（后端暂未返回真实数据）
    </div>

    <!-- 筛选栏 -->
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
          <el-select
            v-model="selectedEmployee"
            placeholder="选择员工"
            clearable
            style="width:160px"
            @change="onFilterChange"
          >
            <el-option label="全部员工" value="" />
            <el-option v-for="e in employees" :key="e.id" :label="e.name" :value="e.id" />
          </el-select>
          <el-select
            v-model="selectedDept"
            placeholder="部门筛选"
            clearable
            style="width:140px"
            @change="onFilterChange"
          >
            <el-option label="全部部门" value="" />
            <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
          </el-select>
        </div>
      </div>
    </div>

    <!-- 汇总数字卡片 -->
    <div class="stats-grid mb-6">
      <div class="stat-card blue">
        <div class="stat-label">平均出勤天数</div>
        <div class="stat-value">{{ summary.avgDays }}<span class="stat-unit"> 天</span></div>
      </div>
      <div class="stat-card green">
        <div class="stat-label">平均工时/天</div>
        <div class="stat-value">{{ summary.avgHours }}<span class="stat-unit"> h</span></div>
      </div>
      <div class="stat-card amber">
        <div class="stat-label">迟到率</div>
        <div class="stat-value">{{ summary.lateRate }}<span class="stat-unit"> %</span></div>
      </div>
      <div class="stat-card red">
        <div class="stat-label">缺勤率</div>
        <div class="stat-value">{{ summary.absentRate }}<span class="stat-unit"> %</span></div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="card">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <!-- Tab1: 打卡时间趋势（折线图） -->
        <el-tab-pane label="打卡时间趋势" name="clockTrend">
          <div ref="chartClockRef" class="chart-box" />
        </el-tab-pane>

        <!-- Tab2: 每日工时趋势（面积图） -->
        <el-tab-pane label="每日工时趋势" name="workHours">
          <div ref="chartHoursRef" class="chart-box" />
        </el-tab-pane>

        <!-- Tab3: 出勤状态分布（横向堆叠柱状图） -->
        <el-tab-pane label="出勤状态分布" name="statusBar">
          <div ref="chartBarRef" class="chart-box" />
        </el-tab-pane>

        <!-- Tab4: 整体状态占比（环形图） -->
        <el-tab-pane label="整体状态占比" name="statusPie">
          <div ref="chartPieRef" class="chart-box" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { adminAttendanceApi, adminEmployeeApi } from '@/api'
import { InfoFilled } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

// ── 响应式状态 ──────────────────────────────────────────────
const selectedMonth = ref(dayjs().format('YYYY-MM'))    // 当前选择的月份
const selectedEmployee = ref('')                         // 选中的员工 id，空字符串表示全部
const selectedDept = ref('')                             // 选中的部门，空字符串表示全部
const activeTab = ref('clockTrend')                      // 当前激活的 tab
const allData = ref([])                                  // 原始接口数据（或 mock 数据）
const employees = ref([])                                // 员工列表
const isMockData = ref(false)                            // 是否使用了演示数据

// ── DOM 引用与 ECharts 实例 ─────────────────────────────────
const chartClockRef = ref(null)  // 折线图容器
const chartHoursRef = ref(null)  // 面积图容器
const chartBarRef = ref(null)    // 柱状图容器
const chartPieRef = ref(null)    // 饼图容器

let chartClock = null   // ECharts 折线图实例
let chartHours = null   // ECharts 面积图实例
let chartBar = null     // ECharts 柱状图实例
let chartPie = null     // ECharts 饼图实例

// ResizeObserver，用于监听容器尺寸变化
let resizeObserver = null

// ── 颜色常量 ───────────────────────────────────────────────
const COLOR_PRIMARY = '#1a56db'   // 蓝色：主色
const COLOR_SUCCESS = '#10b981'   // 绿色：成功
const COLOR_WARNING = '#f59e0b'   // 橙色：警告
const COLOR_DANGER  = '#ef4444'   // 红色：危险
const COLOR_PURPLE  = '#8b5cf6'   // 紫色：请假
const COLOR_YELLOW  = '#eab308'   // 黄色：早退

const STATUS_COLORS = {
  normal:     COLOR_SUCCESS,
  late:       COLOR_WARNING,
  early:      COLOR_YELLOW,
  'late-early': '#fb923c',
  absent:     COLOR_DANGER,
  leave:      COLOR_PRIMARY,
  holiday:    COLOR_PURPLE,
  weekend:    '#d1d5db'
}

const STATUS_LABELS = {
  normal:     '正常',
  late:       '迟到',
  early:      '早退',
  'late-early': '迟到早退',
  absent:     '缺勤',
  leave:      '请假',
  holiday:    '节假日',
  weekend:    '休息日'
}

// ── 计算：部门列表 ─────────────────────────────────────────
const departments = computed(() =>
  [...new Set(employees.value.map(e => e.department).filter(Boolean))]
)

// ── 计算：筛选后的数据集合 ────────────────────────────────
const filteredData = computed(() => {
  let data = allData.value
  if (selectedEmployee.value) data = data.filter(d => d.employeeId === selectedEmployee.value)
  if (selectedDept.value) data = data.filter(d => d.department === selectedDept.value)
  return data
})

// ── 计算：当月工作日日期列表（跳过 weekend/holiday） ──────
const workDays = computed(() => {
  const [y, m] = selectedMonth.value.split('-').map(Number)
  const daysInMonth = dayjs(`${y}-${m}`).daysInMonth()
  const dates = []
  // 收集所有记录中 status 不是 weekend/holiday 的日期
  const allDates = new Set()
  for (const emp of filteredData.value) {
    for (const r of emp.records || []) {
      if (!['weekend', 'holiday'].includes(r.status)) allDates.add(r.date)
    }
  }
  // 按日期排序
  return Array.from(allDates).sort()
})

// ── 计算：汇总统计卡片数据 ────────────────────────────────
const summary = computed(() => {
  const data = filteredData.value
  if (!data.length) return { avgDays: 0, avgHours: 0, lateRate: 0, absentRate: 0 }

  let totalAttend = 0   // 总出勤天数
  let totalHours = 0    // 总工时
  let totalWork = 0     // 总工作日记录数
  let totalLate = 0     // 迟到次数
  let totalAbsent = 0   // 缺勤次数

  for (const emp of data) {
    const recs = emp.records || []
    const workRecs = recs.filter(r => !['weekend', 'holiday'].includes(r.status))
    totalWork += workRecs.length
    totalAttend += recs.filter(r => r.checkInTime).length
    totalHours += recs.reduce((s, r) => s + (r.workHours || 0), 0)
    totalLate += recs.filter(r => ['late', 'late-early'].includes(r.status)).length
    totalAbsent += recs.filter(r => r.status === 'absent').length
  }

  const empCount = data.length
  const avgDays = empCount ? (totalAttend / empCount).toFixed(1) : 0
  const avgHours = totalAttend ? (totalHours / totalAttend).toFixed(1) : 0
  const lateRate = totalWork ? ((totalLate / totalWork) * 100).toFixed(1) : 0
  const absentRate = totalWork ? ((totalAbsent / totalWork) * 100).toFixed(1) : 0

  return { avgDays, avgHours, lateRate, absentRate }
})

// ── Mock 数据生成 ──────────────────────────────────────────
// 若 API 返回空数组，生成当月演示数据
function generateMockData(year, month) {
  const mockEmployees = [
    { id: 'e1', name: '张三', department: '技术部' },
    { id: 'e2', name: '李四', department: '技术部' },
    { id: 'e3', name: '王五', department: '市场部' },
    { id: 'e4', name: '赵六', department: '市场部' },
    { id: 'e5', name: '陈七', department: '人事部' }
  ]

  const daysInMonth = dayjs(`${year}-${month}`).daysInMonth()

  // 正态分布随机数生成（Box-Muller）
  function randNormal(mean, std) {
    const u = Math.random()
    const v = Math.random()
    return mean + std * Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v)
  }

  // 将小时数转为 HH:mm 字符串
  function hourToTime(h) {
    const hh = Math.floor(h)
    const mm = Math.round((h - hh) * 60)
    return `${String(hh).padStart(2, '0')}:${String(mm).padStart(2, '0')}`
  }

  return mockEmployees.map(emp => {
    const records = []
    for (let day = 1; day <= daysInMonth; day++) {
      const date = dayjs(`${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`)
      const dateStr = date.format('YYYY-MM-DD')
      const dow = date.day() // 0=日 6=六
      const weekday = ['日', '一', '二', '三', '四', '五', '六'][dow]

      if (dow === 0 || dow === 6) {
        // 周末
        records.push({ date: dateStr, weekday, status: 'weekend', checkInTime: null, checkOutTime: null, workHours: null })
        continue
      }

      const rand = Math.random()
      if (rand < 0.05) {
        // 缺勤
        records.push({ date: dateStr, weekday, status: 'absent', checkInTime: null, checkOutTime: null, workHours: null })
      } else if (rand < 0.12) {
        // 请假
        records.push({ date: dateStr, weekday, status: 'leave', checkInTime: null, checkOutTime: null, workHours: null })
      } else {
        // 正常上班：上班时间正态分布 mean=9.0h std=0.4h，下班时间 mean=18.2h std=0.5h
        const inHour = Math.max(7.5, Math.min(12, randNormal(9.0, 0.4)))
        const outHour = Math.max(16, Math.min(22, randNormal(18.2, 0.5)))
        const workHours = outHour - inHour
        const checkIn = hourToTime(inHour)
        const checkOut = hourToTime(outHour)

        let status = 'normal'
        const isLate = inHour > 9.083      // 上班超过 09:05
        const isEarly = outHour < 17.917   // 下班早于 17:55
        if (isLate && isEarly) status = 'late-early'
        else if (isLate) status = 'late'
        else if (isEarly) status = 'early'

        records.push({ date: dateStr, weekday, status, checkInTime: checkIn, checkOutTime: checkOut, workHours })
      }
    }
    return { employeeId: emp.id, employeeName: emp.name, department: emp.department, records }
  })
}

// ── 数据加载 ──────────────────────────────────────────────
async function loadData() {
  if (!selectedMonth.value) return
  const [y, m] = selectedMonth.value.split('-').map(Number)
  try {
    const result = await adminAttendanceApi.getAll({ year: y, month: m })
    if (result && result.length > 0) {
      allData.value = result
      isMockData.value = false
    } else {
      // API 返回空，使用演示数据
      allData.value = generateMockData(y, m)
      isMockData.value = true
    }
  } catch {
    allData.value = generateMockData(y, m)
    isMockData.value = true
  }
  // 数据更新后重新渲染当前 tab 的图表
  await nextTick()
  renderActiveChart()
}

// ── 加载员工列表 ──────────────────────────────────────────
async function loadEmployees() {
  try {
    const result = await adminEmployeeApi.getList()
    employees.value = result || []
  } catch {
    employees.value = []
  }
}

// ── 筛选条件变化处理 ──────────────────────────────────────
async function onFilterChange() {
  await nextTick()
  renderActiveChart()
}

// ── Tab 切换处理 ───────────────────────────────────────────
async function onTabChange(name) {
  await nextTick()
  renderActiveChart()
}

// ── 渲染当前激活 tab 的图表 ────────────────────────────────
function renderActiveChart() {
  if (activeTab.value === 'clockTrend') renderClockTrend()
  else if (activeTab.value === 'workHours') renderWorkHours()
  else if (activeTab.value === 'statusBar') renderStatusBar()
  else if (activeTab.value === 'statusPie') renderStatusPie()
}

// ── 时间字符串转小时数（"09:30" → 9.5） ──────────────────
function timeToHour(timeStr) {
  if (!timeStr) return null
  const [h, mi] = timeStr.split(':').map(Number)
  return h + mi / 60
}

// ── Tab1: 打卡时间趋势折线图 ──────────────────────────────
function renderClockTrend() {
  if (!chartClockRef.value) return
  if (!chartClock) chartClock = echarts.init(chartClockRef.value)

  const dates = workDays.value
  const data = filteredData.value

  let inSeries, outSeries

  if (selectedEmployee.value && data.length === 1) {
    // 显示单员工的打卡时间
    const emp = data[0]
    const recMap = Object.fromEntries((emp.records || []).map(r => [r.date, r]))
    inSeries = dates.map(d => {
      const r = recMap[d]
      return r?.checkInTime ? timeToHour(r.checkInTime) : null
    })
    outSeries = dates.map(d => {
      const r = recMap[d]
      return r?.checkOutTime ? timeToHour(r.checkOutTime) : null
    })
  } else {
    // 显示所有筛选员工的平均打卡时间
    inSeries = dates.map(d => {
      const vals = data.flatMap(emp => {
        const r = (emp.records || []).find(rec => rec.date === d)
        return r?.checkInTime ? [timeToHour(r.checkInTime)] : []
      })
      return vals.length ? vals.reduce((a, b) => a + b, 0) / vals.length : null
    })
    outSeries = dates.map(d => {
      const vals = data.flatMap(emp => {
        const r = (emp.records || []).find(rec => rec.date === d)
        return r?.checkOutTime ? [timeToHour(r.checkOutTime)] : []
      })
      return vals.length ? vals.reduce((a, b) => a + b, 0) / vals.length : null
    })
  }

  // Y 轴刻度格式：小时数 → HH:mm 字符串
  function hourLabel(h) {
    if (h == null) return ''
    const hh = Math.floor(h)
    const mm = Math.round((h - hh) * 60)
    return `${String(hh).padStart(2, '0')}:${String(mm).padStart(2, '0')}`
  }

  chartClock.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      formatter(params) {
        let str = `<b>${params[0]?.axisValue}</b><br/>`
        for (const p of params) {
          if (p.value != null) str += `${p.marker}${p.seriesName}：${hourLabel(p.value)}<br/>`
        }
        return str
      }
    },
    legend: { top: 8, data: ['上班打卡时间', '下班打卡时间'] },
    grid: { top: 50, left: 60, right: 30, bottom: 50 },
    xAxis: {
      type: 'category',
      data: dates.map(d => d.slice(5)), // 只显示 MM-DD
      axisLabel: { rotate: 45, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      min: 6, max: 22,
      interval: 2,
      axisLabel: { formatter: val => hourLabel(val) }
    },
    series: [
      {
        name: '上班打卡时间',
        type: 'line',
        data: inSeries,
        connectNulls: false,
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        lineStyle: { color: COLOR_PRIMARY, width: 2 },
        itemStyle: { color: COLOR_PRIMARY },
        markLine: {
          silent: true,
          lineStyle: { type: 'dashed', color: COLOR_PRIMARY, opacity: 0.5 },
          data: [{ yAxis: 9, name: '标准上班 09:00' }],
          label: { formatter: '标准上班 09:00', position: 'end', fontSize: 11 }
        }
      },
      {
        name: '下班打卡时间',
        type: 'line',
        data: outSeries,
        connectNulls: false,
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        lineStyle: { color: COLOR_SUCCESS, width: 2 },
        itemStyle: { color: COLOR_SUCCESS },
        markLine: {
          silent: true,
          lineStyle: { type: 'dashed', color: COLOR_SUCCESS, opacity: 0.5 },
          data: [{ yAxis: 18, name: '标准下班 18:00' }],
          label: { formatter: '标准下班 18:00', position: 'end', fontSize: 11 }
        }
      }
    ]
  })
}

// ── Tab2: 每日工时趋势面积图 ──────────────────────────────
function renderWorkHours() {
  if (!chartHoursRef.value) return
  if (!chartHours) chartHours = echarts.init(chartHoursRef.value)

  const dates = workDays.value
  const data = filteredData.value
  const MAX_LINES = 8  // 超过 8 人时合并为平均

  const seriesList = []

  if (data.length <= MAX_LINES) {
    // 每个员工单独一条线
    for (const emp of data) {
      const recMap = Object.fromEntries((emp.records || []).map(r => [r.date, r]))
      const vals = dates.map(d => {
        const r = recMap[d]
        return r?.workHours != null ? parseFloat(r.workHours.toFixed(2)) : null
      })
      seriesList.push({
        name: emp.employeeName,
        type: 'line',
        data: vals,
        smooth: true,
        connectNulls: false,
        symbolSize: 4,
        areaStyle: { opacity: 0.08 },
        markLine: null
      })
    }
  } else {
    // 超过 8 人，展示平均
    const avgVals = dates.map(d => {
      const vals = data.flatMap(emp => {
        const r = (emp.records || []).find(rec => rec.date === d)
        return r?.workHours != null ? [r.workHours] : []
      })
      return vals.length ? parseFloat((vals.reduce((a, b) => a + b, 0) / vals.length).toFixed(2)) : null
    })
    seriesList.push({
      name: '平均工时',
      type: 'line',
      data: avgVals,
      smooth: true,
      connectNulls: false,
      symbolSize: 5,
      lineStyle: { color: COLOR_PRIMARY, width: 2.5 },
      itemStyle: { color: COLOR_PRIMARY },
      areaStyle: { color: COLOR_PRIMARY, opacity: 0.12 }
    })
  }

  // 标准工时 8h 参考线加在第一条 series 上
  if (seriesList.length > 0) {
    seriesList[0].markLine = {
      silent: true,
      lineStyle: { type: 'dashed', color: COLOR_WARNING, opacity: 0.7 },
      data: [{ yAxis: 8, name: '标准工时 8h' }],
      label: { formatter: '标准工时 8h', position: 'end', fontSize: 11, color: COLOR_WARNING }
    }
  }

  chartHours.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      formatter(params) {
        let str = `<b>${params[0]?.axisValue}</b><br/>`
        for (const p of params) {
          if (p.value != null) str += `${p.marker}${p.seriesName}：${p.value}h<br/>`
        }
        return str
      }
    },
    legend: { top: 8, type: 'scroll' },
    grid: { top: 50, left: 55, right: 30, bottom: 50 },
    xAxis: {
      type: 'category',
      data: dates.map(d => d.slice(5)),
      axisLabel: { rotate: 45, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      min: 0, max: 14,
      axisLabel: { formatter: val => val + 'h' }
    },
    series: seriesList
  })
}

// ── Tab3: 出勤状态分布横向堆叠柱状图 ─────────────────────
function renderStatusBar() {
  if (!chartBarRef.value) return
  if (!chartBar) chartBar = echarts.init(chartBarRef.value)

  const data = filteredData.value

  // 统计每位员工各状态天数
  const statusTypes = ['normal', 'late', 'early', 'late-early', 'absent', 'leave']
  const empNames = data.map(e => e.employeeName)

  const seriesMap = {}
  for (const s of statusTypes) {
    seriesMap[s] = data.map(emp =>
      (emp.records || []).filter(r => r.status === s).length
    )
  }

  const series = statusTypes.map(s => ({
    name: STATUS_LABELS[s],
    type: 'bar',
    stack: 'total',
    data: seriesMap[s],
    itemStyle: { color: STATUS_COLORS[s] },
    label: {
      show: true,
      position: 'inside',
      fontSize: 11,
      formatter: p => p.value > 0 ? p.value : ''
    }
  }))

  chartBar.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      top: 8,
      data: statusTypes.map(s => STATUS_LABELS[s])
    },
    grid: { top: 50, left: 90, right: 30, bottom: 30 },
    xAxis: {
      type: 'value',
      axisLabel: { formatter: val => val + '天' }
    },
    yAxis: {
      type: 'category',
      data: empNames,
      axisLabel: { fontSize: 12 }
    },
    series
  })
}

// ── Tab4: 整体状态占比环形图 ──────────────────────────────
function renderStatusPie() {
  if (!chartPieRef.value) return
  if (!chartPie) chartPie = echarts.init(chartPieRef.value)

  const data = filteredData.value
  const countMap = {}

  // 统计所有员工所有工作日记录的状态频次（排除 weekend/holiday）
  for (const emp of data) {
    for (const r of emp.records || []) {
      if (['weekend', 'holiday'].includes(r.status)) continue
      countMap[r.status] = (countMap[r.status] || 0) + 1
    }
  }

  const total = Object.values(countMap).reduce((a, b) => a + b, 0)
  const pieData = Object.entries(countMap)
    .filter(([, v]) => v > 0)
    .map(([k, v]) => ({
      name: STATUS_LABELS[k] || k,
      value: v,
      itemStyle: { color: STATUS_COLORS[k] }
    }))
    .sort((a, b) => b.value - a.value)

  chartPie.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter(p) {
        const pct = total ? ((p.value / total) * 100).toFixed(1) : 0
        return `${p.marker}${p.name}：${p.value} 天（${pct}%）`
      }
    },
    legend: {
      orient: 'vertical',
      right: 30,
      top: 'center',
      formatter(name) {
        const item = pieData.find(d => d.name === name)
        if (!item) return name
        const pct = total ? ((item.value / total) * 100).toFixed(1) : 0
        return `${name}  ${item.value}天  ${pct}%`
      }
    },
    series: [
      {
        name: '出勤状态占比',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        data: pieData
      }
    ]
  })
}

// ── 图表 resize 处理 ──────────────────────────────────────
function resizeAllCharts() {
  chartClock?.resize()
  chartHours?.resize()
  chartBar?.resize()
  chartPie?.resize()
}

// ── 生命周期 ──────────────────────────────────────────────
onMounted(async () => {
  await loadEmployees()
  await loadData()

  // 监听容器大小变化
  resizeObserver = new ResizeObserver(() => resizeAllCharts())
  const containers = [chartClockRef.value, chartHoursRef.value, chartBarRef.value, chartPieRef.value]
  containers.forEach(el => el && resizeObserver.observe(el))
})

onUnmounted(() => {
  // 销毁所有 ECharts 实例，释放内存
  chartClock?.dispose()
  chartHours?.dispose()
  chartBar?.dispose()
  chartPie?.dispose()
  resizeObserver?.disconnect()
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

/* 图表容器 */
.chart-box {
  width: 100%;
  height: 420px;
}

/* 演示数据横幅 */
.demo-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 8px;
  color: #92400e;
  font-size: 13px;
}
</style>
