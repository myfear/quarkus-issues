package quarkus.issues.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import quarkus.issues.model.CachePayload;
import quarkus.issues.model.Issue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CacheLoader {
    private static final ObjectMapper MAPPER = JsonMapper.builder().build();

    public static List<Issue> load(Path cachePath) {
        if (cachePath == null || !Files.exists(cachePath)) {
            return new ArrayList<>();
        }
        try {
            String raw = Files.readString(cachePath);
            Object parsed = MAPPER.readValue(raw, Object.class);
            if (parsed instanceof List) {
                @SuppressWarnings("unchecked")
                List<Issue> list = MAPPER.convertValue(parsed, MAPPER.getTypeFactory().constructCollectionType(List.class, Issue.class));
                return list != null ? list : new ArrayList<>();
            }
            CachePayload payload = MAPPER.readValue(raw, CachePayload.class);
            return payload != null && payload.getIssues() != null ? payload.getIssues() : new ArrayList<>();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load cache from " + cachePath, e);
        }
    }

    public static void save(Path cachePath, List<Issue> issues) {
        try {
            CachePayload payload = new CachePayload();
            payload.setIssues(issues);
            payload.setFetchedAt(DateTimeFormatter.ISO_INSTANT.format(Instant.now().atOffset(ZoneOffset.UTC)));
            Files.createDirectories(cachePath.getParent());
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(cachePath.toFile(), payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save cache to " + cachePath, e);
        }
    }
}
