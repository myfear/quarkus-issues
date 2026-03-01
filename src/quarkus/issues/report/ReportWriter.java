package quarkus.issues.report;

import quarkus.issues.aggregation.Aggregation;
import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.model.Issue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class ReportWriter {

    @SuppressWarnings("unchecked")
    public static void writeReport(
            List<Issue> issues,
            Aggregation.Result agg,
            Map<String, Object> potential,
            MappingConfig mappingConfig,
            Path reportPath,
            String runDate,
            boolean predictionsUsed,
            int topN
    ) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Quarkus GitHub issues – downstream product optimization");
        lines.add("");
        lines.add("**Generated:** " + runDate + "  ");
        lines.add("**Total open issues (excluding PRs):** " + issues.size());
        lines.add("");
        if (predictionsUsed) {
            long nPred = issues.stream().filter(i -> "predicted".equals(i.getArea_source())).count();
            lines.add("**Issues with predicted area (Ollama):** " + nPred);
            lines.add("");
        }
        lines.add("---");
        lines.add("");
        lines.add("## 1. Summary by GitHub area");
        lines.add("");
        lines.add("| Area | Count |");
        lines.add("|------|-------|");
        agg.byArea.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .forEach(e -> lines.add("| " + e.getKey() + " | " + e.getValue().size() + " |"));

        lines.add("");
        lines.add("## 2. Summary by kind");
        lines.add("");
        lines.add("| Kind | Count |");
        lines.add("|------|-------|");
        agg.byKind.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .forEach(e -> lines.add("| " + e.getKey() + " | " + e.getValue().size() + " |"));

        lines.add("");
        lines.add("## 3. Custom product buckets (for RHBQ / IBM Build)");
        lines.add("");
        lines.add("| Bucket | Total | Bugs | Enhancements |");
        lines.add("|--------|-------|------|--------------|");
        agg.byBucket.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .forEach(e -> {
                    String bucket = e.getKey();
                    List<Issue> bucketIssues = e.getValue();
                    Map<String, List<Integer>> kinds = agg.bucketKind.getOrDefault(bucket, Collections.emptyMap());
                    int bugs = kinds.entrySet().stream().filter(k -> k.getKey().toLowerCase().contains("bug")).mapToInt(k -> k.getValue().size()).sum();
                    int enhancements = kinds.entrySet().stream().filter(k -> k.getKey().toLowerCase().contains("enhancement")).mapToInt(k -> k.getValue().size()).sum();
                    lines.add("| " + bucket + " | " + bucketIssues.size() + " | " + bugs + " | " + enhancements + " |");
                });

        lines.add("");
        lines.add("## 4. Optimization potential");
        lines.add("");
        lines.add("### Top areas by open issue volume");
        lines.add("");
        for (Object o : (List<?>) potential.getOrDefault("top_areas_by_volume", Collections.emptyList())) {
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) o;
            lines.add("- **" + e.getKey() + "**: " + e.getValue());
        }
        lines.add("");
        lines.add("### Top areas by open bugs (stability / backport candidates)");
        lines.add("");
        for (Object o : (List<?>) potential.getOrDefault("top_areas_by_bugs", Collections.emptyList())) {
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) o;
            lines.add("- **" + e.getKey() + "**: " + e.getValue());
        }
        lines.add("");
        lines.add("### Top areas by open enhancements (feature-gap candidates)");
        lines.add("");
        for (Object o : (List<?>) potential.getOrDefault("top_areas_by_enhancements", Collections.emptyList())) {
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) o;
            lines.add("- **" + e.getKey() + "**: " + e.getValue());
        }
        lines.add("");
        lines.add("### Top product buckets by volume");
        lines.add("");
        for (Object o : (List<?>) potential.getOrDefault("top_buckets_by_volume", Collections.emptyList())) {
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) o;
            lines.add("- **" + e.getKey() + "**: " + e.getValue());
        }

        // Enhanced dimensions (Section 11)
        lines.add("");
        lines.add("## 4b. Summary by state");
        lines.add("");
        Map<String, Long> byState = issues.stream().map(Issue::getState).filter(Objects::nonNull).collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        lines.add("| State | Count |");
        lines.add("|-------|-------|");
        byState.forEach((s, c) -> lines.add("| " + s + " | " + c + " |"));

        lines.add("");
        lines.add("## 4c. Summary by priority");
        lines.add("");
        Map<String, Long> byPriority = issues.stream().map(Issue::getPriority_label).filter(Objects::nonNull).filter(p -> !p.isEmpty()).collect(Collectors.groupingBy(p -> p, Collectors.counting()));
        if (byPriority.isEmpty()) {
            lines.add("(No priority labels in dataset)");
        } else {
            lines.add("| Priority | Count |");
            lines.add("|----------|-------|");
            byPriority.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue())).forEach(e -> lines.add("| " + e.getKey() + " | " + e.getValue() + " |"));
        }

        lines.add("");
        lines.add("## 4d. Time-series (backlog age, MTTR)");
        lines.add("");
        long openCount = issues.stream().filter(i -> "open".equalsIgnoreCase(i.getState())).count();
        OptionalDouble avgAge = issues.stream().filter(i -> i.getAge_days() != null).mapToInt(Issue::getAge_days).average();
        List<Issue> closedWithMttr = issues.stream().filter(i -> i.getMttr_days() != null).collect(Collectors.toList());
        OptionalDouble avgMttr = closedWithMttr.stream().mapToInt(Issue::getMttr_days).average();
        lines.add("- Open issues: " + openCount);
        lines.add("- Average age (days) of issues with created_at: " + (avgAge.isPresent() ? String.format("%.1f", avgAge.getAsDouble()) : "n/a"));
        lines.add("- Closed issues with MTTR: " + closedWithMttr.size() + "; average MTTR (days): " + (avgMttr.isPresent() ? String.format("%.1f", avgMttr.getAsDouble()) : "n/a"));

        lines.add("");
        lines.add("## 4e. Issues by assignee (top " + topN + ")");
        lines.add("");
        Map<String, Long> byAssignee = new HashMap<>();
        issues.forEach(i -> {
            if (i.getAssignees() != null && !i.getAssignees().isEmpty()) {
                i.getAssignees().forEach(a -> byAssignee.merge(a, 1L, Long::sum));
            } else {
                byAssignee.merge("(unassigned)", 1L, Long::sum);
            }
        });
        byAssignee.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue())).limit(topN).forEach(e -> lines.add("- **" + e.getKey() + "**: " + e.getValue()));

        lines.add("");
        lines.add("## 4f. Issues by milestone (top " + topN + ")");
        lines.add("");
        Map<String, Long> byMilestone = issues.stream().map(Issue::getMilestone_title).filter(Objects::nonNull).filter(m -> !m.isEmpty()).collect(Collectors.groupingBy(m -> m, Collectors.counting()));
        if (byMilestone.isEmpty()) {
            lines.add("(No milestones in dataset)");
        } else {
            byMilestone.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue(), a.getValue())).limit(topN).forEach(e -> lines.add("- **" + e.getKey() + "**: " + e.getValue()));
        }

        // PM relevance section (Section 12)
        lines.add("");
        lines.add("## 5. PM relevance");
        lines.add("");
        lines.add("| Bucket | PM relevance | Count |");
        lines.add("|--------|---------------|-------|");
        agg.byBucket.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .forEach(e -> {
                    String bucket = e.getKey();
                    String tier = mappingConfig.getPmRelevanceForBucket(bucket);
                    lines.add("| " + bucket + " | " + tier + " | " + e.getValue().size() + " |");
                });

        // Upstream relevance section (Section 12)
        lines.add("");
        lines.add("## 6. Upstream relevance");
        lines.add("");
        Map<String, Long> byTier = issues.stream()
                .map(Issue::getUpstream_relevance)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
        lines.add("| Tier | Count |");
        lines.add("|------|-------|");
        for (String tier : List.of("high", "medium", "low")) {
            long c = byTier.getOrDefault(tier, 0L);
            lines.add("| " + tier + " | " + c + " |");
        }
        lines.add("");
        lines.add("### High upstream relevance by bucket");
        lines.add("");
        Map<String, Long> highByBucket = issues.stream()
                .filter(i -> "high".equals(i.getUpstream_relevance()))
                .collect(Collectors.groupingBy(i -> LabelBucketLogic.assignBucket(i, mappingConfig.getProductBuckets()), Collectors.counting()));
        highByBucket.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(topN)
                .forEach(e -> lines.add("- **" + e.getKey() + "**: " + e.getValue()));

        lines.add("");
        Files.createDirectories(reportPath.getParent());
        Files.writeString(reportPath, String.join("\n", lines));
    }
}
