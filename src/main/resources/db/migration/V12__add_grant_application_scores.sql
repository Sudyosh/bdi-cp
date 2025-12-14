-- Migration: Add grant application scores table
-- Version: V12
-- Description: Create table for storing scores per scoring criteria item per grant application

CREATE TABLE fund_grant_application_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grant_application_id BIGINT NOT NULL,
    scoring_criteria_item_id INT NOT NULL,
    score DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_scoring_criteria_item UNIQUE (scoring_criteria_item_id),

    CONSTRAINT fk_gas_grant_application
        FOREIGN KEY (grant_application_id)
        REFERENCES fund_grant_applications(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_gas_scoring_criteria_item
        FOREIGN KEY (scoring_criteria_item_id)
        REFERENCES fund_scoring_criteria_items(id)
        ON DELETE CASCADE,

    INDEX idx_grant_application_id (grant_application_id),
    INDEX idx_scoring_criteria_item_id (scoring_criteria_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE fund_grant_application_scores
COMMENT = 'Scores for grant applications by scoring criteria item';


