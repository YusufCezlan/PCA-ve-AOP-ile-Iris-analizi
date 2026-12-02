package org.example.support;

import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.PcaResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Veri seti özetini ve PCA sonuçlarını konsola tablo halinde yazar. */
@Component
public class ConsoleReportPrinter {

    private static final String LINE = "=".repeat(78);

    public void printDatasetSummary(DatasetSummary s) {
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(LINE).append('\n');
        sb.append("IRIS VERİ SETİ - KAPSAM VE İSTATİSTİKLER\n").append(LINE).append('\n');
        sb.append(String.format("Örnek (satır) sayısı : %d%n", s.rowCount()));
        sb.append(String.format("Özellik sayısı       : %d (sepal_length, sepal_width, petal_length, petal_width - cm)%n",
                s.featureCount()));
        sb.append(String.format("Hedef değişken       : species (%d sınıf)%n", s.classDistribution().size()));
        s.classDistribution().forEach((k, v) ->
                sb.append(String.format("    %-12s : %d örnek (%%%.1f)%n", k, v, 100.0 * v / s.rowCount())));
        sb.append(String.format("Eksik değer          : %d%n", s.missingValueCount()));
        sb.append(String.format("Tekrarlanan satır    : %d%n", s.duplicateRowCount()));
        sb.append(String.format("Atlanan bozuk satır  : %d%n%n", s.skippedRowCount()));

        sb.append("Genel tanımlayıcı istatistikler:\n");
        appendStatsTable(sb, s.featureStatistics());

        for (Map.Entry<String, List<FeatureStatistics>> e : s.statisticsBySpecies().entrySet()) {
            sb.append("\nTür: ").append(e.getKey()).append('\n');
            appendStatsTable(sb, e.getValue());
        }

        sb.append("\nKorelasyon matrisi (Pearson):\n");
        appendMatrix(sb, s.correlationMatrix(), s.featureStatistics().stream().map(FeatureStatistics::name).toList());
        System.out.println(sb);
    }

    public void printPcaResult(PcaResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(LINE).append('\n');
        sb.append("PCA SONUÇLARI\n").append(LINE).append('\n');
        sb.append("Kovaryans matrisi (standartlaştırılmış veri):\n");
        appendMatrix(sb, r.covarianceMatrix(), r.featureNames());

        sb.append(String.format("%n%-6s %12s %16s %14s%n", "Bileşen", "Özdeğer", "Açıklanan (%)", "Kümülatif (%)"));
        for (int i = 0; i < r.eigenvalues().length; i++) {
            sb.append(String.format(Locale.ROOT, "PC%-5d %12.4f %16.2f %14.2f%n", i + 1, r.eigenvalues()[i],
                    r.explainedVarianceRatio()[i] * 100, r.cumulativeVarianceRatio()[i] * 100));
        }

        sb.append("\nBileşen yüklemeleri (özvektörler):\n");
        sb.append(String.format("%-14s", ""));
        for (int k = 0; k < r.componentCount(); k++) {
            sb.append(String.format("%10s", "PC" + (k + 1)));
        }
        sb.append('\n');
        for (int j = 0; j < r.featureNames().size(); j++) {
            sb.append(String.format("%-14s", r.featureNames().get(j)));
            for (int k = 0; k < r.componentCount(); k++) {
                sb.append(String.format(Locale.ROOT, "%10.4f", r.components()[k][j]));
            }
            sb.append('\n');
        }

        sb.append(String.format(Locale.ROOT, "%nSeçilen bileşen sayısı: %d -> toplam varyansın %%%.2f'si korunuyor%n",
                r.componentCount(), r.cumulativeVarianceRatio()[r.componentCount() - 1] * 100));
        sb.append(String.format(Locale.ROOT, "Geri oluşturma hatası (MSE): %.6f%n", r.reconstructionError()));
        sb.append("\nİlk 5 örneğin izdüşümü:\n");
        for (int i = 0; i < Math.min(5, r.projected().length); i++) {
            sb.append(String.format("  %-12s", r.labels().get(i)));
            for (double v : r.projected()[i]) {
                sb.append(String.format(Locale.ROOT, "%10.4f", v));
            }
            sb.append('\n');
        }
        System.out.println(sb);
    }

    private static void appendStatsTable(StringBuilder sb, List<FeatureStatistics> stats) {
        sb.append(String.format("  %-14s %8s %8s %8s %8s %8s%n", "Özellik", "Min", "Maks", "Ort.", "Medyan", "Std"));
        for (FeatureStatistics f : stats) {
            sb.append(String.format(Locale.ROOT, "  %-14s %8.3f %8.3f %8.3f %8.3f %8.3f%n",
                    f.name(), f.min(), f.max(), f.mean(), f.median(), f.stdDev()));
        }
    }

    private static void appendMatrix(StringBuilder sb, double[][] m, List<String> names) {
        sb.append(String.format("  %-14s", ""));
        names.forEach(n -> sb.append(String.format("%14s", n)));
        sb.append('\n');
        for (int i = 0; i < m.length; i++) {
            sb.append(String.format("  %-14s", names.get(i)));
            for (double v : m[i]) {
                sb.append(String.format(Locale.ROOT, "%14.4f", v));
            }
            sb.append('\n');
        }
    }
}
