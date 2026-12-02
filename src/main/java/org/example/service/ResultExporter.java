package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.exception.AppException;
import org.example.model.PcaResult;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** PCA sonuçlarını CSV dosyalarına yazar (rapor ve ileri analiz için). */
@Service
public class ResultExporter {

    @LogStep("PCA sonuçları CSV olarak kaydediliyor")
    @Timed
    public List<Path> export(PcaResult result, Path outputDir) {
        try {
            Files.createDirectories(outputDir);
            return List.of(writeProjection(result, outputDir.resolve("pca_projection.csv")),
                    writeComponents(result, outputDir.resolve("pca_components.csv")));
        } catch (IOException e) {
            throw new AppException("PCA sonuçları yazılamadı: " + outputDir, e);
        }
    }

    private static Path writeProjection(PcaResult r, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder header = new StringBuilder("species");
        for (int k = 1; k <= r.componentCount(); k++) {
            header.append(",PC").append(k);
        }
        lines.add(header.toString());
        for (int i = 0; i < r.projected().length; i++) {
            StringBuilder sb = new StringBuilder(r.labels().get(i));
            for (double v : r.projected()[i]) {
                sb.append(',').append(String.format(Locale.ROOT, "%.6f", v));
            }
            lines.add(sb.toString());
        }
        return Files.write(file, lines, StandardCharsets.UTF_8);
    }

    private static Path writeComponents(PcaResult r, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("component,eigenvalue,explained_ratio,cumulative_ratio," + String.join(",", r.featureNames()));
        for (int k = 0; k < r.eigenvalues().length; k++) {
            StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "PC%d,%.6f,%.6f,%.6f",
                    k + 1, r.eigenvalues()[k], r.explainedVarianceRatio()[k], r.cumulativeVarianceRatio()[k]));
            if (k < r.componentCount()) {
                for (double v : r.components()[k]) {
                    sb.append(',').append(String.format(Locale.ROOT, "%.6f", v));
                }
            }
            lines.add(sb.toString());
        }
        return Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
