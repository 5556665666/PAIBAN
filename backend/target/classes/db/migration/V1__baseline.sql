
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    employee_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_username UNIQUE (username)
);

CREATE TABLE organization_units (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    parent_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_org_parent FOREIGN KEY (parent_id) REFERENCES organization_units(id)
);

CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    org_id BIGINT NOT NULL,
    parent_id BIGINT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_dept_org FOREIGN KEY (org_id) REFERENCES organization_units(id),
    CONSTRAINT fk_dept_parent FOREIGN KEY (parent_id) REFERENCES departments(id)
);

CREATE TABLE positions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    department_id BIGINT,
    level INT DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pos_dept FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    employee_no VARCHAR(50) NOT NULL,
    main_position_id BIGINT,
    phone VARCHAR(20),
    email VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    unavailable_rules TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_main_pos FOREIGN KEY (main_position_id) REFERENCES positions(id),
    CONSTRAINT uk_employee_no UNIQUE (employee_no)
);

CREATE TABLE employee_position (
    employee_id BIGINT NOT NULL,
    position_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (employee_id, position_id),
    CONSTRAINT fk_ep_emp FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_ep_pos FOREIGN KEY (position_id) REFERENCES positions(id)
);

CREATE TABLE employee_shift_tag (
    employee_id BIGINT NOT NULL,
    shift_tag VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (employee_id, shift_tag),
    CONSTRAINT fk_est_emp FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE shift_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_cross_day BOOLEAN NOT NULL DEFAULT FALSE,
    is_night_shift BOOLEAN NOT NULL DEFAULT FALSE,
    color VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE position_staffing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    position_id BIGINT NOT NULL,
    shift_id BIGINT NOT NULL,
    min_count INT NOT NULL DEFAULT 0,
    target_count INT NOT NULL DEFAULT 1,
    max_count INT NOT NULL DEFAULT 99,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ps_pos FOREIGN KEY (position_id) REFERENCES positions(id),
    CONSTRAINT fk_ps_shift FOREIGN KEY (shift_id) REFERENCES shift_templates(id),
    CONSTRAINT uk_ps_pos_shift UNIQUE (position_id, shift_id)
);

CREATE TABLE schedule_generation_jobs (
    id VARCHAR(36) PRIMARY KEY,
    org_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    progress INT DEFAULT 0,
    error_message TEXT,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_org FOREIGN KEY (org_id) REFERENCES organization_units(id),
    CONSTRAINT fk_job_user FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE schedule_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(36),
    org_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    version_number INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    generated_at TIMESTAMP,
    published_at TIMESTAMP,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sv_job FOREIGN KEY (job_id) REFERENCES schedule_generation_jobs(id),
    CONSTRAINT fk_sv_org FOREIGN KEY (org_id) REFERENCES organization_units(id),
    CONSTRAINT fk_sv_user FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT uk_sv_org_period_version UNIQUE (org_id, start_date, end_date, version_number)
);

CREATE TABLE schedule_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    position_id BIGINT NOT NULL,
    shift_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ASSIGNED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sa_version FOREIGN KEY (version_id) REFERENCES schedule_versions(id),
    CONSTRAINT fk_sa_emp FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_sa_pos FOREIGN KEY (position_id) REFERENCES positions(id),
    CONSTRAINT fk_sa_shift FOREIGN KEY (shift_id) REFERENCES shift_templates(id),
    CONSTRAINT uk_sa_key UNIQUE (version_id, employee_id, work_date, shift_id)
);

CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_no VARCHAR(50) NOT NULL UNIQUE,
    employee_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    reason VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approve_comment VARCHAR(500),
    approved_by BIGINT,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_lr_emp FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_lr_approver FOREIGN KEY (approved_by) REFERENCES users(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    resource_type VARCHAR(50) NOT NULL,
    resource_id BIGINT,
    user_id BIGINT NOT NULL,
    org_id BIGINT,
    before_data TEXT,
    after_data TEXT,
    request_id VARCHAR(36),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_al_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_al_org FOREIGN KEY (org_id) REFERENCES organization_units(id)
);

CREATE TABLE employee_schedule_preference (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    preference_key VARCHAR(50) NOT NULL,
    preference_value TEXT NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_esp_emp FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT uk_esp_key UNIQUE (employee_id, preference_key, effective_from)
);

CREATE TABLE version_violations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version_id BIGINT NOT NULL,
    violation_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    description VARCHAR(500),
    employee_id BIGINT,
    position_id BIGINT,
    shift_id BIGINT,
    work_date DATE,
    CONSTRAINT fk_vv_version FOREIGN KEY (version_id) REFERENCES schedule_versions(id),
    CONSTRAINT fk_vv_emp FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT fk_vv_pos FOREIGN KEY (position_id) REFERENCES positions(id),
    CONSTRAINT fk_vv_shift FOREIGN KEY (shift_id) REFERENCES shift_templates(id)
);

CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_positions_status ON positions(status);
CREATE INDEX idx_schedule_versions_status ON schedule_versions(status);
CREATE INDEX idx_schedule_assignments_date ON schedule_assignments(work_date);
CREATE INDEX idx_leave_requests_status ON leave_requests(status);
CREATE INDEX idx_leave_requests_employee ON leave_requests(employee_id);
