package quarkus.issues.export;

import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.model.Issue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CsvWriter {

    public static void writeCsv(List<Issue> issues, Map<String, String> areaToBucket, MappingConfig mappingConfig, Path csvPath) throws IOException {
        if (csvPath.getParent() != null) {
            Files.createDirectories(csvPath.getParent());
        }
        StringBuilder out = new StringBuilder();
        out.append("number,title,areas,kinds,custom_bucket,area_source,url");
        out.append(",state,state_reason,created_at,closed_at,age_days,mttr_days,assignees,milestone,priority,voters,has_customer_request,pm_relevance,upstream_relevance");
        out.append("\n");
        for (Issue issue : issues) {
            String areas = String.join(";", LabelBucketLogic.getLabelNames(issue, "area/"));
            String kinds = String.join(";", LabelBucketLogic.getLabelNames(issue, "kind/"));
            String bucket = LabelBucketLogic.assignBucket(issue, areaToBucket);
            String areaSource = issue.getArea_source() != null ? issue.getArea_source() : "github";
            String title = issue.getTitle() != null ? issue.getTitle().replace("\n", " ") : "";
            String url = issue.getHtml_url() != null ? issue.getHtml_url() : "";
            out.append(issue.getNumber()).append(",");
            out.append(escapeCsv(title)).append(",");
            out.append(escapeCsv(areas)).append(",");
            out.append(escapeCsv(kinds)).append(",");
            out.append(escapeCsv(bucket)).append(",");
            out.append(escapeCsv(areaSource)).append(",");
            out.append(escapeCsv(url));

            out.append(",").append(escapeCsv(issue.getState()));
            out.append(",").append(escapeCsv(issue.getState_reason()));
            out.append(",").append(escapeCsv(issue.getCreated_at()));
            out.append(",").append(escapeCsv(issue.getClosed_at()));
            out.append(",").append(issue.getAge_days() != null ? issue.getAge_days() : "");
            out.append(",").append(issue.getMttr_days() != null ? issue.getMttr_days() : "");
            out.append(",").append(issue.getAssignees() != null ? escapeCsv(String.join(";", issue.getAssignees())) : "");
            out.append(",").append(escapeCsv(issue.getMilestone_title()));
            out.append(",").append(escapeCsv(issue.getPriority_label()));
            out.append(",").append(issue.getVoters() != null ? issue.getVoters() : "");
            out.append(",").append(Boolean.TRUE.equals(issue.getHas_customer_request()) ? "true" : "false");
            out.append(",").append(escapeCsv(issue.getPm_relevance()));
            out.append(",").append(escapeCsv(issue.getUpstream_relevance()));
            out.append("\n");
        }
        Files.writeString(csvPath, out.toString());
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
