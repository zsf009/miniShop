package com.example.demo.service;

import com.example.demo.model.dto.DishCategoryDTO;
import com.example.demo.model.dto.StallDetailsDTO;

/**
 * 摊位详情（菜单）Service 接口。
 */
public interface StallDetailsService {

    /**
     * 查询某个摊位的菜单：摊位基本信息 + 分组及其下的菜品。
     *
     * <p>查看菜单不需要是老板，任何已登录用户都可查。
     *
     * @param stallId 摊位 ID
     * @return 嵌套的摊位详情结构
     * @throws com.example.demo.common.BusinessException stallId 不合法为 400；摊位不存在为 404
     */
    StallDetailsDTO getMyStallDetails(Long stallId);

    /**
     * 保存或更新一个分组。
     *
     * @param categoryName 分组名称
     * @return 保存后的分组名称
     */
    DishCategoryDTO saveCategory(String categoryName);
}
