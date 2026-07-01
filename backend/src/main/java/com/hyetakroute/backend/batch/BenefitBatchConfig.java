package com.hyetakroute.backend.batch;

import com.hyetakroute.backend.ai.BenefitNormalizationResult;
import com.hyetakroute.backend.ai.BenefitNormalizationService;
import com.hyetakroute.backend.crawl.BenefitCrawlService;
import com.hyetakroute.backend.crawl.CrawlRunResponse;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BenefitBatchConfig {

    @Bean
    Job gtdcRawCrawlJob(JobRepository jobRepository, Step gtdcRawCrawlStep) {
        return new JobBuilder("gtdcRawCrawlJob", jobRepository)
                .start(gtdcRawCrawlStep)
                .build();
    }

    @Bean
    Step gtdcRawCrawlStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            BenefitCrawlService benefitCrawlService
    ) {
        return new StepBuilder("gtdcRawCrawlStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    int pages = intParameter(chunkContext, "pages", 1);
                    int limit = intParameter(chunkContext, "limit", 20);
                    CrawlRunResponse response = benefitCrawlService.crawlGtdcEvents(pages, limit);
                    contribution.incrementWriteCount(response.collectedCount());
                    incrementWriteSkipCount(contribution, response.failedCount());
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    Job benefitNormalizeJob(JobRepository jobRepository, Step benefitNormalizeStep) {
        return new JobBuilder("benefitNormalizeJob", jobRepository)
                .start(benefitNormalizeStep)
                .build();
    }

    @Bean
    Step benefitNormalizeStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            BenefitNormalizationService normalizationService
    ) {
        return new StepBuilder("benefitNormalizeStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    int limit = intParameter(chunkContext, "normalizeLimit", 10);
                    BenefitNormalizationResult result = normalizationService.normalizePending(limit);
                    contribution.incrementReadCount();
                    contribution.incrementWriteCount(result.normalizedCount());
                    contribution.incrementFilterCount(result.skippedCount());
                    incrementWriteSkipCount(contribution, result.failedCount());
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    Job benefitPipelineJob(JobRepository jobRepository, Step gtdcRawCrawlStep, Step benefitNormalizeStep) {
        return new JobBuilder("benefitPipelineJob", jobRepository)
                .start(gtdcRawCrawlStep)
                .next(benefitNormalizeStep)
                .build();
    }

    private int intParameter(org.springframework.batch.core.scope.context.ChunkContext chunkContext, String key, int defaultValue) {
        Object value = chunkContext.getStepContext().getJobParameters().get(key);
        if (value == null) {
            return defaultValue;
        }
        return Integer.parseInt(value.toString());
    }

    private void incrementWriteSkipCount(org.springframework.batch.core.StepContribution contribution, int count) {
        for (int i = 0; i < count; i++) {
            contribution.incrementWriteSkipCount();
        }
    }
}
