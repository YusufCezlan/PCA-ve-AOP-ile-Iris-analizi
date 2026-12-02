package org.example.model;

import java.util.List;

/**
 * Yüklenmiş Iris veri setini tutan değiştirilemez (immutable) model.
 */
public final class IrisDataset {

    public static final List<String> FEATURE_NAMES =
            List.of("sepal_length", "sepal_width", "petal_length", "petal_width");

    private final List<IrisSample> samples;
    private final String source;
    private final int skippedRows;

    public IrisDataset(List<IrisSample> samples, String source, int skippedRows) {
        this.samples = List.copyOf(samples);
        this.source = source;
        this.skippedRows = skippedRows;
    }

    public List<IrisSample> samples() {
        return samples;
    }

    public int size() {
        return samples.size();
    }

    public int featureCount() {
        return FEATURE_NAMES.size();
    }

    public String source() {
        return source;
    }

    public int skippedRows() {
        return skippedRows;
    }

    /** Özellikleri n x d boyutunda bir matris olarak döndürür. */
    public double[][] toMatrix() {
        double[][] matrix = new double[samples.size()][];
        for (int i = 0; i < samples.size(); i++) {
            matrix[i] = samples.get(i).features();
        }
        return matrix;
    }

    public List<String> labels() {
        return samples.stream().map(IrisSample::species).toList();
    }

    @Override
    public String toString() {
        return "IrisDataset[" + samples.size() + " örnek, " + featureCount() + " özellik]";
    }
}
