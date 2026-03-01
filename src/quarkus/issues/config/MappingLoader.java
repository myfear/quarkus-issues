package quarkus.issues.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class MappingLoader {
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    public static MappingConfig load(Path mappingPath) {
        if (mappingPath == null || !Files.exists(mappingPath)) {
            return new MappingConfig();
        }
        try {
            String raw = Files.readString(mappingPath);
            MappingConfig config;
            String suffix = mappingPath.getFileName().toString();
            if (suffix.endsWith(".yaml") || suffix.endsWith(".yml")) {
                config = YAML_MAPPER.readValue(raw, MappingConfig.class);
            } else {
                config = JSON_MAPPER.readValue(raw, MappingConfig.class);
            }
            return config != null ? config : new MappingConfig();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load mapping from " + mappingPath, e);
        }
    }

    /** Area -> bucket map (for compatibility). */
    public static Map<String, String> loadProductBuckets(Path mappingPath) {
        return load(mappingPath).getProductBuckets();
    }
}
