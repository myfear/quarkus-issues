package quarkus.issues.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import quarkus.issues.aggregation.Aggregation;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.model.Issue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class JsonExport {
    private static final ObjectMapper MAPPER = JsonMapper.builder().build();

    public static void writeJson(List<Issue> issues, Aggregation.Result agg, Map<String, Object> potential,
                                MappingConfig mappingConfig, Path jsonPath) throws Exception {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("total_issues", issues.size());
        meta.put("by_area", agg.byArea.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().size())));
        meta.put("by_kind", agg.byKind.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().size())));
        meta.put("by_bucket", agg.byBucket.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().size())));
        Map<String, Long> byPmRelevance = issues.stream()
                .map(Issue::getPm_relevance)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
        meta.put("by_pm_relevance", byPmRelevance);
        Map<String, Long> byUpstreamRelevance = issues.stream()
                .map(Issue::getUpstream_relevance)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
        meta.put("by_upstream_relevance", byUpstreamRelevance);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("meta", meta);
        payload.put("optimization_potential", potential);
        payload.put("issues", issues);

        if (jsonPath.getParent() != null) {
            Files.createDirectories(jsonPath.getParent());
        }
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(jsonPath.toFile(), payload);
    }
}
