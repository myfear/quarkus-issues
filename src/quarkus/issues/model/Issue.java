package quarkus.issues.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

/** Issue POJO: base (Python-compatible) + enhanced + relevance. All new fields optional. */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Issue {
    // Base (Python-compatible)
    private int number;
    private String title;
    private String state;
    private List<Label> labels = new ArrayList<>();
    private String created_at;
    private String updated_at;
    private String html_url;
    private String predicted_area;
    private String area_source;

    // Enhanced (Section 11)
    private String closed_at;
    private String state_reason;
    private List<String> assignees;
    private String milestone_title;
    private Integer milestone_number;
    private Integer voters;           // reactions +1
    private Integer reactions_total;
    private String priority_label;    // first priority/ or severity/ label
    private Integer age_days;
    private Integer mttr_days;
    private Boolean has_customer_request;
    private String body;

    // Relevance (Section 12)
    private String pm_relevance;      // tier from mapping by bucket
    private String upstream_relevance; // computed tier or score

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public List<Label> getLabels() { return labels; }
    public void setLabels(List<Label> labels) { this.labels = labels != null ? labels : new ArrayList<>(); }
    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
    public String getUpdated_at() { return updated_at; }
    public void setUpdated_at(String updated_at) { this.updated_at = updated_at; }
    public String getHtml_url() { return html_url; }
    public void setHtml_url(String html_url) { this.html_url = html_url; }
    public String getPredicted_area() { return predicted_area; }
    public void setPredicted_area(String predicted_area) { this.predicted_area = predicted_area; }
    public String getArea_source() { return area_source; }
    public void setArea_source(String area_source) { this.area_source = area_source; }
    public String getClosed_at() { return closed_at; }
    public void setClosed_at(String closed_at) { this.closed_at = closed_at; }
    public String getState_reason() { return state_reason; }
    public void setState_reason(String state_reason) { this.state_reason = state_reason; }
    public List<String> getAssignees() { return assignees; }
    public void setAssignees(List<String> assignees) { this.assignees = assignees; }
    public String getMilestone_title() { return milestone_title; }
    public void setMilestone_title(String milestone_title) { this.milestone_title = milestone_title; }
    public Integer getMilestone_number() { return milestone_number; }
    public void setMilestone_number(Integer milestone_number) { this.milestone_number = milestone_number; }
    public Integer getVoters() { return voters; }
    public void setVoters(Integer voters) { this.voters = voters; }
    public Integer getReactions_total() { return reactions_total; }
    public void setReactions_total(Integer reactions_total) { this.reactions_total = reactions_total; }
    public String getPriority_label() { return priority_label; }
    public void setPriority_label(String priority_label) { this.priority_label = priority_label; }
    public Integer getAge_days() { return age_days; }
    public void setAge_days(Integer age_days) { this.age_days = age_days; }
    public Integer getMttr_days() { return mttr_days; }
    public void setMttr_days(Integer mttr_days) { this.mttr_days = mttr_days; }
    public Boolean getHas_customer_request() { return has_customer_request; }
    public void setHas_customer_request(Boolean has_customer_request) { this.has_customer_request = has_customer_request; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getPm_relevance() { return pm_relevance; }
    public void setPm_relevance(String pm_relevance) { this.pm_relevance = pm_relevance; }
    public String getUpstream_relevance() { return upstream_relevance; }
    public void setUpstream_relevance(String upstream_relevance) { this.upstream_relevance = upstream_relevance; }

    public static class Label {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
