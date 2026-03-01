package quarkus.issues.classifier;

import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.chat.ChatModel;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OllamaClassifier {

    private static final Pattern AREA_LABEL = Pattern.compile("(area/[a-zA-Z0-9\\-]+)");

    public static String classifyWithOllama(String title, String body, List<String> allowedAreas,
                                            String modelName, String baseUrl) {
        ChatModel model = OllamaChatModel.builder()
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.0)
                .build();
        String areasList = String.join(", ", allowedAreas);
        StringBuilder userContent = new StringBuilder();
        userContent.append("List of valid area labels: ").append(areasList).append("\n\n");
        userContent.append("Issue title: ").append(title).append("\n");
        if (body != null && !body.isEmpty()) {
            String snippet = body.length() > 500 ? body.substring(0, 500) + "…" : body;
            userContent.append("\nFirst part of body:\n").append(snippet).append("\n");
        }
        userContent.append("\nWhich single area label fits this issue best? Reply with only the label, e.g. area/arc.");

        String systemContent = "You are a classifier for Quarkus GitHub issues. Reply with exactly one area label from the list. No explanation, only the label.";

        try {
            String fullPrompt = systemContent + "\n\n" + userContent.toString();
            String text = model.chat(fullPrompt);
            return parseAreaFromResponse(text, allowedAreas);
        } catch (Exception e) {
            System.err.println("  Ollama error: " + e.getMessage());
            return null;
        }
    }

    static String parseAreaFromResponse(String text, List<String> allowedAreas) {
        if (text == null || text.isBlank()) return null;
        String firstLine = text.strip().split("\n")[0].strip();
        if (allowedAreas.contains(firstLine)) return firstLine;
        Matcher m = AREA_LABEL.matcher(firstLine);
        if (m.find()) {
            String label = m.group(1);
            if (allowedAreas.contains(label)) return label;
        }
        return null;
    }
}
