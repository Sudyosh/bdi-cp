-- Migration: Fix foreign key constraint for example_file_id in fund_project_dynamic_fields
-- Version: V4
-- Description: แก้ไข foreign key constraint ให้ example_file_id เป็น nullable และเพิ่ม proper error handling

-- แก้ไข foreign key constraint ให้เป็น nullable
ALTER TABLE fund_project_dynamic_fields 
MODIFY COLUMN example_file_id BIGINT NULL;

-- เพิ่ม index สำหรับ example_file_id เพื่อประสิทธิภาพ
CREATE INDEX idx_dynamic_field_example_file 
ON fund_project_dynamic_fields (example_file_id);

-- เพิ่ม comment ให้กับ column
ALTER TABLE fund_project_dynamic_fields 
MODIFY COLUMN example_file_id BIGINT NULL COMMENT 'Reference to system_file_upload_job.id (nullable)';
