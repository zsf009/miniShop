package com.example.demo.mapper;

import com.example.demo.model.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账号数据访问接口。
 * 只负责数据存取，不含业务逻辑，不做 DTO 转换；返回值一律是 Entity 或基本类型。
 * SQL 定义在 resources/mapper/AccountMapper.xml。
 *
 * <p>账号是固定种子数据，本期只有读方法，没有增删改。
 */
@Mapper
public interface AccountMapper {

    /**
     * 按账号名查询，账号名有唯一索引故最多一条。
     *
     * @param accountName 账号名，调用方需先去首尾空格
     * @return 账号实体（含密码，仅供 Service 比对），不存在时返回 null
     */
    Account selectByAccountName(@Param("accountName") String accountName);

    /**
     * 按 ID 查询。
     *
     * @param id 账号 ID
     * @return 账号实体，不存在时返回 null
     */
    Account selectById(@Param("id") Long id);
}
