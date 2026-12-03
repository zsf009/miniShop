package com.example.demo.model.converter;

import com.example.demo.model.dto.SessionDTO;
import com.example.demo.model.entity.Account;

/**
 * Account 实体到对外 DTO 的转换器。
 *
 * <p>唯一职责是把账号转成登录态结构，**并剔除密码字段**。
 * 不提供 toEntity：账号是固定种子数据，不存在由外部入参构造账号实体的场景。
 */
public class AccountConverter {

    private AccountConverter() {
        // 工具类，禁止实例化
    }

    /**
     * 转为登录态 DTO。
     * 密码字段不参与转换，因此不可能随响应泄露。
     *
     * @param account 账号实体，为 null 时返回 null
     * @param token   已签发的 JWT，由 Service 传入；Converter 不负责签发
     */
    public static SessionDTO toSessionDTO(Account account, String token) {
        if (account == null) {
            return null;
        }
        return new SessionDTO(account.getId(), account.getAccountName(), account.getRole(), token);
    }
}
