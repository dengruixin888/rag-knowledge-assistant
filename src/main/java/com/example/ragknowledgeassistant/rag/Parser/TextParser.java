package com.example.ragknowledgeassistant.rag.Parser;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class TextParser implements DocumentParser{
    @Override
    public Boolean isType(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if(!fileName.isEmpty()){
            String type = fileName.substring(fileName.lastIndexOf(".")+1);
            if("txt".equals(type)){
                return true;
            }
        }
        return false;
    }
    @Override
    public List<Document> parser(MultipartFile file, Long kbId, String fileId) throws IOException {
        Resource resource = file.getResource();
        TextReader textReader = new TextReader(resource);
        textReader.setCharset(StandardCharsets.UTF_8);

        List<Document> documents = textReader.get();
        String source = resource.getURL().toString();
        int i=0;
        for(Document document:documents){
            document.getMetadata().put("kb_id",kbId);
            document.getMetadata().put("file_id",fileId);
            document.getMetadata().put("file_name",file.getOriginalFilename());
            document.getMetadata().put("file_type","txt");
            document.getMetadata().put("source",source);
            document.getMetadata().put("page_number",i+1);
            i++;
        }
        return documents;
    }
}
