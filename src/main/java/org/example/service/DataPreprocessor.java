package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.exception.DataValidationException;
import org.example.model.IrisDataset;
import org.example.model.PreprocessedData;
import org.example.support.Stats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PCA öncesi ön işleme:
 * <ol>
 *     <li>Eksik değerlerin (NaN) sütun ortalaması ile doldurulması</li>
 *     <li>|z| &gt; 3 olan aykırı değerlerin raporlanması</li>
 *     <li>Z-skor standartlaştırma: z = (x - ortalama) / standart sapma</li>
 * </ol>
 * Standartlaştırma, farklı ölçekteki özelliklerin PCA'da eşit ağırlıkta
 * değerlendirilmesini sağlar (aksi halde varyansı büyük olan özellik baskın olur).
 */
@Service
public class DataPreprocessor {

    private static final Logger log = LoggerFactory.getLogger(DataPreprocessor.class);
    private static final double OUTLIER_Z = 3.0;

    @LogStep("Veri ön işleme (eksik değer, aykırı değer, standartlaştırma)")
    @Timed
    @ValidateData
    public PreprocessedData preprocess(IrisDataset dataset) {
        double[][] x = dataset.toMatrix();
        int n = x.length;
        int d = dataset.featureCount();
        List<String> features = IrisDataset.FEATURE_NAMES;

        imputeMissingWithMean(x, features);

        double[] means = new double[d];
        double[] stds = new double[d];
        for (int j = 0; j < d; j++) {
            double[] col = Stats.column(x, j);
            means[j] = Stats.mean(col);
            stds[j] = Stats.sampleStdDev(col);
            if (!(stds[j] > 1e-12)) {
                throw new DataValidationException("Standartlaştırma",
                        List.of("'" + features.get(j) + "' sütununun varyansı sıfır, standartlaştırılamaz"));
            }
            log.debug("{}: ortalama={}, std={}", features.get(j), fmt(means[j]), fmt(stds[j]));
        }

        double[][] z = new double[n][d];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < d; j++) {
                z[i][j] = (x[i][j] - means[j]) / stds[j];
            }
        }
        reportOutliers(z, features);

        return new PreprocessedData(z, means, stds, dataset.labels(), features);
    }

    private static void imputeMissingWithMean(double[][] x, List<String> features) {
        for (int j = 0; j < features.size(); j++) {
            double[] col = Stats.nonMissing(Stats.column(x, j));
            double mean = Stats.mean(col);
            int filled = 0;
            for (double[] row : x) {
                if (Double.isNaN(row[j])) {
                    row[j] = mean;
                    filled++;
                }
            }
            if (filled > 0) {
                log.info("'{}' sütununda {} eksik değer ortalama ({}) ile dolduruldu",
                        features.get(j), filled, fmt(mean));
            }
        }
    }

    private static void reportOutliers(double[][] z, List<String> features) {
        for (int j = 0; j < features.size(); j++) {
            int count = 0;
            for (double[] row : z) {
                if (Math.abs(row[j]) > OUTLIER_Z) {
                    count++;
                }
            }
            if (count > 0) {
                log.info("'{}' özelliğinde |z| > {} olan {} aykırı değer tespit edildi (veriden çıkarılmadı)",
                        features.get(j), OUTLIER_Z, count);
            }
        }
    }

    private static String fmt(double v) {
        return String.format("%.4f", v);
    }
}
