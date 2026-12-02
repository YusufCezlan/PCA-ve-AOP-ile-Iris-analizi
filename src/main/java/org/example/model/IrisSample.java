package org.example.model;

/**
 * Iris veri setindeki tek bir örneği (satırı) temsil eder.
 * Ölçüler santimetre cinsindendir.
 */
public record IrisSample(double sepalLength,
                         double sepalWidth,
                         double petalLength,
                         double petalWidth,
                         String species) {

    /** Sayısal özellikleri {@link IrisDataset#FEATURE_NAMES} sırasıyla döndürür. */
    public double[] features() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }
}
