package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.mapper.DishCategoryMapper;
import com.example.demo.mapper.DishMapper;
import com.example.demo.mapper.StallMapper;
import com.example.demo.model.converter.MenuConverter;
import com.example.demo.model.converter.StallConverter;
import com.example.demo.model.dto.DishCategoryDTO;
import com.example.demo.model.dto.ProductCategoryDTO;
import com.example.demo.model.dto.ProductDTO;
import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.model.entity.Dish;
import com.example.demo.model.entity.DishCategory;
import com.example.demo.model.entity.Stall;
import com.example.demo.service.StallDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 摊位详情（菜单）Service 实现类。
 *
 * <p>三次单表查询后在内存里组装嵌套结构：摊位 → 分组 → 菜品。
 * 不用 JOIN 是因为一个摊位的分组、菜品是多对多层级，JOIN 会产生笛卡尔积，
 * 在 Java 里组装更清晰，且三次都是走索引的简单查询。
 */
@Service
public class StallDetailsServiceImpl implements StallDetailsService {

    private static final Logger log = LoggerFactory.getLogger(StallDetailsServiceImpl.class);

    private final StallMapper stallMapper;
    private final DishCategoryMapper dishCategoryMapper;
    private final DishMapper dishMapper;

    public StallDetailsServiceImpl(StallMapper stallMapper,
                                   DishCategoryMapper dishCategoryMapper,
                                   DishMapper dishMapper) {
        this.stallMapper = stallMapper;
        this.dishCategoryMapper = dishCategoryMapper;
        this.dishMapper = dishMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StallDetailsDTO getMyStallDetails(Long stallId) {
        // 1. 参数与摊位存在性校验
        if (stallId == null || stallId <= 0) {
            throw new BusinessException("摊位 ID 不合法");
        }
        Stall stall = stallMapper.selectById(stallId);
        if (stall == null) {
            // 入参 id 只进日志，不进 message
            log.warn("摊位不存在, stallId={}", stallId);
            throw new BusinessException(404, "摊位不存在");
        }

        // 2. 查分组（隐藏分组已由 SQL 过滤）、查菜品（含售完的）
        List<DishCategory> categories = dishCategoryMapper.selectByStallId(stallId);
        List<Dish> dishes = dishMapper.selectByStallId(stallId);

        // 3. 按 categoryId 把菜品分组，便于按分组顺序装配
        Map<Long, List<ProductDTO>> productsByCategory = new HashMap<>();
        for (Dish dish : dishes) {
            ProductDTO product = MenuConverter.toProductDTO(dish);
            productsByCategory.computeIfAbsent(dish.getCategoryId(), k -> new ArrayList<>()).add(product);
        }

        // 4. 按分组顺序产出：分组下的菜品为空则给 []；孤立菜品（分组不存在或已隐藏）记 warn 丢弃
        List<ProductCategoryDTO> categoryDTOs = new ArrayList<>();
        for (DishCategory category : categories) {
            List<ProductDTO> products = productsByCategory.remove(category.getId());
            if (products == null) {
                products = new ArrayList<>();
            }
            categoryDTOs.add(new ProductCategoryDTO(
                    category.getId(),
                    category.getStallId(),
                    category.getName(),
                    category.getSortOrder(),
                    products
            ));
        }
        if (!productsByCategory.isEmpty()) {
            log.warn("存在无归属分组的菜品，已忽略, stallId={}, categoryIds={}", stallId, productsByCategory.keySet());
        }

        // 5. 组装结果，摊位基本信息复用 StallConverter
        return new StallDetailsDTO(StallConverter.toDTO(stall), categoryDTOs);
    }

    @Override
    @Transactional
    public DishCategoryDTO saveCategory(String categoryName) {
        // 1. 参数校验
        if (categoryName == null || categoryName.isEmpty()) {
            throw new BusinessException("分组名称不能为空");
        }
        // 2. 检查分组是否存在
        DishCategory existingCategory = dishCategoryMapper.selectByName(categoryName);
        if (existingCategory != null) {
            // 分组已存在，更新
            existingCategory.setName(categoryName);
            dishCategoryMapper.updateById(existingCategory);
            return new DishCategoryDTO(existingCategory.getId());
        }
        // 3. 分组不存在，创建新分组
        DishCategory newCategory = new DishCategory();
        newCategory.setName(categoryName);
        newCategory.setSortOrder(0);
        dishCategoryMapper.insert(newCategory);
        return new DishCategoryDTO(newCategory.getId());
    }
}
