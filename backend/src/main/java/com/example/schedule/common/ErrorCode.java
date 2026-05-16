package com.example.schedule.common;

public enum ErrorCode {
    OK("OK", "成功"),
    UNAUTHORIZED("UNAUTHORIZED", "未登录"),
    FORBIDDEN("FORBIDDEN", "无权限"),
    NOT_FOUND("NOT_FOUND", "资源不存在"),
    CONFLICT_REVISION("CONFLICT_REVISION", "乐观锁冲突"),
    SCHEDULE_PUBLISHED_IMMUTABLE("SCHEDULE_PUBLISHED_IMMUTABLE", "已发布不可改"),
    SOLVER_INFEASIBLE("SOLVER_INFEASIBLE", "无解"),
    SOLVER_HARD_VIOLATION("SOLVER_HARD_VIOLATION", "硬约束未满足"),
    VALIDATION_ERROR("VALIDATION_ERROR", "参数校验失败"),
    DUPLICATE_KEY("DUPLICATE_KEY", "重复键"),
    INVALID_REQUEST("INVALID_REQUEST", "无效请求"),
    INTERNAL_ERROR("INTERNAL_ERROR", "内部错误");
    
    private final String code;
    private final String message;
    
    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
