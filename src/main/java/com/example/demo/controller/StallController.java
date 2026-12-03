package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallSaveRequest;
import com.example.demo.service.StallService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 摊位 Controller。
 * 只负责接收请求、调用 Service、返回结果，不包含业务逻辑。
 *
 * <p>同时承载两类路径：{@code /api/stalls}（消费者看全部摊位）与
 * {@code /api/owners/{ownerId}/stall}（老板看和改自己的摊位，后者是从属关系的自然表达），
 * 因此类上不加 {@code @RequestMapping} 前缀。
 *
 * <p>⚠️⚠️ <b>本期最大的安全缺口：这里的 ownerId 完全来自客户端，服务端不做任何身份认证。</b>
 * 前端登录后把 accountId 存在本地，调用时作为路径参数传回，服务端只校验
 * 「这个 ID 对应的账号是不是老板」，无法校验「请求者是不是这个账号」。
 * 改一下 URL 里的数字就能读写别人的摊位，其中 PUT 是越权写，危害最大。
 *
 * <p><b>本期代码不得部署到任何可被外部访问的环境。</b>
 * 下一个涉及登录态的需求必须首先改造：身份由服务端会话或签名令牌解析，
 * 路径不再接收 ownerId，接口改为「我的摊位」语义。
 */
@RestController
public class StallController {

    private final StallService stallService;

    public StallController(StallService stallService) {
        this.stallService = stallService;
    }

    /**
     * 查询摊位列表，按更新时间倒序
     * GET /api/stalls
     */
    @GetMapping("/api/stalls")
    public Result<List<StallDTO>> listStalls() {
        return Result.success(stallService.listAll());
    }

    /**
     * 查询某老板自己的摊位，未填写时 data 为 null
     * GET /api/owners/{ownerId}/stall
     */
    @GetMapping("/api/owners/{ownerId}/stall")
    public Result<StallDTO> getOwnerStall(@PathVariable Long ownerId) {
        return Result.success(stallService.getByOwnerId(ownerId));
    }

    /**
     * 保存某老板的摊位信息
     * PUT /api/owners/{ownerId}/stall
     */
    @PutMapping("/api/owners/{ownerId}/stall")
    public Result<StallDTO> saveOwnerStall(@PathVariable Long ownerId,
                                          @RequestBody StallSaveRequest request) {
        return Result.success(stallService.save(ownerId, request));
    }
}
