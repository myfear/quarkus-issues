package quarkus.issues.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Mapping YAML: product_buckets (area -> bucket) and optional pm_relevance (bucket -> tier). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MappingConfig {
    @JsonProperty("product_buckets")
    private Map<String, String> productBuckets = new HashMap<>();

    @JsonProperty("pm_relevance")
    private Map<String, String> pmRelevance = new HashMap<>();

    public Map<String, String> getProductBuckets() {
        return productBuckets != null ? productBuckets : Collections.emptyMap();
    }
    public void setProductBuckets(Map<String, String> productBuckets) {
        this.productBuckets = productBuckets != null ? productBuckets : new HashMap<>();
    }
    public Map<String, String> getPmRelevance() {
        return pmRelevance != null ? pmRelevance : Collections.emptyMap();
    }
    public void setPmRelevance(Map<String, String> pmRelevance) {
        this.pmRelevance = pmRelevance != null ? pmRelevance : new HashMap<>();
    }

    /** PM relevance tier for a bucket; default if not in map. */
    public String getPmRelevanceForBucket(String bucket) {
        if (bucket == null) return Constants.DEFAULT_PM_RELEVANCE;
        return getPmRelevance().getOrDefault(bucket, Constants.DEFAULT_PM_RELEVANCE);
    }
}
