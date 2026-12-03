package com.example.demo.model.dto;

/**
 * 登录成功后返回的登录态，对应 POST /api/sessions 的响应 data。
 *
 * <p>**不含密码字段**，密码在 Converter 层即被剔除，不依赖序列化配置。
 *
 * <p>前端保存 token 后，调用需要登录的接口时放进 {@code Authorization: Bearer <token>} 头。
 * accountId 与 account 仅供前端展示和路由判断使用，**服务端不再从客户端接收身份** ——
 * 身份一律从 token 解析。
 */
public class SessionDTO {

    private Long accountId;
    private String account;
    private String role;
    private String token;

    public SessionDTO() {
    }

    public SessionDTO(Long accountId, String account, String role, String token) {
        this.accountId = accountId;
        this.account = account;
        this.role = role;
        this.token = token;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
