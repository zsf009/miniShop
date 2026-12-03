package com.example.demo.model.entity;

import java.time.LocalDateTime;

/**
 * 账号实体，对应数据库表 `account`。
 * 字段由 MyBatis 经无参构造 + setter 映射（下划线列名自动转驼峰）。
 *
 * <p>⚠️ 含明文 password 字段，**绝不能作为接口返回值**。
 * 对外一律经 {@link com.example.demo.model.converter.AccountConverter} 转成
 * {@link com.example.demo.model.dto.SessionDTO}，由 Converter 负责剔除密码。
 */
public class Account {

    /** 角色取值：老板 */
    public static final String ROLE_OWNER = "OWNER";

    /** 角色取值：消费者 */
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    private Long id;
    private String accountName;
    private String password;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Account() {
    }

    /** 是否老板账号 */
    public boolean isOwner() {
        return ROLE_OWNER.equals(role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
