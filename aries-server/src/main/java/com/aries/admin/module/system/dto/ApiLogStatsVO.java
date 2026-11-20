package com.aries.admin.module.system.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 接口日志统计
 */
@Data
public class ApiLogStatsVO {

    private Long total = 0L;

    private Long successCount = 0L;

    private Long errorCount = 0L;

    private Double avgCostTime = 0D;

    private List<NameValue> methodStats = new ArrayList<>();

    private List<NameValue> statusStats = new ArrayList<>();

    private List<TrendPoint> trend = new ArrayList<>();

    private List<NameValue> topUrls = new ArrayList<>();

    @Data
    public static class NameValue {
        private String name;
        private Long value;

        public NameValue() {
        }

        public NameValue(String name, Long value) {
            this.name = name;
            this.value = value;
        }
    }

    @Data
    public static class TrendPoint {
        private String time;
        private Long total;
        private Long error;
        private Double avgCost;

        public TrendPoint() {
        }

        public TrendPoint(String time, Long total, Long error, Double avgCost) {
            this.time = time;
            this.total = total;
            this.error = error;
            this.avgCost = avgCost;
        }
    }
}
