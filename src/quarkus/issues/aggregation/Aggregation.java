package quarkus.issues.aggregation;

import quarkus.issues.config.Constants;
import quarkus.issues.model.Issue;

import java.util.*;
import java.util.stream.Collectors;

public class Aggregation {

    public static class Result {
        public Map<String, List<Issue>> byArea = new LinkedHashMap<>();
        public Map<String, List<Issue>> byKind = new LinkedHashMap<>();
        public Map<String, Map<String, List<Integer>>> cross = new LinkedHashMap<>(); // area -> kind -> issue numbers
        public Map<String, List<Issue>> byBucket = new LinkedHashMap<>();
        public Map<String, Map<String, List<Integer>>> bucketKind = new LinkedHashMap<>(); // bucket -> kind -> issue numbers
    }

    public static Result aggregateByLabels(List<Issue> issues, Map<String, String> areaToBucket) {
        Result r = new Result();
        for (Issue issue : issues) {
            List<String> areas = LabelBucketLogic.getLabelNames(issue, "area/");
            List<String> kinds = LabelBucketLogic.getLabelNames(issue, "kind/");
            List<String> areaList = areas.isEmpty() ? List.of(Constants.UNCATEGORIZED_AREA) : areas;
            List<String> kindList = kinds.isEmpty() ? List.of(Constants.UNCATEGORIZED_KIND) : kinds;

            for (String area : areaList) {
                r.byArea.computeIfAbsent(area, k -> new ArrayList<>()).add(issue);
            }
            for (String kind : kindList) {
                r.byKind.computeIfAbsent(kind, k -> new ArrayList<>()).add(issue);
            }
            for (String area : areaList) {
                for (String kind : kindList) {
                    r.cross
                            .computeIfAbsent(area, k -> new LinkedHashMap<>())
                            .computeIfAbsent(kind, k -> new ArrayList<>())
                            .add(issue.getNumber());
                }
            }

            String bucket = LabelBucketLogic.assignBucket(issue, areaToBucket);
            r.byBucket.computeIfAbsent(bucket, k -> new ArrayList<>()).add(issue);
            for (String kind : kindList) {
                r.bucketKind
                        .computeIfAbsent(bucket, k -> new LinkedHashMap<>())
                        .computeIfAbsent(kind, k -> new ArrayList<>())
                        .add(issue.getNumber());
            }
        }
        return r;
    }

    public static Map<String, Object> optimizationPotential(Result agg, int topN) {
        Map<String, Object> potential = new LinkedHashMap<>();
        List<Map.Entry<String, Integer>> areaTotal = new ArrayList<>();
        List<Map.Entry<String, Integer>> areaBugs = new ArrayList<>();
        List<Map.Entry<String, Integer>> areaEnhancements = new ArrayList<>();
        for (Map.Entry<String, Map<String, List<Integer>>> e : agg.cross.entrySet()) {
            String area = e.getKey();
            int total = e.getValue().values().stream().mapToInt(List::size).sum();
            int bugs = e.getValue().entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("bug"))
                    .mapToInt(k -> k.getValue().size()).sum();
            int enhancements = e.getValue().entrySet().stream()
                    .filter(k -> k.getKey().toLowerCase().contains("enhancement"))
                    .mapToInt(k -> k.getValue().size()).sum();
            areaTotal.add(Map.entry(area, total));
            areaBugs.add(Map.entry(area, bugs));
            areaEnhancements.add(Map.entry(area, enhancements));
        }
        areaTotal.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        areaBugs.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        areaEnhancements.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        potential.put("top_areas_by_volume", areaTotal.stream().limit(topN).collect(Collectors.toList()));
        potential.put("top_areas_by_bugs", areaBugs.stream().filter(e -> e.getValue() > 0).limit(topN).collect(Collectors.toList()));
        potential.put("top_areas_by_enhancements", areaEnhancements.stream().filter(e -> e.getValue() > 0).limit(topN).collect(Collectors.toList()));

        List<Map.Entry<String, Integer>> bucketTotals = agg.byBucket.entrySet().stream()
                .map(e -> Map.entry(e.getKey(), e.getValue().size()))
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(topN)
                .collect(Collectors.toList());
        potential.put("top_buckets_by_volume", bucketTotals);
        return potential;
    }
}
