package quarkus.issues.client;

import quarkus.issues.model.Issue;
import org.kohsuke.github.GHIssue;
import org.kohsuke.github.GHIssueState;
import org.kohsuke.github.GitHub;
import org.kohsuke.github.GHRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GitHubClient {

    public static List<Issue> fetchIssues(String state) throws IOException {
        String token = System.getenv("GITHUB_TOKEN");
        if (token == null) token = System.getenv("GH_TOKEN");
        GitHub github = (token != null && !token.isEmpty())
                ? GitHub.connectUsingOAuth(token)
                : GitHub.connectAnonymously();
        GHRepository repo = github.getRepository("quarkusio/quarkus");
        GHIssueState issueState = "closed".equalsIgnoreCase(state)
                ? GHIssueState.CLOSED
                : "all".equalsIgnoreCase(state)
                ? GHIssueState.ALL
                : GHIssueState.OPEN;

        List<Issue> issues = new ArrayList<>();
        for (GHIssue gh : repo.getIssues(issueState)) {
            if (gh.isPullRequest()) continue;
            Issue issue = toIssue(gh);
            issues.add(issue);
        }
        return issues;
    }

    private static Issue toIssue(GHIssue gh) throws IOException {
        Issue issue = new Issue();
        issue.setNumber(gh.getNumber());
        issue.setTitle(gh.getTitle() != null ? gh.getTitle() : "");
        issue.setState(gh.getState() != null ? gh.getState().toString().toLowerCase() : "");
        issue.setHtml_url(gh.getHtmlUrl() != null ? gh.getHtmlUrl().toString() : "");
        if (gh.getCreatedAt() != null) {
            issue.setCreated_at(gh.getCreatedAt().toString());
        }
        if (gh.getUpdatedAt() != null) {
            issue.setUpdated_at(gh.getUpdatedAt().toString());
        }
        List<Issue.Label> labels = new ArrayList<>();
        gh.getLabels().forEach(l -> {
            Issue.Label lab = new Issue.Label();
            lab.setName(l.getName());
            labels.add(lab);
        });
        issue.setLabels(labels);

        try {
            if (gh.getClosedAt() != null) {
                issue.setClosed_at(gh.getClosedAt().toString());
            }
        } catch (Exception ignored) {}
        try {
            List<String> assignees = new ArrayList<>();
            gh.getAssignees().forEach(u -> assignees.add(u.getLogin()));
            issue.setAssignees(assignees);
        } catch (Exception ignored) {}
        try {
            if (gh.getMilestone() != null) {
                issue.setMilestone_title(gh.getMilestone().getTitle());
                issue.setMilestone_number(gh.getMilestone().getNumber());
            }
        } catch (Exception ignored) {}
        try {
            if (gh.getBody() != null) {
                issue.setBody(gh.getBody().length() > 2000 ? gh.getBody().substring(0, 2000) : gh.getBody());
            }
        } catch (Exception ignored) {}

        String priorityLabel = labels.stream()
                .map(Issue.Label::getName)
                .filter(n -> n != null && (n.startsWith("priority/") || n.startsWith("severity/")))
                .findFirst()
                .orElse(null);
        issue.setPriority_label(priorityLabel);

        boolean hasCustomerRequest = labels.stream()
                .map(Issue.Label::getName)
                .anyMatch(n -> n != null && (n.toLowerCase().contains("customer-request") || n.toLowerCase().contains("customer request")));
        issue.setHas_customer_request(hasCustomerRequest);

        return issue;
    }
}
