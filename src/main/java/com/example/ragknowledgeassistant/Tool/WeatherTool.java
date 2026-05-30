package com.example.ragknowledgeassistant.Tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class WeatherTool {
    record Request(
            String city
    ){}
    record Response(
            String CityMessage
    ){}

    //简单参数工具
    @Tool(description = "天气查询工具，根据城市名查询指定城市的天气")
    public Response WeatherTool(Request request){
        if("郑州".equals(request.city)){
            Response response = new Response("温度：25%，天气：阴");
            return response;
        }
        return new Response("暂无该城市天气");
    }
    //复杂参数工具
    record Grade(
            String name,
            String age,
            String gender
    ){};
    @Tool(description = "学生查询工具，根据学生的姓名、年龄、性别，查总分成绩")
    public String GradeTotal(Grade grade){
        if("李四".equals(grade.name)&&"12".equals(grade.age)&&"男".equals(grade.gender())){
            return "总分：121";
        }
        return "没有查到该学生的总成绩！";
    }
    //返回对象工具
    record GradeAny(
            String name,
            String age,
            String gender
    ){};
    record GradeRequest(
            Integer China,
            Integer Math,
            Integer English,
            String Remarks
    ){};
    @Tool(description = "学生查询工具，根据学生的姓名、年龄、性别，查各科目成绩")
    public GradeRequest GradeAny(Grade grade){
        if("李四".equals(grade.name)&&"12".equals(grade.age)&&"男".equals(grade.gender())){
            return new GradeRequest(121,115,132,"学生:"+grade.name());
        }
        return new GradeRequest(null,null,null,"没有查到该学生的信息");
    }
}
