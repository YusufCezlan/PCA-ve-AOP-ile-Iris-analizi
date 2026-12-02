package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.exception.AppException;
import org.example.metrics.MethodMetrics;
import org.example.model.PcaResult;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.CategorySeries;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.internal.chartpart.Chart;
import org.knowm.xchart.style.Styler;
import org.knowm.xchart.style.markers.SeriesMarkers;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.IntStream;

/** PCA sonuçlarını ve performans metriklerini PNG grafik olarak kaydeder (XChart). */
@Service
public class ChartService {

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;

    @LogStep("Sonuçlar görselleştiriliyor")
    @Timed(warnThresholdMs = 3000)
    public List<Path> createPcaCharts(PcaResult result, Path outputDir) {
        List<Path> files = new ArrayList<>();
        files.add(save(scatterChart(result), outputDir, "pca_scatter"));
        files.add(save(explainedVarianceChart(result), outputDir, "pca_explained_variance"));
        files.add(save(loadingsChart(result), outputDir, "pca_loadings"));
        return files;
    }

    @LogStep("Performans grafiği oluşturuluyor")
    @Timed(warnThresholdMs = 3000)
    public Path createPerformanceChart(Collection<MethodMetrics> metrics, Path outputDir) {
        return save(performanceChart(metrics), outputDir, "performance_metrics");
    }

    /** Metod başına ortalama süre çubuk grafiği. */
    public CategoryChart performanceChart(Collection<MethodMetrics> metrics) {
        List<MethodMetrics> sorted = metrics.stream()
                .sorted((a, b) -> Double.compare(b.averageMillis(), a.averageMillis()))
                .toList();

        CategoryChart chart = new CategoryChartBuilder().width(WIDTH + 200).height(HEIGHT)
                .title("AOP ile Ölçülen Ortalama Metod Süreleri")
                .xAxisTitle("Metod").yAxisTitle("Ortalama süre (ms)").build();
        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setXAxisLabelRotation(35);
        chart.getStyler().setYAxisDecimalPattern("#0.#");
        chart.addSeries("Ortalama süre (ms)",
                sorted.stream().map(MethodMetrics::methodName).toList(),
                sorted.stream().map(MethodMetrics::averageMillis).toList());
        return chart;
    }

    /** PC1 - PC2 düzleminde türlere göre renklendirilmiş saçılım grafiği. */
    public XYChart scatterChart(PcaResult r) {
        XYChart chart = new XYChartBuilder().width(WIDTH).height(HEIGHT)
                .title(String.format("Iris PCA - PC1 (%%%.1f) / PC2 (%%%.1f)",
                        r.explainedVarianceRatio()[0] * 100,
                        r.explainedVarianceRatio().length > 1 ? r.explainedVarianceRatio()[1] * 100 : 0))
                .xAxisTitle("PC1").yAxisTitle("PC2").build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setMarkerSize(9);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);

        for (String species : new LinkedHashSet<>(r.labels())) {
            int[] idx = IntStream.range(0, r.labels().size())
                    .filter(i -> r.labels().get(i).equals(species)).toArray();
            double[] xs = new double[idx.length];
            double[] ys = new double[idx.length];
            for (int i = 0; i < idx.length; i++) {
                xs[i] = r.projected()[idx[i]][0];
                ys[i] = r.componentCount() > 1 ? r.projected()[idx[i]][1] : 0;
            }
            chart.addSeries(species, xs, ys).setMarker(SeriesMarkers.CIRCLE);
        }
        return chart;
    }

    /** Scree grafiği: bileşen başına açıklanan varyans (çubuk) ve kümülatif oran (çizgi). */
    public CategoryChart explainedVarianceChart(PcaResult r) {
        List<String> names = IntStream.rangeClosed(1, r.eigenvalues().length).mapToObj(i -> "PC" + i).toList();
        List<Double> ratio = new ArrayList<>();
        List<Double> cumulative = new ArrayList<>();
        for (int i = 0; i < r.eigenvalues().length; i++) {
            ratio.add(r.explainedVarianceRatio()[i] * 100);
            cumulative.add(r.cumulativeVarianceRatio()[i] * 100);
        }

        CategoryChart chart = new CategoryChartBuilder().width(WIDTH).height(HEIGHT)
                .title("Açıklanan Varyans Oranı (Scree Plot)")
                .xAxisTitle("Temel bileşen").yAxisTitle("Varyans (%)").build();
        chart.getStyler().setOverlapped(true);
        chart.getStyler().setYAxisMin(0.0);
        chart.getStyler().setYAxisMax(100.0);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.addSeries("Bileşen başına (%)", names, ratio);
        CategorySeries line = chart.addSeries("Kümülatif (%)", names, cumulative);
        line.setChartCategorySeriesRenderStyle(CategorySeries.CategorySeriesRenderStyle.Line);
        line.setMarker(SeriesMarkers.CIRCLE);
        return chart;
    }

    /** Her özelliğin seçilen bileşenlere katkısı (yüklemeler / loadings). */
    public CategoryChart loadingsChart(PcaResult r) {
        CategoryChart chart = new CategoryChartBuilder().width(WIDTH).height(HEIGHT)
                .title("Bileşen Yüklemeleri (Loadings)")
                .xAxisTitle("Özellik").yAxisTitle("Yükleme").build();
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNW);
        chart.getStyler().setYAxisDecimalPattern("#0.00");
        for (int k = 0; k < r.componentCount(); k++) {
            List<Double> values = new ArrayList<>();
            for (double v : r.components()[k]) {
                values.add(v);
            }
            chart.addSeries("PC" + (k + 1), r.featureNames(), values);
        }
        return chart;
    }

    private static Path save(Chart<?, ?> chart, Path dir, String name) {
        try {
            Files.createDirectories(dir);
            Path file = dir.resolve(name + ".png");
            BitmapEncoder.saveBitmap(chart, file.toString(), BitmapEncoder.BitmapFormat.PNG);
            return file;
        } catch (IOException e) {
            throw new AppException("Grafik kaydedilemedi: " + name, e);
        }
    }
}
