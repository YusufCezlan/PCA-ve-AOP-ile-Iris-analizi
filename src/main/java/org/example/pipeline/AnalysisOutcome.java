package org.example.pipeline;

import org.example.model.DatasetSummary;
import org.example.model.PcaResult;

import java.nio.file.Path;
import java.util.List;

/** İş akışının sonucu: veri seti özeti, PCA sonucu ve oluşturulan dosyalar. */
public record AnalysisOutcome(DatasetSummary summary, PcaResult pcaResult, List<Path> files) {

    @Override
    public String toString() {
        return "AnalysisOutcome[" + pcaResult + ", " + files.size() + " dosya]";
    }
}
