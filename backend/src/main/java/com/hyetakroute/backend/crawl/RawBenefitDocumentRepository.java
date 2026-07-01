package com.hyetakroute.backend.crawl;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class RawBenefitDocumentRepository {

    private final JdbcClient jdbcClient;

    RawBenefitDocumentRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    boolean saveIfNew(RawBenefitDocument document) {
        try {
            jdbcClient.sql("""
                            INSERT INTO raw_benefit_documents
                            (crawl_run_id, crawl_source_id, source_url, title, raw_text, raw_html,
                             image_urls_json, detail_collected, image_ocr_required, published_at, content_hash)
                            VALUES
                            (:crawlRunId, :crawlSourceId, :sourceUrl, :title, :rawText, :rawHtml,
                             :imageUrlsJson, TRUE, :imageOcrRequired, :publishedAt, :contentHash)
                            """)
                    .param("crawlRunId", document.crawlRunId())
                    .param("crawlSourceId", document.crawlSourceId())
                    .param("sourceUrl", document.sourceUrl())
                    .param("title", document.title())
                    .param("rawText", document.rawText())
                    .param("rawHtml", document.rawHtml())
                    .param("imageUrlsJson", document.imageUrlsJson())
                    .param("imageOcrRequired", document.imageOcrRequired())
                    .param("publishedAt", document.publishedAt())
                    .param("contentHash", document.contentHash())
                    .update();
            return true;
        } catch (DuplicateKeyException ignored) {
            return false;
        }
    }
}
