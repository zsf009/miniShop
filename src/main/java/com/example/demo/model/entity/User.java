package com.example.demo.model.entity;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库表 `user`。
 * 字段由 MyBatis 经无参构造 + setter 映射（下划线列名自动转驼峰）。
 * 时间字段由数据库默认值维护，仅作读取，不对外暴露给 DTO。
 */
public class User {

    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User() {
    }

    /**
     * 业务字段构造器。
     * 时间字段由数据库维护，不在此赋值。
     */
    public User(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
