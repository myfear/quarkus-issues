package quarkus.issues.report;

import quarkus.issues.aggregation.Aggregation;
import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.config.Constants;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.model.Issue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/** Writes the management report Markdown with charts and tables (Investment Mix, Stability Index, Triage, Ecosystem). */
public class MgmtReportWriter {

    private static final String LANGUAGES_ECOSYSTEM_BUCKET = "Languages/Ecosystem";

    /**
     * Writes the management report to reportPath, generating charts under chartsDir and embedding them via relative paths.
     * If chartsDir is null, skips chart generation and image links.
     */
    public static void write(List<Issue> issues, Aggregation.Result agg, MappingConfig mappingConfig,
                            Path reportPath, Path chartsDir, String runDate) throws IOException {
        Map<String, String> areaToBucket = mappingConfig.getProductBuckets();

        String investmentMixRel = null;
        String stabilityIndexRel = null;
        if (chartsDir != null) {
            Files.createDirectories(chartsDir);
            MgmtReportCharts.writeInvestmentMixDonut(agg, chartsDir);
            MgmtReportCharts.writeStabilityScatter(agg, chartsDir);
            Path reportParent = reportPath.getParent();
            if (reportParent != null) {
                investmentMixRel = reportParent.relativize(chartsDir.resolve("investment-mix.png")).toString().replace('\\', '/');
                stabilityIndexRel = reportParent.relativize(chartsDir.resolve("stability-index.png")).toString().replace('\\', '/');
            } else {
                investmentMixRel = "investment-mix.png";
                stabilityIndexRel = "stability-index.png";
            }
        }

        List<String> lines = new ArrayList<>();
        int totalIssues = issues.size();
        lines.add("# Quarkus issues – management report");
        lines.add("");
        lines.add("Generated: " + runDate + " | Total issues: " + totalIssues);
        lines.add("");

        // 1. Investment Mix
        lines.add("## 1. Investment Mix (resource allocation)");
        lines.add("");
        lines.add("Where engineering effort is going by bucket (innovation vs maintenance).");
        lines.add("");
        if (investmentMixRel != null) {
            lines.add("![Investment Mix](" + investmentMixRel + ")");
            lines.add("");
        }
        List<Map.Entry<String, List<Issue>>> bucketSorted = agg.byBucket.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> -e.getValue().size()))
                .collect(Collectors.toList());
        lines.add("| Bucket | Count | % |");
        lines.add("|--------|-------|---|");
        for (Map.Entry<String, List<Issue>> e : bucketSorted) {
            int n = e.getValue().size();
            double pct = totalIssues > 0 ? 100.0 * n / totalIssues : 0;
            lines.add("| " + e.getKey() + " | " + n + " | " + String.format("%.1f", pct) + "% |");
        }
        lines.add("");

        // 2. Stability Index
        lines.add("## 2. Stability Index (bug vs enhancement ratio)");
        lines.add("");
        lines.add("Buckets by total issue volume and ratio of bugs to enhancements.");
        lines.add("");
        if (stabilityIndexRel != null) {
            lines.add("![Stability Index](" + stabilityIndexRel + ")");
            lines.add("");
        }
        lines.add("### Drill-down by bucket");
        lines.add("");
        lines.add("| Bucket | Total | Bugs | Enhancements | Ratio |");
        lines.add("|--------|-------|------|--------------|-------|");
        for (Map.Entry<String, Map<String, List<Integer>>> e : agg.bucketKind.entrySet().stream()
                .sorted(Comparator.comparingInt(x -> -x.getValue().values().stream().mapToInt(List::size).sum()))
                .collect(Collectors.toList())) {
            String bucket = e.getKey();
            Map<String, List<Integer>> kindToIds = e.getValue();
            int total = kindToIds.values().stream().mapToInt(List::size).sum();
            int bugs = kindToIds.entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("bug"))
                    .mapToInt(k -> k.getValue().size()).sum();
            int enhancements = kindToIds.entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("enhancement"))
                    .mapToInt(k -> k.getValue().size()).sum();
            double ratio = (bugs + enhancements) > 0 ? (double) bugs / (bugs + enhancements) : 0.0;
            lines.add("| " + bucket + " | " + total + " | " + bugs + " | " + enhancements + " | " + String.format("%.2f", ratio) + " |");
        }
        lines.add("");
        lines.add("### Areas driving bugs (per bucket)");
        lines.add("");
        for (String bucket : agg.bucketKind.keySet().stream()
                .sorted(Comparator.comparing(b -> -agg.byBucket.getOrDefault(b, List.of()).size()))
                .collect(Collectors.toList())) {
            List<String> areasInBucket = areaToBucket.entrySet().stream()
                    .filter(x -> bucket.equals(x.getValue()))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
            List<Map.Entry<String, Integer>> areaBugs = new ArrayList<>();
            for (String area : areasInBucket) {
                Map<String, List<Integer>> kindToIds = agg.cross.get(area);
                if (kindToIds == null) continue;
                int bugs = kindToIds.entrySet().stream()
                        .filter(k -> k.getKey().toLowerCase().contains("bug"))
                        .mapToInt(k -> k.getValue().size()).sum();
                if (bugs > 0) areaBugs.add(Map.entry(area, bugs));
            }
            areaBugs.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
            if (areaBugs.isEmpty()) continue;
            lines.add("**" + bucket + "**");
            for (Map.Entry<String, Integer> ae : areaBugs) {
                lines.add("- " + ae.getKey() + ": " + ae.getValue() + " bugs");
            }
            lines.add("");
        }

        // 3. Triage & Backlog Health
        lines.add("## 3. Triage & Backlog Health");
        lines.add("");
        List<Issue> noKind = issues.stream()
                .filter(i -> {
                    List<String> kinds = LabelBucketLogic.getLabelNames(i, "kind/");
                    return kinds.isEmpty() || (kinds.size() == 1 && Constants.UNCATEGORIZED_KIND.equals(kinds.get(0)));
                })
                .collect(Collectors.toList());
        List<Issue> inOther = issues.stream()
                .filter(i -> Constants.DEFAULT_BUCKET.equals(LabelBucketLogic.assignBucket(i, areaToBucket)))
                .collect(Collectors.toList());
        long intersection = issues.stream()
                .filter(i -> {
                    List<String> kinds = LabelBucketLogic.getLabelNames(i, "kind/");
                    boolean untriagedKind = kinds.isEmpty() || (kinds.size() == 1 && Constants.UNCATEGORIZED_KIND.equals(kinds.get(0)));
                    boolean other = Constants.DEFAULT_BUCKET.equals(LabelBucketLogic.assignBucket(i, areaToBucket));
                    return untriagedKind && other;
                })
                .count();
        lines.add("- **Untriaged (no kind):** " + noKind.size());
        lines.add("- **In bucket Other:** " + inOther.size());
        lines.add("- **Intersection (no kind and Other):** " + intersection);
        lines.add("");
        lines.add("### Aging (untriaged by days open)");
        lines.add("");
        lines.add("| Issue # | Title | Days open | Bucket |");
        lines.add("|---------|-------|-----------|--------|");
        List<Issue> untriagedForAging = noKind.stream()
                .sorted(Comparator.comparing(i -> -(i.getAge_days() != null ? i.getAge_days() : 0)))
                .limit(50)
                .collect(Collectors.toList());
        for (Issue i : untriagedForAging) {
            int days = i.getAge_days() != null ? i.getAge_days() : 0;
            String title = (i.getTitle() != null ? i.getTitle() : "").replace("|", "\\|");
            if (title.length() > 60) title = title.substring(0, 57) + "...";
            String bucket = LabelBucketLogic.assignBucket(i, areaToBucket);
            lines.add("| [#" + i.getNumber() + "](" + (i.getHtml_url() != null ? i.getHtml_url() : "") + ") | " + title + " | " + days + " | " + bucket + " |");
        }
        lines.add("");

        // 4. Ecosystem & Integration
        lines.add("## 4. Ecosystem & Integration");
        lines.add("");
        List<Issue> ecosystemIssues = agg.byBucket.getOrDefault(LANGUAGES_ECOSYSTEM_BUCKET, List.of());
        int ecosystemTotal = ecosystemIssues.size();
        lines.add("Total issues in **" + LANGUAGES_ECOSYSTEM_BUCKET + "**: " + ecosystemTotal);
        lines.add("");
        List<String> ecosystemAreas = areaToBucket.entrySet().stream()
                .filter(e -> LANGUAGES_ECOSYSTEM_BUCKET.equals(e.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        lines.add("| Area | Count |");
        lines.add("|------|-------|");
        for (String area : ecosystemAreas) {
            int count = agg.byArea.getOrDefault(area, List.of()).size();
            if (count > 0) {
                lines.add("| " + area + " | " + count + " |");
            }
        }
        lines.add("");

        Files.createDirectories(reportPath.getParent() != null ? reportPath.getParent() : reportPath.getFileSystem().getPath("."));
        Files.writeString(reportPath, String.join("\n", lines));
    }
}
