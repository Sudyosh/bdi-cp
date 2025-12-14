-- Migration: Rename tables for better clarity and meaning
-- Version: V6
-- Description: เปลี่ยนชื่อตารางเพื่อให้สื่อความหมายชัดเจนขึ้น

-- Rename main application table
RENAME TABLE fund_project_participants TO fund_grant_applications;

-- Rename related tables
RENAME TABLE fund_participant_required_documents TO fund_application_documents;
RENAME TABLE fund_project_dynamic_field_answers TO fund_application_form_answers;
RENAME TABLE fund_participant_approval_stages TO fund_application_approval_stages;
RENAME TABLE fund_participant_document_reviews TO fund_application_document_reviews;

-- Update indexes for fund_grant_applications (formerly fund_project_participants)
DROP INDEX idx_participants_user ON fund_grant_applications;
CREATE INDEX idx_grant_applications_user ON fund_grant_applications(user_id);

DROP INDEX idx_participants_project ON fund_grant_applications;
CREATE INDEX idx_grant_applications_project ON fund_grant_applications(project_id);

DROP INDEX idx_participants_application_status ON fund_grant_applications;
CREATE INDEX idx_grant_applications_status ON fund_grant_applications(application_status);

DROP INDEX idx_participants_current_step ON fund_grant_applications;
CREATE INDEX idx_grant_applications_current_step ON fund_grant_applications(current_step);

-- Add comments to tables for better documentation
ALTER TABLE fund_grant_applications 
COMMENT = 'ตารางหลักสำหรับเก็บข้อมูลการยื่นขอทุน (Grant Applications)';

ALTER TABLE fund_application_documents 
COMMENT = 'ตารางเก็บเอกสารที่แนบมาพร้อมกับคำขอทุน';

ALTER TABLE fund_application_form_answers 
COMMENT = 'ตารางเก็บคำตอบของฟอร์มการยื่นขอทุน (Dynamic Fields)';

ALTER TABLE fund_application_approval_stages 
COMMENT = 'ตารางเก็บขั้นตอนการอนุมัติคำขอทุน';

ALTER TABLE fund_application_document_reviews 
COMMENT = 'ตารางเก็บการตรวจสอบเอกสารของคำขอทุน';
