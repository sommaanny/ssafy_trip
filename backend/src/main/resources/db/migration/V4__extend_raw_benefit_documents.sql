ALTER TABLE raw_benefit_documents ADD COLUMN raw_html TEXT;
ALTER TABLE raw_benefit_documents ADD COLUMN image_urls_json TEXT;
ALTER TABLE raw_benefit_documents ADD COLUMN detail_collected BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE raw_benefit_documents ADD COLUMN image_ocr_required BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE raw_benefit_documents ADD COLUMN published_at DATE;
