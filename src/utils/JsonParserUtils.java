package utils;

import com.google.gson.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper for parsing API JSON responses into a list of idea strings.
 */
public class JsonParserUtils {

    /**
     * Extract bullet-like lines from OpenAI chat-completion JSON.
     *
     * @param jsonResponse JSON string from OpenAI chat completion
     * @return List of extracted ideas
     */
    public static List<String> extractIdeasFromChatCompletion(String jsonResponse) {
        List<String> ideas = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
            String content = root.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            for (String line : content.split("\\R")) {
                String cleaned = line.replaceAll("^[0-9+\\-.)\\s]*", "").trim();
                if (!cleaned.isEmpty()) ideas.add(cleaned);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse OpenAI chat-completion response: " + e.getMessage());
        }
        return ideas;
    }

    /**
     * Extract bullet-like lines from Gemini JSON response.
     *
     * @param jsonResponse raw JSON from the Gemini API
     * @return list of idea titles
     */
    public static List<String> extractIdeasFromGemini(String jsonResponse) {
        List<String> ideas = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
            if (!root.has("candidates")) {
                throw new IllegalArgumentException("No candidates found in response: " + jsonResponse);
            }

            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates.size() > 0) {
                JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                JsonObject content = firstCandidate.getAsJsonObject("content");
                JsonArray parts = content.getAsJsonArray("parts");

                if (parts != null && parts.size() > 0) {
                    String text = parts.get(0).getAsJsonObject().get("text").getAsString();

                    for (String line : text.split("\\R")) {
                        String cleaned = line.replaceAll("^[0-9+\\-•.)\\s]*", "").trim();
                        if (!cleaned.isEmpty()) ideas.add(cleaned);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Gemini response: " + e.getMessage());
        }
        return ideas;
    }

    /**
     * Extract bullet-like lines from Hugging Face text generation JSON response.
     *
     * @param jsonResponse raw JSON from the Hugging Face Inference API
     * @return list of idea titles
     */
    public static List<String> extractIdeasFromHuggingFace(String jsonResponse) {
        List<String> ideas = new ArrayList<>();
        try {
            JsonElement parsed = JsonParser.parseString(jsonResponse);
            if (!parsed.isJsonArray()) {
                throw new IllegalArgumentException("Expected JSON array but found: " + parsed);
            }

            JsonArray root = parsed.getAsJsonArray();
            if (root.size() == 0) return ideas;

            JsonObject firstObj = root.get(0).getAsJsonObject();
            if (!firstObj.has("generated_text")) {
                throw new IllegalArgumentException("No 'generated_text' field found in response: " + firstObj);
            }

            String generatedText = firstObj.get("generated_text").getAsString();
            // Split by new lines, commas, or bullet points
            for (String line : generatedText.split("\\R|,|•")) {
                String cleaned = line.replaceAll("^[0-9+\\-•.)\\s]*", "").trim();
                if (!cleaned.isEmpty()) ideas.add(cleaned);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Hugging Face response JSON: " + e.getMessage());
        }
        return ideas;
    }
}
