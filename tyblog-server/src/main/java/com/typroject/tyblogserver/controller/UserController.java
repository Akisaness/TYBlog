package com.typroject.tyblogserver.controller;

import com.typroject.tyblogapi.dto.LoginDTO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogcore.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationManager authenticationManager;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        Map<String, String> claims = new HashMap<>();
        claims.put("username", loginDTO.getUsername());
        String token = JwtUtil.createToken(claims);

        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }
}