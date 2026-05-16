INSERT INTO organization_units (id, name, code, type, status) VALUES 
(1, '总公司', 'HQ', 'ENTERPRISE', 'ACTIVE')
ON DUPLICATE KEY UPDATE name=VALUES(name), code=VALUES(code), type=VALUES(type), status=VALUES(status);

INSERT INTO organization_units (id, name, code, type, parent_id, status) VALUES 
(2, '北京门店', 'BJ_STORE', 'STORE', 1, 'ACTIVE'),
(3, '上海门店', 'SH_STORE', 'STORE', 1, 'ACTIVE')
ON DUPLICATE KEY UPDATE name=VALUES(name), code=VALUES(code), type=VALUES(type), parent_id=VALUES(parent_id), status=VALUES(status);

INSERT INTO departments (id, name, code, org_id, status) VALUES 
(1, '运营部', 'OP', 1, 'ACTIVE'),
(2, '技术部', 'TECH', 1, 'ACTIVE')
ON DUPLICATE KEY UPDATE name=VALUES(name), code=VALUES(code), org_id=VALUES(org_id), status=VALUES(status);

INSERT INTO positions (id, name, code, department_id, level, status) VALUES 
(1, '店长', 'STORE_MANAGER', 1, 3, 'ACTIVE'),
(2, '收银员', 'CASHIER', 1, 1, 'ACTIVE'),
(3, '导购', 'SALES', 1, 1, 'ACTIVE'),
(4, '运维工程师', 'OPS_ENG', 2, 2, 'ACTIVE')
ON DUPLICATE KEY UPDATE name=VALUES(name), code=VALUES(code), department_id=VALUES(department_id), level=VALUES(level), status=VALUES(status);

INSERT INTO shift_templates (id, name, code, start_time, end_time, is_cross_day, is_night_shift, color) VALUES 
(1, '早班', 'MORNING', '08:00:00', '16:00:00', FALSE, FALSE, '#4CAF50'),
(2, '中班', 'AFTERNOON', '12:00:00', '20:00:00', FALSE, FALSE, '#FF9800'),
(3, '晚班', 'EVENING', '16:00:00', '00:00:00', TRUE, TRUE, '#F44336'),
(4, '夜班', 'NIGHT', '22:00:00', '06:00:00', TRUE, TRUE, '#9C27B0')
ON DUPLICATE KEY UPDATE name=VALUES(name), code=VALUES(code), start_time=VALUES(start_time), end_time=VALUES(end_time), is_cross_day=VALUES(is_cross_day), is_night_shift=VALUES(is_night_shift), color=VALUES(color);

INSERT INTO position_staffing (id, position_id, shift_id, min_count, target_count, max_count) VALUES 
(1, 1, 1, 1, 1, 2),
(2, 1, 2, 1, 1, 2),
(3, 1, 3, 1, 1, 2),
(4, 2, 1, 2, 3, 4),
(5, 2, 2, 2, 3, 4),
(6, 2, 3, 1, 2, 3),
(7, 3, 1, 3, 4, 5),
(8, 3, 2, 3, 4, 5),
(9, 3, 3, 2, 3, 4)
ON DUPLICATE KEY UPDATE position_id=VALUES(position_id), shift_id=VALUES(shift_id), min_count=VALUES(min_count), target_count=VALUES(target_count), max_count=VALUES(max_count);

INSERT INTO employees (id, name, employee_no, main_position_id, phone, email, status) VALUES 
(1, '张三', 'EMP001', 1, '13800138001', 'zhangsan@example.com', 'ACTIVE'),
(2, '李四', 'EMP002', 2, '13800138002', 'lisi@example.com', 'ACTIVE'),
(3, '王五', 'EMP003', 2, '13800138003', 'wangwu@example.com', 'ACTIVE'),
(4, '赵六', 'EMP004', 3, '13800138004', 'zhaoliu@example.com', 'ACTIVE'),
(5, '钱七', 'EMP005', 3, '13800138005', 'qianqi@example.com', 'ACTIVE'),
(6, '孙八', 'EMP006', 3, '13800138006', 'sunba@example.com', 'ACTIVE')
ON DUPLICATE KEY UPDATE name=VALUES(name), employee_no=VALUES(employee_no), main_position_id=VALUES(main_position_id), phone=VALUES(phone), email=VALUES(email), status=VALUES(status);

INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (1, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (1, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (2, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (2, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (2, 'EVENING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (3, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (3, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (3, 'EVENING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (4, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (4, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (4, 'EVENING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (4, 'NIGHT') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (5, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (5, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (5, 'EVENING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (5, 'NIGHT') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (6, 'MORNING') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);
INSERT INTO employee_shift_tag (employee_id, shift_tag) VALUES (6, 'AFTERNOON') ON DUPLICATE KEY UPDATE shift_tag=VALUES(shift_tag);

INSERT INTO employee_position (employee_id, position_id) VALUES (1, 1) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
INSERT INTO employee_position (employee_id, position_id) VALUES (2, 2) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
INSERT INTO employee_position (employee_id, position_id) VALUES (3, 2) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
INSERT INTO employee_position (employee_id, position_id) VALUES (4, 3) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
INSERT INTO employee_position (employee_id, position_id) VALUES (5, 3) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
INSERT INTO employee_position (employee_id, position_id) VALUES (6, 3) ON DUPLICATE KEY UPDATE position_id=VALUES(position_id);
