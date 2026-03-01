package quarkus.issues.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.model.Issue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class PredictionsLoader {
    private static final ObjectMapper MAPPER = JsonMapper.builder().build();

    /** Load predictions: issue number (string key) -> { predicted_area: "area/..." } */
    @SuppressWarnings("unchecked")
    public static Map<String, Map<String, Object>> load(Path predictionsPath) {
        if (predictionsPath == null || !Files.exists(predictionsPath)) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> raw = MAPPER.readValue(predictionsPath.toFile(), Map.class);
            Map<String, Map<String, Object>> out = new HashMap<>();
            for (Map.Entry<String, Object> e : raw.entrySet()) {
                String key = e.getKey();
                Object v = e.getValue();
                if (v instanceof Map) {
                    out.put(key, (Map<String, Object>) v);
                } else {
                    out.put(key, Collections.singletonMap("predicted_area", v != null ? v.toString() : ""));
                }
            }
            return out;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to load predictions from " + predictionsPath, ex);
        }
    }

    public static void mergeIntoIssues(List<Issue> issues, Map<String, Map<String, Object>> predictions) {
        for (Issue issue : issues) {
            String key = String.valueOf(issue.getNumber());
            List<String> areas = LabelBucketLogic.getLabelNames(issue, "area/");
            if (areas.isEmpty() && predictions.containsKey(key)) {
                Object pred = predictions.get(key).get("predicted_area");
                if (pred != null && !pred.toString().isEmpty()) {
                    issue.setPredicted_area(pred.toString());
                    issue.setArea_source("predicted");
                }
            }
            if (issue.getArea_source() == null) {
                issue.setArea_source("github");
            }
        }
    }
}
