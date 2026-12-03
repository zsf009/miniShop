package com.example.demo.mapper;

import com.example.demo.model.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户数据访问接口。
 * 只负责数据存取，不含业务逻辑，不做 DTO 转换；返回值一律是 Entity 或基本类型。
 * SQL 定义在 resources/mapper/UserMapper.xml。
 */
@Mapper
public interface UserMapper {

    /**
     * 分页查询用户，按 ID 升序。
     *
     * @param offset 偏移量，从 0 开始
     * @param size   本页条数
     * @return 用户列表，无数据时为空列表（不为 null）
     */
    List<User> selectList(@Param("offset") long offset, @Param("size") int size);

    /**
     * 按 ID 查询用户。
     *
     * @param id 用户 ID
     * @return 用户实体，不存在时返回 null
     */
    User selectById(@Param("id") Long id);
}
