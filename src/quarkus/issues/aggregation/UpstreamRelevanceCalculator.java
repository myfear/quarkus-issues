package quarkus.issues.aggregation;

import quarkus.issues.model.Issue;

import java.util.List;

/** Compute upstream_relevance tier from enhanced fields (Section 12). */
public class UpstreamRelevanceCalculator {

    public static void computeAndSet(List<Issue> issues) {
        for (Issue issue : issues) {
            String tier = compute(issue);
            issue.setUpstream_relevance(tier);
        }
    }

    /** Returns "high", "medium", or "low". */
    public static String compute(Issue issue) {
        int points = 0;
        // Priority
        String p = issue.getPriority_label();
        if (p != null) {
            if (p.contains("urgent")) points += 3;
            else if (p.contains("high")) points += 2;
            else if (p.contains("medium")) points += 1;
        }
        // Voters (cap at 3)
        int voters = issue.getVoters() != null ? issue.getVoters() : 0;
        points += Math.min(voters / 5, 3);
        // Milestone
        if (issue.getMilestone_title() != null && !issue.getMilestone_title().isEmpty()) points += 1;
        // Assignee
        if (issue.getAssignees() != null && !issue.getAssignees().isEmpty()) points += 1;
        // Customer request
        if (Boolean.TRUE.equals(issue.getHas_customer_request())) points += 2;
        // Old open (age_days > 90)
        if (issue.getAge_days() != null && issue.getAge_days() > 90 && "open".equalsIgnoreCase(issue.getState())) points += 1;
        // Bug
        List<String> kinds = LabelBucketLogic.getLabelNames(issue, "kind/");
        if (kinds.stream().anyMatch(k -> k != null && k.toLowerCase().contains("bug"))) points += 1;

        if (points >= 6) return "high";
        if (points >= 3) return "medium";
        return "low";
    }
}
