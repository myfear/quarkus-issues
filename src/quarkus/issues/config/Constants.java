package quarkus.issues.config;

/** Shared constants for Quarkus issues analyzer. */
public class Constants {
    public static final String API_BASE = "https://api.github.com/repos/quarkusio/quarkus";
    public static final String CACHE_FILENAME = "reports/data/quarkus-issues.json";
    public static final String REPORT_FILENAME = "reports/quarkus-issues-report.md";
    public static final String PREDICTIONS_FILENAME = "reports/data/uncategorized-predictions.json";
    public static final String DEFAULT_MAPPING_PATH = "config/mapping.yaml";
    public static final int DEFAULT_PER_PAGE = 100;
    public static final String UNCATEGORIZED_AREA = "Uncategorized (no area)";
    public static final String UNCATEGORIZED_KIND = "No kind";
    public static final String DEFAULT_BUCKET = "Other";
    public static final String DEFAULT_PM_RELEVANCE = "medium";
}
