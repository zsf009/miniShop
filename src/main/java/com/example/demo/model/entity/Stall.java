package com.example.demo.model.entity;

import java.time.LocalDateTime;

/**
 * 摊位实体，对应数据库表 `stall`。
 * 字段由 MyBatis 经无参构造 + setter 映射（下划线列名自动转驼峰）。
 *
 * <p>记录在老板首次保存摊位信息时创建，故表中存在的摊位信息必然完整
 * （名称与主营业务都非空），消费者列表查询不需要额外的完整性过滤。
 */
public class Stall {

    private Long id;
    private Long ownerId;
    private String stallName;
    private String mainBusiness;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Stall() {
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
