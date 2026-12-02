package org.example.service;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.example.annotation.Timed;
import org.example.model.EigenPair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * PCA'nın kullandığı matris işlemleri. Her işlem ayrı bir bean metodu olduğu için
 * AOP ile ayrı ayrı ölçülür ve performans raporunda alt adım olarak görünür.
 */
@Service
public class LinearAlgebraService {

    /**
     * Kovaryans matrisi: C = (1 / (n - 1)) * Xc^T * Xc, burada Xc ortalaması çıkarılmış veridir.
     * Standartlaştırılmış veri için bu matris korelasyon matrisine eşittir.
     */
    @Timed
    public double[][] covariance(double[][] x) {
        int n = x.length;
        int d = x[0].length;
        double[] means = new double[d];
        for (double[] row : x) {
            for (int j = 0; j < d; j++) {
                means[j] += row[j] / n;
            }
        }
        double[][] cov = new double[d][d];
        for (double[] row : x) {
            for (int a = 0; a < d; a++) {
                double da = row[a] - means[a];
                for (int b = a; b < d; b++) {
                    cov[a][b] += da * (row[b] - means[b]);
                }
            }
        }
        for (int a = 0; a < d; a++) {
            for (int b = a; b < d; b++) {
                cov[a][b] /= (n - 1);
                cov[b][a] = cov[a][b];
            }
        }
        return cov;
    }

    /**
     * Simetrik matrisin özdeğer/özvektör ayrışımı (Apache Commons Math).
     * Sonuç özdeğere göre büyükten küçüğe sıralanır. Özvektörlerin işareti keyfi
     * olduğundan, tekrarlanabilir sonuç için en büyük mutlak bileşeni pozitif yapılır.
     */
    @Timed
    public List<EigenPair> eigenDecomposition(double[][] symmetricMatrix) {
        EigenDecomposition decomposition = new EigenDecomposition(new Array2DRowRealMatrix(symmetricMatrix));
        double[] values = decomposition.getRealEigenvalues();

        List<EigenPair> pairs = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            double[] vector = decomposition.getEigenvector(i).toArray();
            pairs.add(new EigenPair(values[i], normalizeSign(vector)));
        }
        pairs.sort(Comparator.comparingDouble(EigenPair::eigenvalue).reversed());
        return pairs;
    }

    /** İzdüşüm: Z = X * W^T, W satırları seçilen bileşenlerdir (k x d). */
    @Timed
    public double[][] project(double[][] x, double[][] components) {
        double[][] z = new double[x.length][components.length];
        for (int i = 0; i < x.length; i++) {
            for (int k = 0; k < components.length; k++) {
                double sum = 0;
                for (int j = 0; j < x[i].length; j++) {
                    sum += x[i][j] * components[k][j];
                }
                z[i][k] = sum;
            }
        }
        return z;
    }

    /** Geri oluşturma: X' = Z * W (k bileşenden orijinal d boyutlu uzaya). */
    @Timed
    public double[][] reconstruct(double[][] projected, double[][] components) {
        int d = components[0].length;
        double[][] x = new double[projected.length][d];
        for (int i = 0; i < projected.length; i++) {
            for (int k = 0; k < components.length; k++) {
                for (int j = 0; j < d; j++) {
                    x[i][j] += projected[i][k] * components[k][j];
                }
            }
        }
        return x;
    }

    private static double[] normalizeSign(double[] v) {
        int maxIdx = 0;
        for (int i = 1; i < v.length; i++) {
            if (Math.abs(v[i]) > Math.abs(v[maxIdx])) {
                maxIdx = i;
            }
        }
        if (v[maxIdx] < 0) {
            for (int i = 0; i < v.length; i++) {
                v[i] = -v[i];
            }
        }
        return v;
    }
}
