import axios from 'axios'
import type {
  ApiResponse,
  LoginRequest,
  LoginResponse,
  CurrentUserResponse,
  EmployeeResponse,
  EmployeeCreateRequest,
  EmployeeUpdateRequest,
  EmployeeImportRequest,
  EmployeeImportResultResponse,
  OrganizationUnitResponse,
  OrganizationUnitCreateRequest,
  OrganizationUnitUpdateRequest,
  DepartmentResponse,
  DepartmentCreateRequest,
  PositionResponse,
  PositionCreateRequest,
  PositionStaffing,
  PositionStaffingRequest,
  ShiftTemplateResponse,
  ShiftTemplateCreateRequest,
  ScheduleGenerationRequest,
  ScheduleGenerationJobResponse,
  ScheduleVersionResponse,
  ScheduleCopyRequest,
  ShiftAssignmentResponse,
  ShiftAssignmentRequest,
  BatchShiftAssignmentRequest,
  LeaveRequestResponse,
  LeaveRequestCreateRequest,
  LeaveRequestApproveRequest,
  AttendanceReportResponse,
  UtilizationReportResponse,
  ReportExportRequest,
  PageResponse
} from './types'

const api = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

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

api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      const isLoginRequest = error.config?.url?.includes('/auth/login')
      if (!isLoginRequest) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

export default api

export const authApi = {
  login: (data: LoginRequest) => api.post<any, ApiResponse<LoginResponse>>('/auth/login', data),
  logout: () => api.post<any, ApiResponse<void>>('/auth/logout'),
  getCurrentUser: () => api.get<any, ApiResponse<CurrentUserResponse>>('/auth/me')
}

export const employeeApi = {
  getAll: (page = 0, pageSize = 20) => api.get<any, ApiResponse<PageResponse<EmployeeResponse>>>('/employees', { params: { page, pageSize } }),
  getById: (id: number) => api.get<any, ApiResponse<EmployeeResponse>>(`/employees/${id}`),
  getCurrent: () => api.get<any, ApiResponse<EmployeeResponse>>('/employees/me'),
  getByStatus: (status: string) => api.get<any, ApiResponse<EmployeeResponse[]>>(`/employees/status/${status}`),
  create: (data: EmployeeCreateRequest) => api.post<any, ApiResponse<EmployeeResponse>>('/employees', data),
  update: (id: number, data: EmployeeUpdateRequest) => api.patch<any, ApiResponse<EmployeeResponse>>(`/employees/${id}`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/employees/${id}`),
  importEmployees: (data: EmployeeImportRequest) => api.post<any, ApiResponse<EmployeeImportResultResponse>>('/employees/import', data)
}

export const organizationApi = {
  getAll: () => api.get<any, ApiResponse<OrganizationUnitResponse[]>>('/organizations'),
  getById: (id: number) => api.get<any, ApiResponse<OrganizationUnitResponse>>(`/organizations/${id}`),
  create: (data: OrganizationUnitCreateRequest) => api.post<any, ApiResponse<OrganizationUnitResponse>>('/organizations', data),
  update: (id: number, data: OrganizationUnitUpdateRequest) => api.patch<any, ApiResponse<OrganizationUnitResponse>>(`/organizations/${id}`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/organizations/${id}`)
}

export const departmentApi = {
  getAll: () => api.get<any, ApiResponse<DepartmentResponse[]>>('/departments'),
  getById: (id: number) => api.get<any, ApiResponse<DepartmentResponse>>(`/departments/${id}`),
  getByOrgId: (orgId: number) => api.get<any, ApiResponse<DepartmentResponse[]>>(`/departments/org/${orgId}`),
  create: (data: DepartmentCreateRequest) => api.post<any, ApiResponse<DepartmentResponse>>('/departments', data),
  update: (id: number, data: DepartmentCreateRequest) => api.put<any, ApiResponse<DepartmentResponse>>(`/departments/${id}`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/departments/${id}`)
}

export const positionApi = {
  getAll: () => api.get<any, ApiResponse<PositionResponse[]>>('/positions'),
  getById: (id: number) => api.get<any, ApiResponse<PositionResponse>>(`/positions/${id}`),
  getByDepartmentId: (departmentId: number) => api.get<any, ApiResponse<PositionResponse[]>>(`/positions/department/${departmentId}`),
  create: (data: PositionCreateRequest) => api.post<any, ApiResponse<PositionResponse>>('/positions', data),
  update: (id: number, data: PositionCreateRequest) => api.put<any, ApiResponse<PositionResponse>>(`/positions/${id}`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/positions/${id}`),
  getStaffing: (positionId: number) => api.get<any, ApiResponse<PositionStaffing[]>>(`/positions/${positionId}/staffing`),
  setStaffing: (positionId: number, data: PositionStaffingRequest) => api.put<any, ApiResponse<void>>(`/positions/${positionId}/staffing`, data),
  deleteStaffing: (id: number) => api.delete<any, ApiResponse<void>>(`/positions/staffing/${id}`)
}

export const shiftTemplateApi = {
  getAll: () => api.get<any, ApiResponse<ShiftTemplateResponse[]>>('/shift-templates'),
  getById: (id: number) => api.get<any, ApiResponse<ShiftTemplateResponse>>(`/shift-templates/${id}`),
  create: (data: ShiftTemplateCreateRequest) => api.post<any, ApiResponse<ShiftTemplateResponse>>('/shift-templates', data),
  update: (id: number, data: ShiftTemplateCreateRequest) => api.put<any, ApiResponse<ShiftTemplateResponse>>(`/shift-templates/${id}`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/shift-templates/${id}`)
}

export const scheduleApi = {
  generate: (data: ScheduleGenerationRequest) => api.post<any, ApiResponse<ScheduleGenerationJobResponse>>('/schedules/generate', data),
  getJobStatus: (jobId: string) => api.get<any, ApiResponse<ScheduleGenerationJobResponse>>(`/schedules/jobs/${jobId}`),
  cancelJob: (jobId: string) => api.delete<any, ApiResponse<void>>(`/schedules/jobs/${jobId}`)
}

export const scheduleVersionApi = {
  getAll: (params?: { orgId?: number; startDate?: string; endDate?: string }) => api.get<any, ApiResponse<ScheduleVersionResponse[]>>('/schedule-versions', { params }),
  getById: (id: number) => api.get<any, ApiResponse<ScheduleVersionResponse>>(`/schedule-versions/${id}`),
  publish: (id: number) => api.post<any, ApiResponse<ScheduleVersionResponse>>(`/schedule-versions/${id}/publish`),
  revoke: (id: number) => api.post<any, ApiResponse<ScheduleVersionResponse>>(`/schedule-versions/${id}/revoke`),
  copy: (id: number, data: ScheduleCopyRequest) => api.post<any, ApiResponse<ScheduleVersionResponse>>(`/schedule-versions/${id}/copy`, data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/schedule-versions/${id}`)
}

export const leaveRequestApi = {
  getAll: (params?: { status?: string; page?: number; pageSize?: number }) => api.get<any, ApiResponse<PageResponse<LeaveRequestResponse>>>('/requests', { params }),
  getById: (id: number) => api.get<any, ApiResponse<LeaveRequestResponse>>(`/requests/${id}`),
  create: (data: LeaveRequestCreateRequest) => api.post<any, ApiResponse<LeaveRequestResponse>>('/requests', data),
  approve: (id: number, data: LeaveRequestApproveRequest) => api.post<any, ApiResponse<LeaveRequestResponse>>(`/requests/${id}/approve`, data),
  reject: (id: number, data: LeaveRequestApproveRequest) => api.post<any, ApiResponse<LeaveRequestResponse>>(`/requests/${id}/reject`, data)
}

export const reportApi = {
  getAttendance: (params?: { orgId?: number; startDate?: string; endDate?: string }) => api.get<any, ApiResponse<AttendanceReportResponse>>('/reports/attendance', { params }),
  getUtilization: (params?: { orgId?: number; startDate?: string; endDate?: string }) => api.get<any, ApiResponse<UtilizationReportResponse>>('/reports/utilization', { params }),
  createExport: (data: ReportExportRequest) => api.post<any, ApiResponse<{ exportJobId: string }>>('/reports/export', data),
  getExportStatus: (jobId: string) => api.get<any, ApiResponse<{ status: string; downloadUrl: string }>>(`/reports/export/${jobId}`)
}

export const assignmentApi = {
  getByVersion: (versionId: number) => api.get<any, ApiResponse<ShiftAssignmentResponse[]>>(`/assignments/version/${versionId}`),
  getByVersionAndRange: (versionId: number, startDate: string, endDate: string) => api.get<any, ApiResponse<ShiftAssignmentResponse[]>>(`/assignments/version/${versionId}/range`, { params: { startDate, endDate } }),
  getMy: (params?: { startDate?: string; endDate?: string }) => api.get<any, ApiResponse<ShiftAssignmentResponse[]>>('/assignments/my', { params }),
  create: (data: ShiftAssignmentRequest) => api.post<any, ApiResponse<ShiftAssignmentResponse>>('/assignments', data),
  batchCreate: (data: BatchShiftAssignmentRequest) => api.post<any, ApiResponse<ShiftAssignmentResponse[]>>('/assignments/batch', data),
  delete: (id: number) => api.delete<any, ApiResponse<void>>(`/assignments/${id}`)
}