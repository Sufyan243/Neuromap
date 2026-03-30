package utils;

import java.util.*;

public class EmotionAnalyzer {

    private static final Map<String, String> emotionKeywords = new LinkedHashMap<>();

    static {
        // Using LinkedHashMap to preserve priority
        emotionKeywords.put("happy", "joy");
        emotionKeywords.put("excited", "joy");
        emotionKeywords.put("sad", "sadness");
        emotionKeywords.put("depressed", "sadness");
        emotionKeywords.put("angry", "anger");
        emotionKeywords.put("furious", "anger");
        emotionKeywords.put("fear", "fear");
        emotionKeywords.put("scared", "fear");
        emotionKeywords.put("surprised", "surprise");
        emotionKeywords.put("shocked", "surprise");
    }

    public static String detectEmotion(String text) {
        text = text.toLowerCase();

        Set<String> foundEmotions = new LinkedHashSet<>();

        for (Map.Entry<String, String> entry : emotionKeywords.entrySet()) {
            if (text.contains(entry.getKey())) {
                foundEmotions.add(entry.getValue());
            }
        }

        if (foundEmotions.isEmpty()) return "neutral";

       
        if (foundEmotions.size() == 1) return foundEmotions.iterator().next();

       System.out.println("Detected emotions: " + foundEmotions);

        return foundEmotions.iterator().next();

 
    }
}
