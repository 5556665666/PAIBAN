
ALTER TABLE shift_templates ADD COLUMN description VARCHAR(500);
ALTER TABLE shift_templates ADD COLUMN break_duration INT DEFAULT 0;
