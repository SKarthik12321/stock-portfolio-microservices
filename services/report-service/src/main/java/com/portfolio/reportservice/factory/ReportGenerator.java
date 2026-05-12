package com.portfolio.reportservice.factory;

import java.util.List;
import java.util.Map;

public interface ReportGenerator {
    /**
     * Generate a report from the given data.
     *
     * @param summary  portfolio summary map (keys: name, totalCurrentValue, totalGainLoss, etc.)
     * @param holdings list of holding maps
     * @return report as byte array
     */
    byte[] generate(Map<String, Object> summary, List<Map<String, Object>> holdings);

    String getReportType();
}
