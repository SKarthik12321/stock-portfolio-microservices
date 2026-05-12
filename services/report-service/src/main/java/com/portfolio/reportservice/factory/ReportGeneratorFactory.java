package com.portfolio.reportservice.factory;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ReportGeneratorFactory {

    private final Map<String, ReportGenerator> generators;

    public ReportGeneratorFactory(List<ReportGenerator> generatorList) {
        this.generators = generatorList.stream()
                .collect(Collectors.toMap(
                        g -> g.getReportType().toUpperCase(),
                        Function.identity()
                ));
    }

    /**
     * Returns the correct ReportGenerator based on the type parameter.
     *
     * @param type "PDF" or "EXCEL"
     * @return the matching ReportGenerator
     */
    public ReportGenerator getGenerator(String type) {
        ReportGenerator generator = generators.get(type.toUpperCase());
        if (generator == null) {
            throw new IllegalArgumentException("Unsupported report type: " + type + ". Supported: " + generators.keySet());
        }
        return generator;
    }
}
