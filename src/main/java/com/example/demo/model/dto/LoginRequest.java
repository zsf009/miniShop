package com.example.demo.model.dto;

/**
 * 登录入参，对应 POST /api/sessions 的请求体。
 *
 * <p>role 用 String 而非枚举：枚举反序列化失败会抛 HttpMessageNotReadableException
 * 被兜底成 code=500，语义错误。String 接收后在 Service 内显式校验，非法值返回 code=400。
 */
public class LoginRequest {

    private String account;
    private String password;
    private String role;

    public LoginRequest() {
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
