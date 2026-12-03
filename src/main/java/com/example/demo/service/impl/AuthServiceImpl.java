package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.mapper.AccountMapper;
import com.example.demo.model.converter.AccountConverter;
import com.example.demo.model.dto.LoginRequest;
import com.example.demo.model.dto.SessionDTO;
import com.example.demo.model.entity.Account;
import com.example.demo.security.JwtService;
import com.example.demo.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录 Service 实现类。
 *
 * <p>校验通过后签发 JWT，服务端不保存会话状态。
 *
 * <p>⚠️ 本期为固定账号 + 明文密码，**上线前必须替换的两处**：
 * <ol>
 *   <li>密码比对改为加盐哈希校验，不再做明文 equals</li>
 *   <li>角色不匹配时改回统一的「账号或密码错误」文案 —— 当前的明确提示会泄露账号存在性，
 *       本期是为降低高频误操作成本而刻意取舍（需求 MS-1-01 第二章已说明）</li>
 * </ol>
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    /** 账号不存在与密码错误共用的文案，两种情况必须完全一致 */
    private static final String CREDENTIAL_ERROR = "账号或密码错误";

    private final AccountMapper accountMapper;
    private final JwtService jwtService;

    public AuthServiceImpl(AccountMapper accountMapper, JwtService jwtService) {
        this.accountMapper = accountMapper;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDTO login(LoginRequest request) {
        if (request == null) {
            throw new BusinessException("请求内容不能为空");
        }

        // 账号去首尾空格：用户复制粘贴时容易带上看不见的空格
        String account = request.getAccount() == null ? "" : request.getAccount().trim();
        if (account.isEmpty()) {
            throw new BusinessException("账号不能为空");
        }
        // 密码原样校验，不做任何去空格处理：空格可能是密码的一部分
        String password = request.getPassword();
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        String role = request.getRole() == null ? "" : request.getRole().trim();
        if (role.isEmpty()) {
            throw new BusinessException("角色不能为空");
        }
        if (!Account.ROLE_OWNER.equals(role) && !Account.ROLE_CUSTOMER.equals(role)) {
            log.warn("登录失败, 角色参数不合法: role={}", role);
            throw new BusinessException("角色参数不合法");
        }

        // 先验账号密码，再验角色。颠倒顺序会泄露账号存在性
        Account stored = accountMapper.selectByAccountName(account);
        if (stored == null || !password.equals(stored.getPassword())) {
            // 账号名可记日志，密码在任何级别的日志中都不出现
            log.warn("登录失败, 账号或密码错误: account={}", account);
            throw new BusinessException(CREDENTIAL_ERROR);
        }

        if (!role.equals(stored.getRole())) {
            log.warn("登录失败, 角色不匹配: account={}, 选择={}, 实际={}", account, role, stored.getRole());
            throw new BusinessException(stored.isOwner()
                    ? "该账号是老板账号，请切换到老板登录"
                    : "该账号是消费者账号，请切换到消费者登录");
        }

        return AccountConverter.toSessionDTO(stored, jwtService.issueToken(stored));
    }
}
