package org.example.model;

/** Tek bir özelliğin tanımlayıcı istatistikleri. */
public record FeatureStatistics(String name,
                                double min,
                                double max,
                                double mean,
                                double median,
                                double stdDev) {
}
