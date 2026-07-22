package com.typroject.tyblogserver.controller;

import com.typroject.tyblogcore.exception.BusinessException;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogcore.result.ResultCode;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/success")
    public Result<String> success() {
        return Result.success("Hello TYblog!");
    }

    @GetMapping("/error")
    public Result<Void> error() {
        throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
    }

    @GetMapping("/exception")
    public Result<Void> exception() {
        int i = 1 / 0;
        return Result.success();
    }

    @GetMapping("/encode")
    public String encode(@RequestParam String password) {
        return new BCryptPasswordEncoder().encode(password);
    }
}