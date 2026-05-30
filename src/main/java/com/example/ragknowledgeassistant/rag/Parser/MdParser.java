package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Component
public class MdParser implements DocumentParser{
    @Override
    public Boolean isType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        String type = fileName.substring(fileName.lastIndexOf(".") + 1);
        return "md".equalsIgnoreCase(type) || "markdown".equalsIgnoreCase(type);
    }
    @Override
    public List<Document> parser(MultipartFile file, Long kbId, String fileId) throws IOException {
        Resource resource = file.getResource();
        MarkdownDocumentReaderConfig markdownDocumentReaderConfig = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(true)
                .withIncludeBlockquote(true)
                .withAdditionalMetadata("source",resource.getFilename())
                .build();
        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource.getURL().toString(),markdownDocumentReaderConfig);

        List<Document> documents = markdownDocumentReader.get();
        String source = resource.getURL().toString();
        int i=0;
        for(Document document:documents){
            document.getMetadata().put("kb_id",kbId);
            document.getMetadata().put("file_id",fileId);
            document.getMetadata().put("file_name",file.getOriginalFilename());
            document.getMetadata().put("file_type","md");
            document.getMetadata().put("source",source);
            document.getMetadata().put("page_number",i+1);
            i++;
        }
        return documents;
    }
}
