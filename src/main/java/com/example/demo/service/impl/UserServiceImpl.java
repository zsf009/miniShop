package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.mapper.UserMapper;
import com.example.demo.model.converter.UserConverter;
import com.example.demo.model.dto.UserDTO;
import com.example.demo.model.entity.User;
import com.example.demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户 Service 实现类。
 * 唯一的业务逻辑层：参数校验、抛 BusinessException、Entity → DTO 转换都在这里完成。
 * 数据存取全部经 UserMapper，不再有内存 mock 数据。
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    /**
     * 列表查询的条数上限。
     * 编码规范禁止无界查询，而 GET /api/users 的现有契约是返回裸数组，
     * 故此处以固定上限兜底。正式分页结构待首个列表类业务需求统一定义。
     */
    private static final int DEFAULT_LIST_LIMIT = 200;

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        List<User> users = userMapper.selectList(0L, DEFAULT_LIST_LIMIT);
        // Entity → DTO，不直接暴露数据库实体；无数据时返回空列表而非 null
        List<UserDTO> result = new ArrayList<>(users.size());
        for (User user : users) {
            result.add(UserConverter.toDTO(user));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("用户 ID 不合法");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            // 入参值只进日志，不进 message——message 会被前端直接展示给用户
            log.warn("用户不存在, id={}", id);
            throw new BusinessException(404, "用户不存在");
        }
        return UserConverter.toDTO(user);
    }
}
