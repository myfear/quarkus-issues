package quarkus.issues.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import quarkus.issues.aggregation.LabelBucketLogic;
import quarkus.issues.classifier.OllamaClassifier;
import quarkus.issues.config.Constants;
import quarkus.issues.config.MappingConfig;
import quarkus.issues.config.MappingLoader;
import quarkus.issues.loader.CacheLoader;
import quarkus.issues.loader.PredictionsLoader;
import quarkus.issues.model.Issue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

@Command(name = "classify_uncategorized", mixinStandardHelpOptions = true,
        description = "Classify uncategorized Quarkus issues (no area label) with Ollama.")
public class ClassifyUncategorized implements Callable<Integer> {

    @Option(names = {"--cache"}, description = "Path to quarkus-issues.json (default: reports/data/quarkus-issues.json)")
    String cachePath;

    @Option(names = {"--mapping"}, description = "Path to mapping.yaml (default: config/mapping.yaml)")
    String mappingPath;

    @Option(names = {"--predictions-out"}, defaultValue = Constants.PREDICTIONS_FILENAME, description = "Output predictions JSON path")
    String predictionsOut = Constants.PREDICTIONS_FILENAME;

    @Option(names = {"--limit"}, defaultValue = "0", description = "Limit number of issues to classify (0 = all)")
    int limit;

    @Option(names = {"--refresh-predictions"}, description = "Re-run Ollama for all uncategorized, ignore existing cache")
    boolean refreshPredictions;

    @Option(names = {"--ollama-model"}, defaultValue = "llama3.2", description = "Ollama model name")
    String ollamaModel = "llama3.2";

    @Option(names = {"--ollama-host"}, description = "Ollama host (default: http://localhost:11434 or OLLAMA_HOST)")
    String ollamaHost;

    @Override
    public Integer call() throws Exception {
        Path scriptDir = Paths.get(System.getProperty("user.dir"));
        Path cache = (cachePath != null && !cachePath.isEmpty())
                ? Paths.get(cachePath)
                : scriptDir.resolve(Constants.CACHE_FILENAME);
        Path mapping = (mappingPath != null && !mappingPath.isEmpty())
                ? Paths.get(mappingPath)
                : scriptDir.resolve(Constants.DEFAULT_MAPPING_PATH);
        Path predictionsPath = Paths.get(predictionsOut).isAbsolute()
                ? Paths.get(predictionsOut)
                : scriptDir.resolve(predictionsOut);

        if (!Files.exists(cache)) {
            System.err.println("Issues cache not found: " + cache + ". Run fetch_and_analyze first (without --no-cache).");
            return 1;
        }

        List<Issue> issues = CacheLoader.load(cache);
        MappingConfig mappingConfig = MappingLoader.load(mapping);
        List<String> allowedAreas = new ArrayList<>(mappingConfig.getProductBuckets().keySet());
        Collections.sort(allowedAreas);

        List<Issue> uncategorized = issues.stream()
                .filter(i -> LabelBucketLogic.getLabelNames(i, "area/").isEmpty())
                .collect(Collectors.toList());
        if (uncategorized.isEmpty()) {
            System.out.println("No uncategorized issues.");
            return 0;
        }

        List<Issue> toProcess = limit > 0 ? uncategorized.subList(0, Math.min(limit, uncategorized.size())) : uncategorized;

        Map<String, Map<String, Object>> predictions = new LinkedHashMap<>();
        if (!refreshPredictions && Files.exists(predictionsPath)) {
            predictions.putAll(PredictionsLoader.load(predictionsPath));
        }

        List<Issue> needPredict = toProcess.stream()
                .filter(i -> !predictions.containsKey(String.valueOf(i.getNumber())))
                .collect(Collectors.toList());
        System.out.println("Uncategorized issues: " + uncategorized.size() + " (processing " + toProcess.size() + ", need prediction: " + needPredict.size() + ")");

        String host = (ollamaHost != null && !ollamaHost.isEmpty()) ? ollamaHost : System.getenv("OLLAMA_HOST");
        if (host == null || host.isEmpty()) host = "http://localhost:11434";

        for (int i = 0; i < needPredict.size(); i++) {
            Issue issue = needPredict.get(i);
            String pred = OllamaClassifier.classifyWithOllama(
                    issue.getTitle() != null ? issue.getTitle() : "",
                    issue.getBody(),
                    allowedAreas,
                    ollamaModel,
                    host
            );
            if (pred == null) pred = "area/housekeeping";
            predictions.put(String.valueOf(issue.getNumber()), Map.of("predicted_area", pred));
            if ((i + 1) % 10 == 0) {
                System.out.println("  Classified " + (i + 1) + "/" + needPredict.size());
            }
            Thread.sleep(100);
        }

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        if (predictionsPath.getParent() != null) {
            Files.createDirectories(predictionsPath.getParent());
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(predictionsPath.toFile(), predictions);
        System.out.println("Wrote " + predictions.size() + " predictions to " + predictionsPath);
        return 0;
    }
}
