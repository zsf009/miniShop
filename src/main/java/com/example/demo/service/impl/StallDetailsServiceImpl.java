package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.mapper.AccountMapper;
import com.example.demo.mapper.StallDetailsMapper;
import com.example.demo.mapper.StallMapper;
import com.example.demo.model.converter.StallConverter;
import com.example.demo.model.converter.StallDetailsConverter;
import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallDetailsDTO;
import com.example.demo.model.dto.StallSaveRequest;
import com.example.demo.model.entity.Account;
import com.example.demo.model.entity.Stall;
import com.example.demo.service.StallDetailsService;
import com.example.demo.service.StallService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 摊位 Service 实现类。
 */
@Service
public class StallDetailsServiceImpl implements StallDetailsService {

    private static final Logger log = LoggerFactory.getLogger(StallDetailsServiceImpl.class);

    /** 摊位名称与主营业务的最大字符数，按去首尾空格后计算 */
    private static final int TEXT_MAX_LENGTH = 20;

    private final StallDetailsMapper stallDetailsMapper;
    private final AccountMapper accountMapper;

    public StallDetailsServiceImpl(StallDetailsMapper stallDetailsMapper, AccountMapper accountMapper) {
        this.stallDetailsMapper = stallDetailsMapper;
        this.accountMapper = accountMapper;
    }
    @Override
    @Transactional(readOnly = true)
    public StallDetailsDTO getMyStallDetails(Long stallId) {
        requireOwner(stallId);
        // 查不到返回 null，表示老板还没填写摊位信息，不是错误
        return StallDetailsConverter.toDTO(stallDetailsMapper.selectByStallId(stallId));
    }



    /**
     * 校验 ownerId 合法、账号存在、且角色为老板。
     *
     * <p>ownerId 由 Controller 从已验签的 JWT 中取得，**不来自客户端传参**，
     * 因此「请求者就是这个账号」已由鉴权层保证。这里只负责业务校验：
     * 账号是否仍存在、角色是否为老板（消费者的 token 不能操作摊位）。
     */
    private void requireOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new BusinessException("摊主 ID 不合法");
        }
        Account account = accountMapper.selectById(ownerId);
        if (account == null) {
            // 入参 id 只进日志，不进 message
            log.warn("账号不存在, ownerId={}", ownerId);
            throw new BusinessException(404, "账号不存在");
        }
        if (!account.isOwner()) {
            log.warn("非老板账号访问摊位接口, ownerId={}, role={}", ownerId, account.getRole());
            throw new BusinessException("该账号不是老板账号");
        }
    }

    /** 去首尾空格，null 归一为空串，便于统一判空 */
    private String normalize(String text) {
        return text == null ? "" : text.trim();
    }
}
