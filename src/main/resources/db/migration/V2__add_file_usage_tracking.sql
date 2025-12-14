-- Migration: Add file usage tracking fields to system_file_upload_job table
-- Version: V2
-- Description: เพิ่ม fields สำหรับติดตามการใช้งานไฟล์และ retention period

-- เพิ่ม columns ใหม่
ALTER TABLE system_file_upload_job 
ADD COLUMN is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'เช็คว่าไฟล์นี้ถูกใช้ไปแล้วหรือไม่';

ALTER TABLE system_file_upload_job 
ADD COLUMN retention_days INTEGER NOT NULL DEFAULT 90 COMMENT 'จำนวนวันที่เก็บไฟล์ (default 90 วัน)';

-- สร้าง index สำหรับการค้นหาไฟล์ที่ควรถูกลบ
CREATE INDEX idx_file_upload_job_cleanup 
ON system_file_upload_job (is_used, created_at) 
WHERE is_used = FALSE;

-- สร้าง index สำหรับการค้นหาตาม retention days
CREATE INDEX idx_file_upload_job_retention 
ON system_file_upload_job (created_at, retention_days);

-- อัปเดตข้อมูลที่มีอยู่ให้มีค่า default ที่เหมาะสม
UPDATE system_file_upload_job 
SET is_used = FALSE, 
    retention_days = 90
WHERE is_used IS NULL 
   OR retention_days IS NULL;

-- เพิ่ม comment ให้กับ table
ALTER TABLE system_file_upload_job 
COMMENT = 'ตารางสำหรับเก็บข้อมูลการอัปโหลดไฟล์ พร้อมการติดตามการใช้งานและ retention period';
