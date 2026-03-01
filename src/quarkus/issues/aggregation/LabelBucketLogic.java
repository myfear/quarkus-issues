package quarkus.issues.aggregation;

import quarkus.issues.config.Constants;
import quarkus.issues.model.Issue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LabelBucketLogic {

    public static List<String> getLabelNames(Issue issue, String prefix) {
        List<String> names = issue.getLabels().stream()
                .map(Issue.Label::getName)
                .filter(n -> n != null && n.startsWith(prefix))
                .collect(Collectors.toList());
        if (names.isEmpty() && "area/".equals(prefix) && issue.getPredicted_area() != null && !issue.getPredicted_area().isEmpty()) {
            List<String> one = new ArrayList<>();
            one.add(issue.getPredicted_area());
            return one;
        }
        return names;
    }

    public static String assignBucket(Issue issue, Map<String, String> areaToBucket) {
        List<String> areas = getLabelNames(issue, "area/");
        for (String area : areas) {
            if (areaToBucket.containsKey(area)) {
                return areaToBucket.get(area);
            }
        }
        return Constants.DEFAULT_BUCKET;
    }
}
