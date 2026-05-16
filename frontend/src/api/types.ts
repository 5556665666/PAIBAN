export interface ApiResponse<T> {
  code: string
  message: string
  details: string[] | null
  data: T
  timestamp: number
}

export interface PageResponse<T> {
  content: T[]
  page: number
  pageSize: number
  total: number
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: UserInfo
}

export interface UserInfo {
  id: number
  username: string
  role: 'ADMIN' | 'EMPLOYEE'
  employeeId: number | null
}

export interface CurrentUserResponse {
  id: number
  username: string
  role: 'ADMIN' | 'EMPLOYEE'
  employeeId: number | null
  employeeName: string | null
  employeeNo: string | null
}

export interface EmployeeResponse {
  id: number
  name: string
  employeeNo: string
  mainPositionId: number | null
  mainPositionName: string | null
  positionIds: number[]
  positionNames: string[]
  shiftTags: string[]
  phone: string | null
  email: string | null
  status: 'ACTIVE' | 'INACTIVE'
  unavailableRules: string | null
  createdAt: string
  updatedAt: string
}

export interface EmployeeCreateRequest {
  name: string
  employeeNo: string
  mainPositionId?: number
  positionIds?: number[]
  shiftTags?: string[]
  phone?: string
  email?: string
  unavailableRules?: string
}

export interface EmployeeUpdateRequest {
  name?: string
  mainPositionId?: number
  positionIds?: number[]
  shiftTags?: string[]
  phone?: string
  email?: string
  unavailableRules?: string
  status?: 'ACTIVE' | 'INACTIVE'
}

export interface EmployeeImportRequest {
  fileContent: string
  fileType?: string
}

export interface EmployeeImportResultResponse {
  totalRows: number
  successCount: number
  failureCount: number
  errors: ImportError[]
}

export interface ImportError {
  rowNumber: number
  field: string
  message: string
}

export interface OrganizationUnitResponse {
  id: number
  name: string
  code: string
  type: 'ENTERPRISE' | 'STORE' | 'DEPARTMENT'
  parentId: number | null
  status: 'ACTIVE' | 'INACTIVE'
  createdAt: string
  updatedAt: string
}

export interface OrganizationUnitCreateRequest {
  name: string
  code: string
  type: string
  parentId?: number
}

export interface OrganizationUnitUpdateRequest {
  name?: string
  parentId?: number
  status?: 'ACTIVE' | 'INACTIVE'
}

export interface DepartmentResponse {
  id: number
  name: string
  code: string
  orgId: number
  orgName: string
  parentId: number | null
  status: 'ACTIVE' | 'INACTIVE'
  createdAt: string
  updatedAt: string
}

export interface DepartmentCreateRequest {
  name: string
  code: string
  orgId: number
  parentId?: number
}

export interface PositionResponse {
  id: number
  name: string
  code: string
  departmentId: number | null
  departmentName: string | null
  level: number | null
  status: 'ACTIVE' | 'INACTIVE'
  createdAt: string
  updatedAt: string
}

export interface PositionCreateRequest {
  name: string
  code: string
  departmentId?: number
  level?: number
}

export interface PositionStaffing {
  id: number
  positionId: number
  shiftId: number
  minCount: number
  targetCount: number
  maxCount: number
  createdAt: string
  updatedAt: string
}

export interface PositionStaffingRequest {
  positionId: number
  staffingDetails: StaffingDetail[]
}

export interface StaffingDetail {
  shiftId: number
  minCount: number
  targetCount: number
  maxCount: number
}

export interface ShiftTemplateResponse {
  id: number
  name: string
  code: string
  startTime: string
  endTime: string
  isCrossDay: boolean
  isNightShift: boolean
  color: string | null
  description: string | null
  breakDuration: number | null
  createdAt: string
  updatedAt: string
}

export interface ShiftTemplateCreateRequest {
  name: string
  code: string
  startTime: string
  endTime: string
  isCrossDay?: boolean
  isNightShift?: boolean
  color?: string
  description?: string
  breakDuration?: number
}

export interface ScheduleGenerationRequest {
  orgId: number
  startDate: string
  endDate: string
  strategy?: string
  prioritizeHardConstraints?: boolean
  enableRandomOptimization?: boolean
  randomSeed?: number
}

export interface ScheduleGenerationJobResponse {
  id: string
  orgId: number
  orgName: string
  startDate: string
  endDate: string
  status: 'PENDING' | 'RUNNING' | 'SUCCESS' | 'FAILED' | 'TIMEOUT'
  progress: number | null
  errorMessage: string | null
  createdBy: number
  createdByName: string
  createdAt: string
  updatedAt: string
}

export interface ScheduleVersionResponse {
  id: number
  jobId: string
  orgId: number
  orgName: string
  startDate: string
  endDate: string
  versionNumber: number
  status: 'DRAFT' | 'PUBLISHED' | 'REVOKED'
  generatedAt: string
  publishedAt: string | null
  sourceVersionId: number | null
  createdBy: number
  createdByName: string
  createdAt: string
  updatedAt: string
}

export interface ScheduleCopyRequest {
  targetStartDate: string
  targetEndDate: string
  skipHolidays?: boolean
  conflictStrategy?: string
}

export interface ShiftAssignmentResponse {
  id: number
  versionId: number
  employeeId: number
  employeeName: string
  employeeNo: string
  positionId: number
  positionName: string
  shiftId: number
  shiftName: string
  shiftCode: string
  startTime: string
  endTime: string
  isCrossDay: boolean
  isNightShift: boolean
  color: string | null
  workDate: string
  status: string
}

export interface ShiftAssignmentRequest {
  versionId: number
  employeeId: number
  positionId: number
  shiftId: number
  workDate: string
}

export interface BatchShiftAssignmentRequest {
  versionId: number
  assignments: {
    employeeId: number
    positionId: number
    shiftId: number
    workDate: string
  }[]
}

export interface LeaveRequestResponse {
  id: number
  requestNo: string
  employeeId: number
  employeeName: string
  employeeNo: string
  type: 'LEAVE' | 'SWAP' | 'CHANGE_SHIFT'
  startDate: string
  endDate: string
  startTime: string | null
  endTime: string | null
  reason: string | null
  status: 'PENDING' | 'APPROVED' | 'REJECTED'
  approveComment: string | null
  approvedBy: number | null
  approvedByName: string | null
  approvedAt: string | null
  createdAt: string
  updatedAt: string
}

export interface LeaveRequestCreateRequest {
  type: string
  startDate: string
  endDate: string
  startTime?: string
  endTime?: string
  reason?: string
  swapEmployeeId?: number
  swapShiftId?: number
}

export interface LeaveRequestApproveRequest {
  comment?: string
}

export interface AttendanceReportResponse {
  orgId: number
  orgName: string
  period: string
  attendanceRate: number
  totalEmployees: number
  presentDays: number
  absentDays: number
  lateCount: number
  earlyLeaveCount: number
  employeeDetails: EmployeeAttendanceDetail[]
}

export interface EmployeeAttendanceDetail {
  employeeId: number
  employeeName: string
  employeeNo: string
  positionName: string
  attendanceRate: number
  workDays: number
  absentDays: number
  lateCount: number
}

export interface UtilizationReportResponse {
  orgId: number
  orgName: string
  period: string
  overallUtilization: number
  averageWorkingHours: number
  totalScheduledHours: number
  totalActualHours: number
  positionDetails: PositionUtilization[]
}

export interface PositionUtilization {
  positionId: number
  positionName: string
  utilization: number
  scheduledHours: number
  actualHours: number
  employeeCount: number
}

export interface ReportExportRequest {
  reportType?: string
  orgId?: number
  departmentId?: number
  positionId?: number
  employeeId?: number
  startDate?: string
  endDate?: string
  format?: string
}