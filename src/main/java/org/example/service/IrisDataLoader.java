package org.example.service;

import org.example.annotation.LogStep;
import org.example.annotation.Timed;
import org.example.annotation.ValidateData;
import org.example.exception.DataLoadException;
import org.example.model.IrisDataset;
import org.example.model.IrisSample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Iris veri setini CSV dosyasından okur.
 * <p>
 * Kaynak önce dosya sisteminde, bulunamazsa classpath içinde aranır.
 * Eksik değerler ("", "?", "NA") {@link Double#NaN} olarak okunur ve
 * ön işleme adımında doldurulur; bozuk satırlar loglanarak atlanır.
 */
@Service
public class IrisDataLoader {

    public static final String DEFAULT_RESOURCE = "data/iris.csv";

    private static final Logger log = LoggerFactory.getLogger(IrisDataLoader.class);
    private static final Set<String> MISSING_TOKENS = Set.of("", "?", "NA", "NaN", "null");
    private static final int EXPECTED_COLUMNS = 5;

    @LogStep("Veri seti yükleniyor")
    @Timed
    @ValidateData(ValidateData.Mode.RESULT)
    public IrisDataset load(String source) {
        if (source == null || source.isBlank()) {
            throw new DataLoadException("Veri kaynağı belirtilmedi");
        }
        List<String> lines = readLines(source);
        return parse(lines, source);
    }

    private List<String> readLines(String source) {
        try {
            Path path = Path.of(source);
            if (Files.isRegularFile(path)) {
                log.debug("Veri dosya sisteminden okunuyor: {}", path.toAbsolutePath());
                return Files.readAllLines(path, StandardCharsets.UTF_8);
            }
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(source)) {
                if (in == null) {
                    throw new DataLoadException("Veri kaynağı bulunamadı: " + source);
                }
                log.debug("Veri classpath'ten okunuyor: {}", source);
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            }
        } catch (IOException e) {
            throw new DataLoadException("Veri kaynağı okunamadı: " + source, e);
        }
    }

    private IrisDataset parse(List<String> lines, String source) {
        List<IrisSample> samples = new ArrayList<>();
        int skipped = 0;

        for (int lineNo = 1; lineNo <= lines.size(); lineNo++) {
            String line = lines.get(lineNo - 1).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (lineNo == 1 && isHeader(line)) {
                log.debug("Başlık satırı atlandı: {}", line);
                continue;
            }

            String[] tokens = line.split(",", -1);
            if (tokens.length != EXPECTED_COLUMNS) {
                log.warn("Satır {} atlandı: {} sütun bekleniyordu, {} bulundu -> '{}'",
                        lineNo, EXPECTED_COLUMNS, tokens.length, line);
                skipped++;
                continue;
            }
            try {
                samples.add(new IrisSample(
                        parseValue(tokens[0]),
                        parseValue(tokens[1]),
                        parseValue(tokens[2]),
                        parseValue(tokens[3]),
                        normalizeSpecies(tokens[4])));
            } catch (NumberFormatException e) {
                log.warn("Satır {} atlandı: sayısal olmayan değer -> '{}'", lineNo, line);
                skipped++;
            }
        }
        log.info("{} satır okundu, {} satır atlandı (kaynak: {})", samples.size(), skipped, source);
        return new IrisDataset(samples, source, skipped);
    }

    private static boolean isHeader(String line) {
        String first = line.split(",", -1)[0].trim();
        return !first.isEmpty() && !Character.isDigit(first.charAt(0)) && !first.startsWith("-");
    }

    private static double parseValue(String token) {
        String t = token.trim();
        return MISSING_TOKENS.contains(t) ? Double.NaN : Double.parseDouble(t);
    }

    /** "Iris-setosa" -> "setosa" */
    private static String normalizeSpecies(String raw) {
        String s = raw.trim();
        return s.regionMatches(true, 0, "Iris-", 0, 5) ? s.substring(5) : s;
    }
}
