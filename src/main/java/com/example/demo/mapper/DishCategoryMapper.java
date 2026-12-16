package com.example.demo.mapper;

import com.example.demo.model.entity.DishCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品分组数据访问接口，对应表 `dish_category`。
 * SQL 定义在 resources/mapper/DishCategoryMapper.xml。
 */
@Mapper
public interface DishCategoryMapper {

    /**
     * 查询某摊位下显示的分组（status=1），按 sort_order、id 升序。
     *
     * <p>隐藏分组（status=0）不返回，前端展示顺序即为接口返回顺序。
     *
     * @param stallId 摊位 ID
     * @return 分组列表，无数据时为空列表（不为 null）
     */
    List<DishCategory> selectByStallId(@Param("stallId") Long stallId);

    /**
     * 根据名称查询分组。
     *
     * @param name 分组名称
     * @return 分组实体，无数据时为 null
     */
    DishCategory selectByName(@Param("name") String name);

    /**
     * 更新一个分组。
     *
     * @param category 分组实体
     */
    DishCategory updateById(DishCategory category);

    /**
     * 插入一个分组。
     *
     * @param category 分组实体
     * @return 插入后的分组实体，包含 id 字段
     */
    DishCategory insert(DishCategory category);
}
