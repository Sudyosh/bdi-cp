-- Migration: เพิ่ม column bucket_name ในตาราง system_file_upload_job
-- เพื่อเก็บชื่อ bucket ที่ใช้เก็บไฟล์

-- เพิ่ม column bucket_name
ALTER TABLE system_file_upload_job 
ADD COLUMN bucket_name VARCHAR(255);


-- อัปเดตข้อมูลเก่าให้มี bucket_name เป็น default
UPDATE system_file_upload_job 
SET bucket_name = 'bdi-fund-platform' 
WHERE bucket_name IS NULL;
