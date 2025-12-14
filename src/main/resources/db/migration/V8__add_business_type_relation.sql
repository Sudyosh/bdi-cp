-- Migration: Add business type relation for grant applications
-- Version: V8
-- Description: เพิ่มตารางสำหรับเก็บความสัมพันธ์ระหว่างคำขอทุนกับประเภทธุรกิจ

-- Create junction table for many-to-many relationship between grant applications and business types
CREATE TABLE fund_grant_application_business_types (
    grant_application_id BIGINT NOT NULL,
    business_type_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    PRIMARY KEY (grant_application_id, business_type_id),
    
    -- Foreign key constraints
    CONSTRAINT fk_grant_app_business_types_application 
        FOREIGN KEY (grant_application_id) 
        REFERENCES fund_grant_applications(id) 
        ON DELETE CASCADE,
        
    CONSTRAINT fk_grant_app_business_types_business_type 
        FOREIGN KEY (business_type_id) 
        REFERENCES bdi_acc_business_types(id) 
        ON DELETE CASCADE
);

-- Add indexes for better performance
CREATE INDEX idx_grant_app_business_types_application 
    ON fund_grant_application_business_types(grant_application_id);

CREATE INDEX idx_grant_app_business_types_business_type 
    ON fund_grant_application_business_types(business_type_id);

-- Add table comment
ALTER TABLE fund_grant_application_business_types 
COMMENT = 'ตารางเก็บความสัมพันธ์ระหว่างคำขอทุนกับประเภทธุรกิจ (Many-to-Many)';

-- Migrate existing business_type data if any exists
-- This will handle the case where there might be existing String business_type data
-- that needs to be migrated to the new relationship structure
-- Note: This is a placeholder - actual migration logic would depend on existing data structure

-- Example migration for existing data (uncomment and modify as needed):
-- INSERT INTO fund_grant_application_business_types (grant_application_id, business_type_id)
-- SELECT 
--     ga.id as grant_application_id,
--     bt.id as business_type_id
-- FROM fund_grant_applications ga
-- JOIN bdi_acc_business_types bt ON ga.business_type = bt.type
-- WHERE ga.business_type IS NOT NULL AND ga.business_type != '';

-- After migration, drop the old business_type column (uncomment when ready):
-- ALTER TABLE fund_grant_applications DROP COLUMN business_type;
