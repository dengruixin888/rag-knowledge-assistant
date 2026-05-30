package com.example.ragknowledgeassistant.Controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

@RestController
@RequestMapping("/Json")
public class StructureAiController {


    private ChatClient.Builder builder;
    private ChatClient client;
    private Validator validator;

    //性别枚举
    private enum OrderStatus {
        MAN,
        WOMEN,
    }
    //JSON Scheme
    String Schema = """
            {
            "type":"object",
            "properties":{
                    "name":{
                        "type":"string"
                        "description":"用户名称"
                    },
                    "age":{
                        "type":"int"
                        "description":"用户年龄"
                    },
                    "city":{
                        "type":"string"
                        "description":"用户城市"
                    },
                    "gender":{
                        "type":"string"
                        "description":"用户性别"
                    }
                }
                "required":["name","gender"]
            }
            """;
    //System prompt
    String SystemPrompt = """
                       你是一个严格的信息抽取器。
                       要求：
                       1. 只从用户提供的文本中抽取信息。
                       2. 不要编造不存在的信息。
                       3. 如果字段无法确定，请返回 null。
                       4. 只返回 JSON。
                       5. 不要输出 Markdown。
                       6. 不要输出解释。
                        
                        你只能输出JSON数组，不能输出解释和Markdown.
                        ---
                        JSON Scheme:
                        {Scheme}
                        ---
                        gender属性只能是以下值之一：
                        MAN,WOMEN
                        ---
                        如果某个字段无法从文本中确定，请返回 null。
                        不要编造信息。
                        ---
                        """;
    //初始化工具
    public StructureAiController(ChatClient.Builder builder,Validator validator){
        this.client = builder
                .defaultSystem(u->u.text(SystemPrompt).param("Scheme",Schema))
                .defaultAdvisors()
                .build();
        this.validator = validator;
    }

    //返回体
    record Response(
            @NotNull(message = "姓名不能为空")
            String name,

            @Min(value = 18,message = "不得小于18岁")
            @Max(value = 65,message = "不得大于65岁")
            String age,

            @NotNull(message = "城市不能为空")
            String city,

            @NotNull(message = "性别不能为空")
            String gender
    ){}

    //对话接口
    @PostMapping("/chat")
    public Response chat(@RequestParam String message){
        Response message1 = client.prompt()
                .user(u -> u.text("""
                        以下是用户信息：
                        {message}
                        请抽取以下字段：
                        - name: 用户姓名
                        - age: 用户年龄，整数
                        - city: 用户城市
                        """).param("message", message))
                .call()
                .entity(new ParameterizedTypeReference<>() {
                });
        validate(message1);
        return message1;
    }

    //参数检验
    public void validate(Response message){
        Set<ConstraintViolation<Response>> constraintViolations = validator.validate(message);
        if(!constraintViolations.isEmpty()){
            throw new IllegalArgumentException("参数不合法");
        }
    }
}
