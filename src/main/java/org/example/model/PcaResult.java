package org.example.model;

import java.util.List;

/**
 * PCA analizinin tüm çıktıları.
 *
 * @param covarianceMatrix        standartlaştırılmış verinin kovaryans (= korelasyon) matrisi
 * @param eigenvalues             büyükten küçüğe sıralanmış tüm özdeğerler
 * @param components              seçilen bileşenler; components[k], k. temel bileşenin özvektörü (yüklemeleri)
 * @param explainedVarianceRatio  her bileşenin açıkladığı varyans oranı (tüm bileşenler)
 * @param cumulativeVarianceRatio kümülatif açıklanan varyans oranı
 * @param projected               verinin seçilen bileşenlere izdüşümü (n x k)
 * @param reconstructionError     k bileşenle geri oluşturmadaki ortalama kare hata (MSE)
 */
public record PcaResult(double[][] covarianceMatrix,
                        double[] eigenvalues,
                        double[][] components,
                        double[] explainedVarianceRatio,
                        double[] cumulativeVarianceRatio,
                        double[][] projected,
                        double reconstructionError,
                        List<String> labels,
                        List<String> featureNames) {

    public int componentCount() {
        return components.length;
    }

    @Override
    public String toString() {
        return "PcaResult[" + componentCount() + " bileşen, açıklanan varyans="
                + String.format("%%%.2f", cumulativeVarianceRatio[componentCount() - 1] * 100) + "]";
    }
}
