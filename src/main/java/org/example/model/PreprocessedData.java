package org.example.model;

import java.util.List;

/**
 * Ön işleme sonrası veri: z-skor ile standartlaştırılmış matris ve
 * geri dönüşüm için kullanılan ortalama / standart sapma değerleri.
 */
public record PreprocessedData(double[][] standardized,
                               double[] means,
                               double[] stdDevs,
                               List<String> labels,
                               List<String> featureNames) {

    public int rows() {
        return standardized.length;
    }

    public int columns() {
        return standardized.length == 0 ? 0 : standardized[0].length;
    }

    @Override
    public String toString() {
        return "PreprocessedData[" + rows() + "x" + columns() + ", standartlaştırılmış]";
    }
}
