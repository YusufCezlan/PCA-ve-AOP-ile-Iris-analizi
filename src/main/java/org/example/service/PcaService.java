package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.model.EigenPair;
import org.example.model.PcaResult;
import org.example.model.PreprocessedData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Temel Bileşenler Analizi (PCA).
 * <pre>
 * 1. Standartlaştırılmış veri X (n x d)
 * 2. Kovaryans matrisi C = X^T X / (n - 1)          (d x d)
 * 3. Özdeğer ayrışımı C v = λ v, λ'lar büyükten küçüğe
 * 4. Açıklanan varyans oranı = λ_i / Σ λ
 * 5. İlk k özvektör ile izdüşüm Z = X W^T           (n x k)
 * 6. Geri oluşturma hatası MSE = mean((X - Z W)^2)
 * </pre>
 */
@Service
public class PcaService {

    private static final Logger log = LoggerFactory.getLogger(PcaService.class);

    private final LinearAlgebraService linearAlgebra;

    public PcaService(LinearAlgebraService linearAlgebra) {
        this.linearAlgebra = linearAlgebra;
    }

    @LogStep("PCA analizi uygulanıyor")
    @Timed
    @ValidateData
    public PcaResult fit(PreprocessedData data, int nComponents) {
        double[][] x = data.standardized();

        double[][] covariance = linearAlgebra.covariance(x);
        List<EigenPair> pairs = linearAlgebra.eigenDecomposition(covariance);

        int d = pairs.size();
        double[] eigenvalues = new double[d];
        double total = 0;
        for (int i = 0; i < d; i++) {
            eigenvalues[i] = pairs.get(i).eigenvalue();
            total += eigenvalues[i];
        }

        double[] ratio = new double[d];
        double[] cumulative = new double[d];
        for (int i = 0; i < d; i++) {
            ratio[i] = eigenvalues[i] / total;
            cumulative[i] = ratio[i] + (i > 0 ? cumulative[i - 1] : 0);
            log.debug("PC{}: özdeğer={}, oran={}", i + 1,
                    String.format("%.4f", eigenvalues[i]), String.format("%.4f", ratio[i]));
        }

        double[][] components = new double[nComponents][];
        for (int k = 0; k < nComponents; k++) {
            components[k] = pairs.get(k).eigenvector();
        }

        double[][] projected = linearAlgebra.project(x, components);
        double[][] reconstructed = linearAlgebra.reconstruct(projected, components);
        double mse = meanSquaredError(x, reconstructed);

        log.info("{} bileşen toplam varyansın %{} kadarını açıklıyor (geri oluşturma MSE = {})",
                nComponents, String.format("%.2f", cumulative[nComponents - 1] * 100), String.format("%.4f", mse));

        return new PcaResult(covariance, eigenvalues, components, ratio, cumulative,
                projected, mse, data.labels(), data.featureNames());
    }

    private static double meanSquaredError(double[][] a, double[][] b) {
        double sum = 0;
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a[i].length; j++) {
                double diff = a[i][j] - b[i][j];
                sum += diff * diff;
                count++;
            }
        }
        return sum / count;
    }
}
