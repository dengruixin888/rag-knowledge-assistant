package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Component
public class TikaParser implements DocumentParser{
    @Override
    public Boolean isType(MultipartFile file) {
        return true;
    }
    @Override
    public List<Document> parser(MultipartFile file, Long kbId, String fileId) throws IOException {
        Resource resource = file.getResource();
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(resource);
        List<Document> documents = tikaDocumentReader.get();
        String source = resource.getURL().toString();
        int i=0;
        for(Document document:documents){
            document.getMetadata().put("kb_id",kbId);
            document.getMetadata().put("file_id",fileId);
            document.getMetadata().put("file_name",file.getOriginalFilename());
            document.getMetadata().put("file_type","file");
            document.getMetadata().put("source",source);
            document.getMetadata().put("page_number",i+1);
            i++;
        }
        return documents;
    }
}
