package com.example.ragknowledgeassistant.rag.ask.citation;

import com.example.ragknowledgeassistant.rag.ask.dto.RagSourceResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CitationExtractor {

    private static final Pattern CITATION_PATTERN = Pattern.compile("\\[(\\d+)]");

    public List<RagSourceResponse> builder(String answer, List<RagSourceResponse> sourceList) {
        Set<Integer> citedIndices = extractCitationNumbers(answer);
        List<RagSourceResponse> cited = new ArrayList<>();

        for (Integer index : citedIndices) {
            if (index >= 0 && index < sourceList.size()) {
                RagSourceResponse source = sourceList.get(index);
                source.setCited(true);
                cited.add(source);
            }
        }
        return cited;
    }

    public List<Integer> markCited(String answer, List<RagSourceResponse> sourceList) {
        sourceList.forEach(source -> source.setCited(false));
        Set<Integer> citedIndices = extractCitationNumbers(answer);
        List<Integer> invalidCitationNumbers = new ArrayList<>();

        for (Integer index : citedIndices) {
            if (index >= 0 && index < sourceList.size()) {
                sourceList.get(index).setCited(true);
            } else {
                invalidCitationNumbers.add(index);
            }
        }
        return invalidCitationNumbers;
    }

    public long citedCount(List<RagSourceResponse> sourceList) {
        return sourceList.stream()
                .filter(source -> Boolean.TRUE.equals(source.getCited()))
                .count();
    }

    private Set<Integer> extractCitationNumbers(String answer) {
        Matcher matcher = CITATION_PATTERN.matcher(answer == null ? "" : answer);
        Set<Integer> citedIndices = new LinkedHashSet<>();
        while (matcher.find()) {
            citedIndices.add(Integer.parseInt(matcher.group(1)));
        }
        return citedIndices;
    }
}
