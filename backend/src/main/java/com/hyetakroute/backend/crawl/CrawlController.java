package com.hyetakroute.backend.crawl;

import com.hyetakroute.backend.global.response.ApiResponse;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crawls")
public class CrawlController {

    private final JobLauncher jobLauncher;
    private final Job gtdcRawCrawlJob;
    private final Job benefitNormalizeJob;
    private final Job benefitPipelineJob;

    public CrawlController(
            JobLauncher jobLauncher,
            @Qualifier("gtdcRawCrawlJob") Job gtdcRawCrawlJob,
            @Qualifier("benefitNormalizeJob") Job benefitNormalizeJob,
            @Qualifier("benefitPipelineJob") Job benefitPipelineJob
    ) {
        this.jobLauncher = jobLauncher;
        this.gtdcRawCrawlJob = gtdcRawCrawlJob;
        this.benefitNormalizeJob = benefitNormalizeJob;
        this.benefitPipelineJob = benefitPipelineJob;
    }

    @PostMapping("/gtdc-events")
    public ApiResponse<BatchJobRunResponse> crawlGtdcEvents(
            @RequestParam(defaultValue = "1") int pages,
            @RequestParam(defaultValue = "20") int limit
    ) throws Exception {
        int safePages = Math.max(1, Math.min(pages, 20));
        int safeLimit = Math.max(1, Math.min(limit, 200));
        JobExecution execution = jobLauncher.run(gtdcRawCrawlJob, new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .addLong("pages", (long) safePages)
                .addLong("limit", (long) safeLimit)
                .toJobParameters());
        return ApiResponse.ok(toResponse(execution));
    }

    @PostMapping("/normalize-benefits")
    public ApiResponse<BatchJobRunResponse> normalizeBenefits(
            @RequestParam(defaultValue = "10") int limit
    ) throws Exception {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        JobExecution execution = jobLauncher.run(benefitNormalizeJob, new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .addLong("normalizeLimit", (long) safeLimit)
                .toJobParameters());
        return ApiResponse.ok(toResponse(execution));
    }

    @PostMapping("/benefit-pipeline")
    public ApiResponse<BatchJobRunResponse> runBenefitPipeline(
            @RequestParam(defaultValue = "1") int pages,
            @RequestParam(defaultValue = "20") int crawlLimit,
            @RequestParam(defaultValue = "10") int normalizeLimit
    ) throws Exception {
        int safePages = Math.max(1, Math.min(pages, 20));
        int safeCrawlLimit = Math.max(1, Math.min(crawlLimit, 200));
        int safeNormalizeLimit = Math.max(1, Math.min(normalizeLimit, 100));
        JobExecution execution = jobLauncher.run(benefitPipelineJob, new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .addLong("pages", (long) safePages)
                .addLong("limit", (long) safeCrawlLimit)
                .addLong("normalizeLimit", (long) safeNormalizeLimit)
                .toJobParameters());
        return ApiResponse.ok(toResponse(execution));
    }

    private BatchJobRunResponse toResponse(JobExecution execution) {
        return new BatchJobRunResponse(
                execution.getId(),
                execution.getJobInstance().getJobName(),
                execution.getStatus().name(),
                execution.getExitStatus().getExitCode()
        );
    }
}
