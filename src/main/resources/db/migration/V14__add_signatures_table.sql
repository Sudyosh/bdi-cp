-- Migration: Add signatures table
-- Version: V14
-- Description: เพิ่มตารางสำหรับเก็บข้อมูลลายเซ็นและตราประทับ

-- Create fund_signatures table
CREATE TABLE fund_signatures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    signature_type VARCHAR(20) NOT NULL,
    owner_id BIGINT NOT NULL,
    file_id BIGINT NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (owner_id) REFERENCES bdi_users(ID) ON DELETE CASCADE,
    FOREIGN KEY (file_id) REFERENCES system_file_upload_job(id) ON DELETE CASCADE,
    
    INDEX idx_owner_id (owner_id),
    INDEX idx_signature_type (signature_type),
    INDEX idx_file_id (file_id),
    INDEX idx_owner_type (owner_id, signature_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add comment to table
ALTER TABLE fund_signatures 
COMMENT = 'ตารางเก็บข้อมูลลายเซ็นและตราประทับ (Signatures and Seals)';

