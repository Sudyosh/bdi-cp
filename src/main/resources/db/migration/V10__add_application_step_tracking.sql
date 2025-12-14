-- Create application step tracking table
CREATE TABLE fund_application_step_tracking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grant_application_id BIGINT NOT NULL,
    step VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    submitted_at TIMESTAMP NULL,
    reviewed_at TIMESTAMP NULL,
    reviewer_comment TEXT NULL,
    reviewed_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (grant_application_id) REFERENCES fund_grant_applications(id) ON DELETE CASCADE,
    INDEX idx_grant_application_step (grant_application_id, step),
    INDEX idx_grant_application_status (grant_application_id, status),
    INDEX idx_step_status (step, status)
);

-- Add comment to table
ALTER TABLE fund_application_step_tracking COMMENT = 'ตารางติดตาม step และสถานะการตรวจสอบของแต่ละ application';
