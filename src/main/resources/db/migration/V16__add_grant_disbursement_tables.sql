CREATE TABLE fund_grant_disbursement_requests (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    grant_application_id BIGINT NOT NULL,
    is_draft BOOLEAN NOT NULL DEFAULT TRUE,
    submitted_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_disb_req_grant_application
        FOREIGN KEY (grant_application_id)
        REFERENCES fund_grant_applications(id)
        ON DELETE CASCADE,
    CONSTRAINT uk_disb_req_grant_application UNIQUE (grant_application_id)
);

CREATE TABLE fund_grant_disbursement_installments (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    disbursement_request_id BIGINT NOT NULL,
    expense_category_id BIGINT NOT NULL,
    deliver_date DATE NOT NULL,
    total_support_amount DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_disb_installment_request
        FOREIGN KEY (disbursement_request_id)
        REFERENCES fund_grant_disbursement_requests(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_disb_installment_expense_category
        FOREIGN KEY (expense_category_id)
        REFERENCES fund_project_map_expense_categories(id)
);

CREATE TABLE fund_grant_disbursement_subcategories (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    installment_id BIGINT NOT NULL,
    sub_category_name VARCHAR(500) NULL,
    support_amount DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_disb_subcategory_installment
        FOREIGN KEY (installment_id)
        REFERENCES fund_grant_disbursement_installments(id)
        ON DELETE CASCADE
);

CREATE TABLE fund_grant_disbursement_dynamic_answers (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    disbursement_request_id BIGINT NOT NULL,
    field_id BIGINT NOT NULL,
    answer_text TEXT NULL,
    CONSTRAINT fk_disb_dynamic_request
        FOREIGN KEY (disbursement_request_id)
        REFERENCES fund_grant_disbursement_requests(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_disb_dynamic_field
        FOREIGN KEY (field_id)
        REFERENCES fund_project_dynamic_fields(id),
    CONSTRAINT uk_disb_dynamic_request_field UNIQUE (disbursement_request_id, field_id)
);

CREATE INDEX idx_disb_installment_request ON fund_grant_disbursement_installments(disbursement_request_id);
CREATE INDEX idx_disb_installment_category ON fund_grant_disbursement_installments(expense_category_id);
CREATE INDEX idx_disb_subcategory_installment ON fund_grant_disbursement_subcategories(installment_id);
CREATE INDEX idx_disb_dynamic_request ON fund_grant_disbursement_dynamic_answers(disbursement_request_id);
CREATE INDEX idx_disb_dynamic_field ON fund_grant_disbursement_dynamic_answers(field_id);

