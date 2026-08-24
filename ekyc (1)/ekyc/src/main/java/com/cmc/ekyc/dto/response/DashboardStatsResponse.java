package com.cmc.ekyc.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DashboardStatsResponse {
    private long totalCustomers;
    private long totalVerifications;
    private long successfulMatches;
    private long failedMatches;

    // Dữ liệu cho trang Tổng quan
    private double avgOcrScore;
    private double avgFaceMatchScore;
    private List<ChartItem> chartData;

    // ĐÃ THÊM: Dữ liệu mở rộng cho trang Báo cáo
    private double avgProcessingTime;
    private List<ErrorStatItem> errorStats;

    @Data
    @Builder
    public static class ChartItem {
        private String name;
        private long register;
        private long verified;
    }

    @Data
    @Builder
    public static class ErrorStatItem {
        private String reason;
        private int percent;
        private long count;
    }
}