package com.example.demo.service;

import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallSaveRequest;

import java.util.List;

/**
 * 摊位 Service 接口。
 */
public interface StallService {

    /**
     * 查询消费者可见的摊位列表，按更新时间倒序（最近填写或修改的排最前）。
     *
     * <p>表中的摊位信息必然完整（记录在老板首次保存时才创建），因此无需过滤未填写的摊位。
     *
     * <p>⚠️ **本期刻意不分页**，与 skill `ms-coding-standards`「列表查询必须分页」相悖。
     * 依据是本期账号固定、最多 3 个摊位（需求 MS-1-01 与 MS-1-01 后端开发文档第七章均已表态）。
     * **这不是可沿用的先例**：进入「附近摊位发现」需求时摊位数量会增长，
     * 届时必须改为分页或按距离截断。
     *
     * @return 摊位列表，无数据时为空列表（不为 null）
     */
    List<StallDTO> listAll();

    /**
     * 查询某个老板自己的摊位。
     *
     * @param ownerId 摊主的账号 ID
     * @return 摊位信息；**老板尚未填写时返回 null，这是正常情况而非错误**
     * @throws com.example.demo.common.BusinessException ownerId 不合法或账号角色不是老板为 400；
     *                                                   账号不存在为 404
     */
    StallDTO getByOwnerId(Long ownerId);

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
    StallDTO save(Long ownerId, StallSaveRequest request);
}
