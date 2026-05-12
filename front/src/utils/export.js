import dayjs from 'dayjs'

const STATUS_MAP = {
  normal:     '正常',
  late:       '迟到',
  early:      '早退',
  absent:     '缺勤',
  leave:      '请假',
  holiday:    '节假日',
  weekend:    '休息日',
  'late-early': '迟到早退'
}

export function statusText(status) {
  return STATUS_MAP[status] || '-'
}

export function formatHours(h) {
  if (h == null) return '-'
  const hrs = Math.floor(h)
  const mins = Math.round((h - hrs) * 60)
  return mins > 0 ? `${hrs}h${mins}m` : `${hrs}h`
}

// CSV export with UTF-8 BOM (for Excel compatibility)
export function exportCSV(records, year, month, employeeName = '') {
  const title = `${year}年${month}月考勤表${employeeName ? '_' + employeeName : ''}`
  const headers = ['日期', '星期', '上班打卡', '下班打卡', '工作时长', '状态']
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']

  const rows = records.map(r => {
    const d = dayjs(r.date)
    return [
      r.date,
      `周${weekdays[d.day()]}`,
      r.checkInTime || '-',
      r.checkOutTime || '-',
      r.workHours != null ? formatHours(r.workHours) : '-',
      statusText(r.status)
    ]
  })

  const csv = [headers, ...rows]
    .map(row => row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(','))
    .join('\r\n')

  const BOM = '﻿'
  const blob = new Blob([BOM + csv], { type: 'text/csv;charset=utf-8' })
  triggerDownload(blob, `${title}.csv`)
}

// PDF export using browser print (handles Chinese natively)
export function exportPDF(records, year, month, employeeName = '', summary = {}) {
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  const title = `${year}年${month}月考勤表${employeeName ? ' - ' + employeeName : ''}`

  const rows = records.map(r => {
    const d = dayjs(r.date)
    const statusLabel = statusText(r.status)
    const statusColor = {
      normal: '#059669', late: '#d97706', absent: '#dc2626',
      leave: '#2563eb', holiday: '#7c3aed', weekend: '#9ca3af'
    }[r.status] || '#6b7280'

    return `
      <tr>
        <td>${r.date}</td>
        <td>周${weekdays[d.day()]}</td>
        <td>${r.checkInTime || '-'}</td>
        <td>${r.checkOutTime || '-'}</td>
        <td>${r.workHours != null ? formatHours(r.workHours) : '-'}</td>
        <td style="color:${statusColor};font-weight:600">${statusLabel}</td>
      </tr>`
  }).join('')

  const html = `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<title>${title}</title>
<style>
  body { font-family: 'PingFang SC','Microsoft YaHei',Arial,sans-serif; margin: 0; color: #1a1a2e; }
  .header { text-align: center; padding: 24px 0 16px; border-bottom: 2px solid #1a56db; margin-bottom: 20px; }
  h1 { font-size: 20px; margin: 0 0 4px; }
  .sub { font-size: 13px; color: #6b7280; }
  .summary { display: flex; gap: 32px; margin-bottom: 20px; padding: 16px; background: #f8fafc; border-radius: 8px; }
  .s-item { text-align: center; }
  .s-val { font-size: 22px; font-weight: 700; color: #1a56db; }
  .s-lab { font-size: 12px; color: #6b7280; margin-top: 2px; }
  table { width: 100%; border-collapse: collapse; font-size: 13px; }
  th { background: #1a56db; color: white; padding: 10px 12px; text-align: center; font-weight: 600; }
  td { padding: 9px 12px; text-align: center; border-bottom: 1px solid #e4e7ed; }
  tr:nth-child(even) td { background: #f8fafc; }
  .footer { margin-top: 20px; font-size: 12px; color: #9ca3af; text-align: right; }
  @media print { @page { margin: 12mm; size: A4 landscape; } }
</style>
</head>
<body>
<div class="header">
  <h1>${title}</h1>
  <div class="sub">导出时间：${dayjs().format('YYYY-MM-DD HH:mm:ss')}</div>
</div>
<div class="summary">
  <div class="s-item"><div class="s-val">${summary.totalDays || 0}</div><div class="s-lab">出勤天数</div></div>
  <div class="s-item"><div class="s-val">${formatHours(summary.totalHours)}</div><div class="s-lab">总工时</div></div>
  <div class="s-item"><div class="s-val">${summary.lateDays || 0}</div><div class="s-lab">迟到次数</div></div>
  <div class="s-item"><div class="s-val">${summary.absentDays || 0}</div><div class="s-lab">缺勤天数</div></div>
  <div class="s-item"><div class="s-val">${summary.leaveDays || 0}</div><div class="s-lab">请假天数</div></div>
</div>
<table>
  <thead><tr><th>日期</th><th>星期</th><th>上班打卡</th><th>下班打卡</th><th>工作时长</th><th>状态</th></tr></thead>
  <tbody>${rows}</tbody>
</table>
<div class="footer">本表由考勤系统自动生成，如有疑问请联系HR部门</div>
<script>window.onload=()=>{ window.print(); window.close(); }<\/script>
</body></html>`

  const w = window.open('', '_blank', 'width=1000,height=700')
  w.document.write(html)
  w.document.close()
}

function triggerDownload(blob, filename) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}
