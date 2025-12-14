-- Migration: Add current_status column and status history table
-- Version: V17
-- Description: เพิ่ม current_status column สำหรับ dashboard และตารางเก็บประวัติสถานะ

-- Add current_status column to fund_grant_applications
ALTER TABLE fund_grant_applications 
ADD COLUMN current_status VARCHAR(100) NULL COMMENT 'สถานะรวมจากทั้ง 3 phase (Application, Submit Document, Disbursement)';

-- Create index for current_status for better query performance
CREATE INDEX idx_grant_applications_current_status ON fund_grant_applications(current_status);

-- Update existing records to calculate current_status
-- Note: This will set current_status based on the priority: Disbursement > Submit Document > Application
UPDATE fund_grant_applications 
SET current_status = CASE
    -- Phase 3: Disbursement (Priority สูงสุด)
    WHEN disbursmeent_status = 'PENDING_REVIEW' THEN 'DISBURSEMENT_PENDING_REVIEW'
    WHEN disbursement_status = 'RETURNED_FOR_REVISION' THEN 'DISBURSEMENT_RETURNED_FOR_REVISION'
    WHEN disbursement_status = 'PENDING_EX' THEN 'DISBURSEMENT_PENDING_EX'
    WHEN disbursement_status = 'APPROVED' THEN 'DISBURSEMENT_APPROVED'
    
    -- Phase 2: Submit Document
    WHEN submit_document_status = 'PENDING_DOCUMENT' THEN 'SUBMIT_DOCUMENT_PENDING_DOCUMENT'
    WHEN submit_document_status = 'PENDING_REVIEW' THEN 'SUBMIT_DOCUMENT_PENDING_REVIEW'
    WHEN submit_document_status = 'PASSED_REVIEW' THEN 'SUBMIT_DOCUMENT_PASSED_REVIEW'
    WHEN submit_document_status = 'RETURNED_FOR_REVISION' THEN 'SUBMIT_DOCUMENT_RETURNED_FOR_REVISION'
    WHEN submit_document_status = 'CONFIRM_WITHDRAWAL' THEN 'SUBMIT_DOCUMENT_CONFIRM_WITHDRAWAL'
    WHEN submit_document_status = 'WITHDRAWN' THEN 'SUBMIT_DOCUMENT_WITHDRAWN'
    WHEN submit_document_status = 'COMPLETED' THEN 'SUBMIT_DOCUMENT_COMPLETED'
    
    -- Phase 1: Application (Priority ต่ำสุด)
    WHEN application_status = 'DRAFT' THEN 'DRAFT'
    WHEN application_status = 'PENDING_REVIEW' THEN 'APPLICATION_PENDING_REVIEW'
    WHEN application_status = 'DOCUMENTS_COMPLETED' THEN 'APPLICATION_DOCUMENTS_COMPLETED'
    WHEN application_status = 'RETURNED_FOR_REVISION' THEN 'APPLICATION_RETURNED_FOR_REVISION'
    WHEN application_status = 'INCONSISTENT_ATTRIBUTES' THEN 'APPLICATION_INCONSISTENT_ATTRIBUTES'
    WHEN application_status = 'CONFIRM_WITHDRAWAL' THEN 'APPLICATION_CONFIRM_WITHDRAWAL'
    WHEN application_status = 'NOT_FUNDED' THEN 'APPLICATION_NOT_FUNDED'
    WHEN application_status = 'EXPIRED' THEN 'APPLICATION_EXPIRED'
    WHEN application_status = 'WITHDRAWN' THEN 'APPLICATION_WITHDRAWN'
    WHEN application_status = 'DELETED' THEN 'APPLICATION_DELETED'
    
    -- Default
    ELSE 'DRAFT'
END
WHERE current_status IS NULL;

