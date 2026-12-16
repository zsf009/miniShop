package com.example.demo.model.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜品分组对外结构，对应前端 types/product.ts 的 ProductCategory。
 *
 * <p>sort 对应数据库 sort_order，前端声明但自己不重排，展示顺序即为接口返回顺序。
 * products 是该分组下的菜品，无菜品时为空数组而非 null（前端直接 .map 渲染）。
 */
public class ProductCategoryDTO {

    private Long id;
    private Long stallId;
    private String name;
    private Integer sort;
    private List<ProductDTO> products = new ArrayList<>();

    public ProductCategoryDTO() {
    }

    public ProductCategoryDTO(Long id, Long stallId, String name, Integer sort, List<ProductDTO> products) {
        this.id = id;
        this.stallId = stallId;
        this.name = name;
        this.sort = sort;
        this.products = products;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public List<ProductDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductDTO> products) {
        this.products = products;
    }
}
