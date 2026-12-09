package com.example.demo.service;

import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.model.dto.StallSaveRequest;

import java.util.List;

/**
 * 摊位 Service 接口。
 */
public interface StallDetailsService {



    /**
     * 查询某个老板自己的摊位。
     *
     * @param ownerId 摊主的账号 ID
     * @return 摊位信息；**老板尚未填写时返回 null，这是正常情况而非错误**
     * @throws com.example.demo.common.BusinessException ownerId 不合法或账号角色不是老板为 400；
     *                                                   账号不存在为 404
     */
    StallDetailsDTO getMyStallDetails(Long ownerId);

    /**
     * 保存某个老板的摊位信息，不存在则创建、已存在则覆盖。
     *
     * <p>名称与主营业务都必填，去首尾空格后长度须为 1–20 字。
     * 每次保存都会刷新更新时间，使该摊位重新排到列表最前。
     *
     * @param ownerId 摊主的账号 ID
     * @param request 摊位信息入参
     * @return 保存后**从数据库重新读出**的记录，其 updatedAt 是数据库里的真实值
     * @throws com.example.demo.common.BusinessException ownerId 不合法、必填项为空、超长、
     *                                                   账号角色不是老板为 400；账号不存在为 404
     */
//    StallDTO save(Long ownerId, StallSaveRequest request);
}
