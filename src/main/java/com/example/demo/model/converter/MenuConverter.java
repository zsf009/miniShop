package com.example.demo.model.converter;

import com.example.demo.model.dto.ProductCategoryDTO;
import com.example.demo.model.dto.ProductDTO;
import com.example.demo.model.entity.Dish;
import com.example.demo.model.entity.DishCategory;

import java.math.RoundingMode;
import java.util.ArrayList;

/**
 * 菜单相关实体的转换器：Entity → DTO。
 *
 * <p>这里集中处理「数据库字段」到「前端契约字段」的差异，SQL 和 Service 都不用关心：
 * <ul>
 *     <li>price：BigDecimal → 固定两位小数字符串（如 8 → "8.00"），保证页面显示 ¥8.00</li>
 *     <li>status → available：1 → true（可售），其余 → false（售完）</li>
 *     <li>sort_order → sort：分组排序字段改名</li>
 * </ul>
 */
public class MenuConverter {

    private MenuConverter() {
        // 工具类，禁止实例化
    }

    /**
     * 菜品实体转 DTO。
     *
     * @param dish 菜品实体
     * @return 前端菜品结构
     */
    public static ProductDTO toProductDTO(Dish dish) {
        if (dish == null) {
            return null;
        }
        String price = dish.getPrice() == null
                ? null
                : dish.getPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
        boolean available = dish.getStatus() != null && dish.getStatus() == 1;
        return new ProductDTO(
                dish.getId(),
                dish.getStallId(),
                dish.getCategoryId(),
                dish.getName(),
                price,
                available
        );
    }

    /**
     * 分组实体转 DTO（不含菜品，菜品由 Service 分组后填入）。
     *
     * @param category 分组实体
     * @return 前端分组结构
     */
    public static ProductCategoryDTO toCategoryDTO(DishCategory category) {
        if (category == null) {
            return null;
        }
        return new ProductCategoryDTO(
                category.getId(),
                category.getStallId(),
                category.getName(),
                category.getSortOrder(),
                new ArrayList<>()
        );
    }
}
