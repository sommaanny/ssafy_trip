package com.hyetakroute.backend.admin;

import com.hyetakroute.backend.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/batch")
public class AdminBatchController {

    private final AdminBatchRepository batchRepository;

    public AdminBatchController(AdminBatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    @GetMapping("/overview")
    public ApiResponse<AdminBatchOverview> overview(@RequestParam(defaultValue = "20") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return ApiResponse.ok(batchRepository.overview(safeLimit));
    }
}
