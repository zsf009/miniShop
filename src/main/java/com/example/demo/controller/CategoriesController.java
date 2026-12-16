package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.model.dto.DishCategoryDTO;
import com.example.demo.service.StallDetailsService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/minishop/categories")
public class CategoriesController {

    private final StallDetailsService stallDetailsService;

    public CategoriesController(StallDetailsService stallDetailsService) {
        this.stallDetailsService = stallDetailsService;
    }
    /**
     *新增分组
     * @param categoryName 分组名称
     * @return 保存后的分组名称
     *
     */
    @PutMapping("/saveformCategoryName")
    public Result<DishCategoryDTO> saveCategory(@RequestParam String categoryName) {
        return Result.success(stallDetailsService.saveCategory(categoryName));
    }
}
