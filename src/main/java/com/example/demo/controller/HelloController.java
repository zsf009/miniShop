package com.example.demo.controller;

import com.example.demo.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查 / 测试接口。
 */
@RestController
public class HelloController {

    /**
     * 简单的健康检查接口
     * GET /hello
     */
    @GetMapping("/hello")
    public Result<String> sayHello() {
        return Result.success("Hello Spring Boot!");
    }
}
