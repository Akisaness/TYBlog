package com.typroject.tyblogserver.controller;

import com.typroject.tyblogapi.dto.LoginDTO;
import com.typroject.tyblogcore.result.Result;
import com.typroject.tyblogcore.util.JwtUtil;
import com.typroject.tyblogserver.service.IUserService;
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
    private final IUserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        Map<String, String> claims = new HashMap<>();
        claims.put("username", loginDTO.getUsername());
        String token = JwtUtil.createToken(claims);

        // 获取用户角色
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("role", role);  // ROLE_ADMIN 或 ROLE_USER

        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody LoginDTO loginDTO) {
        userService.register(loginDTO);
        return Result.success();
    }
}