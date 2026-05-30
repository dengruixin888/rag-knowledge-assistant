package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Component
public class PdfParser implements DocumentParser{
    @Override
    public Boolean isType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String type = fileName.substring(fileName.lastIndexOf(".")+1);

        if("pdf".equals(type)){
            return true;
        }
        return false;
    }

    @Override
    public List<Document> parser(MultipartFile file, Long kbId, String fileId) throws IOException {
        Resource resource = file.getResource();
        PagePdfDocumentReader DocumentReader = new PagePdfDocumentReader(
                resource,
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(
                                ExtractedTextFormatter.builder()
                                        .build()
                        )
                        .build()
        );

        List<Document> documents = DocumentReader.get();
        String source = resource.getURL().toString();
        int i = 0;
        for(Document document:documents){
            document.getMetadata().put("kb_id",kbId);
            document.getMetadata().put("file_id",fileId);
            document.getMetadata().put("file_name",file.getOriginalFilename());
            document.getMetadata().put("file_type","pdf");
            document.getMetadata().put("source",source);
            document.getMetadata().put("page_number",i+1);
            i++;
        }
        return documents;
    }
}
