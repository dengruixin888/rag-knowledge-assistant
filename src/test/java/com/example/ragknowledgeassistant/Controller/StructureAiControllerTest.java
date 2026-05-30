package com.example.ragknowledgeassistant.Controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Manual integration test: calls configured chat model and requires full application context.")
class StructureAiControllerTest {

    @Autowired
    private StructureAiController structureAiController;

    @Test
    void chat() {
        String s = "我叫小明，今年19岁了，住在北京;我叫小李，今年22岁了，住在上海;我叫小白，今年20岁了，住在杭州";
        StructureAiController.Response responses = structureAiController.chat(s);
//        for (StructureAiController.Response response:responses) {
            System.out.printf(responses.name());
            System.out.printf(responses.age());
            System.out.printf(responses.city());
//        }
    }
}
