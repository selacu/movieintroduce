package com.example.filmrcs.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/log-demo")
public class LogDemoController {

    @GetMapping("/test")
    public String testLogLevels() {
        log.trace("这是一条 TRACE 级别的日志");
        log.debug("这是一条 DEBUG 级别的日志");
        log.info("这是一条 INFO 级别的日志");
        log.warn("这是一条 WARN 级别的日志");
        log.error("这是一条 ERROR 级别的日志");
        
        try {
            int result = 10 / 0;
        } catch (Exception e) {
            log.error("发生异常：", e);
        }
        
        return "日志测试完成，请查看控制台和日志文件";
    }
}