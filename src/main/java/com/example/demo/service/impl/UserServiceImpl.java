package com.example.demo.service.impl;

import com.example.demo.common.BusinessException;
import com.example.demo.model.converter.UserConverter;
import com.example.demo.model.dto.UserDTO;
import com.example.demo.model.entity.User;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户 Service 实现类。
 * 负责业务逻辑处理。实际项目中会注入 Repository/Mapper 操作数据库。
 */
@Service
public class UserServiceImpl implements UserService {

    /**
     * 模拟数据源。
     * 实际项目中替换为 @Autowired UserRepository 或 UserMapper。
     */
    private final List<User> mockDatabase = List.of(
            new User(1L, "张三", "zhangsan@example.com"),
            new User(2L, "李四", "lisi@example.com"),
            new User(3L, "王五", "wangwu@example.com")
    );

    @Override
    public List<UserDTO> getAllUsers() {
        // Entity → DTO，不直接暴露数据库实体
        List<UserDTO> result = new ArrayList<>();
        for (User user : mockDatabase) {
            result.add(UserConverter.toDTO(user));
        }
        return result;
    }

    @Override
    public UserDTO getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("用户 ID 不合法");
        }
        return mockDatabase.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .map(UserConverter::toDTO)
                .orElseThrow(() -> new BusinessException(404, "用户不存在: id=" + id));
    }
}
