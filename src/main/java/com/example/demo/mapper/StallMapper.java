package com.example.demo.mapper;

import com.example.demo.model.entity.Stall;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 摊位数据访问接口。
 * 只负责数据存取，不含业务逻辑，不做 DTO 转换；返回值一律是 Entity 或基本类型。
 * SQL 定义在 resources/mapper/StallMapper.xml。
 */
@Mapper
public interface StallMapper {

    /**
     * 查询全部摊位，按更新时间倒序。
     *
     * <p>表中的摊位信息必然完整（记录在首次保存时才创建），故无需完整性过滤条件。
     * 本期不分页，原因见 {@link com.example.demo.service.StallService#listAll()}。
     *
     * @return 摊位列表，无数据时为空列表（不为 null）
     */
    List<Stall> selectAllOrderByUpdatedAtDesc();

    /**
     * 按摊位主键 ID 查询，用于摊位详情（菜单查询）时校验摊位是否存在并取基本信息。
     *
     * @param id 摊位 ID
     * @return 摊位实体，不存在时返回 null
     */
    Stall selectById(@Param("id") Long id);

    /**
     * 按摊主账号 ID 查询，owner_id 有唯一索引故最多一条。
     *
     * @param ownerId 摊主的账号 ID
     * @return 摊位实体，老板尚未填写摊位信息时返回 null
     */
    Stall selectByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * 保存摊位信息：不存在则插入，已存在则更新。
     *
     * <p>用 INSERT ... ON DUPLICATE KEY UPDATE 单语句完成，靠 uk_stall_owner
     * 唯一约束保证「一个老板只有一个摊位」，避免「先查再写」两步操作的并发重复插入。
     * updated_at 显式赋值，使内容未变化的重复保存也会刷新时间（列表排序依赖它）。
     *
     * @param ownerId      摊主的账号 ID
     * @param stallName    摊位名称，调用方需先完成去空格与长度校验
     * @param mainBusiness 主营业务，同上
     * @return 受影响行数（插入为 1，更新为 2，内容完全未变时可能为 0）
     */
    int upsert(@Param("ownerId") Long ownerId,
               @Param("stallName") String stallName,
               @Param("mainBusiness") String mainBusiness);
}
