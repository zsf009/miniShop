package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.model.dto.LoginRequest;
import com.example.demo.model.dto.SessionDTO;
import com.example.demo.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录态 Controller。
 * 只负责接收请求、调用 Service、返回结果，不包含业务逻辑。
 *
 * <p>只有「建立登录态」一个接口：退出登录由前端清除本地登录态完成，
 * 服务端不保存会话状态，无需对应接口。
 */
@RestController
@RequestMapping("/minishop/sessions")
public class SessionController {

    private final AuthService authService;

    public SessionController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 登录
     * POST /api/sessions
     */
    @PostMapping
    public Result<SessionDTO> login(@RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }
}
