package com.example.demo.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 摊位实体，对应数据库表 `stall`。
 * 字段由 MyBatis 经无参构造 + setter 映射（下划线列名自动转驼峰）。
 *
 * <p>记录在老板首次保存摊位信息时创建，故表中存在的摊位信息必然完整
 * （名称与主营业务都非空），消费者列表查询不需要额外的完整性过滤。
 */
public class StallDetails {

    private Long id;
    private Long stallId;
    private Long categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer sortOrder;
    private Boolean status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;



    public StallDetails() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
    }
    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getStallName() {
        return name;
    }

    public void setStallName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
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
