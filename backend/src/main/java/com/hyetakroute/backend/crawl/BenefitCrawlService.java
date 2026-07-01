package com.hyetakroute.backend.crawl;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BenefitCrawlService {

    private static final String GTDC_SOURCE_NAME = "강릉관광개발공사 행사안내";

    private final BenefitCrawlRunRepository crawlRunRepository;
    private final RawBenefitDocumentRepository rawDocumentRepository;
    private final GtdcEventCrawler gtdcEventCrawler;

    public BenefitCrawlService(
            BenefitCrawlRunRepository crawlRunRepository,
            RawBenefitDocumentRepository rawDocumentRepository,
            GtdcEventCrawler gtdcEventCrawler
    ) {
        this.crawlRunRepository = crawlRunRepository;
        this.rawDocumentRepository = rawDocumentRepository;
        this.gtdcEventCrawler = gtdcEventCrawler;
    }

    public CrawlRunResponse crawlGtdcEvents(int pages, int limit) {
        Long sourceId = crawlRunRepository.findEnabledSourceId(GTDC_SOURCE_NAME)
                .orElseThrow(() -> new IllegalStateException("활성화된 GTDC 크롤링 소스를 찾을 수 없습니다."));
        Long crawlRunId = crawlRunRepository.startRun(sourceId, "gtdcEventDetailCrawlJob", "MANUAL");

        int collectedCount = 0;
        int failedCount = 0;
        try {
            List<CrawlCandidate> candidates = gtdcEventCrawler.crawlList(pages, limit);
            for (CrawlCandidate candidate : candidates) {
                try {
                    RawBenefitDocument document = gtdcEventCrawler.crawlDetail(crawlRunId, sourceId, candidate);
                    if (rawDocumentRepository.saveIfNew(document)) {
                        collectedCount++;
                    }
                } catch (RuntimeException | java.io.IOException e) {
                    failedCount++;
                }
            }
            crawlRunRepository.finishRun(crawlRunId, collectedCount, failedCount);
            return new CrawlRunResponse(crawlRunId, collectedCount, failedCount);
        } catch (RuntimeException | java.io.IOException e) {
            crawlRunRepository.failRun(crawlRunId, collectedCount, failedCount + 1, e.getMessage());
            throw new IllegalStateException("GTDC 상세 크롤링에 실패했습니다.", e);
        }
    }
}
