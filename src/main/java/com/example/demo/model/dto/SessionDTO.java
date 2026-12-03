package com.example.demo.model.dto;

/**
 * 登录成功后返回的登录态，对应 POST /api/sessions 的响应 data。
 *
 * <p>**不含密码字段**，密码在 Converter 层即被剔除，不依赖序列化配置。
 * 前端保存 accountId 后用于摊位接口的路径参数。
 */
public class SessionDTO {

    private Long accountId;
    private String account;
    private String role;

    public SessionDTO() {
    }

    public SessionDTO(Long accountId, String account, String role) {
        this.accountId = accountId;
        this.account = account;
        this.role = role;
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
}
