-- Migration: Add status column to voting agenda item users join table
-- Version: V13
-- Description: เพิ่มคอลัมน์ status ในตาราง fund_voting_agenda_item_map_users เพื่อติดตามสถานะของผู้เข้าร่วมประชุม

-- Add status column to fund_voting_agenda_item_map_users table
ALTER TABLE fund_voting_agenda_item_map_users 
ADD COLUMN status VARCHAR(50) NOT NULL DEFAULT 'INVITED';

-- Add index for status column for better query performance
CREATE INDEX idx_voting_agenda_item_user_status ON fund_voting_agenda_item_map_users(status);

-- Update comment for table
ALTER TABLE fund_voting_agenda_item_map_users 
COMMENT = 'ตารางความสัมพันธ์ระหว่างรายการวาระการประชุมกับผู้ใช้ พร้อมสถานะการเข้าร่วม (Many-to-Many with status)';

