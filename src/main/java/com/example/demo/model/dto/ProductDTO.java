package com.example.demo.model.dto;

/**
 * 菜品对外结构，对应前端 types/product.ts 的 Product。
 *
 * <p>price 用 String 而非 BigDecimal：金额固定两位小数（如 "8.00"），
 * 若用数字经 JSON.parse 会丢掉尾随零变成 8，页面展示就成了「¥8」。
 * available 对应数据库 status（1→true，0→false），前端据此显示「售完」。
 */
public class ProductDTO {

    private Long id;
    private Long stallId;
    private Long categoryId;
    private String name;
    private String price;
    private Boolean available;

    public ProductDTO() {
    }

    public ProductDTO(Long id, Long stallId, Long categoryId, String name, String price, Boolean available) {
        this.id = id;
        this.stallId = stallId;
        this.categoryId = categoryId;
        this.name = name;
        this.price = price;
        this.available = available;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
