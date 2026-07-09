package com.cmc.ekyc.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsResponse {
    private long totalCustomers;
    private long totalVerifications;
    private long successfulMatches;
    private long failedMatches;
}