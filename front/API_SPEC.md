# 考勤系统 API 接口规范

> 所有接口前缀：`/api`  
> 认证方式：JWT Bearer Token（除登录接口外，所有请求需携带 `Authorization: Bearer <token>`）

---

## Auth 认证

### 员工登录
`POST /api/auth/employee/login`
```json
// Request
{ "username": "emp001", "password": "123456" }

// Response 200
{
  "token": "eyJhbGci...",
  "user": {
    "id": 1,
    "name": "张三",
    "department": "技术部",
    "position": "软件工程师",
    "role": "employee"
  }
}
```

### 管理员登录
`POST /api/auth/admin/login`
```json
// Request
{ "username": "admin", "password": "admin123" }

// Response 200
{
  "token": "eyJhbGci...",
  "user": { "id": 100, "name": "HR管理员", "role": "admin" }
}
```

### 退出
`POST /api/auth/logout` → 200

---

## Employee - 考勤

### 查询今日状态
`GET /api/employee/attendance/today`
```json
// Response
{
  "checkedIn": true,
  "checkInTime": "09:05:00",
  "checkOutTime": null,
  "workHours": null,
  "status": "late"
}
```

### 上班打卡
`POST /api/employee/attendance/checkin`
```json
// Response（同 today 结构，checkedIn=true）
{ "checkedIn": true, "checkInTime": "09:30:00", "checkOutTime": null, "workHours": null, "status": "late" }
```

### 下班打卡
`POST /api/employee/attendance/checkout`
```json
{ "checkedIn": true, "checkInTime": "09:00:00", "checkOutTime": "18:02:00", "workHours": 9.0, "status": "normal" }
```

### 月度考勤记录
`GET /api/employee/attendance/monthly?year=2025&month=5`
```json
// Response: 该月每一天的记录数组
[
  {
    "date": "2025-05-01",
    "weekday": "周四",
    "checkInTime": "09:00:00",
    "checkOutTime": "18:00:00",
    "workHours": 9.0,
    "status": "normal",
    "remark": ""
  },
  {
    "date": "2025-05-03",
    "weekday": "周六",
    "checkInTime": null,
    "checkOutTime": null,
    "workHours": null,
    "status": "weekend",
    "remark": ""
  }
]
// status 枚举: normal | late | early | late-early | absent | leave | holiday | weekend
```

---

## Employee - 请假

### 提交请假申请
`POST /api/employee/leave`
```json
// Request
{
  "type": "sick",
  "startDate": "2025-05-10",
  "endDate": "2025-05-12",
  "days": 3,
  "reason": "发烧，需要休息"
}

// Response 200
{ "id": 55, "status": "pending" }
```

### 查看我的请假记录
`GET /api/employee/leave`
```json
[
  {
    "id": 55,
    "type": "sick",
    "startDate": "2025-05-10",
    "endDate": "2025-05-12",
    "days": 3,
    "reason": "发烧，需要休息",
    "status": "pending",
    "approverComment": null,
    "createdAt": "2025-05-06 09:30:00"
  }
]
// type 枚举: annual | sick | personal | marriage | bereavement | compensatory | other
// status 枚举: pending | approved | rejected
```

---

## Employee - 消息

### 获取消息列表
`GET /api/employee/messages`
```json
[
  {
    "id": 1,
    "fromName": "HR管理员",
    "content": "明天9点全体会议，请准时参加",
    "isBroadcast": true,
    "read": false,
    "createdAt": "2025-05-05 16:00:00"
  }
]
```

### 标记已读
`PUT /api/employee/messages/{id}/read` → 200

---

## Admin - 员工管理

### 获取全部员工
`GET /api/admin/employees`
```json
[
  { "id": 1, "name": "张三", "department": "技术部", "position": "工程师", "email": "zhang@co.com" },
  { "id": 2, "name": "李四", "department": "市场部", "position": "销售", "email": "li@co.com" }
]
```

---

## Admin - 考勤管理

### 查看所有员工月度考勤
`GET /api/admin/attendance?year=2025&month=5`
```json
[
  {
    "employeeId": 1,
    "employeeName": "张三",
    "department": "技术部",
    "records": [
      { "date": "2025-05-01", "weekday": "周四", "checkInTime": "09:00:00", "checkOutTime": "18:00:00", "workHours": 9.0, "status": "normal" }
    ]
  }
]
```

---

## Admin - 请假审批

### 查看请假申请列表
`GET /api/admin/leave?status=all`
> `status` 参数: `pending` | `approved` | `rejected` | `all`
```json
[
  {
    "id": 55,
    "employeeId": 1,
    "employeeName": "张三",
    "department": "技术部",
    "type": "sick",
    "startDate": "2025-05-10",
    "endDate": "2025-05-12",
    "days": 3,
    "reason": "发烧",
    "status": "pending",
    "approverComment": null,
    "createdAt": "2025-05-06 09:30:00"
  }
]
```

### 批准请假
`PUT /api/admin/leave/{id}/approve` → 200

### 拒绝请假
`PUT /api/admin/leave/{id}/reject`
```json
// Request
{ "reason": "近期项目紧张，无法批准" }
// Response 200
```

---

## Admin - 消息

### 获取已发送消息
`GET /api/admin/messages`
```json
[
  {
    "id": 1,
    "toId": null,
    "toName": null,
    "isBroadcast": true,
    "content": "明天9点全体会议",
    "createdAt": "2025-05-05 16:00:00"
  },
  {
    "id": 2,
    "toId": 1,
    "toName": "张三",
    "isBroadcast": false,
    "content": "你的请假申请已批准",
    "createdAt": "2025-05-05 17:00:00"
  }
]
```

### 发送给指定员工
`POST /api/admin/messages/send`
```json
// Request
{ "toId": 1, "content": "请尽快提交报告" }
// Response 200
```

### 群发消息
`POST /api/admin/messages/broadcast`
```json
// Request
{ "content": "明天上午9点开全体会议，请准时参加" }
// Response 200
```

---

## 通用错误格式
```json
{ "message": "错误描述", "code": 400 }
```
- `401` Unauthorized → 前端自动跳转登录页
- `403` Forbidden
- `404` Not Found
- `500` Internal Server Error
