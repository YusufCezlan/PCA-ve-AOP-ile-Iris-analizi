package org.example.validation;

import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.example.support.Stats;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Doğrulama kuralları. {@code ValidationAspect} metod argümanlarını ve dönüş
 * değerlerini buraya gönderir; her metod ihlal mesajlarının listesini döndürür
 * (boş liste = geçerli).
 */
@Component
public class DataValidator {

    private static final double TOLERANCE = 1e-6;
    private static final int MAX_REPORTED = 5;

    /** Tüm argümanları tek tek ve birlikte (çapraz kurallar) doğrular. */
    public List<String> validateArguments(Object[] args) {
        List<String> violations = new ArrayList<>();
        PreprocessedData preprocessed = null;
        for (Object arg : args) {
            if (arg == null) {
                violations.add("argüman null olamaz");
            } else if (arg instanceof IrisDataset ds) {
                violations.addAll(validateDataset(ds));
            } else if (arg instanceof PreprocessedData pd) {
                violations.addAll(validatePreprocessed(pd, false));
                preprocessed = pd;
            }
        }
        // Çapraz kural: bileşen sayısı 1 ile özellik sayısı arasında olmalı
        if (preprocessed != null) {
            for (Object arg : args) {
                if (arg instanceof Integer k && (k < 1 || k > preprocessed.columns())) {
                    violations.add("bileşen sayısı 1 ile " + preprocessed.columns() + " arasında olmalı, verilen: " + k);
                }
            }
        }
        return violations;
    }

    /** Dönüş değerini (son koşul) doğrular. */
    public List<String> validateResult(Object result) {
        return switch (result) {
            case null -> List.of("dönüş değeri null");
            case IrisDataset ds -> validateDataset(ds);
            case PreprocessedData pd -> validatePreprocessed(pd, true);
            case PcaResult pr -> validatePcaResult(pr);
            default -> List.of();
        };
    }

    public List<String> validateDataset(IrisDataset ds) {
        List<String> v = new ArrayList<>();
        if (ds.size() == 0) {
            v.add("veri seti boş");
            return v;
        }
        Set<String> classes = new HashSet<>();
        int index = 0;
        for (IrisSample s : ds.samples()) {
            index++;
            if (s.species() == null || s.species().isBlank()) {
                addLimited(v, "satır " + index + ": tür (species) etiketi boş");
            } else {
                classes.add(s.species());
            }
            double[] f = s.features();
            for (int j = 0; j < f.length; j++) {
                if (Double.isInfinite(f[j])) {
                    addLimited(v, "satır " + index + ": " + IrisDataset.FEATURE_NAMES.get(j) + " sonsuz değer");
                } else if (f[j] < 0) {
                    addLimited(v, "satır " + index + ": " + IrisDataset.FEATURE_NAMES.get(j)
                            + " negatif olamaz (" + f[j] + ")");
                }
            }
        }
        if (classes.size() < 2) {
            v.add("en az 2 farklı sınıf olmalı, bulunan: " + classes.size());
        }
        if (ds.size() <= ds.featureCount()) {
            v.add("örnek sayısı (" + ds.size() + ") özellik sayısından (" + ds.featureCount() + ") büyük olmalı");
        }
        return v;
    }

    /**
     * @param checkStandardized true ise her sütunun ortalamasının ~0 ve
     *                          standart sapmasının ~1 olduğu da kontrol edilir
     */
    public List<String> validatePreprocessed(PreprocessedData pd, boolean checkStandardized) {
        List<String> v = new ArrayList<>();
        double[][] x = pd.standardized();
        if (x.length == 0) {
            v.add("standartlaştırılmış matris boş");
            return v;
        }
        int d = x[0].length;
        for (int i = 0; i < x.length; i++) {
            if (x[i].length != d) {
                addLimited(v, "satır " + (i + 1) + " sütun sayısı tutarsız");
                continue;
            }
            for (int j = 0; j < d; j++) {
                if (!Double.isFinite(x[i][j])) {
                    addLimited(v, "satır " + (i + 1) + ", sütun " + (j + 1) + ": sonlu olmayan değer (" + x[i][j] + ")");
                }
            }
        }
        if (pd.labels().size() != x.length) {
            v.add("etiket sayısı (" + pd.labels().size() + ") satır sayısıyla (" + x.length + ") uyuşmuyor");
        }
        if (checkStandardized && v.isEmpty()) {
            for (int j = 0; j < d; j++) {
                double[] col = Stats.column(x, j);
                double mean = Stats.mean(col);
                double std = Stats.sampleStdDev(col);
                if (Math.abs(mean) > TOLERANCE || Math.abs(std - 1) > TOLERANCE) {
                    v.add(pd.featureNames().get(j) + " standartlaştırılmamış (ortalama=" + mean + ", std=" + std + ")");
                }
            }
        }
        return v;
    }

    /** PCA'nın matematiksel doğruluğunu kontrol eden son koşullar. */
    public List<String> validatePcaResult(PcaResult r) {
        List<String> v = new ArrayList<>();
        double[] ev = r.eigenvalues();
        for (int i = 0; i < ev.length; i++) {
            if (ev[i] < -TOLERANCE) {
                v.add("PC" + (i + 1) + " özdeğeri negatif: " + ev[i]);
            }
            if (i > 0 && ev[i] > ev[i - 1] + TOLERANCE) {
                v.add("özdeğerler büyükten küçüğe sıralı değil");
            }
        }
        double ratioSum = 0;
        for (double ratio : r.explainedVarianceRatio()) {
            ratioSum += ratio;
        }
        if (Math.abs(ratioSum - 1) > TOLERANCE) {
            v.add("açıklanan varyans oranlarının toplamı 1 değil: " + ratioSum);
        }
        // Bileşenler birim uzunlukta ve birbirine dik (ortonormal) olmalı: W W^T = I
        double[][] w = r.components();
        for (int a = 0; a < w.length; a++) {
            for (int b = a; b < w.length; b++) {
                double dot = 0;
                for (int j = 0; j < w[a].length; j++) {
                    dot += w[a][j] * w[b][j];
                }
                double expected = a == b ? 1 : 0;
                if (Math.abs(dot - expected) > TOLERANCE) {
                    v.add("PC" + (a + 1) + "·PC" + (b + 1) + " = " + dot + " (beklenen " + expected + ")");
                }
            }
        }
        if (r.projected().length != r.labels().size()) {
            v.add("izdüşüm satır sayısı etiket sayısıyla uyuşmuyor");
        }
        return v;
    }

    private static void addLimited(List<String> v, String message) {
        if (v.size() < MAX_REPORTED) {
            v.add(message);
        } else if (v.size() == MAX_REPORTED) {
            v.add("... (diğer ihlaller kısaltıldı)");
        }
    }
}
