package org.example.ui;

import com.formdev.flatlaf.FlatLightLaf;
import org.example.metrics.MethodMetrics;
import org.example.metrics.PerformanceMonitor;
import org.example.model.DatasetSummary;
import org.example.model.FeatureStatistics;
import org.example.model.PcaResult;
import org.example.pipeline.AnalysisOutcome;
import org.example.service.ChartService;
import org.knowm.xchart.XChartPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Analizin tüm çıktılarını tek pencerede toplayan masaüstü arayüzü:
 * veri seti özeti, PCA sonuçları, grafikler, AOP performans metrikleri ve log dosyaları.
 * <p>
 * Arayüz yalnızca hazır sonuçları gösterir; hesaplama ve AOP izleme işini yapmaz.
 */
public class ResultsWindow extends JFrame {

    private static final Color CARD_BORDER = new Color(0xD9DDE3);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color ERROR_COLOR = new Color(0xC62828);
    private static final Color WARN_COLOR = new Color(0xB26A00);
    private static final Color DEBUG_COLOR = new Color(0x8A8F98);
    private static final Pattern LOG_LINE_START = Pattern.compile("^\\d{4}-\\d{2}-\\d{2} .*");
    private static final List<String> LOG_FILES = List.of("application.log", "errors.log", "performance.log");

    private final Path outputDir;
    private final Path logDir;

    public ResultsWindow(AnalysisOutcome outcome, PerformanceMonitor monitor, ChartService charts,
                         Path outputDir, Path logDir) {
        super("Iris PCA + AOP - Sonuçlar");
        this.outputDir = outputDir;
        this.logDir = logDir;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Veri Seti", datasetTab(outcome.summary()));
        tabs.addTab("PCA Sonuçları", pcaTab(outcome.pcaResult()));
        tabs.addTab("Grafikler", chartsTab(outcome.pcaResult(), charts));
        tabs.addTab("AOP Performans", performanceTab(monitor, charts));
        tabs.addTab("Loglar", logsTab());

        JPanel root = new JPanel(new BorderLayout());
        root.add(tabs, BorderLayout.CENTER);
        root.add(statusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 840);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
    }

    /** Temayı ayarlar, pencereyi oluşturur ve gösterir. Swing (EDT) thread'inde çağrılmalıdır. */
    public static ResultsWindow open(AnalysisOutcome outcome, PerformanceMonitor monitor, ChartService charts,
                                     Path outputDir, Path logDir) {
        FlatLightLaf.setup();
        UIManager.put("TabbedPane.showTabSeparators", true);
        ResultsWindow window = new ResultsWindow(outcome, monitor, charts, outputDir, logDir);
        window.setVisible(true);
        return window;
    }

    // ------------------------------------------------------------------ Veri Seti

    private JComponent datasetTab(DatasetSummary s) {
        JPanel cards = cardRow(
                card("Örnek sayısı", String.valueOf(s.rowCount())),
                card("Özellik sayısı", String.valueOf(s.featureCount())),
                card("Sınıf sayısı", String.valueOf(s.classDistribution().size())),
                card("Eksik değer", String.valueOf(s.missingValueCount())),
                card("Tekrarlanan satır", String.valueOf(s.duplicateRowCount())),
                card("Atlanan bozuk satır", String.valueOf(s.skippedRowCount())));

        List<Object[]> classRows = new ArrayList<>();
        s.classDistribution().forEach((k, v) ->
                classRows.add(new Object[]{k, v.intValue(), 100.0 * v / s.rowCount()}));
        JTable classTable = table(new String[]{"Tür", "Örnek", "Oran (%)"}, classRows, 1);

        // Genel ve tür bazında istatistikler arasında geçiş
        JComboBox<String> scope = new JComboBox<>();
        scope.addItem("Tüm veri");
        s.statisticsBySpecies().keySet().forEach(scope::addItem);
        JTable statsTable = table(statsColumns(), statsRows(s.featureStatistics()), 3);
        scope.addActionListener(e -> {
            List<FeatureStatistics> stats = scope.getSelectedIndex() == 0
                    ? s.featureStatistics()
                    : s.statisticsBySpecies().get((String) scope.getSelectedItem());
            statsTable.setModel(model(statsColumns(), statsRows(stats)));
        });
        JPanel statsHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statsHeader.add(new JLabel("Kapsam:"));
        statsHeader.add(scope);

        List<String> names = s.featureStatistics().stream().map(FeatureStatistics::name).toList();
        JTable corrTable = matrixTable(s.correlationMatrix(), names);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.add(section("Sınıf dağılımı", scroll(classTable, 120)), BorderLayout.NORTH);
        left.add(section("Tanımlayıcı istatistikler (cm)", withHeader(statsHeader, scroll(statsTable, 160))),
                BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.add(section("Korelasyon matrisi (Pearson)", scroll(corrTable, 150)), BorderLayout.NORTH);
        right.add(note("<html>Kırmızı: güçlü pozitif ilişki, mavi: negatif ilişki.<br>"
                + "petal_length ile petal_width arasındaki 0.96'lık korelasyon, verinin daha az boyutla "
                + "ifade edilebileceğini gösterir. PCA bu bilgiyi kullanır.</html>"), BorderLayout.CENTER);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.add(left);
        body.add(right);
        return page(cards, body);
    }

    private static String[] statsColumns() {
        return new String[]{"Özellik", "Min", "Maks", "Ortalama", "Medyan", "Std. sapma"};
    }

    private static List<Object[]> statsRows(List<FeatureStatistics> stats) {
        return stats.stream()
                .map(f -> new Object[]{f.name(), f.min(), f.max(), f.mean(), f.median(), f.stdDev()})
                .toList();
    }

    // ------------------------------------------------------------------ PCA

    private JComponent pcaTab(PcaResult r) {
        int k = r.componentCount();
        JPanel cards = cardRow(
                card("Seçilen bileşen", String.valueOf(k)),
                card("Korunan varyans", String.format(Locale.ROOT, "%%%.2f", r.cumulativeVarianceRatio()[k - 1] * 100)),
                card("PC1 açıklanan", String.format(Locale.ROOT, "%%%.2f", r.explainedVarianceRatio()[0] * 100)),
                card("Geri oluşturma MSE", String.format(Locale.ROOT, "%.4f", r.reconstructionError())));

        List<Object[]> eigenRows = new ArrayList<>();
        for (int i = 0; i < r.eigenvalues().length; i++) {
            eigenRows.add(new Object[]{"PC" + (i + 1), r.eigenvalues()[i],
                    r.explainedVarianceRatio()[i] * 100, r.cumulativeVarianceRatio()[i] * 100,
                    i < k ? "Seçildi" : "-"});
        }
        JTable eigenTable = table(new String[]{"Bileşen", "Özdeğer", "Açıklanan (%)", "Kümülatif (%)", "Durum"},
                eigenRows, 4);

        String[] loadCols = new String[k + 1];
        loadCols[0] = "Özellik";
        for (int c = 0; c < k; c++) {
            loadCols[c + 1] = "PC" + (c + 1);
        }
        List<Object[]> loadRows = new ArrayList<>();
        for (int j = 0; j < r.featureNames().size(); j++) {
            Object[] row = new Object[k + 1];
            row[0] = r.featureNames().get(j);
            for (int c = 0; c < k; c++) {
                row[c + 1] = r.components()[c][j];
            }
            loadRows.add(row);
        }
        JTable loadTable = table(loadCols, loadRows, 4);

        List<Object[]> projRows = new ArrayList<>();
        for (int i = 0; i < r.projected().length; i++) {
            Object[] row = new Object[k + 2];
            row[0] = i + 1;
            row[1] = r.labels().get(i);
            for (int c = 0; c < k; c++) {
                row[c + 2] = r.projected()[i][c];
            }
            projRows.add(row);
        }
        String[] projCols = new String[k + 2];
        projCols[0] = "#";
        projCols[1] = "Tür";
        System.arraycopy(loadCols, 1, projCols, 2, k);
        JTable projTable = table(projCols, projRows, 4);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.add(section("Özdeğerler ve açıklanan varyans", scroll(eigenTable, 140)), BorderLayout.NORTH);
        left.add(section("Bileşen yüklemeleri (özvektörler)", scroll(loadTable, 130)), BorderLayout.CENTER);
        left.add(note("<html><body style='width:540px'>PC1 çiçeğin genel büyüklüğünü (özellikle taç yaprak ölçülerini), "
                + "PC2 ise büyük ölçüde çanak yaprak genişliğini (sepal_width) temsil eder.</html>"),
                BorderLayout.SOUTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.add(left);
        body.add(section("İzdüşüm: 150 örneğin yeni koordinatları (sütun başlığına tıklayarak sıralayın)",
                scroll(projTable, 300)));
        return page(cards, body);
    }

    // ------------------------------------------------------------------ Grafikler

    private JComponent chartsTab(PcaResult r, ChartService charts) {
        JTabbedPane inner = new JTabbedPane(JTabbedPane.LEFT);
        inner.addTab("PC1 - PC2 saçılım", new XChartPanel<>(charts.scatterChart(r)));
        inner.addTab("Açıklanan varyans", new XChartPanel<>(charts.explainedVarianceChart(r)));
        inner.addTab("Bileşen yüklemeleri", new XChartPanel<>(charts.loadingsChart(r)));
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(inner, BorderLayout.CENTER);
        p.add(note("Grafiğe sağ tıklayarak PNG/JPG olarak kaydedebilirsiniz. "
                + "Aynı grafikler output/ klasörüne de kaydedildi."), BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------------ Performans

    private JComponent performanceTab(PerformanceMonitor monitor, ChartService charts) {
        Collection<MethodMetrics> metrics = monitor.snapshot();
        long calls = metrics.stream().mapToLong(MethodMetrics::callCount).sum();
        long failures = metrics.stream().mapToLong(MethodMetrics::failureCount).sum();
        Map<String, Long> errors = monitor.errorCounts();

        JPanel cards = cardRow(
                card("Ölçülen çağrı (@Timed)", String.valueOf(calls)),
                card("Başarısız çağrı", String.valueOf(failures)),
                card("Doğrulama kontrolü", String.valueOf(monitor.validationChecks())),
                card("Başarısız doğrulama", String.valueOf(monitor.validationFailures())),
                card("Yakalanan hata", String.valueOf(errors.values().stream().mapToLong(Long::longValue).sum())));

        List<Object[]> rows = metrics.stream()
                .sorted(Comparator.comparingLong(MethodMetrics::totalNanos).reversed())
                .map(m -> new Object[]{m.methodName(), (int) m.callCount(), (int) m.failureCount(),
                        m.successRate(), m.averageMillis(), m.minMillis(), m.maxMillis(), m.totalMillis(),
                        m.cpuMillis(), m.allocatedKb()})
                .toList();
        JTable table = table(new String[]{"Metod", "Çağrı", "Hata", "Başarı (%)", "Ort. (ms)", "Min (ms)",
                "Maks (ms)", "Toplam (ms)", "CPU (ms)", "Bellek (KB)"}, rows, 3);
        table.getColumnModel().getColumn(0).setPreferredWidth(300);

        List<Object[]> errorRows = new ArrayList<>();
        errors.forEach((type, count) -> errorRows.add(new Object[]{type, count.intValue()}));
        JTable errorTable = table(new String[]{"Hata türü", "Adet"}, errorRows, 0);

        JPanel top = new JPanel(new BorderLayout(16, 0));
        top.add(section("Metod bazında ölçümler (PerformanceAspect)", scroll(table, 190)), BorderLayout.CENTER);
        JPanel errorPanel = section("Hata dağılımı (ExceptionHandlingAspect)", scroll(errorTable, 120));
        errorPanel.setPreferredSize(new Dimension(320, 0));
        top.add(errorPanel, BorderLayout.EAST);

        XChartPanel<?> chart = new XChartPanel<>(charts.performanceChart(metrics));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, chart);
        split.setResizeWeight(0.35);
        split.setBorder(null);

        JPanel body = new JPanel(new BorderLayout(0, 6));
        body.add(split, BorderLayout.CENTER);
        body.add(note("İç içe çağrılarda dış metodun süresi iç metodların süresini de kapsar "
                + "(ör. IrisPcaPipeline.run tüm adımları içerir)."), BorderLayout.SOUTH);
        return page(cards, body);
    }

    // ------------------------------------------------------------------ Loglar

    private JComponent logsTab() {
        JComboBox<String> file = new JComboBox<>(LOG_FILES.toArray(String[]::new));
        JComboBox<String> level = new JComboBox<>(new String[]{"TÜMÜ", "ERROR", "WARN", "INFO", "DEBUG"});
        JTextField search = new JTextField(22);
        search.putClientProperty("JTextField.placeholderText", "Ara (ör. PcaService, ADIM, Doğrulama)");
        JButton refresh = new JButton("Yenile");
        JLabel info = new JLabel(" ");
        info.setForeground(MUTED);

        JTextPane text = new JTextPane();
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        Runnable reload = () -> {
            int shown = renderLog(text, logDir.resolve((String) file.getSelectedItem()),
                    (String) level.getSelectedItem(), search.getText().trim());
            info.setText(shown + " satır  |  " + logDir.resolve((String) file.getSelectedItem()).toAbsolutePath());
        };
        file.addActionListener(e -> reload.run());
        level.addActionListener(e -> reload.run());
        search.addActionListener(e -> reload.run());
        refresh.addActionListener(e -> reload.run());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.add(new JLabel("Dosya:"));
        toolbar.add(file);
        toolbar.add(new JLabel("Seviye:"));
        toolbar.add(level);
        toolbar.add(search);
        toolbar.add(refresh);
        toolbar.add(info);

        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        p.add(toolbar, BorderLayout.NORTH);
        p.add(new JScrollPane(text), BorderLayout.CENTER);
        reload.run();
        return p;
    }

    /** Log dosyasını seviye ve metin filtresiyle, seviyeye göre renklendirerek gösterir. */
    private static int renderLog(JTextPane pane, Path file, String level, String query) {
        List<String> lines;
        try {
            lines = Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of("(dosya henüz oluşmadı)");
        } catch (IOException e) {
            lines = List.of("Log dosyası okunamadı: " + e.getMessage());
        }

        StyledDocument doc = pane.getStyledDocument();
        int shown = 0;
        try {
            doc.remove(0, doc.getLength());
            boolean keep = false;
            String lower = query.toLowerCase(Locale.ROOT);
            Color current = Color.BLACK;
            for (String line : lines) {
                if (LOG_LINE_START.matcher(line).matches()) {
                    boolean levelOk = "TÜMÜ".equals(level) || line.contains(" " + level + " ");
                    boolean textOk = lower.isEmpty() || line.toLowerCase(Locale.ROOT).contains(lower);
                    keep = levelOk && textOk;
                    current = line.contains(" ERROR ") ? ERROR_COLOR
                            : line.contains(" WARN ") ? WARN_COLOR
                            : line.contains(" DEBUG ") ? DEBUG_COLOR : Color.BLACK;
                }
                // Stack trace gibi devam satırları, ait olduğu log kaydıyla birlikte gösterilir
                if (keep) {
                    SimpleAttributeSet style = new SimpleAttributeSet();
                    StyleConstants.setForeground(style, current);
                    StyleConstants.setBold(style, current == ERROR_COLOR);
                    doc.insertString(doc.getLength(), line + "\n", style);
                    shown++;
                }
            }
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
        pane.setCaretPosition(0);
        return shown;
    }

    // ------------------------------------------------------------------ Durum çubuğu

    private JComponent statusBar() {
        JButton openOutput = new JButton("Çıktı klasörünü aç");
        openOutput.addActionListener(e -> openFolder(outputDir));
        JButton openLogs = new JButton("Log klasörünü aç");
        openLogs.addActionListener(e -> openFolder(logDir));

        JLabel label = new JLabel("Çıktılar: " + outputDir.toAbsolutePath() + "   |   Loglar: " + logDir.toAbsolutePath());
        label.setForeground(MUTED);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, CARD_BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        bar.add(label, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(openOutput);
        buttons.add(openLogs);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private void openFolder(Path dir) {
        try {
            Files.createDirectories(dir);
            Desktop.getDesktop().open(dir.toAbsolutePath().toFile());
        } catch (IOException | UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, "Klasör açılamadı: " + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ Yardımcılar

    private static JComponent page(JComponent header, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        p.add(header, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private static JPanel cardRow(JComponent... cards) {
        JPanel row = new JPanel(new GridLayout(1, cards.length, 12, 0));
        for (JComponent c : cards) {
            row.add(c);
        }
        return row;
    }

    private static JComponent card(String title, String value) {
        JLabel v = new JLabel(value);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 22f));
        JLabel t = new JLabel(title);
        t.setForeground(MUTED);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(v);
        return p;
    }

    private static JPanel section(String title, JComponent content) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.add(label, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static JComponent withHeader(JComponent header, JComponent content) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.add(header, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private static JLabel note(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setVerticalAlignment(SwingConstants.TOP);
        l.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        return l;
    }

    private static JScrollPane scroll(JTable table, int preferredHeight) {
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(200, preferredHeight));
        return sp;
    }

    private static DefaultTableModel model(String[] columns, List<Object[]> rows) {
        return new DefaultTableModel(rows.toArray(Object[][]::new), columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                Object v = getRowCount() > 0 ? getValueAt(0, column) : null;
                return v == null ? Object.class : v.getClass();
            }
        };
    }

    /** Salt okunur, sütun başlığına tıklayınca sıralanan tablo. */
    private static JTable table(String[] columns, List<Object[]> rows, int decimals) {
        JTable t = new JTable(model(columns, rows));
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setRowHeight(24);
        t.setDefaultRenderer(Double.class, new DecimalRenderer(decimals));
        return t;
    }

    /** Korelasyon matrisi: değerler -1 (mavi) ile +1 (kırmızı) arasında renklendirilir. */
    private static JTable matrixTable(double[][] m, List<String> names) {
        String[] cols = new String[names.size() + 1];
        cols[0] = "";
        for (int i = 0; i < names.size(); i++) {
            cols[i + 1] = names.get(i);
        }
        List<Object[]> rows = new ArrayList<>();
        for (int i = 0; i < m.length; i++) {
            Object[] row = new Object[m.length + 1];
            row[0] = names.get(i);
            for (int j = 0; j < m.length; j++) {
                row[j + 1] = m[i][j];
            }
            rows.add(row);
        }
        JTable t = new JTable(model(cols, rows));
        t.setRowHeight(28);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Double.class, new HeatmapRenderer());
        return t;
    }

    private static class DecimalRenderer extends DefaultTableCellRenderer {
        private final String format;

        DecimalRenderer(int decimals) {
            this.format = "%." + decimals + "f";
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value instanceof Double d ? String.format(Locale.ROOT, format, d) : String.valueOf(value));
        }
    }

    private static class HeatmapRenderer extends DecimalRenderer {
        HeatmapRenderer() {
            super(3);
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            double v = value instanceof Double d ? Math.max(-1, Math.min(1, d)) : 0;
            Color base = v >= 0 ? new Color(0xE53935) : new Color(0x1E88E5);
            double a = Math.abs(v);
            c.setBackground(new Color(
                    (int) (255 + (base.getRed() - 255) * a * 0.85),
                    (int) (255 + (base.getGreen() - 255) * a * 0.85),
                    (int) (255 + (base.getBlue() - 255) * a * 0.85)));
            c.setForeground(a > 0.6 ? Color.WHITE : Color.BLACK);
            return c;
        }
    }
}
