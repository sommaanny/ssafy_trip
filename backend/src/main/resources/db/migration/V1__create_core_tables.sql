CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE places (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    region VARCHAR(100) NOT NULL,
    address VARCHAR(500) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    description TEXT,
    theme VARCHAR(100) NOT NULL,
    base_cost INT NOT NULL DEFAULT 0,
    source_url VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE benefits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    benefit_type VARCHAR(50) NOT NULL,
    region VARCHAR(100) NOT NULL,
    target_category VARCHAR(50) NOT NULL,
    discount_type VARCHAR(50) NOT NULL,
    discount_value INT NOT NULL DEFAULT 0,
    start_date DATE,
    end_date DATE,
    condition_text TEXT,
    apply_method VARCHAR(255),
    official_url VARCHAR(1000),
    calculation_type VARCHAR(50) NOT NULL,
    normalized_status VARCHAR(50) NOT NULL DEFAULT 'NORMALIZED',
    validation_status VARCHAR(50) NOT NULL DEFAULT 'VALID',
    source_name VARCHAR(255),
    source_url VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE place_benefits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    place_id BIGINT NOT NULL,
    benefit_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_place_benefits_place FOREIGN KEY (place_id) REFERENCES places(id),
    CONSTRAINT fk_place_benefits_benefit FOREIGN KEY (benefit_id) REFERENCES benefits(id)
);

CREATE TABLE trip_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    region VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    headcount INT NOT NULL,
    budget_per_person INT NOT NULL,
    budget_min INT,
    budget_max INT,
    selected_benefit_type VARCHAR(100),
    selected_theme VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trip_plans_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE trip_days (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_plan_id BIGINT NOT NULL,
    day_number INT NOT NULL,
    trip_date DATE NOT NULL,
    CONSTRAINT fk_trip_days_trip_plan FOREIGN KEY (trip_plan_id) REFERENCES trip_plans(id)
);

CREATE TABLE plan_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_day_id BIGINT NOT NULL,
    place_id BIGINT,
    item_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    visit_time TIME,
    base_cost INT NOT NULL DEFAULT 0,
    discount_amount INT NOT NULL DEFAULT 0,
    final_cost INT NOT NULL DEFAULT 0,
    memo TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_plan_items_trip_day FOREIGN KEY (trip_day_id) REFERENCES trip_days(id),
    CONSTRAINT fk_plan_items_place FOREIGN KEY (place_id) REFERENCES places(id)
);

CREATE TABLE plan_item_benefits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_item_id BIGINT NOT NULL,
    benefit_id BIGINT NOT NULL,
    calculation_type VARCHAR(50) NOT NULL,
    applied_discount_amount INT NOT NULL DEFAULT 0,
    note TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_plan_item_benefits_item FOREIGN KEY (plan_item_id) REFERENCES plan_items(id),
    CONSTRAINT fk_plan_item_benefits_benefit FOREIGN KEY (benefit_id) REFERENCES benefits(id)
);

CREATE TABLE trip_cost_summaries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_plan_id BIGINT NOT NULL UNIQUE,
    total_cost INT NOT NULL DEFAULT 0,
    auto_discount_total INT NOT NULL DEFAULT 0,
    final_estimated_cost INT NOT NULL DEFAULT 0,
    estimated_cost_per_person INT NOT NULL DEFAULT 0,
    budget_gap_per_person INT NOT NULL DEFAULT 0,
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trip_cost_summaries_trip_plan FOREIGN KEY (trip_plan_id) REFERENCES trip_plans(id)
);

CREATE TABLE crawl_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(255) NOT NULL,
    source_type VARCHAR(50) NOT NULL,
    base_url VARCHAR(1000) NOT NULL,
    crawl_method VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE benefit_crawl_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    crawl_source_id BIGINT NOT NULL,
    job_name VARCHAR(255) NOT NULL,
    trigger_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    collected_count INT NOT NULL DEFAULT 0,
    failed_count INT NOT NULL DEFAULT 0,
    error_message TEXT,
    started_at DATETIME,
    finished_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_benefit_crawl_runs_source FOREIGN KEY (crawl_source_id) REFERENCES crawl_sources(id)
);

CREATE TABLE raw_benefit_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    crawl_run_id BIGINT,
    crawl_source_id BIGINT NOT NULL,
    source_url VARCHAR(1000) NOT NULL,
    title VARCHAR(255) NOT NULL,
    raw_text TEXT NOT NULL,
    content_hash VARCHAR(128) NOT NULL UNIQUE,
    normalized_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    validation_status VARCHAR(50) NOT NULL DEFAULT 'NEEDS_REVIEW',
    error_message TEXT,
    collected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_raw_documents_run FOREIGN KEY (crawl_run_id) REFERENCES benefit_crawl_runs(id),
    CONSTRAINT fk_raw_documents_source FOREIGN KEY (crawl_source_id) REFERENCES crawl_sources(id)
);

CREATE TABLE llm_normalization_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    raw_document_id BIGINT NOT NULL,
    provider VARCHAR(100) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    prompt_version VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL,
    confidence_score DECIMAL(5, 2),
    request_tokens INT NOT NULL DEFAULT 0,
    response_tokens INT NOT NULL DEFAULT 0,
    error_message TEXT,
    started_at DATETIME,
    finished_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_llm_runs_raw_document FOREIGN KEY (raw_document_id) REFERENCES raw_benefit_documents(id)
);
