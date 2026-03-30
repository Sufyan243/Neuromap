package services;

import com.google.gson.*;
import utils.JsonParserUtils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Calls the Hugging Face Inference API to fetch related ideas.
 */
public class AIService {

    // Replace with your actual Hugging Face API key
    private static final String API_KEY = System.getenv().getOrDefault("HF_API_KEY", "<your-huggingface-api-key>");

    // Updated endpoint using distilgpt2 model (supports inference)
private static final String ENDPOINT = "https://api-inference.huggingface.co/models/text-generation";

    /**
     * Fetch 3–5 related ideas for the given topic using Hugging Face API.
     *
     * @param topic Topic text
     * @return List of related ideas
     * @throws IOException On API/network error
     */
    public static List<String> fetchRelatedIdeas(String topic) throws IOException {
        String prompt = "Give me 5 short, distinct concepts most closely related to: " + topic;

        // Build request payload: Hugging Face expects {"inputs": "prompt text"}
        JsonObject payload = new JsonObject();
        payload.addProperty("inputs", prompt);

        System.out.println("DEBUG: Sending Hugging Face Payload: " + payload);

        URL url = new URL(ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        System.out.println("DEBUG: HTTP Response Code: " + responseCode);

        InputStream inputStream = (responseCode >= 200 && responseCode < 300) ?
                conn.getInputStream() : conn.getErrorStream();

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) response.append(line);
        }

        System.out.println("DEBUG: Raw Hugging Face Response: " + response);

        // Parse and extract ideas from Hugging Face response
        // The HF text generation response is usually a JSON array of objects with a "generated_text" field
        return JsonParserUtils.extractIdeasFromHuggingFace(response.toString());
    }
}
