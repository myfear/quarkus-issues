package quarkus.issues.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import quarkus.issues.aggregation.Aggregation;
import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.aggregation.UpstreamRelevanceCalculator;
import quarkus.issues.config.Constants;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.config.MappingLoader;
import quarkus.issues.client.GitHubClient;
import quarkus.issues.loader.CacheLoader;
import quarkus.issues.loader.PredictionsLoader;
import quarkus.issues.model.Issue;
import quarkus.issues.report.MgmtReportWriter;
import quarkus.issues.report.ReportWriter;
import quarkus.issues.report.TimeSeriesHelper;
import quarkus.issues.export.CsvWriter;
import quarkus.issues.export.JsonExport;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

@Command(name = "fetch_and_analyze", mixinStandardHelpOptions = true, description = "Fetch and analyze Quarkus GitHub issues for downstream product optimization.")
public class FetchAndAnalyze implements Callable<Integer> {

    @Option(names = {"--state"}, defaultValue = "open", description = "Issue state: open, closed, all")
    String state = "open";

    @Option(names = {"--no-cache"}, description = "Ignore cache and refetch from API")
    boolean noCache;

    @Option(names = {"--report"}, defaultValue = Constants.REPORT_FILENAME, description = "Output report path")
    String reportPath = Constants.REPORT_FILENAME;

    @Option(names = {"--csv"}, description = "If set, write CSV export to this path")
    String csvPath;

    @Option(names = {"--json"}, description = "If set, write JSON export to this path")
    String jsonPath;

    @Option(names = {"--mapping"}, description = "Path to mapping.yaml (default: config/mapping.yaml)")
    String mappingPath;

    @Option(names = {"--predictions"}, description = "Path to uncategorized-predictions.json to merge")
    String predictionsPath;

    @Option(names = {"--top-n"}, defaultValue = "10", description = "Top N for optimization potential")
    int topN = 10;

    @Option(names = {"--mgmt-report"}, description = "If set, write management report with charts to this path")
    String mgmtReportPath;

    @Option(names = {"--charts-dir"}, description = "Directory for chart PNGs (default: report-charts/ next to mgmt-report)")
    String chartsDirPath;

    private Path scriptDir;

    @Override
    public Integer call() throws Exception {
        scriptDir = Paths.get(System.getProperty("user.dir"));
        Path cachePath = scriptDir.resolve(Constants.CACHE_FILENAME);
        Path mapping = (mappingPath != null && !mappingPath.isEmpty())
                ? Paths.get(mappingPath)
                : scriptDir.resolve(Constants.DEFAULT_MAPPING_PATH);
        if (!mapping.isAbsolute() && !mapping.toFile().exists()) {
            mapping = scriptDir.resolve(mappingPath != null ? mappingPath : Constants.DEFAULT_MAPPING_PATH);
        }
        Path predictions = predictionsPath != null && !predictionsPath.isEmpty()
                ? (Paths.get(predictionsPath).isAbsolute() ? Paths.get(predictionsPath) : scriptDir.resolve(predictionsPath))
                : scriptDir.resolve(Constants.PREDICTIONS_FILENAME);

        System.out.println("Loading issues...");
        List<Issue> issues;
        if (!noCache && cachePath.toFile().exists()) {
            issues = CacheLoader.load(cachePath);
        } else {
            issues = GitHubClient.fetchIssues(state);
            if (!noCache) {
                CacheLoader.save(cachePath, issues);
            }
        }
        System.out.println("  Loaded " + issues.size() + " issues (excluding PRs)");

        if (predictions.toFile().exists()) {
            Map<String, Map<String, Object>> preds = PredictionsLoader.load(predictions);
            PredictionsLoader.mergeIntoIssues(issues, preds);
            long nPred = issues.stream().filter(i -> "predicted".equals(i.getArea_source())).count();
            System.out.println("  Merged predictions: " + nPred + " issues with predicted area");
        } else {
            issues.forEach(i -> { if (i.getArea_source() == null) i.setArea_source("github"); });
        }

        TimeSeriesHelper.computeAndSet(issues);
        MappingConfig mappingConfig = MappingLoader.load(mapping);
        Map<String, String> areaToBucket = mappingConfig.getProductBuckets();

        for (Issue issue : issues) {
            String bucket = LabelBucketLogic.assignBucket(issue, areaToBucket);
            issue.setPm_relevance(mappingConfig.getPmRelevanceForBucket(bucket));
        }
        UpstreamRelevanceCalculator.computeAndSet(issues);

        Aggregation.Result agg = Aggregation.aggregateByLabels(issues, areaToBucket);
        Map<String, Object> potential = Aggregation.optimizationPotential(agg, topN);

        String runDate = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'"));
        Path report = Paths.get(reportPath).isAbsolute() ? Paths.get(reportPath) : scriptDir.resolve(reportPath);
        ReportWriter.writeReport(issues, agg, potential, mappingConfig, report, runDate, predictions.toFile().exists(), topN);
        System.out.println("  Report written to " + report);

        if (csvPath != null && !csvPath.isEmpty()) {
            Path csv = Paths.get(csvPath).isAbsolute() ? Paths.get(csvPath) : scriptDir.resolve(csvPath);
            CsvWriter.writeCsv(issues, areaToBucket, mappingConfig, csv);
            System.out.println("  CSV written to " + csv);
        }
        if (jsonPath != null && !jsonPath.isEmpty()) {
            Path json = Paths.get(jsonPath).isAbsolute() ? Paths.get(jsonPath) : scriptDir.resolve(jsonPath);
            JsonExport.writeJson(issues, agg, potential, mappingConfig, json);
            System.out.println("  JSON written to " + json);
        }

        if (mgmtReportPath != null && !mgmtReportPath.isEmpty()) {
            Path reportPathRes = Paths.get(mgmtReportPath).isAbsolute() ? Paths.get(mgmtReportPath) : scriptDir.resolve(mgmtReportPath);
            Path chartsDir = (chartsDirPath != null && !chartsDirPath.isEmpty())
                    ? (Paths.get(chartsDirPath).isAbsolute() ? Paths.get(chartsDirPath) : scriptDir.resolve(chartsDirPath))
                    : reportPathRes.getParent() != null ? reportPathRes.getParent().resolve("report-charts") : Paths.get("report-charts");
            MgmtReportWriter.write(issues, agg, mappingConfig, reportPathRes, chartsDir, runDate);
            System.out.println("  Management report written to " + reportPathRes);
            System.out.println("  Charts written to " + chartsDir);
        }
        return 0;
    }
}
