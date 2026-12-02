package org.example.model;

import java.util.List;
import java.util.Map;

/**
 * Veri setinin neleri kapsadığını özetleyen rapor: boyut, sınıflar,
 * özellik istatistikleri, eksik ve tekrarlanan kayıtlar.
 */
public record DatasetSummary(int rowCount,
                             int featureCount,
                             Map<String, Long> classDistribution,
                             List<FeatureStatistics> featureStatistics,
                             Map<String, List<FeatureStatistics>> statisticsBySpecies,
                             double[][] correlationMatrix,
                             int missingValueCount,
                             int duplicateRowCount,
                             int skippedRowCount) {

    @Override
    public String toString() {
        return "DatasetSummary[" + rowCount + " satır, " + classDistribution.size() + " sınıf]";
    }
}
