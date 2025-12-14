-- Migration: Add scoring criteria and voting agenda tables
-- Version: V11
-- Description: เพิ่มตารางสำหรับเกณฑ์การให้คะแนนและวาระการประชุม

-- Create fund_scoring_criteria_groups table
CREATE TABLE fund_scoring_criteria_groups (
    id INT AUTO_INCREMENT PRIMARY KEY,
    voting_agenda_item_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    
    FOREIGN KEY (voting_agenda_item_id) REFERENCES fund_voting_agenda_items(id) ON DELETE CASCADE,
    INDEX idx_voting_agenda_item (voting_agenda_item_id),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create fund_scoring_criteria_items table
CREATE TABLE fund_scoring_criteria_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    scoring_criteria_group_id INT NOT NULL,
    name VARCHAR(255),
    max_score DOUBLE,
    
    FOREIGN KEY (scoring_criteria_group_id) REFERENCES fund_scoring_criteria_groups(id) ON DELETE CASCADE,
    INDEX idx_scoring_criteria_group (scoring_criteria_group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create fund_voting_agenda_groups table
CREATE TABLE fund_voting_agenda_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (project_id) REFERENCES fund_projects(id) ON DELETE CASCADE,
    INDEX idx_project (project_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create fund_voting_agenda_items table
CREATE TABLE fund_voting_agenda_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voting_agenda_group_id BIGINT NOT NULL,
    title VARCHAR(255),
    description TEXT,
    status VARCHAR(50),
    meeting_start_at TIMESTAMP NULL,
    meeting_end_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (voting_agenda_group_id) REFERENCES fund_voting_agenda_groups(id) ON DELETE CASCADE,
    INDEX idx_voting_agenda_group (voting_agenda_group_id),
    INDEX idx_status (status),
    INDEX idx_meeting_start_at (meeting_start_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create junction table for many-to-many relationship between voting agenda items and users
CREATE TABLE fund_voting_agenda_item_map_users (
    voting_agenda_item_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    PRIMARY KEY (voting_agenda_item_id, user_id),
    
    FOREIGN KEY (voting_agenda_item_id) REFERENCES fund_voting_agenda_items(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES bdi_users(ID) ON DELETE CASCADE,
    
    INDEX idx_voting_agenda_item_id (voting_agenda_item_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add comments to tables for better documentation
ALTER TABLE fund_scoring_criteria_groups 
COMMENT = 'ตารางกลุ่มเกณฑ์การให้คะแนน (Scoring Criteria Groups)';

ALTER TABLE fund_scoring_criteria_items 
COMMENT = 'ตารางรายการเกณฑ์การให้คะแนน (Scoring Criteria Items)';

ALTER TABLE fund_voting_agenda_groups 
COMMENT = 'ตารางกลุ่มวาระการประชุม (Voting Agenda Groups)';

ALTER TABLE fund_voting_agenda_items 
COMMENT = 'ตารางรายการวาระการประชุม (Voting Agenda Items)';

ALTER TABLE fund_voting_agenda_item_map_users 
COMMENT = 'ตารางความสัมพันธ์ระหว่างรายการวาระการประชุมกับผู้ใช้ (Many-to-Many)';

