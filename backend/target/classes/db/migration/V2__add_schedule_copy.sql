
ALTER TABLE schedule_versions ADD COLUMN source_version_id BIGINT;
ALTER TABLE schedule_versions ADD CONSTRAINT fk_sv_source FOREIGN KEY (source_version_id) REFERENCES schedule_versions(id);
