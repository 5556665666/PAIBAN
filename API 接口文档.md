# 排班系统 - 前端对接 API 文档

**文档版本**: v1.0  
**最后更新**: 2026-05-14  
**后端技术栈**: Spring Boot 3.x + JPA + Flyway  
**数据库**: H2（开发）/ PostgreSQL（生产）

---

## 目录

1. [基础信息](#一基础信息)
2. [认证机制](#二认证机制)
3. [统一响应格式](#三统一响应格式)
4. [API 端点清单](#四 api 端点清单)
5. [枚举值汇总](#五枚举值汇总)
6. [前端开发注意事项](#六前端开发注意事项)

---

## 一、基础信息

### 1.1 服务地址

| 环境 | 地址 | 说明 |
|------|------|------|
| 开发环境 | `http://localhost:8080` | 本地启动 |
| API 前缀 | `/api/v1` | 所有接口统一前缀 |
| Swagger 文档 | `http://localhost:8080/swagger-ui.html` | **推荐直接使用** |
| H2 控制台 | `http://localhost:8080/h2-console` | 数据库调试（仅开发环境） |

### 1.2 启动方式

```bash
# 方式 1: Maven 命令行
cd backend
mvn spring-boot:run

# 方式 2: IDE
运行 src/main/java/com/example/schedule/ScheduleApplication.java
```

### 1.3 配置文件

- 开发环境：`application.yml`（默认 H2 内存数据库）
- 生产环境：切换 `spring.profiles.active=postgres`

---

## 二、认证机制

### 2.1 认证方式

采用 **JWT Bearer Token** 认证，Token 有效期 **24 小时**。

### 2.2 登录流程

```
1. 前端调用 POST /api/v1/auth/login
2. 后端验证用户名密码
3. 返回 JWT Token
4. 前端存储 Token（localStorage）
5. 后续请求在 Header 中携带 Token
```

### 2.3 接口详情

#### 1. 登录

```http
POST /api/v1/auth/login
Content-Type: application/json
```

**请求体：**
```json
{
  "username": "admin",
  "password": "123456"
}
```

**成功响应：**
```json
{
  "code": "OK",
  "message": "成功",
  "details": null,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "username": "admin",
      "role": "ADMIN",
      "employeeId": null
    }
  },
  "timestamp": 1715683200000
}
```

**失败响应（401）：**
```json
{
  "code": "UNAUTHORIZED",
  "message": "用户名或密码错误",
  "details": null,
  "data": null,
  "timestamp": 1715683200000
}
```

#### 2. 获取当前用户信息

```http
GET /api/v1/auth/me
Authorization: Bearer <accessToken>
```

**响应：**
```json
{
  "code": "OK",
  "data": {
    "id": 1,
    "username": "admin",
    "role": "ADMIN",
    "employeeId": null,
    "employeeName": null,
    "employeeNo": null
  }
}
```

#### 3. 注销

```http
POST /api/v1/auth/logout
Authorization: Bearer <accessToken>
```

### 2.4 角色体系

| 角色 | 说明 | 权限范围 |
|------|------|----------|
| `ADMIN` | 管理员 | 查看所有数据、审批请假、生成排班 |
| `EMPLOYEE` | 普通员工 | 仅查看本人信息、提交请假申请 |

### 2.5 测试账号

```
管理员账号：
  用户名：admin
  密码：123456

员工账号：
  用户名：zhangsan
  密码：123456
```

---

## 三、统一响应格式

### 3.1 成功响应

```json
{
  "code": "OK",
  "message": "成功",
  "details": null,
  "data": { ... },
  "timestamp": 1715683200000
}
```

### 3.2 错误响应

```json
{
  "code": "ERROR_CODE",
  "message": "错误描述信息",
  "details": ["具体错误 1", "具体错误 2"],
  "data": null,
  "timestamp": 1715683200000
}
```

### 3.3 错误码表

| Code | HTTP 状态码 | Message | 说明 |
|------|-----------|---------|------|
| `OK` | 200 | 成功 | 请求成功 |
| `UNAUTHORIZED` | 401 | 未登录 | Token 缺失或过期 |
| `FORBIDDEN` | 403 | 无权限 | 角色权限不足 |
| `NOT_FOUND` | 404 | 资源不存在 | 请求的资源不存在 |
| `VALIDATION_ERROR` | 400 | 参数校验失败 | 请求参数格式错误 |
| `DUPLICATE_KEY` | 400 | 重复键 | 唯一键冲突 |
| `INVALID_REQUEST` | 400 | 无效请求 | 请求方法不支持等 |
| `CONFLICT_REVISION` | 409 | 乐观锁冲突 | 数据版本冲突 |
| `SCHEDULE_PUBLISHED_IMMUTABLE` | 409 | 已发布不可改 | 尝试修改已发布排班 |
| `SOLVER_INFEASIBLE` | 422 | 无解 | AI 排班无可行解 |
| `SOLVER_HARD_VIOLATION` | 422 | 硬约束未满足 | 硬约束无法满足 |
| `INTERNAL_ERROR` | 500 | 内部错误 | 服务器内部错误 |

### 3.4 分页响应格式

```json
{
  "code": "OK",
  "message": "成功",
  "data": {
    "content": [
      { ... },
      { ... }
    ],
    "page": 0,
    "pageSize": 20,
    "total": 100
  },
  "timestamp": 1715683200000
}
```

---

## 四、API 端点清单

### 模块 1：认证 `POST /api/v1/auth`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 1.1 | POST | `/login` | 登录 | 公开 | `LoginRequest` | `LoginResponse` |
| 1.2 | POST | `/logout` | 注销 | 已登录 | 无 | `void` |
| 1.3 | GET | `/me` | 当前用户 | 已登录 | 无 | `CurrentUserResponse` |

**请求体结构：**

```typescript
// LoginRequest
{
  username: string;      // 必填
  password: string;      // 必填
}

// LoginResponse
{
  accessToken: string;
  tokenType: "Bearer";
  expiresIn: number;     // 毫秒
  user: {
    id: number;
    username: string;
    role: "ADMIN" | "EMPLOYEE";
    employeeId: number | null;
  };
}

// CurrentUserResponse
{
  id: number;
  username: string;
  role: "ADMIN" | "EMPLOYEE";
  employeeId: number | null;
  employeeName: string | null;
  employeeNo: string | null;
}
```

---

### 模块 2：员工管理 `GET/POST/PATCH/DELETE /api/v1/employees`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 2.1 | GET | `/` | 分页列表 | 已登录 | `?page=0&pageSize=20` | `PageResponse<EmployeeResponse>` |
| 2.2 | GET | `/{id}` | 详情 | 已登录 | — | `EmployeeResponse` |
| 2.3 | GET | `/me` | 当前员工 | 已登录 | — | `EmployeeResponse` |
| 2.4 | GET | `/status/{status}` | 按状态筛选 | 已登录 | — | `List<EmployeeResponse>` |
| 2.5 | POST | `/` | 创建 | ADMIN | `EmployeeCreateRequest` | `EmployeeResponse` |
| 2.6 | PATCH | `/{id}` | 更新 | ADMIN | `EmployeeUpdateRequest` | `EmployeeResponse` |
| 2.7 | DELETE | `/{id}` | 停用 | ADMIN | — | `void` |
| 2.8 | POST | `/import` | 批量导入 | ADMIN | `EmployeeImportRequest` | `EmployeeImportResultResponse` |

**数据结构：**

```typescript
// EmployeeResponse
{
  id: number;
  name: string;
  employeeNo: string;
  mainPositionId: number | null;
  mainPositionName: string | null;
  positionIds: number[];
  positionNames: string[];
  shiftTags: string[];
  phone: string | null;
  email: string | null;
  status: "ACTIVE" | "INACTIVE";
  unavailableRules: string | null;
  createdAt: string;  // ISO 8601
  updatedAt: string;
}

// EmployeeCreateRequest
{
  name: string;              // 必填
  employeeNo: string;        // 必填
  mainPositionId?: number;
  positionIds?: number[];
  shiftTags?: string[];
  phone?: string;
  email?: string;
  unavailableRules?: string;
}

// EmployeeUpdateRequest
{
  name?: string;
  mainPositionId?: number;
  positionIds?: number[];
  shiftTags?: string[];
  phone?: string;
  email?: string;
  unavailableRules?: string;
  status?: "ACTIVE" | "INACTIVE";
}

// EmployeeImportRequest
{
  fileContent: string;   // 必填，CSV 文件内容
  fileType?: string;
}

// EmployeeImportResultResponse
{
  totalRows: number;
  successCount: number;
  failureCount: number;
  errors: Array<{
    rowNumber: number;
    field: string;
    message: string;
  }>;
}
```

---

### 模块 3：组织单元 `GET/POST/PATCH/DELETE /api/v1/organizations`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 3.1 | GET | `/` | 全部列表 | 已登录 | — | `List<OrganizationUnitResponse>` |
| 3.2 | GET | `/{id}` | 详情 | 已登录 | — | `OrganizationUnitResponse` |
| 3.3 | POST | `/` | 创建 | ADMIN | `OrganizationUnitCreateRequest` | `OrganizationUnitResponse` |
| 3.4 | PATCH | `/{id}` | 更新 | ADMIN | `OrganizationUnitUpdateRequest` | `OrganizationUnitResponse` |
| 3.5 | DELETE | `/{id}` | 删除 | ADMIN | — | `void` |

**数据结构：**

```typescript
// OrganizationUnitResponse
{
  id: number;
  name: string;
  code: string;
  type: "ENTERPRISE" | "STORE" | "DEPARTMENT";
  parentId: number | null;
  status: "ACTIVE" | "INACTIVE";
  createdAt: string;
  updatedAt: string;
}

// OrganizationUnitCreateRequest
{
  name: string;      // 必填
  code: string;      // 必填
  type: string;      // 必填
  parentId?: number;
}

// OrganizationUnitUpdateRequest
{
  name?: string;
  parentId?: number;
  status?: "ACTIVE" | "INACTIVE";
}
```

---

### 模块 4：部门管理 `GET/POST/PUT/DELETE /api/v1/departments`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 4.1 | GET | `/` | 全部列表 | 已登录 | — | `List<DepartmentResponse>` |
| 4.2 | GET | `/{id}` | 详情 | 已登录 | — | `DepartmentResponse` |
| 4.3 | GET | `/org/{orgId}` | 按组织查 | 已登录 | — | `List<DepartmentResponse>` |
| 4.4 | POST | `/` | 创建 | ADMIN | `DepartmentCreateRequest` | `DepartmentResponse` |
| 4.5 | PUT | `/{id}` | 更新 | ADMIN | `DepartmentCreateRequest` | `DepartmentResponse` |
| 4.6 | DELETE | `/{id}` | 停用 | ADMIN | — | `void` |

**数据结构：**

```typescript
// DepartmentResponse
{
  id: number;
  name: string;
  code: string;
  orgId: number;
  orgName: string;
  parentId: number | null;
  status: "ACTIVE" | "INACTIVE";
  createdAt: string;
  updatedAt: string;
}

// DepartmentCreateRequest
{
  name: string;      // 必填
  code: string;      // 必填
  orgId: number;     // 必填
  parentId?: number;
}
```

---

### 模块 5：岗位管理 `GET/POST/PUT/DELETE /api/v1/positions`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 5.1 | GET | `/` | 全部列表 | 已登录 | — | `List<PositionResponse>` |
| 5.2 | GET | `/{id}` | 详情 | 已登录 | — | `PositionResponse` |
| 5.3 | GET | `/department/{departmentId}` | 按部门查 | 已登录 | — | `List<PositionResponse>` |
| 5.4 | POST | `/` | 创建 | ADMIN | `PositionCreateRequest` | `PositionResponse` |
| 5.5 | PUT | `/{id}` | 更新 | ADMIN | `PositionCreateRequest` | `PositionResponse` |
| 5.6 | DELETE | `/{id}` | 停用 | ADMIN | — | `void` |

**数据结构：**

```typescript
// PositionResponse
{
  id: number;
  name: string;
  code: string;
  departmentId: number | null;
  departmentName: string | null;
  level: number | null;
  status: "ACTIVE" | "INACTIVE";
  createdAt: string;
  updatedAt: string;
}

// PositionCreateRequest
{
  name: string;          // 必填
  code: string;          // 必填
  departmentId?: number;
  level?: number;
}
```

---

### 模块 6：岗位编制 `GET/PUT/DELETE /api/v1/positions`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 6.1 | GET | `/{positionId}/staffing` | 获取编制 | 已登录 | — | `List<PositionStaffing>` |
| 6.2 | PUT | `/{positionId}/staffing` | 设置编制 | ADMIN | `PositionStaffingRequest` | `void` |
| 6.3 | DELETE | `/staffing/{id}` | 删除编制 | ADMIN | — | `void` |

**数据结构：**

```typescript
// PositionStaffing
{
  id: number;
  positionId: number;
  shiftId: number;
  minCount: number;
  targetCount: number;
  maxCount: number;
  createdAt: string;
  updatedAt: string;
}

// PositionStaffingRequest
{
  positionId: number;  // 必填
  staffingDetails?: Array<{
    shiftId: number;
    minCount: number;
    targetCount: number;
    maxCount: number;
  }>;
}
```

---

### 模块 7：班次模板 `GET/POST/PUT/DELETE /api/v1/shift-templates`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 7.1 | GET | `/` | 全部列表 | 已登录 | — | `List<ShiftTemplateResponse>` |
| 7.2 | GET | `/{id}` | 详情 | 已登录 | — | `ShiftTemplateResponse` |
| 7.3 | POST | `/` | 创建 | ADMIN | `ShiftTemplateCreateRequest` | `ShiftTemplateResponse` |
| 7.4 | PUT | `/{id}` | 更新 | ADMIN | `ShiftTemplateCreateRequest` | `ShiftTemplateResponse` |
| 7.5 | DELETE | `/{id}` | 删除 | ADMIN | — | `void` |

**数据结构：**

```typescript
// ShiftTemplateResponse
{
  id: number;
  name: string;
  code: string;
  startTime: string;    // "08:00:00"
  endTime: string;      // "17:00:00"
  isCrossDay: boolean;
  isNightShift: boolean;
  color: string | null;
  description: string | null;
  breakDuration: number | null;
  createdAt: string;
  updatedAt: string;
}

// ShiftTemplateCreateRequest
{
  name: string;           // 必填
  code: string;           // 必填
  startTime: string;      // 必填，如 "08:00"
  endTime: string;        // 必填，如 "17:00"
  isCrossDay?: boolean;
  isNightShift?: boolean;
  color?: string;
  description?: string;
  breakDuration?: number;
}
```

---

### 模块 8：排班生成 `POST/GET/DELETE /api/v1/schedules`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 8.1 | POST | `/generate` | 提交生成任务 (异步) | ADMIN | `ScheduleGenerationRequest` | `ScheduleGenerationJobResponse` |
| 8.2 | GET | `/jobs/{jobId}` | 查询进度 | ADMIN | — | `ScheduleGenerationJobResponse` |
| 8.3 | DELETE | `/jobs/{jobId}` | 取消任务 | ADMIN | — | `void` |

**⚠️ 重要说明：**

- 排班生成是**异步任务**，提交后立即返回 `jobId`
- 前端需要**轮询** `GET /jobs/{jobId}` 来获取进度（建议每 2-3 秒一次）
- 当 `status` 变为 `SUCCESS` 或 `FAILED` 时停止轮询

**数据结构：**

```typescript
// ScheduleGenerationRequest
{
  orgId: number;                      // 必填
  startDate: string;                  // 必填，"2026-05-14"
  endDate: string;                    // 必填，"2026-05-20"
  strategy?: string;
  prioritizeHardConstraints?: boolean;
  enableRandomOptimization?: boolean;
  randomSeed?: number;
}

// ScheduleGenerationJobResponse
{
  id: string;              // UUID
  orgId: number;
  orgName: string;
  startDate: string;
  endDate: string;
  status: "PENDING" | "RUNNING" | "SUCCESS" | "FAILED" | "TIMEOUT";
  progress: number | null;  // 0-100
  errorMessage: string | null;
  createdBy: number;
  createdByName: string;
  createdAt: string;
  updatedAt: string;
}
```

**轮询示例代码：**

```javascript
async function pollJobStatus(jobId) {
  const poll = async () => {
    const res = await api.get(`/schedules/jobs/${jobId}`);
    const { status, progress } = res.data;
    
    if (status === 'SUCCESS') {
      console.log('生成成功');
      return;
    }
    
    if (status === 'FAILED') {
      console.error('生成失败:', res.data.errorMessage);
      return;
    }
    
    // 继续轮询
    setTimeout(poll, 2000);
  };
  
  poll();
}
```

---

### 模块 9：排班版本 `GET/POST/DELETE /api/v1/schedule-versions`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 9.1 | GET | `/` | 版本列表 | 已登录 | `?orgId&startDate&endDate` | `List<ScheduleVersionResponse>` |
| 9.2 | GET | `/{id}` | 详情 | 已登录 | — | `ScheduleVersionResponse` |
| 9.3 | POST | `/{id}/publish` | 发布 | ADMIN | — | `ScheduleVersionResponse` |
| 9.4 | POST | `/{id}/revoke` | 撤回 | ADMIN | — | `ScheduleVersionResponse` |
| 9.5 | POST | `/{id}/copy` | 复制到其他周期 | ADMIN | `ScheduleCopyRequest` | `ScheduleVersionResponse` |
| 9.6 | DELETE | `/{id}` | 删除 | ADMIN | — | `void` |

**数据结构：**

```typescript
// ScheduleVersionResponse
{
  id: number;
  jobId: string;
  orgId: number;
  orgName: string;
  startDate: string;
  endDate: string;
  versionNumber: number;
  status: "DRAFT" | "PUBLISHED" | "REVOKED";
  generatedAt: string;
  publishedAt: string | null;
  sourceVersionId: number | null;
  createdBy: number;
  createdByName: string;
  createdAt: string;
  updatedAt: string;
}

// ScheduleCopyRequest
{
  targetStartDate: string;   // 必填
  targetEndDate: string;     // 必填
  skipHolidays?: boolean;
  conflictStrategy?: string;
}
```

---

### 模块 10：请假/调班申请 `GET/POST /api/v1/requests`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 10.1 | GET | `/` | 申请列表 | 已登录 | `?status&page=0&pageSize=20` | `PageResponse<LeaveRequestResponse>` |
| 10.2 | GET | `/{id}` | 详情 | 已登录 | — | `LeaveRequestResponse` |
| 10.3 | POST | `/` | 提交申请 | 已登录 | `LeaveRequestCreateRequest` | `LeaveRequestResponse` |
| 10.4 | POST | `/{id}/approve` | 审批通过 | ADMIN | `LeaveRequestApproveRequest` | `LeaveRequestResponse` |
| 10.5 | POST | `/{id}/reject` | 驳回 | ADMIN | `LeaveRequestApproveRequest` | `LeaveRequestResponse` |

**⚠️ 权限逻辑：**

- `EMPLOYEE` 角色：只能查看和提交自己的申请
- `ADMIN` 角色：可以查看和审批所有申请

**数据结构：**

```typescript
// LeaveRequestResponse
{
  id: number;
  requestNo: string;
  employeeId: number;
  employeeName: string;
  employeeNo: string;
  type: "LEAVE" | "SWAP" | "CHANGE_SHIFT";
  startDate: string;
  endDate: string;
  startTime: string | null;   // "09:00:00"
  endTime: string | null;     // "18:00:00"
  reason: string | null;
  status: "PENDING" | "APPROVED" | "REJECTED";
  approveComment: string | null;
  approvedBy: number | null;
  approvedByName: string | null;
  approvedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

// LeaveRequestCreateRequest
{
  type: string;              // 必填
  startDate: string;         // 必填
  endDate: string;           // 必填
  startTime?: string;
  endTime?: string;
  reason?: string;
  swapEmployeeId?: number;   // 调班时使用
  swapShiftId?: number;      // 调班时使用
}

// LeaveRequestApproveRequest
{
  comment?: string;
}
```

---

### 模块 11：统计报表 `GET/POST /api/v1/reports`

| # | 方法 | 路径 | 说明 | 权限 | 请求体/参数 | 返回 |
|---|------|------|------|------|-----------|------|
| 11.1 | GET | `/attendance` | 出勤统计 | ADMIN | `?orgId&startDate&endDate` | `AttendanceReportResponse` |
| 11.2 | GET | `/utilization` | 人力利用率 | ADMIN | `?orgId&startDate&endDate` | `UtilizationReportResponse` |
| 11.3 | POST | `/export` | 创建导出任务 (异步) | ADMIN | `ReportExportRequest` | `{ exportJobId: string }` |
| 11.4 | GET | `/export/{jobId}` | 查询导出状态 | ADMIN | — | `{ status, downloadUrl }` |

**⚠️ 重要说明：**

- 报表导出是**异步任务**，需要轮询查询状态
- 当 `status` 为 `COMPLETED` 时，`downloadUrl` 包含下载链接

**数据结构：**

```typescript
// AttendanceReportResponse
{
  orgId: number;
  orgName: string;
  period: string;
  attendanceRate: number;
  totalEmployees: number;
  presentDays: number;
  absentDays: number;
  lateCount: number;
  earlyLeaveCount: number;
  employeeDetails: Array<{
    employeeId: number;
    employeeName: string;
    employeeNo: string;
    positionName: string;
    attendanceRate: number;
    workDays: number;
    absentDays: number;
    lateCount: number;
  }>;
}

// UtilizationReportResponse
{
  orgId: number;
  orgName: string;
  period: string;
  overallUtilization: number;
  averageWorkingHours: number;
  totalScheduledHours: number;
  totalActualHours: number;
  positionDetails: Array<{
    positionId: number;
    positionName: string;
    utilization: number;
    scheduledHours: number;
    actualHours: number;
    employeeCount: number;
  }>;
}

// ReportExportRequest
{
  reportType?: string;
  orgId?: number;
  departmentId?: number;
  positionId?: number;
  employeeId?: number;
  startDate?: string;
  endDate?: string;
  format?: string;   // "EXCEL" | "PDF"
}
```

---

## 五、枚举值汇总

### 5.1 角色

| 枚举 | 值 |
|------|-----|
| Role | `ADMIN`, `EMPLOYEE` |

### 5.2 状态类

| 枚举 | 值 |
|------|-----|
| Employee.Status | `ACTIVE`, `INACTIVE` |
| Department.Status | `ACTIVE`, `INACTIVE` |
| Position.Status | `ACTIVE`, `INACTIVE` |
| OrganizationUnit.Status | `ACTIVE`, `INACTIVE` |

### 5.3 组织类型

| 枚举 | 值 |
|------|-----|
| OrgType | `ENTERPRISE`, `STORE`, `DEPARTMENT` |

### 5.4 请假申请

| 枚举 | 值 |
|------|-----|
| LeaveRequest.RequestType | `LEAVE`, `SWAP`, `CHANGE_SHIFT` |
| LeaveRequest.Status | `PENDING`, `APPROVED`, `REJECTED` |

### 5.5 排班相关

| 枚举 | 值 |
|------|-----|
| ScheduleVersion.Status | `DRAFT`, `PUBLISHED`, `REVOKED` |
| ScheduleGenerationJob.Status | `PENDING`, `RUNNING`, `SUCCESS`, `FAILED`, `TIMEOUT` |
| ScheduleAssignment.Status | `ASSIGNED`, `CANCELLED`, `COMPLETED` |

---

## 六、前端开发注意事项

### 6.1 Axios 配置示例

```typescript
// src/api/index.ts
import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default api
```

### 6.2 日期时间格式

| 后端类型 | 前端格式 | 示例 |
|---------|---------|------|
| `LocalDate` | `YYYY-MM-DD` | `"2026-05-14"` |
| `LocalTime` | `HH:mm:ss` | `"08:00:00"` |
| `LocalDateTime` | ISO 8601 | `"2026-05-14T08:00:00"` |

### 6.3 异步任务轮询

```typescript
// 通用轮询函数
async function pollUntilComplete(
  checkFn: () => Promise<{ status: string }>,
  intervalMs: number = 2000,
  timeoutMs: number = 300000
) {
  const startTime = Date.now()
  
  while (true) {
    const result = await checkFn()
    
    if (result.status === 'SUCCESS' || result.status === 'COMPLETED') {
      return result
    }
    
    if (result.status === 'FAILED' || result.status === 'TIMEOUT') {
      throw new Error('任务失败')
    }
    
    if (Date.now() - startTime > timeoutMs) {
      throw new Error('轮询超时')
    }
    
    await new Promise(resolve => setTimeout(resolve, intervalMs))
  }
}
```

### 6.4 错误处理

```typescript
// 统一错误处理
function handleApiError(error: any) {
  if (error.response) {
    const { code, message, details } = error.response.data
    
    switch (code) {
      case 'UNAUTHORIZED':
        // 跳转登录
        break
      case 'FORBIDDEN':
        // 提示无权限
        break
      case 'VALIDATION_ERROR':
        // 显示表单校验错误
        console.log(details)
        break
      default:
        // 显示错误提示
        console.error(message)
    }
  }
}
```

### 6.5 权限控制

```typescript
// 路由守卫示例
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  if (to.meta.requiresAdmin && user.role !== 'ADMIN') {
    next('/403')
    return
  }
  
  next()
})
```

### 6.6 CORS 配置

如果前端开发服务器（如 Vite，端口 5173）与后端（端口 8080）不同源，需要在后端配置 CORS：

```java
// SecurityConfig.java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors.configurationSource(request -> {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(List.of("http://localhost:5173"));
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(List.of("*"));
            config.setAllowCredentials(true);
            return config;
        }))
        // ... 其他配置
}
```

---

## 七、快速开始

### 7.1 后端启动

```bash
cd backend
mvn spring-boot:run
```

访问 Swagger UI: http://localhost:8080/swagger-ui.html

### 7.2 前端启动

```bash
cd frontend
npm install
npm run dev
```

### 7.3 测试流程

1. 使用 `admin/123456` 登录
2. 在 Swagger 中测试各个接口
3. 确认接口返回符合预期
4. 前端对接 API

---

## 八、常见问题

### Q1: Token 过期如何处理？

A: 后端返回 401 状态码，前端拦截器捕获后清除本地存储并跳转登录页。

### Q2: 如何知道接口需要什么权限？

A: 查看本文档中每个接口的"权限"列，或直接查看后端 Controller 的 `@PreAuthorize` 注解。

### Q3: 异步任务轮询频率多少合适？

A: 建议 2-3 秒一次，避免过于频繁。

### Q4: 遇到 422 错误怎么办？

A: 通常是 AI 排班无解或硬约束未满足，检查输入参数是否合理。

---

## 九、联系与支持

如有疑问，请查看：
- Swagger UI: http://localhost:8080/swagger-ui.html
- 后端代码：`backend/src/main/java/com/example/schedule/`
- 数据库结构：`backend/src/main/resources/db/migration/`

---

**文档结束**
