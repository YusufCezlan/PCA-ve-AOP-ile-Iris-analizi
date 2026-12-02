package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.example.support.Stats;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Veri setinin hangi verileri kapsadığını çıkarır: sınıf dağılımı,
 * özellik istatistikleri (genel ve tür bazında), korelasyon matrisi,
 * eksik ve tekrarlanan kayıtlar.
 */
@Service
public class DatasetExplorer {

    @LogStep("Veri seti inceleniyor (keşifsel analiz)")
    @Timed
    @ValidateData(ValidateData.Mode.ARGUMENTS)
    public DatasetSummary describe(IrisDataset dataset) {
        double[][] matrix = dataset.toMatrix();

        Map<String, Long> classDistribution = dataset.samples().stream()
                .collect(Collectors.groupingBy(IrisSample::species, LinkedHashMap::new, Collectors.counting()));

        Map<String, List<FeatureStatistics>> bySpecies = new LinkedHashMap<>();
        for (String species : classDistribution.keySet()) {
            double[][] subset = dataset.samples().stream()
                    .filter(s -> s.species().equals(species))
                    .map(IrisSample::features)
                    .toArray(double[][]::new);
            bySpecies.put(species, featureStatistics(subset));
        }

        return new DatasetSummary(
                dataset.size(),
                dataset.featureCount(),
                classDistribution,
                featureStatistics(matrix),
                bySpecies,
                correlationMatrix(matrix),
                countMissing(matrix),
                countDuplicates(dataset),
                dataset.skippedRows());
    }

    private static List<FeatureStatistics> featureStatistics(double[][] matrix) {
        List<FeatureStatistics> result = new ArrayList<>();
        for (int j = 0; j < IrisDataset.FEATURE_NAMES.size(); j++) {
            double[] column = Stats.nonMissing(Stats.column(matrix, j));
            result.add(new FeatureStatistics(
                    IrisDataset.FEATURE_NAMES.get(j),
                    Arrays.stream(column).min().orElse(Double.NaN),
                    Arrays.stream(column).max().orElse(Double.NaN),
                    Stats.mean(column),
                    Stats.median(column),
                    Stats.sampleStdDev(column)));
        }
        return result;
    }

    /** Pearson korelasyon matrisi (eksik değer içeren satırlar dışarıda bırakılır). */
    private static double[][] correlationMatrix(double[][] matrix) {
        double[][] complete = Arrays.stream(matrix)
                .filter(row -> Arrays.stream(row).noneMatch(Double::isNaN))
                .toArray(double[][]::new);
        int d = complete.length == 0 ? 0 : complete[0].length;
        double[][] corr = new double[d][d];
        for (int a = 0; a < d; a++) {
            for (int b = 0; b < d; b++) {
                corr[a][b] = Stats.pearson(Stats.column(complete, a), Stats.column(complete, b));
            }
        }
        return corr;
    }

    private static int countMissing(double[][] matrix) {
        int count = 0;
        for (double[] row : matrix) {
            for (double v : row) {
                if (Double.isNaN(v)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countDuplicates(IrisDataset dataset) {
        Set<IrisSample> seen = new HashSet<>();
        int duplicates = 0;
        for (IrisSample s : dataset.samples()) {
            if (!seen.add(s)) {
                duplicates++;
            }
        }
        return duplicates;
    }
}
