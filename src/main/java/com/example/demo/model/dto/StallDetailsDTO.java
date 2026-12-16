package com.example.demo.model.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 摊位详情对外结构，对应前端 types/product.ts 的 StallDetails。
 *
 * <p>GET /stalls/Details 的响应体：摊位基本信息 + 分组及其下的菜品。
 * 前端据此渲染整页，categories 用空数组而非 null（无菜品时也能安全 .map）。
 */
public class StallDetailsDTO {

    private StallDTO stall;
    private List<ProductCategoryDTO> categories = new ArrayList<>();

    public StallDetailsDTO() {
    }

    public StallDetailsDTO(StallDTO stall, List<ProductCategoryDTO> categories) {
        this.stall = stall;
        this.categories = categories;
    }

    public StallDTO getStall() {
        return stall;
    }

    public void setStall(StallDTO stall) {
        this.stall = stall;
    }

    public List<ProductCategoryDTO> getCategories() {
        return categories;
    }

    public void setCategories(List<ProductCategoryDTO> categories) {
        this.categories = categories;
    }
}
