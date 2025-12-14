-- Migration: Add approval letters table
-- Version: V15
-- Description: เพิ่มตารางสำหรับเก็บข้อมูลหนังสือแจ้งผลอนุมัติโครงการ

-- Create fund_approval_letters table
CREATE TABLE fund_approval_letters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    description TEXT,
    file_id BIGINT NOT NULL,
    signature_id BIGINT,
    signed_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (file_id) REFERENCES system_file_upload_job(id) ON DELETE CASCADE,
    FOREIGN KEY (signature_id) REFERENCES fund_signatures(id) ON DELETE SET NULL,
    
    INDEX idx_file_id (file_id),
    INDEX idx_signature_id (signature_id),
    INDEX idx_signed_date (signed_date),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add comment to table
ALTER TABLE fund_approval_letters 
COMMENT = 'ตารางเก็บข้อมูลหนังสือแจ้งผลอนุมัติโครงการ (Approval Letters)';

