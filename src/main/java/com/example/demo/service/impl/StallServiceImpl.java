package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.mapper.AccountMapper;
import com.example.demo.mapper.StallMapper;
import com.example.demo.model.converter.StallConverter;
import com.example.demo.model.dto.StallDTO;
import com.example.demo.model.dto.StallSaveRequest;
import com.example.demo.model.entity.Account;
import com.example.demo.model.entity.Stall;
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
public class StallServiceImpl implements StallService {

    private static final Logger log = LoggerFactory.getLogger(StallServiceImpl.class);

    /** 摊位名称与主营业务的最大字符数，按去首尾空格后计算 */
    private static final int TEXT_MAX_LENGTH = 20;

    private final StallMapper stallMapper;
    private final AccountMapper accountMapper;

    public StallServiceImpl(StallMapper stallMapper, AccountMapper accountMapper) {
        this.stallMapper = stallMapper;
        this.accountMapper = accountMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StallDTO> listAll() {
        List<Stall> stalls = stallMapper.selectAllOrderByUpdatedAtDesc();
        List<StallDTO> result = new ArrayList<>(stalls.size());
        for (Stall stall : stalls) {
            result.add(StallConverter.toDTO(stall));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public StallDTO getByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        // 查不到返回 null，表示老板还没填写摊位信息，不是错误
        return StallConverter.toDTO(stallMapper.selectByOwnerId(ownerId));
    }

    @Override
    @Transactional
    public StallDTO save(Long ownerId, StallSaveRequest request) {
        requireOwner(ownerId);
        if (request == null) {
            throw new BusinessException("请求内容不能为空");
        }

        String stallName = normalize(request.getStallName());
        if (stallName.isEmpty()) {
            throw new BusinessException("请填写摊位名称");
        }
        if (stallName.length() > TEXT_MAX_LENGTH) {
            throw new BusinessException("摊位名称不能超过 " + TEXT_MAX_LENGTH + " 个字");
        }
        String mainBusiness = normalize(request.getMainBusiness());
        if (mainBusiness.isEmpty()) {
            throw new BusinessException("请填写主营业务");
        }
        if (mainBusiness.length() > TEXT_MAX_LENGTH) {
            throw new BusinessException("主营业务不能超过 " + TEXT_MAX_LENGTH + " 个字");
        }

        stallMapper.upsert(ownerId, stallName, mainBusiness);

        // 重新读出，使返回的 updatedAt 是数据库里的真实值（前端列表排序依赖它），
        // 不能用入参拼对象返回
        Stall saved = stallMapper.selectByOwnerId(ownerId);
        if (saved == null) {
            // upsert 刚写入却查不到，属不应发生的状态，交给全局处理器返回 500
            throw new IllegalStateException("摊位保存后读取失败, ownerId=" + ownerId);
        }
        return StallConverter.toDTO(saved);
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
