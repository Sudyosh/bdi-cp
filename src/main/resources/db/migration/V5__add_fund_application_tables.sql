-- Migration: Update project participants and add application fields
-- Version: V5

-- Add application-related columns to fund_project_participants table
ALTER TABLE fund_project_participants 
ADD COLUMN application_status VARCHAR(20) DEFAULT 'DRAFT',
ADD COLUMN current_step VARCHAR(20) DEFAULT 'DYNAMIC_FIELDS',
ADD COLUMN business_type VARCHAR(255),
ADD COLUMN project_description TEXT,
ADD COLUMN submitted_at TIMESTAMP,
ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- Add indexes for better performance
CREATE INDEX idx_participants_user ON fund_project_participants(user_id);
CREATE INDEX idx_participants_project ON fund_project_participants(project_id);
CREATE INDEX idx_participants_application_status ON fund_project_participants(application_status);
CREATE INDEX idx_participants_current_step ON fund_project_participants(current_step);
