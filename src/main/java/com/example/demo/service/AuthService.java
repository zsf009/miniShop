package com.example.demo.service;

import com.example.demo.model.dto.LoginRequest;
import com.example.demo.model.dto.SessionDTO;

/**
 * 登录 Service 接口。
 *
 * <p>本期为固定账号登录，服务端**不保存任何会话状态**：登录成功只返回登录态数据，
 * 由前端持久化。因此后台服务重启不影响用户的登录状态（需求 MS-1-01 登录状态规则）。
 */
public interface AuthService {

    /**
     * 校验账号密码与所选角色，返回登录态。
     *
     * <p>校验顺序固定为：账号非空 → 密码非空 → 角色非空且合法 → 账号密码匹配 → 角色匹配。
     * **账号密码必须先于角色校验**，顺序颠倒会导致用错密码时提示「请切换角色」，
     * 等于泄露了账号存在性。
     *
     * <p>账号不存在与密码错误返回完全相同的文案，防止通过提示语反推账号是否存在。
     *
     * @param request 登录入参；账号去首尾空格后校验，密码原样校验（空格可能是密码的一部分）
     * @return 登录态（不含密码）
     * @throws com.example.demo.common.BusinessException 入参为空或不合法、账号密码不匹配、
     *                                                   角色与账号实际角色不一致，均为 code=400
     */
    SessionDTO login(LoginRequest request);
}
