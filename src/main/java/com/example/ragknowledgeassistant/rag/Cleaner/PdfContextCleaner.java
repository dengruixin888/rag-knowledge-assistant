package com.example.ragknowledgeassistant.rag.Cleaner;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component("pdfDocumentCleaner")
public class PdfContextCleaner implements Cleaner{
    @Override
    public List<Document> cleaner(List<Document> documents) {
        List<Document> documentList = new ArrayList<>();
        for(Document document:documents){
            String text = document.getText();
            if(text.isEmpty()){
                continue;
            }
            String context = DocumentClear(text);
            if(context.isEmpty()){
                continue;
            }
            Document document1 = new Document(context,document.getMetadata());
            documentList.add(document1);

        }
        return documentList;
    }

    private String DocumentClear(String text){
        return text
                // 去除不可见控制字符
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")
                // 统一换行符
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                // 去除行首行尾空格
                .replaceAll("(?m)^[ \\t]+|[ \\t]+$", "")
                // 多个空行压缩为最多两个换行
                .replaceAll("\\n{3,}", "\n\n")
                // 多个空格压缩为一个
                .replaceAll("[ \\t]{2,}", " ")
                .trim();
    }

    public void Debug(List<Document> documents,List<Document>  documents1) {
        System.out.println("----------清洗前：-------");
        int i = 1;
        for(Document document:documents){
            System.out.printf("第%d页内容：%n",i);
            System.out.println(document.getText());
            System.out.println(document.getMetadata().toString());
            i++;
        }
        System.out.println("----------清洗前：-------");
        i=1;
        System.out.println("-----------清洗后：------");
        for(Document document:documents1){
            System.out.printf("第%d页内容：%n",i);
            System.out.println(document.getText());
            System.out.println(document.getMetadata().toString());
            i++;
        }
        System.out.println("-----------------------");
    }
}
