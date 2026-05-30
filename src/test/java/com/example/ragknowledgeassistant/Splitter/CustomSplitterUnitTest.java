package com.example.ragknowledgeassistant.Splitter;

import com.example.ragknowledgeassistant.rag.Splitter.CustomSplitter;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomSplitterUnitTest {

    private final CustomSplitter customSplitter = new CustomSplitter();

    @Test
    void shouldNotCreateEmptyChunkWhenTextEndsOnChunkBoundary() {
        Document document = new Document("abcd", Map.of("file_id", "file-1"));

        List<Document> chunks = customSplitter.documentSplitter(List.of(document), 2, 0);

        assertThat(chunks).extracting(Document::getText).containsExactly("ab", "cd");
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.getText()).isNotEmpty());
    }

    @Test
    void shouldRejectOverlapGreaterThanOrEqualToChunkSize() {
        Document document = new Document("abcd", Map.of("file_id", "file-1"));

        assertThatThrownBy(() -> customSplitter.documentSplitter(List.of(document), 2, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("overlap must be less than chunkSize");
    }

    @Test
    void shouldCopyMetadataAndKeepChunkIndexIndependent() {
        Document document = new Document("abcdef", Map.of("file_id", "file-1"));

        List<Document> chunks = customSplitter.documentSplitter(List.of(document), 3, 1);

        assertThat(chunks).extracting(Document::getText).containsExactly("abc", "cde", "ef");
        assertThat(chunks).extracting(chunk -> chunk.getMetadata().get("chunk_index")).containsExactly(0, 1, 2);
        assertThat(document.getMetadata()).doesNotContainKey("chunk_index");

        chunks.get(0).getMetadata().put("marker", "first");

        assertThat(chunks.get(1).getMetadata()).doesNotContainKey("marker");
        assertThat(chunks.get(2).getMetadata()).doesNotContainKey("marker");
    }
}
