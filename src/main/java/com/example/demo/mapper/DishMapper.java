package com.example.demo.mapper;

import com.example.demo.model.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品数据访问接口。
 * 只负责数据存取，不含业务逻辑，不做 DTO 转换；返回值一律是 Entity 或基本类型。
 * SQL 定义在 resources/mapper/DishMapper.xml。
 */
@Mapper
public interface DishMapper {

    /**
     * 按摊位 ID 查询其下全部菜品，按分组内排序号排列。
     *
     * <p>不过滤 status：售完（status=0）的菜品也要返回，由前端按 available=false
     * 显示删除线，故这里返回该摊位的全部菜品，交给 Service 按 categoryId 分组。
     *
     * @param stallId 摊位 ID
     * @return 菜品列表，无数据时为空列表（不为 null）
     */
    List<Dish> selectByStallId(@Param("stallId") Long stallId);
}
