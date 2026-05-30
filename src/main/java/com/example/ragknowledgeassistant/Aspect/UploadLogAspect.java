package com.example.ragknowledgeassistant.Aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MemberSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.ai.document.Document;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
public class UploadLogAspect {
    @Pointcut("@annotation(com.example.ragknowledgeassistant.Aspect.UploadLog)")
    public void Pointcut(){}

    @Around("PointCut()")
    public void Log(ProceedingJoinPoint joinPoint){
        log.info("-----------开始上传文件！-----------");
        try {
            LocalTime startLocalDate = LocalTime.now();
            List<Document> doucumentList = (List<Document>) joinPoint.proceed();
            LocalTime lastLocalDate = LocalTime.now();
            Long date = ChronoUnit.SECONDS.between(startLocalDate,lastLocalDate);

            Object[] args = joinPoint.getArgs();
            MethodSignature signature = (MethodSignature)joinPoint.getSignature();
            String[] parameterNames = signature.getParameterNames();
            Long documentId = 0L;
            for(int i = 0;i<args.length;i++){
                if(parameterNames[i]=="documentId"){
                    documentId = (Long) args[i];
                }
            }
            int sum = doucumentList.stream()
                    .map(document -> document.getText())
                    .filter(text->Objects.nonNull(text))
                    .mapToInt(text->text.length())
                    .sum();

            log.info("-----------上传完毕！总字数:{},总文档数:{},文档Id:{},耗时:{}-----------",sum,doucumentList.size(),documentId,date);

        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
