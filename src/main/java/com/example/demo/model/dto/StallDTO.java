package com.example.demo.model.dto;

import java.time.LocalDateTime;

/**
 * 摊位对外结构。
 *
 * <p>updatedAt 序列化为 ISO-8601 字符串（如 2026-12-03T09:26:01.123），
 * 摊位列表的倒序排列依赖该字段，前端类型声明为 string。
 */
public class StallDTO {

    private Long id;
    private Long ownerId;
    private String stallName;
    private String mainBusiness;
    private LocalDateTime updatedAt;

    public StallDTO() {
    }

    public StallDTO(Long id, Long ownerId, String stallName, String mainBusiness, LocalDateTime updatedAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.stallName = stallName;
        this.mainBusiness = mainBusiness;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public String getMainBusiness() {
        return mainBusiness;
    }

    public void setMainBusiness(String mainBusiness) {
        this.mainBusiness = mainBusiness;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
