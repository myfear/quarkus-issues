package quarkus.issues.report;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import quarkus.issues.aggregation.Aggregation;
import quarkus.issues.model.Issue;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Generates PNG charts for the management report: Investment Mix donut, Stability Index scatter. */
public class MgmtReportCharts {

    private static final int CHART_WIDTH = 600;
    private static final int CHART_HEIGHT = 400;
    private static final int TOP_BUCKETS = 10;

    /**
     * Writes Investment Mix donut chart (buckets by issue count). Top 10 buckets by count, rest merged as "Other".
     * @return relative path from report to the PNG (e.g. "report-charts/investment-mix.png")
     */
    public static String writeInvestmentMixDonut(Aggregation.Result agg, Path chartsDir) throws IOException {
        Files.createDirectories(chartsDir);
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        List<Map.Entry<String, List<Issue>>> sorted = agg.byBucket.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> -e.getValue().size()))
                .collect(Collectors.toList());

        int otherCount = 0;
        int shown = 0;
        for (Map.Entry<String, List<Issue>> e : sorted) {
            if (shown < TOP_BUCKETS) {
                dataset.setValue(e.getKey(), e.getValue().size());
                shown++;
            } else {
                otherCount += e.getValue().size();
            }
        }
        if (otherCount > 0) {
            dataset.setValue("Other", otherCount);
        }

        JFreeChart chart = ChartFactory.createRingChart(
                "Investment Mix (issues by bucket)",
                dataset,
                true,
                true,
                false
        );
        RingPlot plot = (RingPlot) chart.getPlot();
        plot.setSectionDepth(0.35);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);

        Path png = chartsDir.resolve("investment-mix.png");
        ChartUtils.saveChartAsPNG(png.toFile(), chart, CHART_WIDTH, CHART_HEIGHT);
        return "investment-mix.png";
    }

    /**
     * Stability Index: scatter plot. Per bucket: total issues (Y), bug ratio bugs/(bugs+enhancements) (X).
     * One series per bucket so the legend and point labels show individual bucket names.
     * @return relative path to the PNG (e.g. "report-charts/stability-index.png")
     */
    public static String writeStabilityScatter(Aggregation.Result agg, Path chartsDir) throws IOException {
        Files.createDirectories(chartsDir);
        XYSeriesCollection dataset = new XYSeriesCollection();

        for (Map.Entry<String, Map<String, List<Integer>>> e : agg.bucketKind.entrySet()) {
            String bucket = e.getKey();
            Map<String, List<Integer>> kindToIds = e.getValue();
            int total = kindToIds.values().stream().mapToInt(List::size).sum();
            int bugs = kindToIds.entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("bug"))
                    .mapToInt(k -> k.getValue().size()).sum();
            int enhancements = kindToIds.entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("enhancement"))
                    .mapToInt(k -> k.getValue().size()).sum();
            double ratio = (bugs + enhancements) > 0
                    ? (double) bugs / (bugs + enhancements)
                    : 0.0;
            XYSeries series = new XYSeries(bucket, false, false);
            series.add(ratio, total);
            dataset.addSeries(series);
        }

        JFreeChart chart = ChartFactory.createScatterPlot(
                "Stability Index (bug ratio vs volume)",
                "Bug ratio (bugs / (bugs + enhancements))",
                "Total issues",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );
        XYPlot plot = (XYPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
        renderer.setDefaultItemLabelGenerator((dataset1, series, item) ->
                dataset1.getSeriesKey(series).toString());
        renderer.setDefaultItemLabelsVisible(true);
        plot.setRenderer(renderer);

        Path png = chartsDir.resolve("stability-index.png");
        ChartUtils.saveChartAsPNG(png.toFile(), chart, CHART_WIDTH, CHART_HEIGHT);
        return "stability-index.png";
    }
}
