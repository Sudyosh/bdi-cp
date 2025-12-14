-- Migration: Add industry type relation for grant applications
-- Version: V9
-- Description: เพิ่มตารางสำหรับเก็บความสัมพันธ์ระหว่างคำขอทุนกับประเภทอุตสาหกรรม

-- Create junction table for many-to-many relationship between grant applications and industry types
CREATE TABLE fund_grant_application_map_industry_types (
    grant_application_id BIGINT NOT NULL,
    industry_type_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    PRIMARY KEY (grant_application_id, industry_type_id),
    
    -- Foreign key constraints
    CONSTRAINT fk_grant_app_industry_types_application 
        FOREIGN KEY (grant_application_id) 
        REFERENCES fund_grant_applications(id) 
        ON DELETE CASCADE,
        
    CONSTRAINT fk_grant_app_industry_types_industry_type 
        FOREIGN KEY (industry_type_id) 
        REFERENCES bdi_acc_industry_type(id) 
        ON DELETE CASCADE
);

-- Add indexes for better performance
CREATE INDEX idx_grant_app_industry_types_application 
    ON fund_grant_application_map_industry_types(grant_application_id);

CREATE INDEX idx_grant_app_industry_types_industry_type 
    ON fund_grant_application_map_industry_types(industry_type_id);

-- Add table comment
ALTER TABLE fund_grant_application_map_industry_types 
COMMENT = 'ตารางเก็บความสัมพันธ์ระหว่างคำขอทุนกับประเภทอุตสาหกรรม (Many-to-Many)';
