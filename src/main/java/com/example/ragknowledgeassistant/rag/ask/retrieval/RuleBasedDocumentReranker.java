package com.example.ragknowledgeassistant.rag.ask.retrieval;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
public class RuleBasedDocumentReranker {

    public List<Document> rerank(String question, List<Document> candidates, int topK) {
        return candidates.stream()
                .map(document -> new ScoredDocument(document, score(question, document)))
                .sorted(Comparator.comparingDouble(ScoredDocument::score).reversed())
                .limit(topK)
                .map(scored -> {
                    scored.document().getMetadata().put("rerank_score", scored.score());
                    return scored.document();
                })
                .toList();
    }

    private double score(String question, Document document) {
        String text = normalize(document.getText());
        String fileName = normalize(String.valueOf(document.getMetadata().getOrDefault("file_name", "")));
        String channel = String.valueOf(document.getMetadata().getOrDefault("retrieval_channel", ""));
        List<String> keywords = extractKeywords(question);

        double keywordScore = 0.0;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                keywordScore += 2.0;
            }
            if (fileName.contains(keyword)) {
                keywordScore += 1.0;
            }
        }

        Object keywordScoreMetadata = document.getMetadata().get("keyword_score");
        if (keywordScoreMetadata instanceof Number number) {
            keywordScore += number.doubleValue();
        }

        double channelBoost = switch (channel) {
            case "hybrid" -> 3.0;
            case "vector" -> 1.0;
            case "keyword" -> 0.8;
            default -> 0.0;
        };
        double lengthScore = Math.min(text.length(), 1200) / 1200.0;
        return keywordScore + channelBoost + lengthScore;
    }

    private List<String> extractKeywords(String question) {
        return Arrays.stream(normalize(question).split("[\\s,.;:!?()\\[\\]{}，。；：！？（）【】《》、]+"))
                .filter(token -> token.length() >= 2)
                .distinct()
                .toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private record ScoredDocument(Document document, double score) {
    }
}
